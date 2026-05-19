package com.example.lostandfound.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lostandfound.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnCreate  = findViewById(R.id.btnCreateAdvert);
        Button btnShowAll = findViewById(R.id.btnShowAll);
        Button btnShowMap = findViewById(R.id.btnShowMap);

        btnCreate.setOnClickListener(v ->
                startActivity(new Intent(this, CreateAdvertActivity.class)));
        btnShowAll.setOnClickListener(v ->
                startActivity(new Intent(this, ItemListActivity.class)));
        btnShowMap.setOnClickListener(v ->
                startActivity(new Intent(this, MapActivity.class)));
    }
}