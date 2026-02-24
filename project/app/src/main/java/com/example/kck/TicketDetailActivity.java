package com.example.kck;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TicketDetailActivity extends AppCompatActivity {
    DatabaseHelper db;
    int id;
    String myFio, myRole;
    LinearLayout chatLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_detail);
        db = new DatabaseHelper(this);
        id = getIntent().getIntExtra("ID", -1);

        var prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        myFio = prefs.getString("FIO", "");
        myRole = prefs.getString("ROLE", "");

        chatLayout = findViewById(R.id.chatLayout);

        // КНОПКА НАЗАД: Просто закрывает экран, возвращая в список
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Панель админа
        View adminPanel = findViewById(R.id.adminPanel);
        EditText etAdm = findViewById(R.id.etAdmName);
        Spinner sp = findViewById(R.id.spStatus);

        if(myRole.equals("Клиент")) {
            adminPanel.setVisibility(View.GONE);
        } else {
            etAdm.setText(myFio); // Админ видит себя исполнителем по умолчанию
            findViewById(R.id.btnSave).setOnClickListener(v -> {
                db.updateTicket(id, sp.getSelectedItem().toString(), etAdm.getText().toString());
                loadData();
                loadChat();
            });
        }

        // Чат
        EditText etMsg = findViewById(R.id.etMsg);
        findViewById(R.id.btnSend).setOnClickListener(v -> {
            if(!etMsg.getText().toString().isEmpty()) {
                db.addMessage(id, myFio + " (" + myRole + ")", etMsg.getText().toString(), 0);
                etMsg.setText("");
                loadChat();
            }
        });

        loadData();
        loadChat();
    }

    private void loadData() {
        Cursor c = db.getReadableDatabase().rawQuery("SELECT * FROM tickets WHERE id=" + id, null);
        if(c.moveToFirst()) {
            ((TextView)findViewById(R.id.tvHeader)).setText("Заявка #" + id);
            ((TextView)findViewById(R.id.tvClient)).setText(c.getString(7)); // FIO
            ((TextView)findViewById(R.id.tvOrg)).setText(c.getString(8)); // Org
            ((TextView)findViewById(R.id.tvDesc)).setText(c.getString(1) + "\n\n" + c.getString(5));
            ((TextView)findViewById(R.id.tvLoc)).setText(c.getString(4));
            ((TextView)findViewById(R.id.tvStatus)).setText(c.getString(10) + " (Исп: " + c.getString(9) + ")");
        }
        c.close();
    }

    private void loadChat() {
        chatLayout.removeAllViews();
        Cursor c = db.getReadableDatabase().rawQuery("SELECT * FROM messages WHERE ticket_id=" + id, null);
        while(c.moveToNext()) {
            String text = c.getString(3);
            String sender = c.getString(2);
            int sys = c.getInt(5);

            TextView tv = new TextView(this);
            tv.setText(sys == 1 ? text : sender + ":\n" + text);
            tv.setPadding(30, 20, 30, 20);

            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.setMargins(0, 0, 0, 16);

            if(sys == 1) { // Системное
                p.gravity = Gravity.CENTER;
                tv.setBackgroundColor(Color.parseColor("#E0E0E0"));
                tv.setTextSize(12);
            } else if(sender.contains(myFio)) { // Мое
                p.gravity = Gravity.END;
                tv.setBackgroundColor(Color.parseColor("#C8E6C9"));
            } else { // Чужое
                p.gravity = Gravity.START;
                tv.setBackgroundColor(Color.WHITE);
            }
            tv.setLayoutParams(p);
            chatLayout.addView(tv);
        }
        c.close();
    }
}
