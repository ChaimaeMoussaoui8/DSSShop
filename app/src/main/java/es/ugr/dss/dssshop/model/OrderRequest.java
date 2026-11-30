package es.ugr.dss.dssshop.model;

import java.util.ArrayList;
import java.util.List;

public class OrderRequest {

    public static class Item {
        private final Long productId;
        private final int quantity;

        public Item(Long productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }

        public Long getProductId() { return productId; }
        public int getQuantity() { return quantity; }
    }

    private final List<Item> items = new ArrayList<>();

    public static OrderRequest fromCart(ShoppingCart cart) {
        OrderRequest request = new OrderRequest();
        for (ShoppingCart.CartItem cartItem : cart.getItems()) {
            request.items.add(new Item(cartItem.getProduct().getId(), cartItem.getQuantity()));
        }
        return request;
    }

    public List<Item> getItems() { return items; }
}