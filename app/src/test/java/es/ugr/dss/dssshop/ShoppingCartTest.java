package es.ugr.dss.dssshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;

public class ShoppingCartTest {

    private static final Gson GSON = new Gson();

    private ShoppingCart cart;
    private Product aceite;
    private Product cafe;

    private static Product product(long id, String name, double price) {
        String json = "{\"id\":" + id + ",\"name\":\"" + name + "\",\"price\":" + price + "}";
        return GSON.fromJson(json, Product.class);
    }

    @Before
    public void setUp() {
        cart = ShoppingCart.getInstance();
        cart.clear();
        aceite = product(1, "Aceite de oliva 1 L", 9.95);
        cafe = product(2, "Cafe molido 250 g", 3.40);
    }

    @Test
    public void newCartIsEmpty() {
        assertEquals(0, cart.getItemCount());
        assertEquals(0.0, cart.getTotal(), 0.001);
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    public void getInstanceAlwaysReturnsSameCart() {
        cart.add(aceite);
        assertEquals(1, ShoppingCart.getInstance().getItemCount());
    }

    @Test
    public void addingSameProductTwiceIncreasesQuantity() {
        cart.add(aceite);
        cart.add(aceite);

        List<ShoppingCart.CartItem> items = cart.getItems();
        assertEquals(1, items.size());
        assertEquals(2, items.get(0).getQuantity());
        assertEquals(2, cart.getItemCount());
    }

    @Test
    public void totalIsSumOfSubtotals() {
        cart.add(aceite);
        cart.add(aceite);
        cart.add(cafe);

        assertEquals(3, cart.getItemCount());
        assertEquals(9.95 * 2 + 3.40, cart.getTotal(), 0.001);
    }

    @Test
    public void removeDecreasesQuantityAndDeletesAtZero() {
        cart.add(aceite);
        cart.add(aceite);
        cart.add(cafe);

        cart.remove(aceite.getId());
        assertEquals(1, cart.getItems().get(0).getQuantity());

        cart.remove(aceite.getId());
        assertEquals(1, cart.getItems().size());
        assertEquals("Cafe molido 250 g", cart.getItems().get(0).getProduct().getName());
    }

    @Test
    public void removingUnknownProductDoesNothing() {
        cart.add(cafe);
        cart.remove(99L);
        assertEquals(1, cart.getItemCount());
    }

    @Test
    public void clearEmptiesCart() {
        cart.add(aceite);
        cart.add(cafe);
        cart.clear();

        assertEquals(0, cart.getItemCount());
        assertEquals(0.0, cart.getTotal(), 0.001);
    }
}