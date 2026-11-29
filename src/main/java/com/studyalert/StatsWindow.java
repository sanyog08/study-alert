package com.studyalert;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class StatsWindow {
    public static void show(JFrame parent, StudyLog log) {
        List<StudyLog.DaySummary> week = log.lastSevenDays(LocalDate.now());
        DefaultTableModel model = new DefaultTableModel(
                new String[] {"Day", "Date", "Minutes", "Completed sessions"}, 0);
        int totalMinutes = 0;
        for (StudyLog.DaySummary day : week) {
            model.addRow(new Object[] {
                    day.date().getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.US), day.date(), day.minutes(), day.sessions()
            });
            totalMinutes += day.minutes();
        }
        JTable table = new JTable(model);
        table.setEnabled(false);
        JLabel total = new JLabel("  Total this week: " + totalMinutes / 60 + " h " + totalMinutes % 60 + " min");
        JDialog dialog = new JDialog(parent, "Weekly Stats", true);
        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(total, BorderLayout.SOUTH);
        dialog.setSize(420, 240);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}