package com.example.elradwa.e_commerce;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

public class addproduct extends AppCompatActivity {
    private ecodatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addproduct);

        database = new ecodatabase(this);
        final EditText productName = findViewById(R.id.editText9);
        final EditText price = findViewById(R.id.editText10);
        final EditText quantity = findViewById(R.id.editText11);
        final Spinner categories = findViewById(R.id.spinner);
        Button add = findViewById(R.id.button6);

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = productName.getText().toString().trim();
                String priceText = price.getText().toString().trim();
                String quantityText = quantity.getText().toString().trim();
                if (name.isEmpty() || priceText.isEmpty() || quantityText.isEmpty()) {
                    Toast.makeText(addproduct.this, "Please fill in all fields",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                int priceValue;
                int quantityValue;
                try {
                    priceValue = Integer.parseInt(priceText);
                    quantityValue = Integer.parseInt(quantityText);
                } catch (NumberFormatException exception) {
                    Toast.makeText(addproduct.this, "Enter a valid whole-number price and quantity",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                if (priceValue < 0 || quantityValue <= 0) {
                    Toast.makeText(addproduct.this, "Price cannot be negative and quantity must be positive",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                int categoryId = categories.getSelectedItemPosition() + 1;
                if (database.addproduct(name, priceValue, quantityValue, categoryId)) {
                    Toast.makeText(addproduct.this, "Product added",
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(addproduct.this, "Could not add product",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }
}
