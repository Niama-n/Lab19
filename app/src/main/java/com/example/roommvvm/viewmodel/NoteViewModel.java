package com.example.roommvvm.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.roommvvm.data.NoteRepository;
import com.example.roommvvm.data.local.Note;

import java.util.List;

public class NoteViewModel extends AndroidViewModel {

    private final NoteRepository repository;
    private final LiveData<List<Note>> allNotesList;

    public NoteViewModel(@NonNull Application application) {
        super(application);
        repository = new NoteRepository(application);
        allNotesList = repository.fetchAllNotes();
    }

    public void insertNote(Note note) {
        repository.insertNote(note);
    }

    public void deleteNote(Note note) {
        repository.deleteNote(note);
    }

    public void clearAllNotes() {
        repository.clearAllNotes();
    }

    public LiveData<List<Note>> fetchAllNotes() {
        return allNotesList;
    }
}
