package com.campuscycle.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Seeds idempotent demo accounts and sample listings at servlet container startup
 * when connected to an empty PostgreSQL database.
 */
@WebListener
public class SeedDataListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String dbUrl = AppConfig.get("dbUrl");
        if (dbUrl == null || dbUrl.isBlank()) {
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            ensureUser(conn, "Campus Admin", "admin@college.edu", "admin123",
                    "CampusCycle University", "Administration", "ADMIN");
            int studentId = ensureUser(conn, "Rohan Sharma", "rohan@college.edu", "admin123",
                    "CampusCycle University", "Computer Science & Engineering", "STUDENT");

            if (countRows(conn, "listings") == 0 && studentId > 0) {
                int catTextbooks = findCategoryId(conn, "Textbooks");
                int catCalc = findCategoryId(conn, "Calculators");
                int catBike = findCategoryId(conn, "Bicycle");
                int catNotes = findCategoryId(conn, "Lab Manuals");

                insertListing(conn, studentId, catTextbooks,
                        "Engineering Mathematics Vol 1 & 2",
                        "Complete BS Grewal Higher Engineering Math with solved question bank.",
                        "SELL", "LIKE_NEW", new BigDecimal("350.00"), null, "Library Gate");
                insertListing(conn, studentId, catCalc,
                        "Casio FX-991EX Scientific Calculator",
                        "ClassWiz advanced scientific calculator with QR code function. Required for engineering.",
                        "BARTER", "LIKE_NEW", BigDecimal.ZERO, "Wireless Mouse or Mechanical Keyboard", "Hostel Block B");
                insertListing(conn, studentId, catBike,
                        "Hero Sprint 21-Speed Mountain Bicycle",
                        "Well maintained 21-speed geared cycle with front suspension and dual disc brakes.",
                        "SELL", "GOOD", new BigDecimal("3200.00"), null, "Hostel 4 Cycle Stand");
                insertListing(conn, studentId, catNotes,
                        "Complete First Year Notes & Lab Manuals (All Subjects)",
                        "Handwritten neat notes and bound lab records for Physics, Chem, Mechanics & Basic Electrical.",
                        "DONATE", "GOOD", BigDecimal.ZERO, null, "Student Activity Center");
            }
        } catch (Exception e) {
            if (sce != null && sce.getServletContext() != null) {
                sce.getServletContext().log("CampusCycle startup seeding skipped: " + e.getMessage(), e);
            }
        }
    }

    private int countRows(Connection conn, String table) throws Exception {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private int ensureUser(Connection conn, String name, String email, String rawPassword,
                           String college, String department, String role) throws Exception {
        try (PreparedStatement find = conn.prepareStatement("SELECT id FROM users WHERE email = ?")) {
            find.setString(1, email);
            try (ResultSet rs = find.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        String hash = PasswordUtil.hash(rawPassword);
        String sql = "INSERT INTO users (name, email, password_hash, college, department, role, verified) " +
                     "VALUES (?, ?, ?, ?, ?, ?, TRUE) RETURNING id";
        try (PreparedStatement ins = conn.prepareStatement(sql)) {
            ins.setString(1, name);
            ins.setString(2, email);
            ins.setString(3, hash);
            ins.setString(4, college);
            ins.setString(5, department);
            ins.setString(6, role);
            try (ResultSet rs = ins.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int findCategoryId(Connection conn, String preferredName) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM categories WHERE name = ? LIMIT 1")) {
            ps.setString(1, preferredName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id FROM categories ORDER BY id LIMIT 1")) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    private void insertListing(Connection conn, int userId, int categoryId, String title, String description,
                               String type, String condition, BigDecimal price, String barterWanted,
                               String pickupLocation) throws Exception {
        String sql = "INSERT INTO listings (user_id, category_id, title, description, listing_type, condition_type, " +
                     "price, barter_wanted, pickup_location, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setString(3, title);
            ps.setString(4, description);
            ps.setString(5, type);
            ps.setString(6, condition);
            ps.setBigDecimal(7, price);
            ps.setString(8, barterWanted);
            ps.setString(9, pickupLocation);
            ps.executeUpdate();
        }
    }
}
