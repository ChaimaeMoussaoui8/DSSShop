package es.ugr.dss.dssshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import com.google.gson.Gson;

import org.junit.Before;
import org.junit.Test;

import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;

public class OrderRequestTest {

    private static final Gson GSON = new Gson();

    private static Product product(long id, String name, double price) {
        String json = "{\"id\":" + id + ",\"name\":\"" + name + "\",\"price\":" + price + "}";
        return GSON.fromJson(json, Product.class);
    }

    @Before
    public void setUp() {
        ShoppingCart.getInstance().clear();
    }

    @Test
    public void productJsonFromApiIsMappedToProduct() {
        Product p = GSON.fromJson(
                "{\"id\":5,\"name\":\"Miel 500 g\",\"price\":6.2,\"imageUrl\":null}", Product.class);

        assertEquals(Long.valueOf(5), p.getId());
        assertEquals("Miel 500 g", p.getName());
        assertEquals(6.2, p.getPrice(), 0.001);
    }

    @Test
    public void orderRequestContainsIdsAndQuantitiesFromCart() {
        ShoppingCart cart = ShoppingCart.getInstance();
        cart.add(product(1, "Aceite de oliva 1 L", 9.95));
        cart.add(product(1, "Aceite de oliva 1 L", 9.95));
        cart.add(product(2, "Cafe molido 250 g", 3.40));

        OrderRequest request = OrderRequest.fromCart(cart);

        assertEquals(2, request.getItems().size());
        assertEquals(Long.valueOf(1), request.getItems().get(0).getProductId());
        assertEquals(2, request.getItems().get(0).getQuantity());
        assertEquals(Long.valueOf(2), request.getItems().get(1).getProductId());
        assertEquals(1, request.getItems().get(1).getQuantity());
    }

    @Test
    public void orderRequestJsonMatchesApiContractAndHasNoPrices() {
        ShoppingCart cart = ShoppingCart.getInstance();
        cart.add(product(1, "Aceite de oliva 1 L", 9.95));
        cart.add(product(1, "Aceite de oliva 1 L", 9.95));

        String json = GSON.toJson(OrderRequest.fromCart(cart));

        assertEquals("{\"items\":[{\"productId\":1,\"quantity\":2}]}", json);
        assertFalse(json.contains("price"));
    }
}