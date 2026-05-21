package org.alamin.dao;

import org.alamin.db.DBConnection;
import org.alamin.model.Product;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // ── CATALOG LOOKUP ───────────────────────────────────────────────────────

    /** Returns String[]{name, priceAsString} or null if not found. */
    public String[] getCatalogProduct(String productId) {
        String sql = "SELECT name, price FROM catalog_products WHERE UPPER(product_id) = UPPER(?)";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return new String[]{rs.getString("name"), String.valueOf(rs.getDouble("price"))};
        } catch (Exception e) {
            System.err.println("Error looking up catalog product: " + e.getMessage());
        }
        return null;
    }

    /** Returns all catalog products as String[]{product_id, name, priceAsString}. */
    public List<String[]> getAllCatalogProducts() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT product_id, name, price FROM catalog_products ORDER BY product_id";
        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{rs.getString("product_id"), rs.getString("name"),
                                      String.valueOf(rs.getDouble("price"))});
        } catch (Exception e) {
            System.err.println("Error loading catalog: " + e.getMessage());
        }
        return list;
    }

    // ── CATALOG CRUD (admin) ─────────────────────────────────────────────────

    public boolean addCatalogProduct(String productId, String name, double price) {
        String sql = "INSERT INTO catalog_products (product_id, name, price) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, productId.toUpperCase());
            ps.setString(2, name);
            ps.setDouble(3, price);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println("Error adding catalog product: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCatalogProduct(String productId, String name, double price) {
        String sql = "UPDATE catalog_products SET name = ?, price = ? WHERE UPPER(product_id) = UPPER(?)";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, productId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println("Error updating catalog product: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCatalogProduct(String productId) {
        String sql = "DELETE FROM catalog_products WHERE UPPER(product_id) = UPPER(?)";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, productId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println("Error deleting catalog product: " + e.getMessage());
            return false;
        }
    }

    // ── SALES ────────────────────────────────────────────────────────────────

    /** Record a new sale; timestamps automatically. */
    public boolean addSale(Product p) {
        String sql = "INSERT INTO sales(product_id, product_name, unit, price, total, sold_by, sold_at) " +
                     "VALUES(?, ?, ?, ?, ?, ?, ?)";
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getProductId());
            ps.setString(2, p.getProductName());
            ps.setInt   (3, p.getUnit());
            ps.setDouble(4, p.getPrice());
            ps.setDouble(5, p.calculateTotal());
            ps.setString(6, p.getSoldBy());
            ps.setString(7, ts);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println("Error recording sale: " + e.getMessage());
            return false;
        }
    }

    /** Update quantity (and recalculate total) for a sale record. */
    public boolean updateSale(int id, int newUnit) {
        String sql = "UPDATE sales SET unit = ?, total = price * ? WHERE id = ?";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, newUnit);
            ps.setInt(2, newUnit);
            ps.setInt(3, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println("Error updating sale: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteSale(int id) {
        String sql = "DELETE FROM sales WHERE id = ?";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println("Error deleting sale: " + e.getMessage());
            return false;
        }
    }

    /** Returns all sales, newest first. */
    public List<Product> getAllSales() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM sales ORDER BY id DESC";
        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapSale(rs));
        } catch (Exception e) {
            System.err.println("Error loading sales: " + e.getMessage());
        }
        return list;
    }

    private Product mapSale(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId         (rs.getInt   ("id"));
        p.setProductId  (rs.getString("product_id"));
        p.setProductName(rs.getString("product_name"));
        p.setUnit       (rs.getInt   ("unit"));
        p.setPrice      (rs.getDouble("price"));
        p.setTotal      (rs.getDouble("total"));
        p.setSoldBy     (rs.getString("sold_by"));
        p.setSoldAt     (rs.getString("sold_at"));
        return p;
    }
}
