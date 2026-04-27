package com.example.pr_21;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ListView userList;
    private SQLiteDatabase db;
    private DatabaseHelper sqlHelper;
    private SimpleCursorAdapter userAdapter;
    private Cursor userCursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userList = findViewById(R.id.userList);
        Button addButton = findViewById(R.id.addButton);

        sqlHelper = new DatabaseHelper(this);
        db = sqlHelper.getWritableDatabase();

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, UserActivity.class);
                startActivity(intent);
            }
        });

        userList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(MainActivity.this, UserActivity.class);
                intent.putExtra("id", id);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers();
    }

    private void loadUsers() {
        if (db == null || !db.isOpen()) return;
        userCursor = db.query(DatabaseHelper.TABLE, null, null, null, null, null, DatabaseHelper.COLUMN_NAME);
        if (userAdapter == null) {
            String[] from = {DatabaseHelper.COLUMN_NAME, DatabaseHelper.COLUMN_YEAR};
            int[] to = {android.R.id.text1, android.R.id.text2};
            userAdapter = new SimpleCursorAdapter(this, android.R.layout.simple_list_item_2,
                    userCursor, from, to, 0);
            userList.setAdapter(userAdapter);
        } else {
            userAdapter.changeCursor(userCursor);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userAdapter != null) {
            userAdapter.changeCursor(null);
        }
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}