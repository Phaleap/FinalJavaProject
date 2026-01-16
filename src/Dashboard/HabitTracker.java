package Dashboard;

import database.DBConnection;
import database.HabitDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class HabitTracker extends JPanel {

    private JTextField txtName, txtStartDate;
    private JComboBox<String> cmbFrequency, cmbCategory;
    private JTextArea txtNotes;
    private JTable table;
    private DefaultTableModel model;
    private JButton btnAdd;
    private int userId;
    private HabitTrackerEdit editPanel;
    private Main main;


    public HabitTracker(int userId, HabitTrackerEdit editPanel, Main main) {
        this.userId = userId;
        this.editPanel = editPanel;
        this.main = main;


        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ================= Form Panel =================
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Habit Information"));

        txtName = new JTextField();
        cmbCategory = new JComboBox<>(new String[]{"Health", "Study", "Work", "Personal"});
        cmbFrequency = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
        txtStartDate = new JTextField("YYYY-MM-DD");

        formPanel.add(new JLabel("Habit Name:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(cmbCategory);
        formPanel.add(new JLabel("Frequency:"));
        formPanel.add(cmbFrequency);
        formPanel.add(new JLabel("Start Date:"));
        formPanel.add(txtStartDate);

        // ================= Notes =================
        txtNotes = new JTextArea(3, 20);
        JScrollPane noteScroll = new JScrollPane(txtNotes);
        noteScroll.setBorder(BorderFactory.createTitledBorder("Notes"));

        // ================= Button Panel =================
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnAdd = new JButton("Add");
        buttonPanel.add(btnAdd);

        // ================= Table =================
        model = new DefaultTableModel(
                new String[]{"ID", "Habit Name", "Category", "Frequency", "Start Date", "Status", "Streak", "Notes"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Habit List"));

        // ================= Layout =================
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(noteScroll, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // ================= Events =================
        btnAdd.addActionListener(e -> addHabit());
        loadHabits();
    }

    public void setEditPanel(HabitTrackerEdit editPanel) {
        this.editPanel = editPanel;
    }

    private void addHabit() {
        String name = txtName.getText().trim();
        String category = cmbCategory.getSelectedItem().toString();
        String frequency = cmbFrequency.getSelectedItem().toString();
        String startDate = txtStartDate.getText().trim();
        String notes = txtNotes.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Habit name cannot be empty!");
            return;
        }

        // Validate date format
        try {
            LocalDate.parse(startDate);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD");
            return;
        }

        try {
            boolean success = HabitDAO.addHabit(userId, name, category, frequency, startDate, notes);
            if (success) {
                JOptionPane.showMessageDialog(this, "Habit added successfully!");
                loadHabits();
                if (editPanel != null) {
                    editPanel.loadHabits();
                }

                clearFields();
            }
            else {
                JOptionPane.showMessageDialog(this, "Failed to add habit!");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding habit!");
        }
    }

    public void loadHabits() {
        model.setRowCount(0);
        String sql = """
                SELECT habit_id, habit_name, category, frequency, start_date, status, notes
                FROM habits
                WHERE user_id = ?
                """;

        try (var con = DBConnection.getConnection();
             var ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("habit_id"),
                        rs.getString("habit_name"),
                        rs.getString("category"),
                        rs.getString("frequency"),
                        rs.getDate("start_date"),
                        rs.getString("status"),
                        0, // Streak placeholder
                        rs.getString("notes")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearFields() {
        txtName.setText("");
        cmbCategory.setSelectedIndex(0);
        cmbFrequency.setSelectedIndex(0);
        txtStartDate.setText("YYYY-MM-DD");
        txtNotes.setText("");
    }
}
