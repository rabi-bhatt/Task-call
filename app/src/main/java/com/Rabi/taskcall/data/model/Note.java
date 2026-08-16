package com.Rabi.taskcall.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public int id;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "content")
    public String content;

    @ColumnInfo(name = "category")
    public String category;

    @ColumnInfo(name = "color_hex")
    public String colorHex;

    @ColumnInfo(name = "is_pinned")
    public boolean isPinned;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;

    public Note() {}

    public Note(String title, String content, String category, String colorHex, boolean isPinned) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.colorHex = colorHex;
        this.isPinned = isPinned;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;
    }

    public static final String CATEGORY_ALL = "All Notes";
    public static final String CATEGORY_PINNED = "Pinned";
}