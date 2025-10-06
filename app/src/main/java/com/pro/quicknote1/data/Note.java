package com.pro.quicknote1.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes_table")
public class Note implements Parcelable {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "note_title")
    @NonNull
    private String title;

    @ColumnInfo(name = "note_content")
    @NonNull
    private String content;

    @ColumnInfo(name = "last_modified_date")
    private long lastModifiedDate;

    @ColumnInfo(name = "image_url")
    private String imageUrl; // nullable

    public Note(@NonNull String title, @NonNull String content, long lastModifiedDate, String imageUrl) {
        this.title = title;
        this.content = content;
        this.lastModifiedDate = lastModifiedDate;
        this.imageUrl = imageUrl;
    }

    protected Note(Parcel in) {
        id = in.readInt();
        title = in.readString();
        content = in.readString();
        lastModifiedDate = in.readLong();
        imageUrl = in.readString();
    }

    public static final Creator<Note> CREATOR = new Creator<Note>() {
        @Override public Note createFromParcel(Parcel in) { return new Note(in); }
        @Override public Note[] newArray(int size) { return new Note[size]; }
    };

    // Getters/Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    @NonNull public String getContent() { return content; }
    public void setContent(@NonNull String content) { this.content = content; }

    public long getLastModifiedDate() { return lastModifiedDate; }
    public void setLastModifiedDate(long lastModifiedDate) { this.lastModifiedDate = lastModifiedDate; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    @Override public int describeContents() { return 0; }
    @Override public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(title);
        dest.writeString(content);
        dest.writeLong(lastModifiedDate);
        dest.writeString(imageUrl);
    }
}
