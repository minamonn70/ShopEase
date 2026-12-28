package com.example.elradwa.e_commerce;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class Loginform extends AppCompatActivity {
    private ecodatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loginform);
        database = new ecodatabase(this);

        final EditText username = findViewById(R.id.editText);
        final EditText password = findViewById(R.id.editText2);
        Button login = findViewById(R.id.button);
        Button signup = findViewById(R.id.button2);

        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = username.getText().toString().trim();
                String secret = password.getText().toString();
                if (name.isEmpty() || secret.isEmpty()) {
                    Toast.makeText(Loginform.this, "Enter your username and password",
                            Toast.LENGTH_SHORT).show();
                } else if (database.login(name, secret)) {
                    startActivity(new Intent(Loginform.this, home.class));
                    finish();
                } else {
                    Toast.makeText(Loginform.this, "Incorrect username or password",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        signup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Loginform.this, Signupform.class));
            }
        });
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }
}
