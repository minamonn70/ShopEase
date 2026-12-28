package com.example.elradwa.e_commerce;

import android.database.Cursor;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public class mycart extends AppCompatActivity {
    private ecodatabase database;
    private ArrayAdapter<String> cartAdapter;
    private final ArrayList<Integer> productIds = new ArrayList<>();
    private TextView totalView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mycart);
        database = new ecodatabase(this);
        totalView = findViewById(R.id.cart_total);
        ListView cart = findViewById(R.id.cart_list);
        cartAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                new ArrayList<String>());
        cart.setAdapter(cartAdapter);
        cart.setEmptyView(findViewById(R.id.empty_cart));
        cart.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                database.removeFromCart(productIds.get(position));
                loadCart();
                Toast.makeText(mycart.this, "Item removed", Toast.LENGTH_SHORT).show();
            }
        });

        Button clearCart = findViewById(R.id.clear_cart);
        clearCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                database.clearCart();
                loadCart();
            }
        });
        loadCart();
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    private void loadCart() {
        Cursor items = database.getCart();
        cartAdapter.clear();
        productIds.clear();
        int total = 0;
        try {
            while (items.moveToNext()) {
                int productId = items.getInt(0);
                String name = items.getString(1);
                int price = items.getInt(2);
                int quantity = items.getInt(3);
                productIds.add(productId);
                cartAdapter.add(name + "   ·   $" + price + " × " + quantity);
                total += price * quantity;
            }
        } finally {
            items.close();
        }
        totalView.setText("Total: $" + total);
    }
}
