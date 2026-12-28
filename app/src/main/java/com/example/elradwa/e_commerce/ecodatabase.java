package com.example.elradwa.e_commerce;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ecodatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ecommerce";
    private static final int DATABASE_VERSION = 3;

    private static final String CREATE_CUSTOMERS =
            "CREATE TABLE customers(custid INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "custname TEXT NOT NULL, username TEXT NOT NULL, password TEXT NOT NULL, " +
                    "gender TEXT NOT NULL, birthdate TEXT NOT NULL, job TEXT NOT NULL)";
    private static final String CREATE_ORDERS =
            "CREATE TABLE orders(ordid INTEGER PRIMARY KEY AUTOINCREMENT, orddate TEXT NOT NULL, " +
                    "address TEXT NOT NULL, cust_id INTEGER, " +
                    "FOREIGN KEY(cust_id) REFERENCES customers(custid))";
    private static final String CREATE_PRODUCTS =
            "CREATE TABLE products(proid INTEGER PRIMARY KEY AUTOINCREMENT, proname TEXT NOT NULL, " +
                    "price INTEGER, quantity INTEGER, cat_id INTEGER, " +
                    "FOREIGN KEY(cat_id) REFERENCES categories(catid))";
    private static final String CREATE_CATEGORIES =
            "CREATE TABLE categories(catid INTEGER PRIMARY KEY AUTOINCREMENT, catname TEXT NOT NULL)";
    private static final String CREATE_ORDER_DETAILS =
            "CREATE TABLE orderdetails(quantity INTEGER, ord_id INTEGER, pro_id INTEGER, " +
                    "FOREIGN KEY(ord_id) REFERENCES orders(ordid), " +
                    "FOREIGN KEY(pro_id) REFERENCES products(proid), PRIMARY KEY(ord_id, pro_id))";
    private static final String CREATE_CART_ITEMS =
            "CREATE TABLE IF NOT EXISTS cart_items(product_id INTEGER PRIMARY KEY, quantity INTEGER NOT NULL, " +
                    "FOREIGN KEY(product_id) REFERENCES products(proid))";

    public ecodatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_CUSTOMERS);
        db.execSQL(CREATE_ORDERS);
        db.execSQL(CREATE_CATEGORIES);
        db.execSQL(CREATE_PRODUCTS);
        db.execSQL(CREATE_ORDER_DETAILS);
        db.execSQL(CREATE_CART_ITEMS);
        seedCategories(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL(CREATE_CART_ITEMS);
            seedCategories(db);
        }
    }

    private void seedCategories(SQLiteDatabase db) {
        String[] names = {"mobiles", "laptops", "tvs", "tablets"};
        for (int i = 0; i < names.length; i++) {
            ContentValues row = new ContentValues();
            row.put("catid", i + 1);
            row.put("catname", names[i]);
            db.insertWithOnConflict("categories", null, row, SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    public boolean register(String customerName, String username, String password,
                            String gender, String birthDate, String job) {
        ContentValues row = new ContentValues();
        row.put("custname", customerName);
        row.put("username", username);
        row.put("password", password);
        row.put("gender", gender);
        row.put("birthdate", birthDate);
        row.put("job", job);
        return getWritableDatabase().insert("customers", null, row) != -1;
    }

    public boolean login(String username, String password) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT custid FROM customers WHERE username = ? AND password = ?",
                new String[]{username, password});
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public boolean addproduct(String productName, int price, int quantity, int categoryId) {
        ContentValues row = new ContentValues();
        row.put("proname", productName);
        row.put("price", price);
        row.put("quantity", quantity);
        row.put("cat_id", categoryId);
        return getWritableDatabase().insert("products", null, row) != -1;
    }

    public Cursor getproducts() {
        return getReadableDatabase().rawQuery(
                "SELECT proid, proname, price, quantity FROM products ORDER BY proid DESC", null);
    }

    public Cursor searchproducts(String product) {
        return getReadableDatabase().rawQuery(
                "SELECT proid, proname, price, quantity FROM products " +
                        "WHERE proname LIKE ? ORDER BY proid DESC",
                new String[]{"%" + product + "%"});
    }

    public boolean addToCart(int productId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        Cursor product = null;
        Cursor cartItem = null;
        try {
            product = db.rawQuery("SELECT quantity FROM products WHERE proid = ?",
                    new String[]{String.valueOf(productId)});
            if (!product.moveToFirst()) {
                return false;
            }
            int available = product.getInt(0);
            cartItem = db.rawQuery("SELECT quantity FROM cart_items WHERE product_id = ?",
                    new String[]{String.valueOf(productId)});
            int inCart = cartItem.moveToFirst() ? cartItem.getInt(0) : 0;
            if (inCart >= available) {
                return false;
            }
            ContentValues row = new ContentValues();
            row.put("product_id", productId);
            row.put("quantity", inCart + 1);
            if (db.insertWithOnConflict("cart_items", null, row,
                    SQLiteDatabase.CONFLICT_REPLACE) == -1) {
                return false;
            }
            db.setTransactionSuccessful();
            return true;
        } finally {
            if (product != null) {
                product.close();
            }
            if (cartItem != null) {
                cartItem.close();
            }
            db.endTransaction();
        }
    }

    public Cursor getCart() {
        return getReadableDatabase().rawQuery(
                "SELECT p.proid, p.proname, p.price, c.quantity " +
                        "FROM cart_items c INNER JOIN products p ON p.proid = c.product_id " +
                        "ORDER BY p.proname",
                null);
    }

    public boolean removeFromCart(int productId) {
        return getWritableDatabase().delete("cart_items", "product_id = ?",
                new String[]{String.valueOf(productId)}) > 0;
    }

    public void clearCart() {
        getWritableDatabase().delete("cart_items", null, null);
    }
}
