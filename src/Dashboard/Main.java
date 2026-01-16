package Dashboard;

import Login.LoginForm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import database.HabitDAO;

import database.HabitDAO.Habit;


public class Main extends JFrame {
    private Runnable filterHabits;
    private JLabel totalHabitsLabel;
    private JLabel activeHabitsLabel;
    private JLabel categoryLabel;
    private HabitTracker addPanel;
    private HabitTrackerEdit editPanel;
    private JPanel todayHabitsPanel;
    private JPanel habitsListPanel;

    private final Color SIDEBAR_BG = new Color(120, 15, 15);
    private final Color SIDEBAR_ITEM = new Color(150, 30, 30);
    private final Color SIDEBAR_HOVER = new Color(170, 50, 50);
    private final Color SIDEBAR_ACTIVE = new Color(200, 80, 80);
    private final Color TEXT_COLOR = Color.WHITE;
    private final Color PRIMARY = new Color(133, 0, 0);
    private final Color SECONDARY = new Color(52, 152, 219);
    private final Color CONTENT_BG = new Color(245, 245, 245);
    private final Color CARD_SHADOW = new Color(0, 0, 0, 30);

    private final Font MENU_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 32);
    private final Font H2_FONT = new Font("Segoe UI", Font.BOLD, 22);

    private JPanel dashboardPanel;
    private JPanel addHabitPanel;
    private JPanel editHabitPanel;
    private Progress progressPanel;


    private JPanel contentPanel;
    private CardLayout cardLayout;
    private int userId;
    private String username;

    public Main(int userId, String username) {
        this.userId = userId;
        this.username = username;

        setTitle("Habit Tracker - Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Initialize progress panel first
        progressPanel = new Progress(userId);

        // 1. Create habit panels
        addPanel = new HabitTracker(userId, null, this);

        editPanel = new HabitTrackerEdit(userId, addPanel);
        addPanel.setEditPanel(editPanel);

        // 2. Create UI panels (dashboard, add, edit)
        createDashboardPanel();  // progressPanel is ready now
        createAddHabitPanel();
        createEditHabitPanel();

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(CONTENT_BG);

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(addHabitPanel, "addHabit");
        contentPanel.add(editHabitPanel, "editHabit");
        contentPanel.add(progressPanel, "progress");

        // ===== Sidebar =====
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(SIDEBAR_BG);

        JPanel menuTop = new JPanel();
        menuTop.setLayout(new BoxLayout(menuTop, BoxLayout.Y_AXIS));
        menuTop.setBackground(SIDEBAR_BG);

        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
        profilePanel.setBackground(SIDEBAR_BG);
        profilePanel.setBorder(new EmptyBorder(30, 0, 20, 0));

        JLabel avatar = createProfileImageLabel("/Dashboard/51.jpg");
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel usernameLabel = new JLabel("Welcome, " + this.username);
        usernameLabel.setForeground(TEXT_COLOR);
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        profilePanel.add(usernameLabel);
        profilePanel.add(avatar);
        profilePanel.add(Box.createVerticalStrut(10));

        JPanel menuButtons = new JPanel();
        menuButtons.setLayout(new BoxLayout(menuButtons, BoxLayout.Y_AXIS));
        menuButtons.setBackground(SIDEBAR_BG);

        JPanel dashboardItem = createMenuItem("Dashboard", "dashboard");
        menuButtons.add(dashboardItem);
        menuButtons.add(createMenuItem("Add Habit", "addHabit"));
        menuButtons.add(createMenuItem("Edit Habit", "editHabit"));
        menuButtons.add(createMenuItem("Progress", "progress"));

        dashboardItem.setBackground(SIDEBAR_ITEM);
        ((JPanel) dashboardItem.getComponent(0)).setBackground(SIDEBAR_ACTIVE);

        menuTop.add(profilePanel);
        menuTop.add(Box.createVerticalStrut(20));
        menuTop.add(menuButtons);

        JPanel menuBottom = new JPanel(new BorderLayout());
        menuBottom.setBackground(SIDEBAR_BG);
        menuBottom.add(createLogoutButton(), BorderLayout.SOUTH);

        sidebar.add(menuTop, BorderLayout.NORTH);
        sidebar.add(menuBottom, BorderLayout.SOUTH);

        // ===== Header =====
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        header.setPreferredSize(new Dimension(0, 70));
        header.setBackground(PRIMARY);

        JLabel mainTitle = new JLabel("Habit Tracker");
        mainTitle.setForeground(TEXT_COLOR);
        mainTitle.setFont(TITLE_FONT);
        header.add(mainTitle);

        // ===== Main panel =====
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "dashboard");
        setVisible(true);
    }




    private void createAddHabitPanel() {
        addHabitPanel = new JPanel(new BorderLayout());
        addHabitPanel.setBackground(CONTENT_BG);
        // Use the class-level variable 'addPanel'
        addHabitPanel.add(addPanel, BorderLayout.CENTER);
    }

    private void createEditHabitPanel() {
        editHabitPanel = new JPanel(new BorderLayout());
        editHabitPanel.setBackground(CONTENT_BG);
        // Use the class-level variable 'editPanel'
        editHabitPanel.add(editPanel, BorderLayout.CENTER);
    }
    private JPanel createMenuItem(String text, String cardName) {
        JPanel item = new JPanel(new BorderLayout());
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        item.setBackground(SIDEBAR_BG);
        item.setBorder(new EmptyBorder(0, 10, 0, 10));

        JPanel indicator = new JPanel();
        indicator.setPreferredSize(new Dimension(5, 0));
        indicator.setBackground(SIDEBAR_BG);

        JLabel label = new JLabel(text);
        label.setFont(MENU_FONT);
        label.setForeground(TEXT_COLOR);
        label.setBorder(new EmptyBorder(12, 15, 12, 10));

        item.add(indicator, BorderLayout.WEST);
        item.add(label, BorderLayout.CENTER);

        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                for (Component c : item.getParent().getComponents()) {
                    if (c instanceof JPanel) {
                        JPanel p = (JPanel) c;
                        p.setBackground(SIDEBAR_BG);
                        ((JPanel) p.getComponent(0)).setBackground(SIDEBAR_BG);
                    }
                }
                item.setBackground(SIDEBAR_ITEM);
                indicator.setBackground(SIDEBAR_ACTIVE);
                cardLayout.show(contentPanel, cardName);
            }

            public void mouseEntered(MouseEvent e) {
                if (indicator.getBackground().equals(SIDEBAR_BG)) {
                    item.setBackground(SIDEBAR_HOVER);
                }
            }

            public void mouseExited(MouseEvent e) {
                if (indicator.getBackground().equals(SIDEBAR_BG)) {
                    item.setBackground(SIDEBAR_BG);
                }
            }
        });

        return item;
    }

    private JButton createLogoutButton() {
        JButton button = new JButton("⎋ Log out");
        button.setFont(MENU_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(120, 20, 20));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(160, 40, 40));
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(120, 20, 20));
            }
        });

        button.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Log out?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });

        return button;
    }

    private JLabel createProfileImageLabel(String path) {
        JLabel label = new JLabel();
        label.setPreferredSize(new Dimension(100, 100));
        label.setBorder(BorderFactory.createLineBorder(TEXT_COLOR, 2));
        try {
            Image img = new ImageIcon(getClass().getResource(path)).getImage();
            label.setIcon(new ImageIcon(img.getScaledInstance(100, 100, Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            label.setIcon(UIManager.getIcon("OptionPane.questionIcon"));
        }
        label.setOpaque(true);
        label.setBackground(Color.DARK_GRAY);
        return label;
    }


    private void createDashboardPanel() {
        // Main dashboard panel
        dashboardPanel = new JPanel(new BorderLayout(20, 20));
        dashboardPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        dashboardPanel.setBackground(CONTENT_BG);

        // ===== TOP SECTION (Greeting + Quote + Quick Actions) =====
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(CONTENT_BG);

        topSection.add(createDashboardHeader());

        // Optional motivational quote
        JLabel quote = new JLabel("\"Consistency is what transforms average into excellence.\"");
        quote.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        quote.setForeground(new Color(100, 100, 100));
        topSection.add(Box.createVerticalStrut(5));
        topSection.add(quote);

        topSection.add(Box.createVerticalStrut(10));
        topSection.add(createQuickActions());

        dashboardPanel.add(topSection, BorderLayout.NORTH);

        // ===== METRICS SECTION =====
        JPanel metrics = new JPanel(new GridLayout(1, 3, 20, 20));
        metrics.setBackground(CONTENT_BG);

        totalHabitsLabel = new JLabel("0");
        activeHabitsLabel = new JLabel("0");
        categoryLabel = new JLabel("0");

        metrics.add(createMetricCard(
                "Total Habits",
                totalHabitsLabel,
                "All habits created",
                PRIMARY
        ));

        metrics.add(createMetricCard(
                "Active Habits",
                activeHabitsLabel,
                "Currently ongoing",
                new Color(46, 204, 113)
        ));

        metrics.add(createMetricCard(
                "Categories",
                categoryLabel,
                "Habit groups",
                SECONDARY
        ));

        // ===== BOTTOM SECTION =====
        JPanel bottom = new JPanel(new GridLayout(1, 3, 20, 20)); // 3 panels side by side
        bottom.setBackground(CONTENT_BG);

        bottom.add(createTodayFocusPanel());        // Clickable today’s habits
        bottom.add(createCalendarCard());           // Monthly calendar


        // ===== CENTER CONTENT =====
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(CONTENT_BG);

        center.add(metrics);
        center.add(Box.createVerticalStrut(20));
        center.add(bottom);

        dashboardPanel.add(center, BorderLayout.CENTER);
    }



    private JPanel createDashboardHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(CONTENT_BG);

        String greeting;
        int hour = java.time.LocalTime.now().getHour();
        if (hour >= 5 && hour < 12) greeting = "Good Morning";
        else if (hour < 17) greeting = "Good Afternoon";
        else greeting = "Good Evening";

        JLabel greet = new JLabel(greeting + "!");
        greet.setFont(TITLE_FONT.deriveFont(Font.BOLD, 36f));

        JLabel subtitle = new JLabel("Here’s your daily snapshot and habit overview.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));

        header.add(greet);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        return header;
    }

    private JPanel createQuickActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setBackground(CONTENT_BG);

        JButton addBtn = new JButton("+ Add Habit");
        JButton editBtn = new JButton("✏ Edit Habit");

        addBtn.setBackground(PRIMARY);
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);

        editBtn.setBackground(SECONDARY);
        editBtn.setForeground(Color.WHITE);
        editBtn.setFocusPainted(false);

        addBtn.addActionListener(e -> cardLayout.show(contentPanel, "addHabit"));
        editBtn.addActionListener(e -> cardLayout.show(contentPanel, "editHabit"));

        panel.add(addBtn);
        panel.add(editBtn);
        styleButton(addBtn, PRIMARY);
        styleButton(editBtn, SECONDARY);
        return panel;
    }
    private JPanel createCalendarCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_SHADOW, 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel title = new JLabel("Monthly Habit Calendar");
        title.setFont(H2_FONT);
        title.setForeground(PRIMARY.darker());
        panel.add(title, BorderLayout.NORTH);

        HabitCalendar calendar = new HabitCalendar(userId);
        panel.add(calendar, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, String subtitle, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_SHADOW, 1, true),
                new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel t = new JLabel(title);
        JLabel s = new JLabel(subtitle);

        t.setForeground(new Color(120, 120, 120));
        t.setFont(new Font("Segoe UI", Font.BOLD, 14));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        valueLabel.setForeground(color);

        s.setForeground(new Color(150, 150, 150));
        s.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        card.add(t);
        card.add(Box.createVerticalStrut(15));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(s);

        return card;
    }
    public void refreshMetrics() {
        totalHabitsLabel.setText(String.valueOf(HabitDAO.getTotalHabits(userId)));
        activeHabitsLabel.setText(String.valueOf(HabitDAO.getActiveHabits(userId)));
        categoryLabel.setText(String.valueOf(HabitDAO.getCategoryCount(userId)));
    }
    private void reloadTodayHabits() {
        habitsListPanel.removeAll();

        var habits = HabitDAO.getTodayHabits(userId);

        if (habits.isEmpty()) {
            JLabel empty = new JLabel("No habits yet. Start by adding one!");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 15));
            empty.setForeground(new Color(130, 130, 130));
            habitsListPanel.add(empty);
        } else {
            for (Habit habit : habits) {
                JPanel item = new JPanel(new BorderLayout());
                item.setBackground(Color.WHITE);
                item.setBorder(new EmptyBorder(5, 0, 5, 0));

                JLabel name = new JLabel(habit.getName());
                name.setBorder(new EmptyBorder(0, 10, 0, 0));

                JButton toggleBtn = new JButton(habit.isCompleted() ? "✔ Done" : "Mark Done");
                toggleBtn.setBackground(habit.isCompleted()
                        ? new Color(46, 204, 113)
                        : PRIMARY
                );
                toggleBtn.setForeground(Color.WHITE);
                toggleBtn.setFocusPainted(false);

                toggleBtn.addActionListener(e -> {
                    boolean newStatus = toggleBtn.getText().equals("Mark Done");
                    HabitDAO.toggleHabitStatus(habit.getId(), newStatus);

                    refreshMetrics();
                    progressPanel.refresh();
                    reloadTodayHabits(); // 🔥 refresh list
                });

                item.add(name, BorderLayout.WEST);
                item.add(toggleBtn, BorderLayout.EAST);
                habitsListPanel.add(item);
            }
        }

        habitsListPanel.revalidate();
        habitsListPanel.repaint();
    }


    private JPanel createTodayFocusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_SHADOW, 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel title = new JLabel("Today’s Habits");
        title.setFont(H2_FONT);
        title.setForeground(PRIMARY.darker());
        panel.add(title, BorderLayout.NORTH);

        // ===== Search Field =====
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        JTextField searchField = new JTextField();
        searchField.setBorder(BorderFactory.createTitledBorder("Search Habits"));
        top.add(searchField, BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);

        // ===== Habit List Panel =====
        habitsListPanel = new JPanel();
        habitsListPanel.setLayout(new BoxLayout(habitsListPanel, BoxLayout.Y_AXIS));
        habitsListPanel.setBackground(Color.WHITE);
        habitsListPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        JScrollPane scroll = new JScrollPane(habitsListPanel);
        scroll.setBorder(null);
        scroll.setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);

        // ===== Class-level Runnable for filtering =====
        filterHabits = () -> {
            String query = searchField.getText().trim().toLowerCase();
            var habits = HabitDAO.getTodayHabits(userId);

            habitsListPanel.removeAll();

            if (habits.isEmpty()) {
                JLabel empty = new JLabel("No habits yet. Start by adding one!");
                empty.setFont(new Font("Segoe UI", Font.ITALIC, 15));
                empty.setForeground(new Color(130, 130, 130));
                habitsListPanel.add(empty);
            } else {
                for (Habit habit : habits) {
                    if (habit.getName().toLowerCase().contains(query)) {
                        JPanel item = new JPanel(new BorderLayout());
                        item.setBackground(Color.WHITE);
                        item.setBorder(new EmptyBorder(5, 0, 5, 0));

                        JLabel name = new JLabel(habit.getName());
                        name.setBorder(new EmptyBorder(0, 10, 0, 0));

                        JButton toggleBtn = new JButton(habit.isCompleted() ? "✔ Done" : "Mark Done");
                        toggleBtn.setBackground(habit.isCompleted() ? new Color(46, 204, 113) : PRIMARY);
                        toggleBtn.setForeground(Color.WHITE);
                        toggleBtn.setFocusPainted(false);

                        toggleBtn.addActionListener(e -> {
                            HabitDAO.toggleHabitStatus(habit.getId(), !habit.isCompleted());
                            refreshMetrics();
                            progressPanel.refresh();
                            filterHabits.run(); // refresh filtered list
                        });

                        item.add(name, BorderLayout.WEST);
                        item.add(toggleBtn, BorderLayout.EAST);
                        habitsListPanel.add(item);
                    }
                }
            }

            habitsListPanel.revalidate();
            habitsListPanel.repaint();
        };

        // ===== Trigger filtering when typing =====
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterHabits.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterHabits.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterHabits.run(); }
        });

        // ===== Initial load =====
        filterHabits.run();

        return panel;
    }




    private JPanel createHabitItem(String habitName) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setBorder(new EmptyBorder(8, 0, 8, 0));

        JLabel name = new JLabel(habitName);
        name.setBorder(new EmptyBorder(0, 10, 0, 0));

        item.add(name, BorderLayout.WEST);
        return item;
    }

    private void styleButton(JButton button, Color bg) {
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }




}