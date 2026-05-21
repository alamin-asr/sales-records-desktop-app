package org.alamin.util;

import org.alamin.db.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBInitializer {

    // Fixed 20 catalog products: {product_id, name, price}
    private static final Object[][] CATALOG = {
        {"1", "Rice (1kg)",          50.00},
        {"2", "Flour (1kg)",         30.00},
        {"3", "Sugar (1kg)",         40.00},
        {"4", "Cooking Oil (1L)",    80.00},
        {"5", "Salt (500g)",         20.00},
        {"6", "Tea (100g)",          60.00},
        {"7", "Coffee (200g)",      120.00},
        {"8", "Milk (1L)",           55.00},
        {"9", "Butter (200g)",       90.00},
        {"10", "Cheese (200g)",      150.00},
        {"11", "Eggs (dozen)",        70.00},
        {"12", "Bread (loaf)",        45.00},
        {"13", "Pasta (500g)",        35.00},
        {"14", "Noodles (pack)",      25.00},
        {"15", "Biscuits (pack)",     30.00},
        {"16", "Chips (pack)",        40.00},
        {"17", "Juice (1L)",          65.00},
        {"18", "Water (1.5L)",        15.00},
        {"19", "Soft Drink (1.5L)",   50.00},
        {"20", "Soap (bar)",          35.00}
    };

    public static void init() {
        try (Connection con = DBConnection.connect()) {
            if (con == null) {
                System.err.println("Failed to connect to database during initialization.");
                return;
            }

            try (Statement st = con.createStatement()) {
                // Users table
                st.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT UNIQUE,
                        password TEXT,
                        role TEXT
                    )
                """);

                // Fixed product catalog (20 products, never changes)
                st.execute("""
                    CREATE TABLE IF NOT EXISTS catalog_products (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        product_id TEXT UNIQUE,
                        name TEXT,
                        price REAL
                    )
                """);

                // Sales / transactions table
                st.execute("""
                    CREATE TABLE IF NOT EXISTS sales (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        product_id   TEXT,
                        product_name TEXT,
                        unit         INTEGER,
                        price        REAL,
                        total        REAL,
                        sold_by      TEXT,
                        sold_at      TEXT
                    )
                """);
            }

            // Insert default admin if not exists
            String checkUser = "SELECT COUNT(*) FROM users WHERE username = ?";
            try (PreparedStatement ps = con.prepareStatement(checkUser)) {
                ps.setString(1, "admin");
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    String hashed = BCrypt.hashpw("admin123", BCrypt.gensalt());
                    String insert = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
                    try (PreparedStatement ins = con.prepareStatement(insert)) {
                        ins.setString(1, "admin");
                        ins.setString(2, hashed);
                        ins.setString(3, "ADMIN");
                        ins.executeUpdate();
                    }
                } else {
                    // Re-hash plain text password if needed
                    String sel = "SELECT password FROM users WHERE username = ?";
                    try (PreparedStatement sel2 = con.prepareStatement(sel)) {
                        sel2.setString(1, "admin");
                        ResultSet rs2 = sel2.executeQuery();
                        if (rs2.next()) {
                            String stored = rs2.getString("password");
                            if (stored == null || (!stored.startsWith("$2a$") && !stored.startsWith("$2b$"))) {
                                String hashed = BCrypt.hashpw("admin123", BCrypt.gensalt());
                                String upd = "UPDATE users SET password = ? WHERE username = ?";
                                try (PreparedStatement updPs = con.prepareStatement(upd)) {
                                    updPs.setString(1, hashed);
                                    updPs.setString(2, "admin");
                                    updPs.executeUpdate();
                                }
                            }
                        }
                    }
                }
            }

            // Seed catalog if empty
            String countSql = "SELECT COUNT(*) FROM catalog_products";
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(countSql)) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String ins = "INSERT INTO catalog_products (product_id, name, price) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(ins)) {
                        for (Object[] row : CATALOG) {
                            ps.setString(1, (String) row[0]);
                            ps.setString(2, (String) row[1]);
                            ps.setDouble(3, (double) row[2]);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                        System.out.println("Seeded 20 catalog products.");
                    }
                }
            }

            System.out.println("Database initialized successfully.");

        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
