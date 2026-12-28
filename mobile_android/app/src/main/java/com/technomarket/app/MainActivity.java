package com.technomarket.app;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends AppCompatActivity {
    private static final ExecutorService io = Executors.newSingleThreadExecutor();
    private Repository repo;
    private RowAdapter adapter;
    private Spinner spinner;
    private Button action;
    private TextView total;
    private List<String[]> categories = new ArrayList<>();
    private int tab, category;

    interface Job { void run() throws Exception; }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        if (state != null) { tab = state.getInt("tab"); category = state.getInt("category"); }
        repo = new Repository(this);
        spinner = findViewById(R.id.spinner);
        action = findViewById(R.id.action);
        total = findViewById(R.id.total);
        adapter = new RowAdapter((id, delta) -> run(() -> repo.change(id, delta)));
        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        BottomNavigationView nav = findViewById(R.id.nav);
        nav.setSelectedItemId(tab == 1 ? R.id.cart : tab == 2 ? R.id.orders : R.id.catalog);
        nav.setOnItemSelectedListener(item -> {
            tab = item.getItemId() == R.id.cart ? 1 : item.getItemId() == R.id.orders ? 2 : 0;
            show();
            return true;
        });
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                if (pos != category) { category = pos; show(); }
            }
            public void onNothingSelected(AdapterView<?> p) { }
        });
        findViewById(R.id.refresh).setOnClickListener(v -> run(() -> repo.refresh()));
        action.setOnClickListener(v -> { if (tab == 1) askAddress(); else logout(); });
        run(() -> repo.refresh());
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab", tab);
        out.putInt("category", category);
    }

    // Выполняет действие в фоне и перерисовывает экран
    private void run(Job job) {
        io.execute(() -> {
            int error = 0;
            try { job.run(); }
            catch (IllegalStateException e) { error = R.string.rejected; }
            catch (Exception e) { error = R.string.offline; }
            int message = error;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                if (message != 0) Snackbar.make(action, message, Snackbar.LENGTH_LONG).setAnchorView(R.id.nav).show();
                show();
            });
        });
    }

    private void show() {
        int t = tab, selected = category;
        io.execute(() -> {
            List<String[]> cats = repo.query("SELECT id, name FROM categories ORDER BY id");
            String where = selected > 0 && selected <= cats.size() ? " WHERE category_id = " + cats.get(selected - 1)[0] : "";
            String sql = t == 0 ? "SELECT id, name || char(10) || printf('%.2f ₽', price) || ', в наличии: ' || stock FROM products" + where
                : t == 1 ? "SELECT p.id, p.name || char(10) || c.quantity || ' шт. по ' || printf('%.2f ₽', p.price) FROM cart c JOIN products p ON p.id = c.product_id"
                : "SELECT id, 'Заказ №' || id || char(10) || total || ' ₽, ' || CASE status WHEN 'new' THEN 'Новый' WHEN 'paid' THEN 'Оплачен' WHEN 'shipped' THEN 'Отправлен' ELSE 'Выполнен' END FROM orders ORDER BY id DESC";
            List<String[]> rows = repo.query(sql);
            String sum = repo.query("SELECT printf('%.2f ₽', IFNULL(SUM(p.price * c.quantity), 0)) FROM cart c JOIN products p ON p.id = c.product_id").get(0)[0];
            runOnUiThread(() -> {
                if (isDestroyed() || t != tab) return;
                if (cats.size() != categories.size()) {
                    categories = cats;
                    List<String> names = new ArrayList<>();
                    names.add(getString(R.string.all));
                    for (String[] c : cats) names.add(c[1]);
                    spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
                    spinner.setSelection(Math.min(category, cats.size()));
                }
                adapter.set(rows, t);
                spinner.setVisibility(t == 0 ? View.VISIBLE : View.INVISIBLE);
                total.setText(t == 1 ? getString(R.string.total, sum) : "");
                action.setVisibility(t == 0 || (t == 1 && rows.isEmpty()) ? View.GONE : View.VISIBLE);
                action.setText(t == 1 ? R.string.order : R.string.logout);
            });
        });
    }

    private void askAddress() {
        EditText input = new EditText(this);
        input.setHint(R.string.address);
        new AlertDialog.Builder(this).setView(input).setPositiveButton(R.string.order, (d, w) -> {
            String address = input.getText().toString().trim();
            if (!address.isEmpty()) run(() -> repo.checkout(address));
        }).show();
    }

    private void logout() {
        getSharedPreferences("auth", 0).edit().clear().apply();
        io.execute(() -> {
            deleteDatabase("shop.db");
            runOnUiThread(() -> { startActivity(new Intent(this, LoginActivity.class)); finish(); });
        });
    }
}
