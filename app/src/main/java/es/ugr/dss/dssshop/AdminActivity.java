package es.ugr.dss.dssshop;

import android.content.SharedPreferences;
import android.os.Bundle;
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

import java.util.List;

import es.ugr.dss.dssshop.adapter.AdminProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.AuthInfo;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ProductRequest;
import okhttp3.Credentials;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private static final String PREFS = "dssshop_prefs";
    private static final String KEY_LAST_ADMIN = "last_admin_username";

    private LinearLayout layoutLogin;
    private LinearLayout layoutManage;
    private EditText inputUsername;
    private EditText inputPassword;
    private EditText inputProductName;
    private EditText inputProductPrice;
    private TextView txtLoggedAs;
    private RecyclerView recyclerAdminProducts;

    private String authorization;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        layoutLogin = findViewById(R.id.layoutLogin);
        layoutManage = findViewById(R.id.layoutManage);
        inputUsername = findViewById(R.id.inputAdminUsername);
        inputPassword = findViewById(R.id.inputAdminPassword);
        inputProductName = findViewById(R.id.inputProductName);
        inputProductPrice = findViewById(R.id.inputProductPrice);
        txtLoggedAs = findViewById(R.id.txtLoggedAs);
        recyclerAdminProducts = findViewById(R.id.recyclerAdminProducts);

        Button btnLogin = findViewById(R.id.btnAdminLogin);
        Button btnAddProduct = findViewById(R.id.btnAddProduct);
        Button btnLogout = findViewById(R.id.btnAdminLogout);
        Button btnBack = findViewById(R.id.btnAdminBack);

        recyclerAdminProducts.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        inputUsername.setText(prefs.getString(KEY_LAST_ADMIN, ""));

        btnLogin.setOnClickListener(v -> login());
        btnAddProduct.setOnClickListener(v -> addProduct());
        btnLogout.setOnClickListener(v -> logout());
        btnBack.setOnClickListener(v -> finish());
    }

    private void login() {
        String username = inputUsername.getText().toString().trim();
        String password = inputPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Username and password required", Toast.LENGTH_SHORT).show();
            return;
        }

        String auth = Credentials.basic(username, password);
        inputPassword.setText("");

        ApiClient.getAdminApi().me(auth).enqueue(new Callback<AuthInfo>() {
            @Override
            public void onResponse(Call<AuthInfo> call, Response<AuthInfo> response) {
                if (response.code() == 401) {
                    showError("Invalid username or password");
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    showError("Login failed (HTTP " + response.code() + ")");
                    return;
                }

                AuthInfo info = response.body();
                if (!info.isAdmin()) {
                    showError("Access denied: user '" + info.getUsername()
                            + "' is not authorized to manage products (ADMIN role required)");
                    return;
                }

                authorization = auth;
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putString(KEY_LAST_ADMIN, info.getUsername())
                        .apply();

                txtLoggedAs.setText("Logged in as " + info.getUsername() + " (ADMIN)");
                layoutLogin.setVisibility(View.GONE);
                layoutManage.setVisibility(View.VISIBLE);
                loadProducts();
            }

            @Override
            public void onFailure(Call<AuthInfo> call, Throwable t) {
                showError("Connection error: " + t.getMessage());
            }
        });
    }

    private void logout() {
        authorization = null;
        layoutManage.setVisibility(View.GONE);
        layoutLogin.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
    }

    private void loadProducts() {
        ApiClient.getProductApi().getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    recyclerAdminProducts.setAdapter(
                            new AdminProductAdapter(response.body(), AdminActivity.this::confirmDelete));
                } else {
                    showError("Could not load products (HTTP " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                showError("Connection error: " + t.getMessage());
            }
        });
    }

    private void addProduct() {
        String name = inputProductName.getText().toString().trim();
        String priceText = inputProductPrice.getText().toString().trim().replace(',', '.');

        if (name.isEmpty()) {
            Toast.makeText(this, "Product name required", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
            return;
        }
        if (price <= 0) {
            Toast.makeText(this, "Price must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getAdminApi()
                .addProduct(authorization, new ProductRequest(name, price))
                .enqueue(new Callback<Product>() {
                    @Override
                    public void onResponse(Call<Product> call, Response<Product> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(AdminActivity.this, "Product added: " + name, Toast.LENGTH_SHORT).show();
                            inputProductName.setText("");
                            inputProductPrice.setText("");
                            loadProducts();
                        } else {
                            handleAdminError(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<Product> call, Throwable t) {
                        showError("Connection error: " + t.getMessage());
                    }
                });
    }

    private void confirmDelete(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Delete product")
                .setMessage("Delete \"" + product.getName() + "\" from the catalogue?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> deleteProduct(product))
                .show();
    }

    private void deleteProduct(Product product) {
        ApiClient.getAdminApi()
                .deleteProduct(authorization, product.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(AdminActivity.this, "Product deleted: " + product.getName(), Toast.LENGTH_SHORT).show();
                            loadProducts();
                        } else {
                            handleAdminError(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        showError("Connection error: " + t.getMessage());
                    }
                });
    }

    private void handleAdminError(Response<?> response) {
        if (response.code() == 401) {
            showError("Session not valid. Please log in again.");
            logout();
        } else if (response.code() == 403) {
            showError("Access denied: ADMIN role required");
        } else {
            showError("Error (HTTP " + response.code() + "): " + readErrorMessage(response));
        }
    }

    private void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Product management")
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