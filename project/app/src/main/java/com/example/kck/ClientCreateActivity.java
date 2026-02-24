package com.example.kck;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ClientCreateActivity extends AppCompatActivity {
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_create);
        db = new DatabaseHelper(this);

        EditText etTheme = findViewById(R.id.etTheme);
        EditText etLoc = findViewById(R.id.etLoc);
        EditText etDesc = findViewById(R.id.etDesc);
        Spinner spType = findViewById(R.id.spType);
        Spinner spPrio = findViewById(R.id.spPrio);

        // КНОПКА НАЗАД: Просто закрывает это окно, возвращая к списку
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSend).setOnClickListener(v -> {
            if(etTheme.getText().toString().isEmpty()) return;

            var prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            db.createTicket(
                    etTheme.getText().toString(),
                    spType.getSelectedItem().toString(),
                    spPrio.getSelectedItem().toString(),
                    etLoc.getText().toString(),
                    etDesc.getText().toString(),
                    prefs.getString("EMAIL", ""),
                    prefs.getString("FIO", ""),
                    prefs.getString("ORG", "")
            );
            Toast.makeText(this, "Успешно!", Toast.LENGTH_SHORT).show();
            finish(); // Возвращает в список
        });
    }
}
