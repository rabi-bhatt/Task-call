package com.Rabi.taskcall.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.Rabi.taskcall.data.model.Note;

import java.util.List;

@Dao
public interface NoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Note note);

    @Update
    void update(Note note);

    @Delete
    void delete(Note note);

    @Query("DELETE FROM notes WHERE id = :noteId")
    void deleteById(int noteId);

    @Query("SELECT * FROM notes ORDER BY is_pinned DESC, updated_at DESC")
    LiveData<List<Note>> getAllNotes();

    /**
     * Single query drives both the category-chip filter and the search box.
     * :category may be "All Notes" (no filter), "Pinned" (is_pinned = 1),
     * or an exact category name. :query matches title or content (empty = match all).
     */
    @Query("SELECT * FROM notes " +
            "WHERE (:category = 'All Notes' " +
            "       OR (:category = 'Pinned' AND is_pinned = 1) " +
            "       OR category = :category) " +
            "AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%') " +
            "ORDER BY is_pinned DESC, updated_at DESC")
    LiveData<List<Note>> filterNotes(String category, String query);

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    Note getNoteByIdSync(int noteId);

    @Query("SELECT COUNT(*) FROM notes")
    LiveData<Integer> getNoteCount();
}