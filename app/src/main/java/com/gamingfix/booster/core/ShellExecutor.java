package com.gamingfix.booster.core;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/** Executa comandos via "su". Sempre chamar fora da thread principal. */
public final class ShellExecutor {

    public static final class Output {
        public final boolean started;
        public final int exitCode;
        public final String text;

        Output(boolean started, int exitCode, String text) {
            this.started = started;
            this.exitCode = exitCode;
            this.text = text;
        }

        public boolean ok() {
            return started && exitCode == 0;
        }
    }

    private ShellExecutor() {}

    public static Output runAsRoot(String command, long timeoutSeconds) {
        Process process = null;
        try {
            process = new ProcessBuilder("su", "-c", command).redirectErrorStream(true).start();
            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new Output(true, -1, "timeout");
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            return new Output(true, process.exitValue(), sb.toString().trim());
        } catch (java.io.IOException e) {
            // binário "su" inexistente
            return new Output(false, -1, String.valueOf(e.getMessage()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (process != null) process.destroyForcibly();
            return new Output(true, -1, "interrompido");
        }
    }
}
