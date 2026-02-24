package com.example.kck;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DatabaseHelper(this);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPass = findViewById(R.id.etPass);

        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            Cursor c = db.login(email, pass);

            if(c.moveToFirst()) {
                // Сохраняем сессию
                SharedPreferences.Editor editor = getSharedPreferences("UserPrefs", MODE_PRIVATE).edit();
                editor.putString("EMAIL", email);
                editor.putString("ROLE", c.getString(3)); // role
                editor.putString("FIO", c.getString(4)); // fio
                editor.putString("ORG", c.getString(5)); // org
                editor.apply();

                if(c.getString(3).equals("Админ")) {
                    startActivity(new Intent(this, AdminTicketListActivity.class));
                } else {
                    startActivity(new Intent(this, ClientTicketListActivity.class));
                }
                finish(); // Закрываем экран логина
            } else {
                Toast.makeText(this, "Ошибка доступа", Toast.LENGTH_SHORT).show();
            }
            c.close();
        });
    }
}
