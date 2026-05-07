package com.example.lostandfound.model;

public class LostItem {
    private int id;
    private String postType;   // "Lost" or "Found"
    private String name;
    private String phone;
    private String category;
    private String description;
    private String dateTime;
    private String location;
    private String imagePath;

    public LostItem() {}

    public LostItem(int id, String postType, String name, String phone,
                    String category, String description, String dateTime,
                    String location, String imagePath) {
        this.id = id;
        this.postType = postType;
        this.name = name;
        this.phone = phone;
        this.category = category;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.imagePath = imagePath;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPostType() { return postType; }
    public void setPostType(String postType) { this.postType = postType; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
