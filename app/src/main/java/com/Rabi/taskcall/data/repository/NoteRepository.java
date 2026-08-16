package com.Rabi.taskcall.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.Rabi.taskcall.data.dao.NoteDao;
import com.Rabi.taskcall.data.database.NoteDatabase;
import com.Rabi.taskcall.data.model.Note;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NoteRepository {

    private final NoteDao noteDao;
    private final ExecutorService executor;

    public NoteRepository(Application application) {
        NoteDatabase db = NoteDatabase.getInstance(application);
        noteDao = db.noteDao();
        executor = Executors.newSingleThreadExecutor();
    }

    // ---------------------------------------------------------------
    // Insert / Update / Delete (run on background thread)
    // ---------------------------------------------------------------

    public void insert(Note note) {
        executor.execute(() -> noteDao.insert(note));
    }

    public void update(Note note) {
        executor.execute(() -> noteDao.update(note));
    }

    public void delete(Note note) {
        executor.execute(() -> noteDao.delete(note));
    }

    public void deleteById(int noteId) {
        executor.execute(() -> noteDao.deleteById(noteId));
    }

    public void togglePin(Note note) {
        note.isPinned = !note.isPinned;
        note.updatedAt = System.currentTimeMillis();
        executor.execute(() -> noteDao.update(note));
    }

    // ---------------------------------------------------------------
    // Queries
    // ---------------------------------------------------------------

    public LiveData<java.util.List<Note>> getAllNotes() {
        return noteDao.getAllNotes();
    }

    public LiveData<java.util.List<Note>> filterNotes(String category, String query) {
        return noteDao.filterNotes(category, query);
    }
}