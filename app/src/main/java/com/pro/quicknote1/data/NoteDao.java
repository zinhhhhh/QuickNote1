package com.pro.quicknote1.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Note note);

    @Update void update(Note note);
    @Delete void delete(Note note);

    // Sort
    @Query("SELECT * FROM notes_table ORDER BY last_modified_date DESC")
    LiveData<List<Note>> getAllNotesDesc();

    @Query("SELECT * FROM notes_table ORDER BY last_modified_date ASC")
    LiveData<List<Note>> getAllNotesAsc();

    // Search + Sort
    @Query("SELECT * FROM notes_table " +
            "WHERE note_title LIKE :search OR note_content LIKE :search " +
            "ORDER BY last_modified_date DESC")
    LiveData<List<Note>> searchNotesDesc(String search);

    @Query("SELECT * FROM notes_table " +
            "WHERE note_title LIKE :search OR note_content LIKE :search " +
            "ORDER BY last_modified_date ASC")
    LiveData<List<Note>> searchNotesAsc(String search);
}
