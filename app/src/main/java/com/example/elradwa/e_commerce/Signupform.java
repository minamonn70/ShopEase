package com.example.elradwa.e_commerce;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

public class Signupform extends AppCompatActivity {
    private ecodatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signupform);

        final EditText customerName = findViewById(R.id.editText3);
        final EditText username = findViewById(R.id.editText4);
        final EditText password = findViewById(R.id.editText5);
        final Spinner gender = findViewById(R.id.spinner2);
        final EditText birthDate = findViewById(R.id.editText7);
        final EditText job = findViewById(R.id.editText8);
        Button register = findViewById(R.id.button3);
        database = new ecodatabase(this);

        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = customerName.getText().toString().trim();
                String user = username.getText().toString().trim();
                String secret = password.getText().toString();
                String date = birthDate.getText().toString().trim();
                String occupation = job.getText().toString().trim();

                if (name.isEmpty() || user.isEmpty() || secret.isEmpty()
                        || date.isEmpty() || occupation.isEmpty()) {
                    Toast.makeText(Signupform.this, "Please fill in all fields",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean registered = database.register(name, user, secret,
                        gender.getSelectedItem().toString(), date, occupation);
                if (registered) {
                    startActivity(new Intent(Signupform.this, home.class));
                    finish();
                } else {
                    Toast.makeText(Signupform.this, "Could not create your account",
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
