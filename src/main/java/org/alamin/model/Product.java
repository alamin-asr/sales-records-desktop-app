package org.alamin.model;

public class Product {
    private int id;
    private String productId;
    private String productName;
    private int unit;
    private double price;
    private double total;
    private String soldBy;
    private String soldAt;

    public double calculateTotal() {
        return unit * price;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getUnit() { return unit; }
    public void setUnit(int unit) { this.unit = unit; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getSoldBy() { return soldBy; }
    public void setSoldBy(String soldBy) { this.soldBy = soldBy; }

    public String getSoldAt() { return soldAt; }
    public void setSoldAt(String soldAt) { this.soldAt = soldAt; }
}
