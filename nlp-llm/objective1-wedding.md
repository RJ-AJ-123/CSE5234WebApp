# Lab 11, Objective 1: Planning a Wedding with an LLM

Tool: ChatGPT (web), one conversation. Shared conversation: https://chatgpt.com/share/6afc89f5-fbb0-83ea-9f5e-acb8e7c5c212

Scenario: wedding of Nikhita Gowda and Kartik Aaryan, December 15, 2026, Columbus, Ohio, 500 guests.

## 1. Prompts

Prompts are listed in the order they were sent. "Result" describes how well each one worked.

| # | Prompt | Technique | Result |
|---|---|---|---|
| 1 | `plan a wedding` | None (baseline) | **Did not work** as a planning prompt: no context, so the model could only ask generic questions (date, location, guests, budget, priorities). Kept as the "bad prompt" baseline. |
| 2 | `You are a senior wedding planner in Columbus, Ohio with 15 years of experience. Plan a wedding for Nikhita Gowda and Kartik Aaryan on December 15, 2026 in Columbus, Ohio, for 500 guests. Before giving a plan, ask me up to 8 clarifying questions you need answered (budget, culture/traditions, ceremony style, etc.). Ask them as a numbered list and wait for my answers.` | Role, context, constraints, ask-before-answer | **Worked.** Eight specific questions (budget, traditions, multi-day events, venue style, food, travel, priorities). |
| 3 | Answers to the 8 questions: $250,000 total budget; South Indian (Kannada) Hindu ceremony plus a short Western-style reception; welcome dinner and sangeet on Dec 14, ceremony and reception on Dec 15; date fixed, nothing booked; one elegant indoor location; mostly vegetarian Indian food, beer and wine at the reception only; ~300 out-of-town guests needing hotel blocks, CMH pickup and shuttles; priorities: guest comfort in winter, authentic traditions, food, full accessibility for elderly relatives. | Supplying context | **Worked.** Gave the model the constraints every later answer depended on. |
| 4 | `Based on my answers, give me a high-level plan as a table: area, key decisions, estimated cost, deadline. Areas: venue, catering, ceremony & rituals, decor, entertainment, attire, photography, guest travel & lodging, timeline, contingency.` | Task decomposition, output format | **Partly worked.** Complete-looking $250,000 table, but the answer used web search (it cited hotel pages), which the lab forbids, and the costs were unexplained. |
| 5 | `From now on, do not search the web; answer only from your own knowledge and say when you are unsure. I want to check your numbers: 1. Catering is $100,000. Show step by step how many meals across all events this covers and the cost per meal. Is that realistic for Indian catering in Columbus? 2. You said the venue costs only $30,000 for two days, two ballrooms and 500 guests. What assumptions is that based on? What is a realistic range? 3. Which 3 numbers in your table are you least confident about, and why?` | Constraint (no search), step-by-step reasoning, interrogation | **Worked best.** The model admitted its figures were allocations, not costed estimates, raised catering to $110k–$145k and venue to ~$40k, and showed the plan actually came to ~$280,000. |
| 6 | `The budget is a hard cap of $250,000. Rebalance the plan to fit it using your revised catering ($120,000) and venue ($40,000) estimates. Show the new table with every line, and list each cut you made, what the guests lose because of it, and why you chose that cut over others. Do not cut guest safety, accessibility, or food quality.` | Hard constraint, trade-off reasoning | **Worked.** Balanced table; $30,000 of cuts from décor, entertainment, attire and video, each with its trade-off. |
| 7 | `You said only four weeks remain. Be honest: is it realistic to book a 500-guest hotel venue, an Indian caterer and a Kannada priest in Columbus for December 14–15 with four weeks' notice, in the holiday season? What is the probability each one is already booked, and what is the backup plan if the first-choice venue is unavailable?` + weather-risk prompt + hour-by-hour run-sheet prompt (sent together) | Interrogation, scenario planning | **Worked.** The model refused to invent probabilities, admitted it had made the timeline sound too easy, assigned the $25,000 contingency to five weather risks, and produced run sheets for both days. |
| 8 | `Now act as a skeptical financial advisor reviewing this whole plan. Find contradictions, missing items, and costs that are likely underestimated (for example: the contingency is now fully assigned to weather, the 250 non-sangeet guests have no dinner on Dec 14, vendor tips, permits, insurance). Then give a revised final budget that still stays at $250,000, and say what you would cut.` | Persona switch, self-critique | **Partly worked.** Found real gaps (no Dec 14 dinner for 250 guests, insurance, gratuities), but claimed its earlier table totaled $255,000 (false; it was $250,000) and produced a new table that summed to $245,000 while claiming $250,000. |
| 9 | `Check your arithmetic. Your previous rebalanced table was 40+120+6+10+4+10+8+15+12+25 = $250,000, not $255,000. Your new table adds up to $245,000, not $250,000, and planned spending is $224,000, not $229,000. Recalculate every total line by line, explain what went wrong, and give the corrected final table.` | Verification with concrete evidence | **Worked.** Admitted both errors, recalculated with running totals, final $224,000 planned + $26,000 contingency = $250,000. |
| 10 | `Summarize the final wedding plan in under 300 words: dates and schedule, venue approach, ceremony, food, guest experience, final budget by category, and the top 3 risks with their mitigations.` | Output length and structure | **Worked.** Final summary (section 2). |

