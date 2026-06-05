package com.example.roommvvm.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.roommvvm.data.local.Note;
import com.example.roommvvm.data.local.NoteDao;
import com.example.roommvvm.data.local.NoteDatabase;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NoteRepository {

    private final NoteDao notesDao;
    private final LiveData<List<Note>> allNotesList;
    private final ExecutorService databaseExecutor;

    public NoteRepository(Application application) {
        NoteDatabase database = NoteDatabase.getDatabaseInstance(application);
        notesDao = database.notesDao();
        allNotesList = notesDao.fetchAllNotes();
        databaseExecutor = Executors.newSingleThreadExecutor();
    }

    public void insertNote(Note note) {
        databaseExecutor.execute(() -> notesDao.insertNote(note));
    }

    public void deleteNote(Note note) {
        databaseExecutor.execute(() -> notesDao.deleteNote(note));
    }

    public void clearAllNotes() {
        databaseExecutor.execute(notesDao::clearAllNotes);
    }

    public LiveData<List<Note>> fetchAllNotes() {
        return allNotesList;
    }
}
