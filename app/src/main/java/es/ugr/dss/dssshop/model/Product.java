package es.ugr.dss.dssshop.model;

public class Product {
    private Long id;
    private String name;
    private double price;
    private String imageUrl;
    private String description;

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public String getDescription() { return description; }
}