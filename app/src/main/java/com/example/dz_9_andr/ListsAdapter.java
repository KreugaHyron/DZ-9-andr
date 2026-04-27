package com.example.dz_9_andr;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.dz_9_andr.data.ShoppingList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ListsAdapter extends RecyclerView.Adapter<ListsAdapter.ViewHolder> {

    private List<ShoppingList> lists;
    private OnListClickListener listener;

    public interface OnListClickListener {
        void onListClick(ShoppingList list);
        void onListLongClick(ShoppingList list);
    }

    public ListsAdapter(List<ShoppingList> lists, OnListClickListener listener) {
        this.lists = lists;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingList list = lists.get(position);
        holder.tvName.setText(list.getName());
        holder.tvDescription.setText(list.getDescription());
        
        Calendar cal = Calendar.getInstance(Locale.ENGLISH);
        cal.setTimeInMillis(list.getDate() * 1000L);
        String date = DateFormat.format("dd.MM.yyyy HH:mm", cal).toString();
        holder.tvDate.setText(date);

        holder.tvStats.setText(String.format(Locale.getDefault(), "%d / %d", list.getBoughtItems(), list.getTotalItems()));

        holder.itemView.setOnClickListener(v -> listener.onListClick(list));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onListLongClick(list);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return lists.size();
    }

    public void updateData(List<ShoppingList> newLists) {
        this.lists = newLists;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription, tvDate, tvStats;

        ViewHolder(View view) {
            super(view);
            tvName = view.findViewById(R.id.tvListName);
            tvDescription = view.findViewById(R.id.tvListDescription);
            tvDate = view.findViewById(R.id.tvListDate);
            tvStats = view.findViewById(R.id.tvListStats);
        }
    }
}
