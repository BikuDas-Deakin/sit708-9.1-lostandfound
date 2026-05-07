package com.example.lostandfound.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lostandfound.R;
import com.example.lostandfound.adapter.ItemAdapter;
import com.example.lostandfound.database.DatabaseHelper;
import com.example.lostandfound.model.LostItem;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class ItemListActivity extends AppCompatActivity {

    private ItemAdapter adapter;
    private DatabaseHelper db;
    private EditText etSearch;
    private ChipGroup chipGroup;
    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("All Adverts");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        etSearch = findViewById(R.id.etSearch);
        chipGroup = findViewById(R.id.chipGroup);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<LostItem> items = db.getAllItems();
        adapter = new ItemAdapter(this, items, item -> {
            Intent intent = new Intent(this, ItemDetailActivity.class);
            intent.putExtra("item_id", item.getId());
            intent.putExtra("post_type", item.getPostType());
            intent.putExtra("name", item.getName());
            intent.putExtra("phone", item.getPhone());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("description", item.getDescription());
            intent.putExtra("date_time", item.getDateTime());
            intent.putExtra("location", item.getLocation());
            intent.putExtra("image_path", item.getImagePath());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        setupChips();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                refreshList();
            }
        });
    }

    private void setupChips() {
        String[] categories = {"All", "Electronics", "Clothing", "Pets", "Jewellery", "Documents", "Keys", "Bags", "Other"};
        for (String cat : categories) {
            Chip chip = new Chip(this);
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChecked(cat.equals("All"));
            chip.setOnClickListener(v -> {
                selectedCategory = cat;
                refreshList();
            });
            chipGroup.addView(chip);
        }
    }

    private void refreshList() {
        String query = etSearch.getText().toString().trim();
        List<LostItem> filtered = db.searchItems(query, selectedCategory);
        adapter.updateList(filtered);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }
}
