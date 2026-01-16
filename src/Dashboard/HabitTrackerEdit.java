package Dashboard;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import database.HabitDAO;
import database.DBConnection;

public class HabitTrackerEdit extends JPanel {

    private JTextField txtName, txtStartDate;
    private JComboBox<String> cmbFrequency, cmbCategory, cmbStatus;
    private JTextArea txtNotes;
    private HabitTracker addPanel;
    private JTable table;
    private DefaultTableModel model;

    private JButton btnEdit, btnClear, btnDelete;
    private int userId;
    private boolean ignoreSelection = false;

    public HabitTrackerEdit(int userId, HabitTracker addPanel) {
        this.userId = userId;
        this.addPanel = addPanel;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ================= FORM PANEL =================
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Habit Information"));

        txtName = new JTextField();
        cmbCategory = new JComboBox<>(new String[]{"Health", "Study", "Work", "Personal"});
        cmbFrequency = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
        txtStartDate = new JTextField("YYYY-MM-DD");
        cmbStatus = new JComboBox<>(new String[]{"Pending", "Completed"});

        formPanel.add(new JLabel("Habit Name:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(cmbCategory);
        formPanel.add(new JLabel("Frequency:"));
        formPanel.add(cmbFrequency);
        formPanel.add(new JLabel("Start Date:"));
        formPanel.add(txtStartDate);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(cmbStatus);

        // ================= NOTES =================
        txtNotes = new JTextArea(3, 20);
        JScrollPane notesScroll = new JScrollPane(txtNotes);
        notesScroll.setBorder(BorderFactory.createTitledBorder("Notes"));

        // ================= BUTTONS =================
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnEdit = new JButton("Update Habit");
        btnClear = new JButton("Clear");
        btnDelete = new JButton("Delete");

        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);

        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        // ================= TABLE =================
        model = new DefaultTableModel(
                new String[]{"ID", "Habit Name", "Category", "Frequency",
                        "Start Date", "Status", "Streak", "Notes"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // hide ID column
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Habit List"));

        // ================= LAYOUT =================
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(notesScroll, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // ================= ACTIONS =================
        btnEdit.addActionListener(e -> editHabit());
        btnClear.addActionListener(e -> clearFields());
        btnDelete.addActionListener(e -> deleteHabit());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (ignoreSelection) return;
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtName.setText(model.getValueAt(row, 1).toString());
                    cmbCategory.setSelectedItem(model.getValueAt(row, 2));
                    cmbFrequency.setSelectedItem(model.getValueAt(row, 3));
                    txtStartDate.setText(model.getValueAt(row, 4).toString());
                    cmbStatus.setSelectedItem(model.getValueAt(row, 5));
                    txtNotes.setText(model.getValueAt(row, 7).toString());

                    btnEdit.setEnabled(true);
                    btnDelete.setEnabled(true);
                }
            }
        });

        loadHabits();
    }

    // ================= METHODS =================
    public void loadHabits() {
        model.setRowCount(0);

        String sql = """
            SELECT habit_id, habit_name, category, frequency,
                   start_date, status, notes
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
                        0, // placeholder for Streak
                        rs.getString("notes")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void editHabit() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        // Validate date
        String startDate = txtStartDate.getText().trim();
        try {
            LocalDate.parse(startDate);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD");
            return;
        }

        int habitId = (int) model.getValueAt(row, 0);

        boolean success = HabitDAO.updateHabit(
                habitId,
                txtName.getText().trim(),
                cmbCategory.getSelectedItem().toString(),
                cmbFrequency.getSelectedItem().toString(),
                startDate,
                cmbStatus.getSelectedItem().toString(),
                txtNotes.getText().trim()
        );

        if (success) {
            JOptionPane.showMessageDialog(this, "Habit updated successfully!");
            loadHabits();
            if (addPanel != null) addPanel.loadHabits();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update habit!");
        }
    }

    private void deleteHabit() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int habitId = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this habit?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean success = HabitDAO.deleteHabit(habitId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Habit deleted successfully!");
            loadHabits();
            if (addPanel != null) addPanel.loadHabits();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete habit!");
        }
    }

    private void clearFields() {
        ignoreSelection = true;

        txtName.setText("");
        cmbCategory.setSelectedIndex(0);
        cmbFrequency.setSelectedIndex(0);
        txtStartDate.setText("YYYY-MM-DD");
        cmbStatus.setSelectedIndex(0);
        txtNotes.setText("");

        table.clearSelection();

        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);

        ignoreSelection = false;
    }

    public void setAddPanel(HabitTracker addPanel) {
        this.addPanel = addPanel;
    }
}
