package com.skillmatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;
import java.io.FileReader;
import java.util.Properties;

@SpringBootApplication
public class SkillmatchBackendApplication {

    public static void main(String[] args) {
        loadEnvFile();
        startDocker();
        SpringApplication.run(SkillmatchBackendApplication.class, args);
    }

    private static void startDocker() {
        try {
            ProcessBuilder checkDocker = new ProcessBuilder("docker", "info");
            checkDocker.redirectErrorStream(true);
            Process check = checkDocker.start();
            int exitCode = check.waitFor();

            if (exitCode == 0) {
                System.out.println("Docker detectado. Levantando servicios...");
                ProcessBuilder composeUp = new ProcessBuilder(
                        "docker", "compose", "-f", "compose.yaml", "up", "-d"
                );
                composeUp.inheritIO();
                Process compose = composeUp.start();
                compose.waitFor();
                System.out.println("Servicios Docker iniciados.");
            } else {
                System.out.println("Docker no está disponible. Usa PostgreSQL local.");
            }
        } catch (Exception e) {
            System.out.println("No se pudo iniciar Docker: " + e.getMessage());
            System.out.println("Usa PostgreSQL local.");
        }
    }

    private static void loadEnvFile() {
        File envFile = new File(".env");
        if (!envFile.exists()) {
            envFile = new File("../.env");
        }
        if (envFile.exists()) {
            Properties props = new Properties();
            try (FileReader reader = new FileReader(envFile)) {
                props.load(reader);
                props.forEach((key, value) -> {
                    if (System.getProperty((String) key) == null) {
                        System.setProperty((String) key, (String) value);
                    }
                });
                System.out.println("Cargadas " + props.size() + " variables desde .env");
            } catch (Exception e) {
                System.err.println("No se pudo cargar .env: " + e.getMessage());
            }
        } else {
            System.out.println("No se encontró archivo .env");
        }
    }

}
