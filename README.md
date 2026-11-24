# Video 15: Spring AI (bonus)

Add Ask VegaCon, a chat on every page that answers from the real schedule.

**Start:** `15-start` · **Answer:** `15-end` · **Needs:** JDK 27, Docker, and an OpenAI API key

```bash
export OPENAI_API_KEY=your-key
```

In IntelliJ, set it in the run configuration's environment variables instead. Without a key the app still starts, and the chat says it isn't set up.

Each step below copies the code from a commit on `15-end`. Run its command from your clone.

## 1. Add the Spring AI OpenAI starter

This adds the Spring AI 2.0.2 BOM and `spring-ai-starter-model-openai` to `pom.xml`. `application.yaml` gets the key, the model, and switches off the starter's other models, since we only chat.

```bash
git restore --source=origin/15-end~6 -- pom.xml src
```

Reload Maven in your IDE after this step.

## 2. Add the chat to every page

This adds the chat box, its JavaScript, the system prompt in `prompts/ask-vegacon.md`, and `POST /ask`. `AskVegaCon` builds a `ChatClient` with that system prompt. It can chat, but it knows nothing about VegaCon yet.

```bash
git restore --source=origin/15-end~5 -- src
```

## 3. Answer from the schedule with tools

```bash
git restore --source=origin/15-end~4 -- src
```

`ConferenceGuide` has four `@Tool` methods. The model calls them to look things up:

```java
@Tool(description = "Find sessions by topic. Matches words in the title, abstract, track, format, level, or speaker names.")
List<Session> findSessions(@ToolParam(description = "A topic or a few words, for example 'virtual threads'") String query) {
```

One line in `AskVegaCon` hands them to the chat:

```java
this.chat = builder.defaultSystem(systemPrompt).defaultTools(guide).build();
```

Ask "When is the opening keynote?"

## 4. Remember the conversation

A `MessageChatMemoryAdvisor` keeps each visitor's conversation, so a follow-up like "where is it?" works. The "New chat" button clears it.

```bash
git restore --source=origin/15-end~3 -- src
```

## 5. Turn down off-topic questions

`OnTopicGuard` is an advisor that runs before the model. A question with no conference words gets a canned answer, and no model call is made.

```bash
git restore --source=origin/15-end~2 -- src
```

## 6. Cap how many questions it answers

Every answer is a paid model call, and anyone can ask. `AskQuota` allows 5 questions per visitor per hour and 50 a day. Both are set under `spring.ask` in `application.yaml`.

```bash
git restore --source=origin/15-end~1 -- src
```

## 7. Test it without calling OpenAI

The tests swap in a stand-in `ChatModel`, so they run without a real key and cost nothing.

```bash
git restore --source=origin/15-end -- src
```

## Check your work

```bash
./mvnw test
```

All 89 tests pass. Then ask the chat about the schedule, and ask for a poem.

## Good to know

- `gpt-6-luna` can't mix reasoning with tool calls on the API Spring AI 2.0 uses, so `application.yaml` sets `reasoning-effort: none`.

## Using a coding agent?

```text
Add Ask VegaCon to this Spring Boot 4 app with Spring AI 2.0.2 and OpenAI: a chat box on every
page that posts to POST /ask. Use a ChatClient with @Tool methods over the schedule, keep chat
memory per session, turn down off-topic questions before the model call, and cap questions per
visitor and per day. Tests must not call OpenAI. Make sure ./mvnw test passes.
```