Discarded prompts (drafted, not sent): separate prompts per area, e.g. `Venue: suggest 3 types of venues in Columbus that can hold 500 guests...` and `Catering for 500 guests ... estimate cost per head`. Dropped because prompt 4 (one table covering every area) followed by targeted follow-ups on the weakest numbers was faster and kept the budget consistent across areas.

## 2. Summary of the event suggested by the LLM

A two-day, all-indoor wedding in one accessible Columbus hotel, December 14–15, 2026, within a $250,000 hard cap.

- **December 14:** setup and guest arrivals; welcome dinner and sangeet for 250 guests (about 6–10 p.m.) with family performances; a simple supper for the other 250 guests.
- **December 15:** breakfast; Kannada Hindu ceremony about 9 a.m.–noon (timing set by the priest's muhurta); vegetarian lunch; protected afternoon rest; reception about 6–9:30 p.m. with a short Western-style program.
- **Venue:** one hotel with suitable rooms; backups are another large hotel or an event venue next to guest hotels. Catering permission, ceremonial fire approval and accessible mandap access must be confirmed before signing.
- **Guests:** discounted guest-paid room blocks, scheduled airport (CMH) transfers, accessible vehicles, indoor waiting areas, quiet seating and help for elderly guests; long-distance guests encouraged to arrive December 12–13.
- **Budget:** venue $40k, catering and beverages $120k, ceremony $6k, décor $5k, entertainment/AV $4k, attire $5k, photography $5k, guest transport $18k, planning $12k, insurance/permits $3k, accessibility $3k, gratuities $3k, contingency $26k.
- **Top risks:** short-notice availability of venue, caterer and priest; winter weather and flight disruption; cost overruns (all figures are unverified allowances, not quotes).

## 3. What I learned

My approach in one line: **set hard constraints first, make soft adjustments second, and question the answers often.** My style was investigative rather than just curious.

- **Hard constraints first.** `plan a wedding` gave only generic questions. Once I fixed the non-negotiables (date, city, 500 guests, a $250,000 hard cap, accessibility for elderly relatives, no web search), every later answer had to work inside them.
- **Let the model ask before it answers.** Asking it for clarifying questions surfaced decisions I had not thought of (multi-day events, room blocks, ritual timing).
- **Soft adjustments second.** With the frame fixed, I refined one area at a time: catering math, venue assumptions, weather, schedule. Each change stayed consistent with the budget instead of starting over.
- **Make it explain trade-offs.** "Stay within $250,000 and do not cut safety, accessibility or food quality" produced explicit cuts with reasons, not vague advice.
- **Question often.** The first table looked complete and authoritative, but when I asked how each number was calculated, the model admitted the figures were only allocations and the plan was really about $30,000 over budget.
- **Check the math yourself.** It "confessed" to an arithmetic error it had not made ($255,000) and then introduced a real one ($245,000). It only fixed this when I wrote out the exact sums.
- **Concrete challenges beat vague ones.** "Check your arithmetic: 40+120+... = $250,000" got a correct line-by-line recalculation; "are you sure?" alone would not.
- **Asking for what it cannot know exposes its limits.** When I asked for booking probabilities, it said it could not give them honestly instead of inventing numbers, and it admitted it had made the four-week timeline sound too easy.
- **Control the tool, not just the prompt.** ChatGPT searched the web on its own in one answer despite the lab rule; I had to forbid it explicitly.
- **Different from searching.** A search gives sources I have to evaluate; an LLM gives one confident answer whose assumptions I have to draw out. The work moves from finding information to verifying it.
