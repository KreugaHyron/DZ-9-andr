package com.example.dz_9_andr;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dz_9_andr.data.DatabaseHelper;
import com.example.dz_9_andr.data.Product;

import java.util.List;
import java.util.Locale;

public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ViewHolder> {

    private List<Product> products;
    private DatabaseHelper dbHelper;
    private OnProductActionListener listener;

    public interface OnProductActionListener {
        void onProductChecked(Product product, boolean isChecked);
        void onProductEdit(Product product);
        void onProductDelete(Product product);
    }

    public ProductsAdapter(List<Product> products, DatabaseHelper dbHelper, OnProductActionListener listener) {
        this.products = products;
        this.dbHelper = dbHelper;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvName.setText(product.getName());
        
        String typeLabel = dbHelper.getTypeLabel(product.getCountType());
        holder.tvDetails.setText(String.format(Locale.getDefault(), "%.1f %s", product.getCount(), typeLabel));
        
        holder.cbChecked.setOnCheckedChangeListener(null);
        holder.cbChecked.setChecked(product.isChecked());
        
        holder.cbChecked.setOnCheckedChangeListener((buttonView, isChecked) -> {
            listener.onProductChecked(product, isChecked);
        });

        holder.btnEdit.setOnClickListener(v -> listener.onProductEdit(product));
        holder.btnDelete.setOnClickListener(v -> listener.onProductDelete(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void updateData(List<Product> newProducts) {
        this.products = newProducts;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbChecked;
        TextView tvName, tvDetails;
        ImageButton btnEdit, btnDelete;

        ViewHolder(View view) {
            super(view);
            cbChecked = view.findViewById(R.id.cbProductChecked);
            tvName = view.findViewById(R.id.tvProductName);
            tvDetails = view.findViewById(R.id.tvProductDetails);
            btnEdit = view.findViewById(R.id.btnEditProduct);
            btnDelete = view.findViewById(R.id.btnDeleteProduct);
        }
    }
}
