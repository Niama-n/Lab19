package com.example.roommvvm.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Note.class}, version = 2, exportSchema = false)
public abstract class NoteDatabase extends RoomDatabase {

    public abstract NoteDao notesDao();

    private static volatile NoteDatabase databaseInstance;

    public static NoteDatabase getDatabaseInstance(Context context) {
        if (databaseInstance == null) {
            synchronized (NoteDatabase.class) {
                if (databaseInstance == null) {
                    databaseInstance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    NoteDatabase.class,
                                    "notes_database"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return databaseInstance;
    }
}
