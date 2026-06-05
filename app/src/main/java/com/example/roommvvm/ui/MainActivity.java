package com.example.roommvvm.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.roommvvm.R;
import com.example.roommvvm.data.local.Note;
import com.example.roommvvm.viewmodel.NoteViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private NoteViewModel mainViewModel;
    private TextInputEditText inputTitle;
    private TextInputEditText inputContent;
    private MaterialButton buttonSave;
    private ExtendedFloatingActionButton buttonClearAll;
    private NoteAdapter notesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup Toolbar
        MaterialToolbar toolbar = findViewById(R.id.mainToolbar);
        setSupportActionBar(toolbar);

        inputTitle = findViewById(R.id.inputTitle);
        inputContent = findViewById(R.id.inputContent);
        buttonSave = findViewById(R.id.buttonSave);
        buttonClearAll = findViewById(R.id.buttonClearAll);

        RecyclerView recyclerView = findViewById(R.id.notesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        notesAdapter = new NoteAdapter();
        recyclerView.setAdapter(notesAdapter);

        mainViewModel = new ViewModelProvider(this).get(NoteViewModel.class);

        mainViewModel.fetchAllNotes().observe(this, notes -> {
            notesAdapter.setNotes(notes);
        });

        buttonSave.setOnClickListener(v -> {
            saveNewNote();
        });

        buttonClearAll.setOnClickListener(v -> {
            mainViewModel.clearAllNotes();
            Toast.makeText(this, "All notes have been cleared", Toast.LENGTH_SHORT).show();
        });

        notesAdapter.setOnItemLongClickListener(note -> {
            mainViewModel.deleteNote(note);
            Toast.makeText(this, "Note deleted successfully", Toast.LENGTH_SHORT).show();
        });

        notesAdapter.setOnItemClickListener(note -> {
            Toast.makeText(this, "Title: " + note.getNoteTitle(), Toast.LENGTH_SHORT).show();
        });
    }

    private void saveNewNote() {
        if (inputTitle.getText() == null || inputContent.getText() == null) return;

        String title = inputTitle.getText().toString().trim();
        String description = inputContent.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Note note = new Note(title, description);
        mainViewModel.insertNote(note);

        inputTitle.setText("");
        inputContent.setText("");
        inputTitle.clearFocus();
        inputContent.clearFocus();

        Toast.makeText(this, "Note added successfully", Toast.LENGTH_SHORT).show();
    }
}
