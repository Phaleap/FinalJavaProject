package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HabitDAO {

    // --- 1. THE HABIT MODEL CLASS ---
    // This allows Main.java to call .getName(), .getId(), and .isCompleted()
    public static class Habit {
        private int id;
        private String name;
        private boolean completed;

        public Habit(int id, String name, boolean completed) {
            this.id = id;
            this.name = name;
            this.completed = completed;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public boolean isCompleted() { return completed; }
    }

    // --- 2. CORE CRUD METHODS ---

    public static boolean addHabit(int userId, String name, String category, String frequency, String startDate, String notes) {
        String sql = "INSERT INTO habits (user_id, habit_name, category, frequency, start_date, notes, status) VALUES (?, ?, ?, ?, ?, ?, 'Pending')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setString(3, category);
            ps.setString(4, frequency);
            ps.setDate(5, Date.valueOf(startDate));
            ps.setString(6, notes);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateHabit(int habitId, String name, String category, String frequency, String startDate, String status, String notes) {
        String sql = "UPDATE habits SET habit_name = ?, category = ?, frequency = ?, start_date = ?, status = ?, notes = ? WHERE habit_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, category);
            ps.setString(3, frequency);
            ps.setDate(4, Date.valueOf(startDate));
            ps.setString(5, status);
            ps.setString(6, notes);
            ps.setInt(7, habitId);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteHabit(int habitId) {
        String sql = "DELETE FROM habits WHERE habit_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, habitId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 3. DASHBOARD & PROGRESS METHODS ---

    public static List<Habit> getTodayHabits(int userId) {
        List<Habit> list = new ArrayList<>();
        String sql = "SELECT habit_id, habit_name, status FROM habits WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                boolean isDone = "Completed".equalsIgnoreCase(rs.getString("status"));
                list.add(new Habit(rs.getInt("habit_id"), rs.getString("habit_name"), isDone));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public static int getTotalHabits(int userId) {
        String sql = "SELECT COUNT(*) FROM habits WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public static int getActiveHabits(int userId) {
        String sql = "SELECT COUNT(*) FROM habits WHERE user_id = ? AND status = 'Pending'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public static int getCategoryCount(int userId) {
        String sql = "SELECT COUNT(DISTINCT category) FROM habits WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static void toggleHabitStatus(int habitId, boolean isCompleted) {
        String status = isCompleted ? "Completed" : "Pending";
        String sql = "UPDATE habits SET status = ? WHERE habit_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, habitId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int getHabitCount(int userId, String status) {
        String sql = "SELECT COUNT(*) FROM habits WHERE user_id = ? AND status = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    // --- PROGRESS SUMMARY MODEL ---
    public static class HabitSummary {
        private String name;
        private int completedDays;
        private int missedDays;
        private int pendingDays;

        public HabitSummary(String name, int completedDays, int missedDays, int pendingDays) {
            this.name = name;
            this.completedDays = completedDays;
            this.missedDays = missedDays;
            this.pendingDays = pendingDays;
        }

        public String getName() { return name; }
        public int getCompletedDays() { return completedDays; }
        public int getMissedDays() { return missedDays; }
        public int getPendingDays() { return pendingDays; }
    }
    // --- PROGRESS TABLE DATA ---
    public static List<HabitSummary> getHabitSummary(int userId) {
        List<HabitSummary> list = new ArrayList<>();

        String sql = """
        SELECT 
            habit_name,
            SUM(CASE WHEN status = 'Completed' THEN 1 ELSE 0 END) AS completed,
            SUM(CASE WHEN status = 'Missed' THEN 1 ELSE 0 END) AS missed,
            SUM(CASE WHEN status = 'Pending' THEN 1 ELSE 0 END) AS pending
        FROM habits
        WHERE user_id = ?
        GROUP BY habit_name
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new HabitSummary(
                        rs.getString("habit_name"),
                        rs.getInt("completed"),
                        rs.getInt("missed"),
                        rs.getInt("pending")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

}