package nl.saxion.game;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Zorgt dat de game ook op een Mac start.
 *
 * Op macOS moet LibGDX (LWJGL3) op de eerste thread van Java draaien. Daarvoor is de
 * JVM-optie -XstartOnFirstThread nodig. Gradle zet die er al bij, maar de groene Run-knop
 * in IntelliJ niet, en dan crasht de game op een Mac meteen.
 *
 * Deze helper kijkt of dat nodig is. Zo ja, dan start hij de game opnieuw op, met die optie
 * erbij, en wacht tot je de game afsluit. Op Windows en Linux doet hij niets.
 */
public final class StartupHelper {

    private static final String RESTARTED = "caveman.restarted";

    private StartupHelper() {
    }

    /**
     * Roep dit als eerste aan in main().
     *
     * @return true als de game in een nieuw proces is gestart; main() moet dan meteen stoppen.
     */
    public static boolean startNewJvmIfRequired(String[] args) {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (!os.contains("mac")) {
            return false; // alleen nodig op een Mac
        }

        long pid = ProcessHandle.current().pid();
        if ("1".equals(System.getenv("JAVA_STARTED_ON_FIRST_THREAD_" + pid))) {
            return false; // -XstartOnFirstThread staat al aan, alles goed
        }
        if (Boolean.getBoolean(RESTARTED)) {
            System.err.println("Caveman Navy: opnieuw starten met -XstartOnFirstThread is niet gelukt.");
            return false;
        }

        String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        if (!new File(java).exists()) {
            System.err.println("Caveman Navy: kan java niet vinden om opnieuw te starten. "
                    + "Zet -XstartOnFirstThread bij de VM options van je run-configuratie.");
            return false;
        }

        List<String> command = new ArrayList<>();
        command.add(java);
        command.add("-XstartOnFirstThread");
        command.add("-D" + RESTARTED + "=true");
        for (String arg : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
            // De debugger van IntelliJ zit al aan het eerste proces vast; niet dubbel koppelen
            if (!arg.startsWith("-agentlib:jdwp") && !arg.startsWith("-Xrunjdwp")) {
                command.add(arg);
            }
        }
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(Main.class.getName());
        for (String arg : args) {
            command.add(arg);
        }

        try {
            Process process = new ProcessBuilder(command).inheritIO().start();
            process.waitFor();
        } catch (Exception e) {
            System.err.println("Caveman Navy: opnieuw starten is niet gelukt: " + e.getMessage());
            return false;
        }
        return true;
    }
}
