package com.technomarket.app;
import android.content.Context;
import android.database.sqlite.*;

public class Db extends SQLiteOpenHelper {
    Db(Context c) { super(c, "shop.db", null, 1); }
    @Override public void onConfigure(SQLiteDatabase d) { d.setForeignKeyConstraintsEnabled(true); }
    @Override public void onCreate(SQLiteDatabase d) {
        d.execSQL("CREATE TABLE categories(id INTEGER PRIMARY KEY, name TEXT)");
        d.execSQL("CREATE TABLE products(id INTEGER PRIMARY KEY, category_id INTEGER REFERENCES categories(id) ON DELETE CASCADE, name TEXT, price REAL, stock INTEGER)");
        d.execSQL("CREATE TABLE cart(product_id INTEGER PRIMARY KEY, quantity INTEGER)");
        d.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY, total TEXT, status TEXT)");
        d.execSQL("CREATE TABLE pending(address TEXT)");
    }
    @Override public void onUpgrade(SQLiteDatabase d, int a, int b) { }
}
