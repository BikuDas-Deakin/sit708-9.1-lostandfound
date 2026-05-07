package com.example.lostandfound.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lostandfound.R;
import com.example.lostandfound.database.DatabaseHelper;

import java.io.File;

public class ItemDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Item Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        int id = getIntent().getIntExtra("item_id", -1);
        String postType = getIntent().getStringExtra("post_type");
        String name = getIntent().getStringExtra("name");
        String phone = getIntent().getStringExtra("phone");
        String category = getIntent().getStringExtra("category");
        String description = getIntent().getStringExtra("description");
        String dateTime = getIntent().getStringExtra("date_time");
        String location = getIntent().getStringExtra("location");
        String imagePath = getIntent().getStringExtra("image_path");

        TextView tvPostType = findViewById(R.id.tvPostType);
        TextView tvName = findViewById(R.id.tvName);
        TextView tvPhone = findViewById(R.id.tvPhone);
        TextView tvCategory = findViewById(R.id.tvCategory);
        TextView tvDescription = findViewById(R.id.tvDescription);
        TextView tvDateTime = findViewById(R.id.tvDateTime);
        TextView tvLocation = findViewById(R.id.tvLocation);
        ImageView ivImage = findViewById(R.id.ivImage);
        Button btnRemove = findViewById(R.id.btnRemove);

        tvPostType.setText(postType);
        boolean isLost = "Lost".equals(postType);
        tvPostType.setBackgroundResource(isLost ? R.drawable.badge_lost : R.drawable.badge_found);

        tvName.setText(name);
        tvPhone.setText(phone);
        tvCategory.setText(category);
        tvDescription.setText(description);
        tvDateTime.setText(dateTime);
        tvLocation.setText(location);

        if (imagePath != null && !imagePath.isEmpty()) {
            File f = new File(imagePath);
            if (f.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                ivImage.setImageBitmap(bmp);
            }
        }

        btnRemove.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Remove Advert")
                    .setMessage("Are you sure you want to remove this advert?")
                    .setPositiveButton("Remove", (dialog, which) -> {
                        DatabaseHelper db = new DatabaseHelper(this);
                        db.deleteItem(id);
                        db.close();
                        Toast.makeText(this, "Advert removed", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
