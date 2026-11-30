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
import es.ugr.dss.dssshop.model.ShoppingCart;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartChangedListener {
        void onCartChanged();
    }

    private final List<ShoppingCart.CartItem> items;
    private final OnCartChangedListener listener;

    public CartAdapter(List<ShoppingCart.CartItem> items, OnCartChangedListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new CartViewHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        ShoppingCart.CartItem item = items.get(position);

        holder.txtName.setText(item.getProduct().getName() + "  x" + item.getQuantity());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f EUR", item.getSubtotal()));
        holder.btnRemove.setText("Remove");

        holder.btnRemove.setOnClickListener(v -> {
            ShoppingCart.getInstance().remove(item.getProduct().getId());
            listener.onCartChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        final TextView txtName;
        final TextView txtPrice;
        final Button btnRemove;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
            btnRemove = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}