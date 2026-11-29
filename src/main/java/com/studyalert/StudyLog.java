package com.studyalert;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudyLog {
    public record DaySummary(LocalDate date, int minutes, int sessions) {}
    private static final String HEADER = "date,end_time,minutes,completed";
    private final Path file;

    public StudyLog(Path file) {
        this.file = file;
    }
    public void logSession(int minutes, boolean completed) {
        LocalDateTime now = LocalDateTime.now();
        String line = now.toLocalDate() + ","
                + now.toLocalTime().withSecond(0).withNano(0) + ","
                + minutes + ","
                + completed + "\n";
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, HEADER + "\n");
            }
            Files.writeString(file, line, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Could not write study log: " + e.getMessage());
        }
    }
    public List<DaySummary> lastSevenDays(LocalDate today) {
        Map<LocalDate, Integer> minutesByDay = new HashMap<>();
        Map<LocalDate, Integer> sessionsByDay = new HashMap<>();
        if (Files.exists(file)) {
            try {
                List<String> lines = Files.readAllLines(file);
                for (int i = 1; i < lines.size(); i++) {
                    String[] parts = lines.get(i).split(",");
                    if (parts.length < 4) {
                        continue;
                    }
                    LocalDate date = LocalDate.parse(parts[0]);
                    int minutes = Integer.parseInt(parts[2]);
                    boolean completed = Boolean.parseBoolean(parts[3]);

                    minutesByDay.put(date, minutesByDay.getOrDefault(date, 0) + minutes);
                    if (completed) {
                        sessionsByDay.put(date, sessionsByDay.getOrDefault(date, 0) + 1);
                    }
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("Could not read study log: " + e.getMessage());
            }
        }
        List<DaySummary> week = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            week.add(new DaySummary(day,
                    minutesByDay.getOrDefault(day, 0),
                    sessionsByDay.getOrDefault(day, 0)));
        }
        return week;
    }
}