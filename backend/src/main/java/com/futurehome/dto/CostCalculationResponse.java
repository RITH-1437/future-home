package com.futurehome.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class CostCalculationResponse {
    
    private List<CostItem> items;
    private Double subtotal;
    private Double tax;
    private Double shipping;
    private Double installation;
    private Double total;
    private String currency;
    private String region;
    private CostBreakdown breakdown;

    // Default constructor
    public CostCalculationResponse() {}

    // Getters and setters
    public List<CostItem> getItems() {
        return items;
    }

    public void setItems(List<CostItem> items) {
        this.items = items;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Double getTax() {
        return tax;
    }

    public void setTax(Double tax) {
        this.tax = tax;
    }

    public Double getShipping() {
        return shipping;
    }

    public void setShipping(Double shipping) {
        this.shipping = shipping;
    }

    public Double getInstallation() {
        return installation;
    }

    public void setInstallation(Double installation) {
        this.installation = installation;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public CostBreakdown getBreakdown() {
        return breakdown;
    }

    public void setBreakdown(CostBreakdown breakdown) {
        this.breakdown = breakdown;
    }

    // Inner classes
    public static class CostItem {
        private String id;
        private String name;
        private String category;
        private Integer quantity;
        private Double unitPrice;
        private Double totalPrice;
        private String description;

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public Double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }
        public Double getTotalPrice() { return totalPrice; }
        public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class CostBreakdown {
        private Double materials;
        private Double furniture;
        private Double lighting;
        private Double labor;

        // Getters and setters
        public Double getMaterials() { return materials; }
        public void setMaterials(Double materials) { this.materials = materials; }
        public Double getFurniture() { return furniture; }
        public void setFurniture(Double furniture) { this.furniture = furniture; }
        public Double getLighting() { return lighting; }
        public void setLighting(Double lighting) { this.lighting = lighting; }
        public Double getLabor() { return labor; }
        public void setLabor(Double labor) { this.labor = labor; }
    }
}