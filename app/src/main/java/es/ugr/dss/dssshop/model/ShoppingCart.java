package es.ugr.dss.dssshop.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    public static class CartItem {
        private final Product product;
        private int quantity;

        CartItem(Product product) {
            this.product = product;
            this.quantity = 1;
        }

        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public double getSubtotal() { return product.getPrice() * quantity; }
    }

    private static ShoppingCart instance;

    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    private ShoppingCart() {
    }

    public static synchronized ShoppingCart getInstance() {
        if (instance == null) {
            instance = new ShoppingCart();
        }
        return instance;
    }

    public void add(Product product) {
        CartItem item = items.get(product.getId());
        if (item == null) {
            items.put(product.getId(), new CartItem(product));
        } else {
            item.quantity++;
        }
    }

    public void remove(Long productId) {
        CartItem item = items.get(productId);
        if (item == null) {
            return;
        }
        item.quantity--;
        if (item.quantity <= 0) {
            items.remove(productId);
        }
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public int getItemCount() {
        int count = 0;
        for (CartItem item : items.values()) {
            count += item.quantity;
        }
        return count;
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : items.values()) {
            total += item.getSubtotal();
        }
        return total;
    }

    public void clear() {
        items.clear();
    }
}