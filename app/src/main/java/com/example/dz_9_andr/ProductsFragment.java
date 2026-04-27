package com.example.dz_9_andr;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dz_9_andr.data.DatabaseHelper;
import com.example.dz_9_andr.data.Product;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class ProductsFragment extends Fragment implements ProductsAdapter.OnProductActionListener {

    private static final String ARG_LIST_ID = "list_id";
    private static final String ARG_LIST_NAME = "list_name";

    private int listId;
    private String listName;
    private DatabaseHelper dbHelper;
    private ProductsAdapter adapter;
    private RecyclerView recyclerView;

    public static ProductsFragment newInstance(int listId, String listName) {
        ProductsFragment fragment = new ProductsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_LIST_ID, listId);
        args.putString(ARG_LIST_NAME, listName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            listId = getArguments().getInt(ARG_LIST_ID);
            listName = getArguments().getString(ARG_LIST_NAME);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_products, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        recyclerView = view.findViewById(R.id.recyclerViewProducts);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ProductsAdapter(dbHelper.getProductsForList(listId), dbHelper, this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddProduct);
        fab.setOnClickListener(v -> showProductDialog(null));

        if (getActivity() != null) {
            getActivity().setTitle(listName);
        }

        return view;
    }

    private void showProductDialog(@Nullable Product productToEdit) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_product, null);
        AutoCompleteTextView actvName = dialogView.findViewById(R.id.actvProductName);
        EditText etCount = dialogView.findViewById(R.id.etProductCount);
        Spinner spinnerType = dialogView.findViewById(R.id.spinnerProductType);
        List<String> history = dbHelper.getUniqueProductNames();
        ArrayAdapter<String> autoAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, history);
        actvName.setAdapter(autoAdapter);
        String[] types = {"шт", "кг", "л"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, types);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(spinnerAdapter);

        if (productToEdit != null) {
            actvName.setText(productToEdit.getName());
            etCount.setText(String.valueOf(productToEdit.getCount()));
            spinnerType.setSelection(productToEdit.getCountType() - 1);
        }

        new AlertDialog.Builder(getContext())
                .setTitle(productToEdit == null ? "Додати покупку" : "Редагувати покупку")
                .setView(dialogView)
                .setPositiveButton("Зберегти", (dialog, which) -> {
                    String name = actvName.getText().toString();
                    String countStr = etCount.getText().toString();
                    int typeId = spinnerType.getSelectedItemPosition() + 1;

                    if (!name.isEmpty() && !countStr.isEmpty()) {
                        double count = Double.parseDouble(countStr);
                        if (productToEdit == null) {
                            dbHelper.insertProduct(name, count, listId, typeId);
                        } else {
                            dbHelper.updateProduct(productToEdit.getId(), name, count, typeId, productToEdit.isChecked());
                        }
                        refreshData();
                    }
                })
                .setNegativeButton("Скасувати", null)
                .show();
    }

    private void refreshData() {
        adapter.updateData(dbHelper.getProductsForList(listId));
    }

    @Override
    public void onProductChecked(Product product, boolean isChecked) {
        dbHelper.updateProductChecked(product.getId(), isChecked);
        product.setChecked(isChecked);
    }

    @Override
    public void onProductEdit(Product product) {
        showProductDialog(product);
    }

    @Override
    public void onProductDelete(Product product) {
        dbHelper.deleteProduct(product.getId());
        refreshData();
    }
}
