package dev.nerezo.lab.agent;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/**
 * Runs the agent on one task from the command line. Run it from the repository root: that folder is
 * the agent's workspace (override with {@code -Dagent.root=...}).
 *
 * <pre>
 * mvn -q -pl labs/06-own-agent exec:java -Dexec.args="Which labs in this repo are Maven modules?"
 * </pre>
 */
public final class Main {

    private Main() {
    }

    /**
     * Entry point.
     *
     * @param args the task, as one or more words
     * @throws IOException when the approval prompt cannot read the console
     */
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("usage: give the task as arguments");
            System.exit(2);
        }
        Workspace workspace = new Workspace(Path.of(System.getProperty("agent.root", ".")));
        AgentConfig config = new AgentConfig("claude-opus-5-6", 16_000, 20,
                "You are a coding assistant working in the repository at the project root. "
                        + "Use the tools to look at the code before you answer. Answer briefly.");
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        Approver askUser = (tool, input) -> {
            System.out.print("Allow " + tool + " " + input + "? [y/N] ");
            System.out.flush();
            try {
                String answer = console.readLine();
                return answer != null && answer.trim().equalsIgnoreCase("y");
            } catch (IOException e) {
                return false;
            }
        };

        // Credentials come from the environment: an `ant auth login` profile or ANTHROPIC_API_KEY.
        AnthropicClient client = AnthropicOkHttpClient.fromEnv();
        List<AgentTool> tools = List.of(new ListFilesTool(workspace), new ReadFileTool(workspace), new SearchFilesTool(workspace));
        Agent agent = new Agent(config, client.messages()::create, tools, askUser, line -> System.err.println("[agent] " + line));

        AgentResult result = agent.run(String.join(" ", args));
        System.out.println(result.text());
        System.err.println("[agent] done after " + result.turns() + " turn(s), stop_reason=" + result.stopReason());
    }
}
