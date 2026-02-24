package com.example.kck;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "ServiceDeskFinal.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Пользователи
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "email TEXT, password TEXT, role TEXT, fio TEXT, org TEXT)");

        // 2. Заявки (Максимально подробные)
        db.execSQL("CREATE TABLE tickets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "theme TEXT, type TEXT, priority TEXT, location TEXT, description TEXT, " +
                "client_email TEXT, client_fio TEXT, client_org TEXT, " + // Кто создал
                "admin_fio TEXT, status TEXT, date_created TEXT)");

        // 3. Сообщения (Чат)
        db.execSQL("CREATE TABLE messages (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ticket_id INTEGER, " +
                "sender_name TEXT, " + // Кто написал (ФИО)
                "message_text TEXT, " +
                "timestamp TEXT, " +
                "is_system INTEGER DEFAULT 0)"); // 0 - обычное, 1 - системное (смена статуса)

        // --- ДЕФОЛТНЫЕ ДАННЫЕ ---
        db.execSQL("INSERT INTO users (email, password, role, fio, org) VALUES ('client@mail.ru', '123', 'Клиент', 'Иванов Иван', 'ООО Ромашка')");
        db.execSQL("INSERT INTO users (email, password, role, fio, org) VALUES ('admin@ksc.ru', '123', 'Админ', 'Петров Сергей', 'IT Отдел')");
        db.execSQL("INSERT INTO users (email, password, role, fio, org) VALUES ('admin2@ksc.ru', '123', 'Админ', 'Сидоров Алексей', 'IT Отдел')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS tickets");
        db.execSQL("DROP TABLE IF EXISTS messages");
        onCreate(db);
    }

    // --- МЕТОДЫ ---

    // Вход
    public Cursor login(String email, String pass) {
        return getReadableDatabase().rawQuery("SELECT * FROM users WHERE email=? AND password=?", new String[]{email, pass});
    }

    // Создание заявки
    public void createTicket(String theme, String type, String priority, String loc, String desc, String cEmail, String cFio, String cOrg) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("theme", theme);
        cv.put("type", type);
        cv.put("priority", priority);
        cv.put("location", loc);
        cv.put("description", desc);
        cv.put("client_email", cEmail);
        cv.put("client_fio", cFio);
        cv.put("client_org", cOrg);
        cv.put("admin_fio", "Не назначен");
        cv.put("status", "Новая");
        cv.put("date_created", getDateTime());
        long id = db.insert("tickets", null, cv);

        // Добавляем первое сообщение в чат
        addMessage((int)id, "Система", "Заявка создана. Ожидайте назначения специалиста.", 1);
    }

    // Обновление заявки Админом
    public void updateTicket(int id, String status, String adminName) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        cv.put("admin_fio", adminName);
        db.update("tickets", cv, "id=?", new String[]{String.valueOf(id)});

        // Пишем в чат об изменениях
        addMessage(id, "Система", "Статус: " + status + ". Исполнитель: " + adminName, 1);
    }

    // Добавить сообщение
    public void addMessage(int ticketId, String sender, String text, int isSystem) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("ticket_id", ticketId);
        cv.put("sender_name", sender);
        cv.put("message_text", text);
        cv.put("is_system", isSystem);
        cv.put("timestamp", getTime());
        db.insert("messages", null, cv);
    }

    private String getDateTime() { return new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date()); }
    private String getTime() { return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()); }
}
