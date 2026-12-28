package com.example.elradwa.e_commerce;

import android.content.Intent;
import android.database.Cursor;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public class home extends AppCompatActivity {
    private ecodatabase database;
    private ArrayAdapter<String> productsAdapter;
    private final ArrayList<Integer> productIds = new ArrayList<>();
    private EditText searchInput;
    private TextView emptyProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        database = new ecodatabase(this);

        searchInput = findViewById(R.id.editText6);
        emptyProducts = findViewById(R.id.empty_products);
        ListView products = findViewById(R.id.list1);
        productsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                new ArrayList<String>());
        products.setAdapter(productsAdapter);
        products.setEmptyView(emptyProducts);

        Button addProduct = findViewById(R.id.button4);
        Button myCart = findViewById(R.id.button5);
        Button search = findViewById(R.id.button7);

        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadProducts(searchInput.getText().toString().trim());
            }
        });
        searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    loadProducts(searchInput.getText().toString().trim());
                    return true;
                }
                return false;
            }
        });

        products.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (database.addToCart(productIds.get(position))) {
                    Toast.makeText(home.this, "Added to your cart", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(home.this, "No more stock available", Toast.LENGTH_SHORT).show();
                }
            }
        });

        addProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(home.this, addproduct.class));
            }
        });
        myCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(home.this, mycart.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (productsAdapter != null) {
            loadProducts(searchInput.getText().toString().trim());
        }
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    private void loadProducts(String query) {
        Cursor products = query.isEmpty()
                ? database.getproducts()
                : database.searchproducts(query);
        productsAdapter.clear();
        productIds.clear();
        try {
            while (products.moveToNext()) {
                productIds.add(products.getInt(0));
                productsAdapter.add(products.getString(1) + "   ·   $" + products.getInt(2)
                        + "   ·   " + products.getInt(3) + " in stock");
            }
        } finally {
            products.close();
        }
    }
}
