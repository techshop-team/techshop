package com.technomarket.app;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import org.json.*;
import java.util.*;

// Сеть и локальный кэш за одним интерфейсом. Вызывать только из фонового потока
public class Repository {
    private final SQLiteDatabase db;
    private final String token;

    Repository(Context c) {
        db = new Db(c.getApplicationContext()).getWritableDatabase();
        token = c.getSharedPreferences("auth", 0).getString("token", null);
    }

    void refresh() throws Exception {
        sendPending();
        List<JSONObject> cats = all("categories/"), products = all("products/"), orders = all("orders/");
        db.beginTransaction();
        try {
            db.execSQL("DELETE FROM categories");
            db.execSQL("DELETE FROM orders");
            for (JSONObject o : cats) db.execSQL("INSERT INTO categories VALUES(?,?)", new Object[]{o.getInt("id"), o.getString("name")});
            for (JSONObject o : products) db.execSQL("INSERT INTO products VALUES(?,?,?,?,?)", new Object[]{o.getInt("id"), o.getInt("category"), o.getString("name"), o.getDouble("price"), o.getInt("stock")});
            for (JSONObject o : orders) db.execSQL("INSERT INTO orders VALUES(?,?,?)", new Object[]{o.getInt("id"), o.getString("total"), o.getString("status")});
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    private List<JSONObject> all(String url) throws Exception {
        List<JSONObject> list = new ArrayList<>();
        while (url != null) {
            JSONObject page = new JSONObject(Api.call("GET", url, null, token));
            JSONArray items = page.getJSONArray("results");
            for (int i = 0; i < items.length(); i++) list.add(items.getJSONObject(i));
            url = page.isNull("next") ? null : page.getString("next");
        }
        return list;
    }

    List<String[]> query(String sql) {
        List<String[]> rows = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c.moveToNext()) {
                String[] row = new String[c.getColumnCount()];
                for (int i = 0; i < row.length; i++) row[i] = c.getString(i);
                rows.add(row);
            }
        }
        return rows;
    }

    void change(String productId, int delta) {
        db.execSQL("INSERT OR IGNORE INTO cart VALUES(?,0)", new Object[]{productId});
        db.execSQL("UPDATE cart SET quantity = quantity + ? WHERE product_id = ?", new Object[]{delta, productId});
        db.execSQL("DELETE FROM cart WHERE quantity <= 0");
    }

    // Сначала сохраняем локально: если сети нет, заказ уйдёт при следующем обновлении
    void checkout(String address) throws Exception {
        db.execSQL("DELETE FROM pending");
        db.execSQL("INSERT INTO pending VALUES(?)", new Object[]{address});
        sendPending();
    }

    private void sendPending() throws Exception {
        List<String[]> pending = query("SELECT address FROM pending");
        if (pending.isEmpty()) return;
        try {
            for (JSONObject line : all("cart/")) Api.call("DELETE", "cart/" + line.getInt("id") + "/", null, token);
            for (String[] line : query("SELECT product_id, quantity FROM cart"))
                Api.call("POST", "cart/", new JSONObject().put("product", line[0]).put("quantity", line[1]).toString(), token);
            Api.call("POST", "orders/", new JSONObject().put("address", pending.get(0)[0]).toString(), token);
        } catch (IllegalStateException e) {
            db.execSQL("DELETE FROM pending"); // сервер отклонил заказ, корзину оставляем
            throw e;
        }
        db.execSQL("DELETE FROM cart");
        db.execSQL("DELETE FROM pending");
    }
}
