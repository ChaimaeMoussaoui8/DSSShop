package es.ugr.dss.dssshop;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.util.Locale;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;
import es.ugr.dss.dssshop.model.ShoppingCart;
import okhttp3.Credentials;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private TextView txtTotal;
    private TextView txtEmptyCart;
    private Button btnCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerCart = findViewById(R.id.recyclerCart);
        txtTotal = findViewById(R.id.txtTotal);
        txtEmptyCart = findViewById(R.id.txtEmptyCart);
        btnCheckout = findViewById(R.id.btnCheckout);
        Button btnBack = findViewById(R.id.btnBackToCatalog);

        recyclerCart.setLayoutManager(new LinearLayoutManager(this));

        btnBack.setOnClickListener(v -> finish());

        btnCheckout.setOnClickListener(v -> {
            if (ShoppingCart.getInstance().getItemCount() == 0) {
                Toast.makeText(this, "The cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            showCheckoutDialog();
        });

        refreshCart();
    }

    private void refreshCart() {
        ShoppingCart cart = ShoppingCart.getInstance();
        recyclerCart.setAdapter(new CartAdapter(cart.getItems(), this::refreshCart));
        txtTotal.setText(String.format(Locale.getDefault(), "Total: %.2f EUR", cart.getTotal()));
        txtEmptyCart.setVisibility(cart.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void showCheckoutDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding / 2, padding, 0);

        EditText inputUsername = new EditText(this);
        inputUsername.setHint("Username");
        layout.addView(inputUsername);

        EditText inputPassword = new EditText(this);
        inputPassword.setHint("Password");
        inputPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(inputPassword);

        new AlertDialog.Builder(this)
                .setTitle("Checkout authentication")
                .setMessage("Enter your Spring Boot shop credentials")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", (dialog, which) -> {
                    String username = inputUsername.getText().toString().trim();
                    String password = inputPassword.getText().toString();

                    if (username.isEmpty() || password.isEmpty()) {
                        Toast.makeText(this, "Username and password required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    sendOrder(username, password);
                })
                .show();
    }

    private void sendOrder(String username, String password) {
        String authorization = Credentials.basic(username, password);
        OrderRequest request = OrderRequest.fromCart(ShoppingCart.getInstance());

        btnCheckout.setEnabled(false);

        ApiClient.getOrderApi()
                .createOrder(authorization, request)
                .enqueue(new Callback<OrderResponse>() {

                    @Override
                    public void onResponse(Call<OrderResponse> call, Response<OrderResponse> response) {
                        btnCheckout.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null) {
                            OrderResponse order = response.body();
                            ShoppingCart.getInstance().clear();
                            refreshCart();
                            showOrderConfirmed(order);
                            return;
                        }

                        if (response.code() == 401) {
                            showError("Invalid username or password");
                        } else {
                            showError("Order rejected (HTTP " + response.code() + "): "
                                    + readErrorMessage(response));
                        }
                    }

                    @Override
                    public void onFailure(Call<OrderResponse> call, Throwable t) {
                        btnCheckout.setEnabled(true);
                        showError("Connection error: " + t.getMessage());
                    }
                });
    }

    private void showOrderConfirmed(OrderResponse order) {
        new AlertDialog.Builder(this)
                .setTitle("Order confirmed")
                .setMessage(String.format(Locale.getDefault(),
                        "Order #%d for %s\nTotal: %.2f EUR\n\nThank you for your purchase!",
                        order.getId(), order.getUsername(), order.getTotal()))
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Checkout error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private String readErrorMessage(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                JSONObject json = new JSONObject(response.errorBody().string());
                return json.optString("message", "Unknown error");
            }
        } catch (Exception ignored) {
        }
        return "Unknown error";
    }
}