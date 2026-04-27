package com.example.dz_9_andr;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dz_9_andr.data.DatabaseHelper;
import com.example.dz_9_andr.data.ShoppingList;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ListsFragment extends Fragment implements ListsAdapter.OnListClickListener {

    private DatabaseHelper dbHelper;
    private ListsAdapter adapter;
    private RecyclerView recyclerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lists, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        recyclerView = view.findViewById(R.id.recyclerViewLists);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        adapter = new ListsAdapter(dbHelper.getAllLists(), this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddList);
        fab.setOnClickListener(v -> showAddListDialog());

        return view;
    }

    private void showAddListDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_list, null);
        EditText etName = dialogView.findViewById(R.id.etListName);
        EditText etDesc = dialogView.findViewById(R.id.etListDescription);

        new AlertDialog.Builder(getContext())
                .setTitle("Новий список")
                .setView(dialogView)
                .setPositiveButton("Додати", (dialog, which) -> {
                    String name = etName.getText().toString();
                    String desc = etDesc.getText().toString();
                    if (!name.isEmpty()) {
                        dbHelper.insertList(name, desc);
                        refreshData();
                    }
                })
                .setNegativeButton("Скасувати", null)
                .show();
    }

    private void refreshData() {
        adapter.updateData(dbHelper.getAllLists());
    }

    @Override
    public void onListClick(ShoppingList list) {
        Fragment productsFragment = ProductsFragment.newInstance(list.getId(), list.getName());
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, productsFragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onListLongClick(ShoppingList list) {
        new AlertDialog.Builder(getContext())
                .setTitle("Видалити список?")
                .setMessage("Ви впевнені, що хочете видалити " + list.getName() + "?")
                .setPositiveButton("Так", (dialog, which) -> {
                    dbHelper.deleteList(list.getId());
                    refreshData();
                })
                .setNegativeButton("Ні", null)
                .show();
    }
}
