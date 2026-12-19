package com.example.sunnotes.storage;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.sunnotes.model.Note;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class NoteStorage {

    private static final String PREF_NAME = "sun_notes";
    private static final String KEY_NOTES = "notes";

    private final SharedPreferences preferences;

    public NoteStorage(Context context) {

        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // Сохранение списка заметок
    public void saveNotes(List<Note> notes) {

        JSONArray jsonArray = new JSONArray();

        try {

            for (Note note : notes) {

                JSONObject object = new JSONObject();

                object.put("title", note.getTitle());
                object.put("description", note.getDescription());
                object.put("date", note.getDate());

                jsonArray.put(object);
            }

            preferences.edit()
                    .putString(KEY_NOTES, jsonArray.toString())
                    .apply();

        } catch (JSONException e) {

            Log.e("NoteStorage", "Ошибка сохранения", e);
        }
    }

    // Загрузка списка заметок
    public List<Note> loadNotes() {

        List<Note> notes = new ArrayList<>();

        String json = preferences.getString(KEY_NOTES, "[]");

        try {

            JSONArray jsonArray = new JSONArray(json);

            for (int i = 0; i < jsonArray.length(); i++) {

                JSONObject object = jsonArray.getJSONObject(i);

                Note note = new Note(
                        object.getString("title"),
                        object.getString("description"),
                        object.getString("date")
                );

                notes.add(note);
            }

        } catch (JSONException e) {

            Log.e("NoteStorage", "Ошибка загрузки", e);
        }

        return notes;
    }
}