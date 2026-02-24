package com.example.kck;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AdminTicketListActivity extends AppCompatActivity {
    DatabaseHelper db;
    LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_ticket_list);
        db = new DatabaseHelper(this);
        container = findViewById(R.id.container);

        // КНОПКА ВЫХОД
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllTickets();
    }

    private void loadAllTickets() {
        container.removeAllViews();
        Cursor c = db.getReadableDatabase().rawQuery("SELECT * FROM tickets ORDER BY id DESC", null);

        while(c.moveToNext()) {
            int id = c.getInt(0);
            String theme = c.getString(1);
            String org = c.getString(8); // Org
            String status = c.getString(10);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(Color.WHITE);
            card.setPadding(40, 40, 40, 40);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(0, 0, 0, 24);
            card.setLayoutParams(p);
            card.setElevation(4f);

            // Верхняя строка: #ID и Организация
            LinearLayout top = new LinearLayout(this);
            TextView tId = new TextView(this);
            tId.setText("#" + id);
            tId.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tOrg = new TextView(this);
            tOrg.setText(org);
            tOrg.setTextColor(Color.GRAY);
            tOrg.setGravity(android.view.Gravity.END);

            top.addView(tId, new LinearLayout.LayoutParams(0, -2, 1));
            top.addView(tOrg, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(top);

            TextView tTheme = new TextView(this);
            tTheme.setText(theme);
            tTheme.setTextSize(18);
            tTheme.setTextColor(Color.BLACK);
            tTheme.setTypeface(null, android.graphics.Typeface.BOLD);
            tTheme.setPadding(0, 10, 0, 10);
            card.addView(tTheme);

            TextView tStatus = new TextView(this);
            tStatus.setText(status);
            tStatus.setTextColor(Color.parseColor("#1565C0"));
            card.addView(tStatus);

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
