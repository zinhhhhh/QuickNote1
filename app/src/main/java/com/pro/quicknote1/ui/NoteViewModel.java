package com.pro.quicknote1.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.pro.quicknote1.data.Note;
import com.pro.quicknote1.data.NoteRepository;

import java.util.List;

public class NoteViewModel extends AndroidViewModel {
    private final NoteRepository repo;

    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> sortDesc = new MutableLiveData<>(true);

    private LiveData<List<Note>> currentSource;
    private final MediatorLiveData<List<Note>> notes = new MediatorLiveData<>();

    public NoteViewModel(@NonNull Application application) {
        super(application);
        repo = new NoteRepository(application);
        // observe query & sort
        notes.addSource(query, s -> recompute());
        notes.addSource(sortDesc, d -> recompute());
        recompute();
    }

    private void recompute() {
        if (currentSource != null) notes.removeSource(currentSource);
        String q = query.getValue();
        boolean desc = sortDesc.getValue() != null ? sortDesc.getValue() : true;
        if (q == null || q.trim().isEmpty()) {
            currentSource = desc ? repo.getAllDesc() : repo.getAllAsc();
        } else {
            String like = '%' + q + '%';
            currentSource = desc ? repo.searchDesc(like) : repo.searchAsc(like);
        }
        notes.addSource(currentSource, notes::setValue);
    }

    public LiveData<List<Note>> getNotes() { return notes; }

    public void setQuery(String q) { query.setValue(q); }
    public void setSortDesc(boolean d) { sortDesc.setValue(d); }

    public void insert(Note n) { repo.insert(n); }
    public void update(Note n) { repo.update(n); }
    public void delete(Note n) { repo.delete(n); }
}

