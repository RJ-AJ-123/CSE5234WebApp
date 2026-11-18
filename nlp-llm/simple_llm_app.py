"""Lab 11, Objective 2: a simple LLM application with LangChain.

Follows the LangChain "Build a simple LLM application with chat models and
prompt templates" tutorial, updated for LangChain 1.x:
  1. initialize a chat model
  2. send messages directly
  3. stream the response
  4. use a prompt template (prompt | model chain)
plus a very simple question, as the lab asks.

Run:  .venv/bin/python simple_llm_app.py
Needs OPENAI_API_KEY in .env (see .env.example).
"""

from pathlib import Path

from dotenv import load_dotenv
from langchain.chat_models import init_chat_model
from langchain_core.messages import HumanMessage, SystemMessage
from langchain_core.prompts import ChatPromptTemplate

load_dotenv(Path(__file__).parent / ".env")

MODEL = "gpt-4o-mini"


def section(title: str) -> None:
    print(f"\n=== {title} ===")


# 1. Initialize the chat model.
model = init_chat_model(MODEL, model_provider="openai", temperature=0)

# 2. Send messages directly: a system instruction and the user's text.
section("1. Direct messages")
messages = [
    SystemMessage("Translate the following from English into Italian"),
    HumanMessage("hi!"),
]
response = model.invoke(messages)
print(response.content)

# 3. Stream the same request token by token.
section("2. Streaming")
for token in model.stream(messages):
    print(token.content, end="|", flush=True)
print()

# 4. Prompt template: the instruction and text become variables.
section("3. Prompt template")
prompt_template = ChatPromptTemplate.from_messages(
    [
        ("system", "Translate the following from English into {language}"),
        ("user", "{text}"),
    ]
)
prompt = prompt_template.invoke({"language": "Italian", "text": "hi!"})
print("Prompt messages:", prompt.to_messages())
print("Answer:", model.invoke(prompt).content)

# The template piped into the model is a reusable chain.
chain = prompt_template | model
for language in ["Spanish", "Chinese"]:
    answer = chain.invoke({"language": language, "text": "Good morning, how are you?"})
    print(f"{language}: {answer.content}")

# 5. A very simple question (Lab 11 Objective 2).
section("4. A simple question")
question = "What is the capital of Ohio? Answer in one sentence."
print("Q:", question)
print("A:", model.invoke(question).content)

# 6. Interactive translator: the user supplies the language and the text.
section("5. Try it yourself (press Enter on an empty line to quit)")
try:
    while True:
        text = input("\nText to translate: ").strip()
        if not text:
            break
        language = input("Into which language? ").strip() or "Italian"
        print("Translation:", chain.invoke({"language": language, "text": text}).content)
except (EOFError, KeyboardInterrupt):
    print()
print("Bye!")
