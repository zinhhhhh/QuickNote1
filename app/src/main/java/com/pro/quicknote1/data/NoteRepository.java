package com.pro.quicknote1.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;

public class NoteRepository {
    private final NoteDao noteDao;

    public NoteRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        noteDao = db.noteDao();
    }

    // khớp với ViewModel:
    public LiveData<List<Note>> getAllDesc() { return noteDao.getAllNotesDesc(); }
    public LiveData<List<Note>> getAllAsc()  { return noteDao.getAllNotesAsc(); }
    public LiveData<List<Note>> searchDesc(String like) { return noteDao.searchNotesDesc(like); }
    public LiveData<List<Note>> searchAsc(String like)  { return noteDao.searchNotesAsc(like); }

    // CRUD chạy nền
    public void insert(Note note) { AppDatabase.DB_EXECUTOR.execute(() -> noteDao.insert(note)); }
    public void update(Note note) { AppDatabase.DB_EXECUTOR.execute(() -> noteDao.update(note)); }
    public void delete(Note note) { AppDatabase.DB_EXECUTOR.execute(() -> noteDao.delete(note)); }
}
