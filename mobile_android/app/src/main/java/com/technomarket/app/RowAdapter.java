package com.technomarket.app;
import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class RowAdapter extends RecyclerView.Adapter<RowAdapter.Holder> {
    interface Click { void on(String id, int delta); }
    static class Holder extends RecyclerView.ViewHolder {
        final TextView text; final Button plus, minus;
        Holder(View v) { super(v); text = v.findViewById(R.id.text); plus = v.findViewById(R.id.plus); minus = v.findViewById(R.id.minus); }
    }
    private List<String[]> rows = new ArrayList<>(); // id, текст
    private int tab;
    private final Click click;
    RowAdapter(Click click) { this.click = click; }
    void set(List<String[]> data, int tab) { rows = data; this.tab = tab; notifyDataSetChanged(); }
    @Override public Holder onCreateViewHolder(ViewGroup p, int type) {
        return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_row, p, false));
    }
    @Override public void onBindViewHolder(Holder h, int i) {
        String[] row = rows.get(i);
        h.text.setText(row[1]);
        h.plus.setVisibility(tab < 2 ? View.VISIBLE : View.GONE);
        h.minus.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        h.plus.setOnClickListener(v -> click.on(row[0], 1));
        h.minus.setOnClickListener(v -> click.on(row[0], -1));
    }
    @Override public int getItemCount() { return rows.size(); }
}
