# Lost & Found App 🔍
An Android application for reporting and browsing lost and found items, built as part of **SIT708 Task 7.1** at Deakin University.

## Overview
The Lost & Found app lets users post adverts for items they have lost or found, browse all active listings, and remove their advert once the item has been returned to its owner. All data is stored locally using a SQLite database via `SQLiteOpenHelper`. The app includes image upload, category filtering, and relative timestamps on every listing.

---

## Features

- **Create Advert**
  - Post type selection: Lost or Found
  - Fields: Name, Phone, Description, Date, Location, Category
  - Image upload via camera capture or gallery picker (using FileProvider)
  - Automatic date/time stamp stored at posting time

- **Browse Listings**
  - RecyclerView list of all active lost and found items
  - Search bar filters listings by name, description, or location
  - ChipGroup category filter (Electronics, Pets, Wallets, Clothing, Keys, Other)
  - Relative timestamps on each card (e.g. "2 hours ago", "3 days ago")

- **Item Detail**
  - Full item details with image preview
  - Remove button to delete the advert from the database

---

## Screenshots

| Main Screen | Create Advert | Item List |
|---|---|---|
| <img width="344" height="758" alt="image" src="https://github.com/user-attachments/assets/51a53f60-c330-4a49-be35-58106a9efdcd" />| <img width="343" height="754" alt="image" src="https://github.com/user-attachments/assets/3842ae98-19b3-4bd0-95fe-3b5f312d1488" />| <img width="343" height="752" alt="image" src="https://github.com/user-attachments/assets/83e3b5ae-04b6-461f-8fea-a952c82be620" />|

| Item Detail | Search / Filter | Image Upload |
|---|---|---|
| <img width="342" height="754" alt="image" src="https://github.com/user-attachments/assets/a0c78080-4ef5-46b1-9f83-4a83238e441a" />| <img width="340" height="754" alt="image" src="https://github.com/user-attachments/assets/b6e63a2d-e179-4cc8-8ac7-746253493b06" />| <img width="341" height="748" alt="image" src="https://github.com/user-attachments/assets/0b619bc7-308c-4b1e-84ac-5a46602d8af1" />|

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java |
| UI | XML Layouts, Material Design Components |
| Database | SQLite via SQLiteOpenHelper |
| Image Handling | FileProvider, ActivityResultLauncher |
| Timestamps | System.currentTimeMillis() + DateUtils |
| Min SDK | API 24 |
| Target SDK | API 35 |

---

## Project Structure

```
app/src/main/
│
├── java/com/example/lostandfound/
│   ├── model/
│   │   └── LostItem.java               — Data model for a lost/found advert
│   ├── database/
│   │   └── DatabaseHelper.java         — SQLiteOpenHelper: create, insert, query, delete, search
│   ├── adapter/
│   │   └── ItemAdapter.java            — RecyclerView adapter with relative timestamps
│   └── ui/
│       ├── MainActivity.java           — Home screen with navigation buttons
│       ├── CreateAdvertActivity.java   — Form to post a new advert + image upload
│       ├── ItemListActivity.java       — Browse all items with search + category filter
│       └── ItemDetailActivity.java     — Full item detail with remove functionality
│
└── res/
    ├── layout/
    │   ├── activity_main.xml
    │   ├── activity_create_advert.xml
    │   ├── activity_item_list.xml
    │   ├── activity_item_detail.xml
    │   └── item_lost_found.xml
    ├── values/
    │   ├── colors.xml
    │   ├── strings.xml
    │   └── themes.xml
    ├── color/
    │   ├── chip_background_selector.xml
    │   └── chip_text_selector.xml
    ├── drawable/
    │   ├── badge_lost.xml
    │   ├── badge_found.xml
    │   ├── badge_category.xml
    │   ├── image_preview_bg.xml
    │   ├── ic_image_placeholder.xml
    │   ├── ic_add.xml
    │   ├── ic_list.xml
    │   ├── ic_search.xml
    │   ├── ic_camera.xml
    │   ├── ic_search_logo.xml
    │   └── ic_location_small.xml
    └── xml/
        └── file_paths.xml              — FileProvider paths for camera image URIs
```

---

## How to Run

### Prerequisites
- Android Studio (Hedgehog or later recommended)
- Android device or emulator running **API 24 or higher**

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/BikuDas-Deakin/SIT708_7.1_Lost-Found.git
   ```

2. **Open in Android Studio**
   - File → Open → select the cloned folder
   - Wait for Gradle sync to complete

3. **Run the app**
   - Select an emulator or connected device (API 24+)
   - Click **Run ▶**

> No API keys or backend setup required — the app runs fully offline using local SQLite storage.

---

## Key Implementation Notes

### SQLite Database (`DatabaseHelper.java`)
Subclasses `SQLiteOpenHelper`. Stores each advert as a row with columns for post type, name, phone, description, date, location, category, image path, and a Unix millisecond timestamp. Supports parameterised LIKE queries for search and equality filtering by category.

### Image Upload (`CreateAdvertActivity.java`)
Uses `FileProvider` to generate a content URI for camera captures (`ActivityResultLauncher` with `TakePicture` contract). Gallery selection uses `GetContent`. The resulting absolute file path is stored as a `TEXT` column in SQLite and loaded with `BitmapFactory` on the detail screen.

### Relative Timestamps (`ItemAdapter.java`)
A Unix millisecond timestamp (`System.currentTimeMillis()`) is recorded at insert time. `DateUtils.getRelativeTimeSpanString()` converts it to a human-readable string (e.g. "just now", "5 minutes ago", "2 days ago") in the RecyclerView adapter.

### Category Filter (`ItemListActivity.java`)
A `ChipGroup` in single-selection mode drives a parameterised SQLite query. Selecting "All" removes the category constraint. The search `TextWatcher` and chip selection both call the same filtered query method, so they compose correctly.

---

## YouTube Demo

Watch the full 4–5 minute demonstration here:
**[https://youtu.be/C50aGjOtxNg](https://youtu.be/C50aGjOtxNg)**

---

## AI Assistance Declaration

This project was completed with supplementary assistance from **Claude (Anthropic)**. The AI tool was used to assist with the following specific areas:

- SQLite database design and `SQLiteOpenHelper` implementation in `DatabaseHelper.java`
- `FileProvider` setup and camera/gallery image selection in `CreateAdvertActivity.java`
- Parameterised LIKE queries for the search and ChipGroup category filter in `ItemListActivity.java`
- Relative timestamp implementation using `DateUtils.getRelativeTimeSpanString()` in `ItemAdapter.java`
- Diagnosing an AAPT build error caused by an unresolved `@style` reference in `AndroidManifest.xml`

All final decisions, testing, and submission were carried out by the student. See the full LLM Declaration Statement in the submission document for annotated prompt details.

---

## Author

**Bisheshwar Das (Biku)** — S225010182  
SIT708 Mobile Application Development, Deakin University, T1 2026
