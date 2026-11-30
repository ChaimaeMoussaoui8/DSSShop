package es.ugr.dss.dssshop.model;

public class ProductRequest {
    private final String name;
    private final double price;

    public ProductRequest(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
}