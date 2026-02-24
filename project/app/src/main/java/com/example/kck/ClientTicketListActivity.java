package com.example.kck;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ClientTicketListActivity extends AppCompatActivity {
    DatabaseHelper db;
    LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_ticket_list);
        db = new DatabaseHelper(this);
        container = findViewById(R.id.container);

        findViewById(R.id.btnCreate).setOnClickListener(v -> startActivity(new Intent(this, ClientCreateActivity.class)));

        // КНОПКА ВЫХОД: Ведет на экран логина
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTickets();
    }

    private void loadTickets() {
        container.removeAllViews();
        String myEmail = getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("EMAIL", "");
        Cursor c = db.getReadableDatabase().rawQuery("SELECT * FROM tickets WHERE client_email=? ORDER BY id DESC", new String[]{myEmail});

        while(c.moveToNext()) {
            int id = c.getInt(0);
            String theme = c.getString(1);
            String status = c.getString(10);
            String date = c.getString(11);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(Color.WHITE);
            card.setPadding(40, 40, 40, 40);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(0, 0, 0, 24);
            card.setLayoutParams(p);
            card.setElevation(4f);

            TextView t1 = new TextView(this);
            t1.setText("#" + id + "  •  " + date);
            t1.setTextColor(Color.GRAY);
            t1.setTextSize(12);
            card.addView(t1);

            TextView t2 = new TextView(this);
            t2.setText(theme);
            t2.setTextSize(18);
            t2.setTextColor(Color.BLACK);
            t2.setTypeface(null, android.graphics.Typeface.BOLD);
            t2.setPadding(0, 10, 0, 10);
            card.addView(t2);

            TextView t3 = new TextView(this);
            t3.setText(status);
            t3.setTextColor(status.equals("Выполнено") ? Color.parseColor("#4CAF50") : Color.parseColor("#1976D2"));
            t3.setTypeface(null, android.graphics.Typeface.BOLD);
            card.addView(t3);

            card.setOnClickListener(v -> {
                Intent i = new Intent(this, TicketDetailActivity.class);
                i.putExtra("ID", id);
                startActivity(i);
            });
            container.addView(card);
        }
        c.close();
    }
}
