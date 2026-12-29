# Lab 6: Building your own agent

Lesson: [course/modules/06-own-agent](../../course/modules/06-own-agent/lesson.md)

A small coding agent in Java on the official Anthropic SDK (`com.anthropic:anthropic-java`). It can list, read and (after part 2) search the files of this repository. It cannot change anything yet.

| File | What it is |
| --- | --- |
| `Agent.java` | The loop. Read this first. |
| `AgentConfig.java` | Model, token cap, turn limit, system prompt (a record, like every config here) |
| `AgentTool.java` | The interface every tool implements: definition, read-only flag, `run` |
| `Workspace.java` | Turns paths from the model into safe paths inside the repo |
| `ListFilesTool.java`, `ReadFileTool.java` | Two finished tools, to copy from |
| `SearchFilesTool.java` | Your tool (part 2) |
| `ModelClient.java` | One method, `create`: the real API in `Main`, a script in tests |
| `Main.java` | Command-line entry point |
| `src/test/.../Fakes.java` | The scripted model the tests use |

All commands run from the repository root.

## Part 1: read the loop and break it

1. Open `src/main/java/dev/nerezo/lab/agent/Agent.java` and read `run`. Find the four steps of the loop from the lesson.
2. Run the tests. They do not call the API.
   ```
   mvn -q -pl labs/06-own-agent test
   ```
   No output means every test passed (`-q` keeps Maven quiet on success).
3. Break the loop on purpose. In `run`, comment out this line:
   ```java
   request.addMessage(reply); // the whole reply, tool_use blocks included, goes back into the history
   ```
   Run the tests again. `run_modelCallsTool_sendsResultBackAndReturnsFinalAnswer` fails: the second request now has 2 messages instead of 3. Against the real API this request would be rejected, because a `tool_result` must follow the `tool_use` it answers. Put the line back.
4. Open `AgentTest.java` and look at one test. The scripted model replays two replies: first a tool call, then an answer. That is all a test of the loop needs.

## Part 2: write a tool

`SearchFilesTool` has a finished definition and an empty `run`. The comments inside list the steps.

1. In `src/test/java/dev/nerezo/lab/agent/SearchFilesToolTest.java`, delete the `@Disabled(...)` line.
2. Run only this test class and watch it fail:
   ```
   mvn -q -pl labs/06-own-agent test -Dtest=SearchFilesToolTest
   ```
3. Fill in `run`. This is a partly filled start; the parts marked `...` are yours:
   ```java
   Path dir = workspace.resolve(String.valueOf(input.get("path")));
   List<String> matches = new ArrayList<>();
   try (Stream<Path> files = Files.walk(dir)) {
       for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
           String relative = workspace.root().relativize(file).toString();
           if (...) {            // skip target/ and .git/, like ListFilesTool
               continue;
           }
           List<String> lines;
           try {
               lines = Files.readAllLines(file);
           } catch (MalformedInputException e) {
               continue;         // not a text file
           }
           for (int i = 0; i < lines.size(); i++) {
               ...               // add "relative:lineNumber: line" when the line contains text
           }                     // and stop at MAX_MATCHES
       }
   }
   return ...;                   // "No matches." when the list is empty
   ```
   You need these imports: `java.nio.charset.MalformedInputException`, `java.nio.file.Files`, `java.nio.file.Path`, `java.util.ArrayList`, `java.util.stream.Stream`.
4. Rerun step 2 until all five tests pass. Then run the whole build: `mvn -q verify`.
5. **Give the agent the tool.** Passing tests are not enough: the model only knows the tools in the request. In `Main.java`, add it to the list:
   ```java
   List<AgentTool> tools = List.of(new ListFilesTool(workspace), new ReadFileTool(workspace), new SearchFilesTool(workspace));
   ```

Why the details matter: the model reads your result as text. `No matches.` is an answer; an empty string looks like a failure, and the model tries again. A binary file that throws would end the whole search; skipping it keeps the tool useful.

## Part 3: run it against the model

This part calls the Claude API and costs a few cents per question.

1. Sign in once (a Claude Console account; this is separate from your Claude Code login):
   ```
   ant auth login   # or set ANTHROPIC_API_KEY, ant CLI: https://platform.claude.com/docs/en/cli-sdks-libraries/cli/quickstart
   ```
   If `ant` prints Apache Ant's help, you have the Java build tool of the same name on your `PATH`. Either call the Anthropic CLI by the full path its installer printed, or create an API key in the Console and run `export ANTHROPIC_API_KEY=<KEY>` in the same terminal.
2. Ask a question about this repository:
   ```
   mvn -q -pl labs/06-own-agent compile exec:java -Dexec.args="Which classes in this repo call System.currentTimeMillis, and which lab is each in?"
   ```
3. Read the `[agent]` lines (they go to stderr, the answer to stdout). For each turn, note: which tools the model called, with what arguments, and how the input tokens grow from turn to turn.

Write down:

- How many turns did it take? Did it use `search_files`, or list and read files one by one?
- Did the input tokens grow each turn? Why? (Hint: lesson, "The loop", fact 2.)
- Try the same question with `search_files` removed from the list in `Main`. How do turns and tokens change?

## Part 4 (bonus): a tool that changes something

Write a `WriteFileTool` whose `readOnly()` returns `false`. The agent will then ask `Allow write_file {...}? [y/N]` before each call. Answer `n` once and see what the model does with the refusal. This is Claude Code's permission prompt, in about ten lines of `Agent.runTool`.

## Note on dependencies

This is the only lab with a dependency besides JUnit: the Anthropic SDK. The lab is about calling the API, and the SDK handles retries, credentials and the request types for you.
