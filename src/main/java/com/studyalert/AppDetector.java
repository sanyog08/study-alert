package com.studyalert;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class AppDetector {
    private final List<String> blockedApps;
    public AppDetector(List<String> blockedApps) {
        this.blockedApps = blockedApps;
    }
    public static AppDetector load(Path file) throws IOException {
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            props.load(reader);
        }
        List<String> apps = new ArrayList<>();
        for (String app : props.getProperty("block.apps", "").split(",")) {
            if (!app.isBlank()) {
                apps.add(app.trim());
            }
        }
        return new AppDetector(apps);
    }
    public String findRunningBlockedApp() {
        List<ProcessHandle> processes = ProcessHandle.allProcesses().toList();
        for (ProcessHandle process : processes) {
            String command = process.info().command().orElse("").toLowerCase();
            for (String app : blockedApps) {
                if (command.contains("/" + app.toLowerCase() + ".app/")) {
                    return app;
                }
            }
        }
        return null;
    }
}