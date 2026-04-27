package com.example.pr_21;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {
    private EditText nameBox;
    private EditText yearBox;
    private Button delButton;
    private Button saveButton;
    private DatabaseHelper sqlHelper;
    private SQLiteDatabase db;
    private long userId = 0;

    @SuppressLint("Range")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        nameBox = findViewById(R.id.name);
        yearBox = findViewById(R.id.year);
        delButton = findViewById(R.id.deleteButton);
        saveButton = findViewById(R.id.saveButton);

        sqlHelper = new DatabaseHelper(this);
        db = sqlHelper.getWritableDatabase();

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            userId = extras.getLong("id");
        }

        if (userId > 0) {
            try (Cursor userCursor = db.rawQuery("select * from " + DatabaseHelper.TABLE + " where " + DatabaseHelper.COLUMN_ID + "=?", new String[]{String.valueOf(userId)})) {
                if (userCursor.moveToFirst()) {
                    nameBox.setText(userCursor.getString(userCursor.getColumnIndex(DatabaseHelper.COLUMN_NAME)));
                    yearBox.setText(String.valueOf(userCursor.getInt(userCursor.getColumnIndex(DatabaseHelper.COLUMN_YEAR))));
                }
            }
        } else {
            delButton.setVisibility(View.GONE);
        }
    }

    public void save(View view) {
        String name = nameBox.getText().toString().trim();
        String yearStr = yearBox.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
            return;
        }
        if (yearStr.isEmpty()) {
            Toast.makeText(this, "Введите год", Toast.LENGTH_SHORT).show();
            return;
        }
        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Год должен быть числом", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COLUMN_NAME, name);
        cv.put(DatabaseHelper.COLUMN_YEAR, year);

        if (userId > 0) {
            db.update(DatabaseHelper.TABLE, cv, DatabaseHelper.COLUMN_ID + "=" + userId, null);
            Toast.makeText(this, "Обновлено", Toast.LENGTH_SHORT).show();
        } else {
            db.insert(DatabaseHelper.TABLE, null, cv);
            Toast.makeText(this, "Добавлено", Toast.LENGTH_SHORT).show();
        }
        goHome();
    }

    public void delete(View view) {
        db.delete(DatabaseHelper.TABLE, DatabaseHelper.COLUMN_ID + "=?", new String[]{String.valueOf(userId)});
        Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show();
        goHome();
    }

    private void goHome() {
        db.close();
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}