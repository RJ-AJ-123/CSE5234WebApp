"""Lab 11, Objective 3 (optional): RAG over the OSU College of Engineering
Strategic Plan 2018.

Follows the LangChain RAG tutorial, updated for LangChain 1.x:
  Indexing:   load the PDF -> split into chunks -> embed -> store in a vector store
  Retrieval:  find the chunks most similar to the question
  Generation: give the question plus those chunks to the model, which must
              answer only from them and cite page numbers

Run:  .venv/bin/python rag_app.py [path/to/plan.pdf]
Needs OPENAI_API_KEY in .env and the PDF from Carmen (Labs folder).
"""

import sys
import warnings
from pathlib import Path

from dotenv import load_dotenv
from langchain.chat_models import init_chat_model

# The tutorial's PyPDFLoader lives in langchain-community, which now warns that it
# is being sunset. It still works; hide the warning so the output stays readable.
warnings.filterwarnings("ignore", category=DeprecationWarning, module="langchain_community")
warnings.filterwarnings("ignore", message=".*langchain-community.*")
from langchain_community.document_loaders import PyPDFLoader  # noqa: E402
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.vectorstores import InMemoryVectorStore
from langchain_openai import OpenAIEmbeddings
from langchain_text_splitters import RecursiveCharacterTextSplitter

HERE = Path(__file__).parent
load_dotenv(HERE / ".env")

PDF_PATH = Path(sys.argv[1]) if len(sys.argv) > 1 else HERE / "Engineering_Strategic-Plan_2018.pdf"
CHAT_MODEL = "gpt-4o-mini"
EMBEDDING_MODEL = "text-embedding-3-small"
TOP_K = 4

QUESTION = (
    "How did OSU plan to measure the success of the MGEL degree program, "
    "a strategic initiative in the College of Engineering?"
)

PROMPT = ChatPromptTemplate.from_messages(
    [
        (
            "system",
            "You answer questions about the Ohio State University College of Engineering "
            "Strategic Plan 2018. Use ONLY the context below. If the context does not contain "
            "the answer, say you don't know. List each measure with its target and deadline, "
            "and cite the page number(s) you used. The plan is a series of tables pairing each "
            "strategy with its metric, and a chunk can contain parts of several unrelated goals: "
            "include a metric only if the context explicitly ties it to the subject of the "
            "question.\n\nContext:\n{context}",
        ),
        ("user", "{question}"),
    ]
)


def section(title: str) -> None:
    print(f"\n=== {title} ===")


def page_of(doc) -> str:
    """Printed page label if the PDF has one, otherwise the 1-based PDF page."""
    return str(doc.metadata.get("page_label") or doc.metadata.get("page", 0) + 1)


# ---------------------------------------------------------------------------
# 1. Indexing
# ---------------------------------------------------------------------------
section("1. Indexing")
pages = PyPDFLoader(str(PDF_PATH)).load()
print(f"Loaded {len(pages)} pages from {PDF_PATH.name}")

splitter = RecursiveCharacterTextSplitter(chunk_size=1000, chunk_overlap=200, add_start_index=True)
chunks = splitter.split_documents(pages)
print(f"Split into {len(chunks)} chunks (1000 characters, 200 overlap)")

vector_store = InMemoryVectorStore(OpenAIEmbeddings(model=EMBEDDING_MODEL))
vector_store.add_documents(chunks)
print(f"Embedded with {EMBEDDING_MODEL} and stored in an in-memory vector store")

model = init_chat_model(CHAT_MODEL, model_provider="openai", temperature=0)


# ---------------------------------------------------------------------------
# 2. Retrieval + generation
# ---------------------------------------------------------------------------
def ask(question: str, show_sources: bool = True) -> None:
    docs = vector_store.similarity_search(question, k=TOP_K)
    context = "\n\n".join(f"[page {page_of(d)}]\n{d.page_content}" for d in docs)
    answer = model.invoke(PROMPT.invoke({"context": context, "question": question}))

    print("Q:", question)
    print("\nA:", answer.content)
    if show_sources:
        print(f"\nRetrieved {len(docs)} chunks:")
        for i, d in enumerate(docs, 1):
            snippet = " ".join(d.page_content.split())[:160]
            print(f"  {i}. page {page_of(d)}: {snippet}...")


section("2. Question from the lab")
ask(QUESTION)

# ---------------------------------------------------------------------------
# 3. Interactive: ask your own questions about the document
# ---------------------------------------------------------------------------
section("3. Ask your own question (press Enter on an empty line to quit)")
try:
    while True:
        question = input("\nQuestion: ").strip()
        if not question:
            break
        ask(question)
except (EOFError, KeyboardInterrupt):
    print()
print("Bye!")
