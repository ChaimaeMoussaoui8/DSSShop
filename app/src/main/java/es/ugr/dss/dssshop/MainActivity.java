package es.ugr.dss.dssshop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.ugr.dss.dssshop.adapter.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerProducts;
    private TextView txtStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerProducts = findViewById(R.id.recyclerProducts);
        txtStatus = findViewById(R.id.txtStatus);

        recyclerProducts.setLayoutManager(new LinearLayoutManager(this));

        Button btnViewCart = findViewById(R.id.btnViewCart);
        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));

        Button btnManageProducts = findViewById(R.id.btnManageProducts);
        btnManageProducts.setOnClickListener(v ->
                startActivity(new Intent(this, AdminActivity.class)));

        Button btnOpenMap = findViewById(R.id.btnOpenMap);
        btnOpenMap.setOnClickListener(v ->
                startActivity(new Intent(this, MapsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        txtStatus.setVisibility(View.VISIBLE);
        txtStatus.setText("Loading products...");

        ApiClient.getProductApi()
                .getProducts()
                .enqueue(new Callback<List<Product>>() {

                    @Override
                    public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                        if (!response.isSuccessful()) {
                            txtStatus.setText("HTTP error: " + response.code());
                            return;
                        }

                        List<Product> products = response.body();

                        if (products == null || products.isEmpty()) {
                            txtStatus.setText("No products found");
                            recyclerProducts.setAdapter(null);
                            return;
                        }

                        txtStatus.setVisibility(View.GONE);
                        recyclerProducts.setAdapter(new ProductAdapter(products));
                    }

                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable t) {
                        txtStatus.setText("Connection error: " + t.getMessage());
                    }
                });
    }
}