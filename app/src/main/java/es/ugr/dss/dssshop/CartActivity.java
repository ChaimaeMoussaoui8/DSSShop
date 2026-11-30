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

import java.util.Locale;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.model.ShoppingCart;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private TextView txtTotal;
    private TextView txtEmptyCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerCart = findViewById(R.id.recyclerCart);
        txtTotal = findViewById(R.id.txtTotal);
        txtEmptyCart = findViewById(R.id.txtEmptyCart);

        Button btnBack = findViewById(R.id.btnBackToCatalog);
        Button btnCheckout = findViewById(R.id.btnCheckout);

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

                    Toast.makeText(this, "Credentials entered", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}