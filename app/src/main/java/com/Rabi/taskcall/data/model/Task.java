package com.Rabi.taskcall.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public int id;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "date_time_millis")
    public long dateTimeMillis;

    @ColumnInfo(name = "repeat_type")
    public String repeatType;

    @ColumnInfo(name = "is_completed")
    public boolean isCompleted;

    @ColumnInfo(name = "completed_at")
    public long completedAt;

    @ColumnInfo(name = "voice_enabled")
    public boolean voiceEnabled;

    @ColumnInfo(name = "voice_gender")
    public String voiceGender;

    @ColumnInfo(name = "volume_level")
    public int volumeLevel;

    @ColumnInfo(name = "repeat_until_done")
    public boolean repeatUntilDone;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public Task() {}

    public Task(String title, String description, long dateTimeMillis,
                String repeatType, boolean voiceEnabled, String voiceGender,
                int volumeLevel, boolean repeatUntilDone) {
        this.title           = title;
        this.description     = description;
        this.dateTimeMillis  = dateTimeMillis;
        this.repeatType      = repeatType;
        this.isCompleted     = false;
        this.completedAt     = 0L;
        this.voiceEnabled    = voiceEnabled;
        this.voiceGender     = voiceGender;
        this.volumeLevel     = volumeLevel;
        this.repeatUntilDone = repeatUntilDone;
        this.createdAt       = System.currentTimeMillis();
    }

    public static final String REPEAT_ONCE    = "ONCE";
    public static final String REPEAT_DAILY   = "DAILY";
    public static final String REPEAT_WEEKLY  = "WEEKLY";
    public static final String REPEAT_MONTHLY = "MONTHLY";

    public static final String VOICE_MALE   = "MALE";
    public static final String VOICE_FEMALE = "FEMALE";
}