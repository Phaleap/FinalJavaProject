package Dashboard;

import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;
import java.time.LocalDate;

public class HabitCalendar extends JPanel {
    private int userId;

    public HabitCalendar(int userId) {
        this.userId = userId;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Header for Days of Week
        JPanel daysHeader = new JPanel(new GridLayout(1, 7));
        daysHeader.setBackground(new Color(240, 240, 240));
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : days) {
            JLabel lbl = new JLabel(day, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            daysHeader.add(lbl);
        }
        add(daysHeader, BorderLayout.NORTH);

        // Calendar Grid
        JPanel grid = new JPanel(new GridLayout(0, 7, 5, 5));
        grid.setBackground(Color.WHITE);

        LocalDate now = LocalDate.now();
        YearMonth yearMonth = YearMonth.of(now.getYear(), now.getMonth());
        int daysInMonth = yearMonth.lengthOfMonth();
        int firstDayOfWeek = yearMonth.atDay(1).getDayOfWeek().getValue() % 7;

        // Add empty slots for the first week
        for (int i = 0; i < firstDayOfWeek; i++) {
            grid.add(new JLabel(""));
        }

        // Add days
        for (int day = 1; day <= daysInMonth; day++) {
            JLabel dayLabel = new JLabel(String.valueOf(day), SwingConstants.CENTER);
            dayLabel.setOpaque(true);
            dayLabel.setBackground(new Color(250, 250, 250));
            dayLabel.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));

            // Highlight today
            if (day == now.getDayOfMonth()) {
                dayLabel.setBackground(new Color(133, 0, 0)); // Your PRIMARY color
                dayLabel.setForeground(Color.WHITE);
            }

            grid.add(dayLabel);
        }
        add(grid, BorderLayout.CENTER);
    }
}