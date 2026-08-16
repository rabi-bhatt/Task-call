package com.Rabi.taskcall.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.core.util.Pair;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.Rabi.taskcall.data.model.Note;
import com.Rabi.taskcall.data.repository.NoteRepository;

import java.util.List;

public class NoteViewModel extends AndroidViewModel {

    private final NoteRepository repository;

    // category first, search query second
    private final MutableLiveData<Pair<String, String>> filterState =
            new MutableLiveData<>(new Pair<>(Note.CATEGORY_ALL, ""));

    private String currentCategory = Note.CATEGORY_ALL;
    private String currentQuery = "";

    public final LiveData<List<Note>> notes;

    public NoteViewModel(@NonNull Application application) {
        super(application);
        repository = new NoteRepository(application);
        notes = Transformations.switchMap(filterState,
                f -> repository.filterNotes(f.first, f.second));
    }

    public void setCategory(String category) {
        currentCategory = category;
        filterState.setValue(new Pair<>(currentCategory, currentQuery));
    }

    public void setQuery(String query) {
        currentQuery = query == null ? "" : query;
        filterState.setValue(new Pair<>(currentCategory, currentQuery));
    }

    public void insert(Note note) {
        repository.insert(note);
    }

    public void update(Note note) {
        repository.update(note);
    }

    public void delete(Note note) {
        repository.delete(note);
    }

    public void togglePin(Note note) {
        repository.togglePin(note);
    }
}