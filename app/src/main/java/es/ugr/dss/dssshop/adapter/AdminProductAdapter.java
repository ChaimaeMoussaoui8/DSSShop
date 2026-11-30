package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.AdminViewHolder> {

    public interface OnDeleteListener {
        void onDelete(Product product);
    }

    private final List<Product> products;
    private final OnDeleteListener listener;

    public AdminProductAdapter(List<Product> products, OnDeleteListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new AdminViewHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        Product p = products.get(position);
        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f EUR", p.getPrice()));
        holder.btnDelete.setText("Delete");
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(p));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class AdminViewHolder extends RecyclerView.ViewHolder {
        final TextView txtName;
        final TextView txtPrice;
        final Button btnDelete;

        AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
            btnDelete = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}