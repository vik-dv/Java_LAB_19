package com.example.sunnotes;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sunnotes.adapter.NoteAdapter;
import com.example.sunnotes.decorator.NoteItemDecoration;
import com.example.sunnotes.model.Note;
import com.example.sunnotes.storage.NoteStorage;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NoteAdapter adapter;

    private List<Note> notes;
    private NoteStorage storage;

    private TextView emptyText;
    private View rootLayout;

  //
  @Override
  protected void onCreate(Bundle savedInstanceState) {

      super.onCreate(savedInstanceState);

      setContentView(R.layout.activity_main);

      rootLayout = findViewById(R.id.rootLayout);

      // Обработка системных отступов
      ViewCompat.setOnApplyWindowInsetsListener(
              rootLayout,
              (view, windowInsets) -> {

                  Insets insets = windowInsets.getInsets(
                          WindowInsetsCompat.Type.systemBars()
                  );

                  view.setPadding(
                          insets.left,
                          insets.top,
                          insets.right,
                          insets.bottom
                  );

                  return windowInsets;
              }
      );

      recyclerView = findViewById(R.id.recyclerView);

      emptyText = findViewById(R.id.emptyText);

      FloatingActionButton fabAdd =
              findViewById(R.id.fabAdd);

      // Загрузка сохранённых заметок
      storage = new NoteStorage(this);

      notes = storage.loadNotes();

      // Настройка RecyclerView
      setupRecyclerView();

      // Добавление заметки
      fabAdd.setOnClickListener(v ->
              showNoteDialog(-1)
      );

      updateEmptyState();
  }
    //

    // Настройка RecyclerView
    private void setupRecyclerView() {

        recyclerView.setLayoutManager(
            new LinearLayoutManager(this)
        );

        adapter = new NoteAdapter(
                notes,
        new NoteAdapter.OnNoteActionListener() {

            @Override
            public void onEdit(int position) {
                showNoteDialog(position);
            }

            @Override
            public void onDelete(int position) {
                showDeleteDialog(position);
            }
        }
        );

        recyclerView.setAdapter(adapter);

        // Преобразование dp в пиксели
        int spacing = Math.round(
                12 * getResources()
                    .getDisplayMetrics()
                    .density
                );

        // Подключение Decorator
        recyclerView.addItemDecoration(
            new NoteItemDecoration(spacing)
        );
    }

    // Добавление или редактирование заметки
    private void showNoteDialog(int position) {

        View dialogView = LayoutInflater
                .from(this)
            .inflate(R.layout.dialog_note, null);

        TextInputEditText editTitle =
        dialogView.findViewById(R.id.editTitle);

        TextInputEditText editDescription =
        dialogView.findViewById(R.id.editDescription);

        boolean isEditing = position >= 0;

        if (isEditing) {

            Note note = notes.get(position);

            editTitle.setText(note.getTitle());

            editDescription.setText(
                note.getDescription()
            );
        }

        AlertDialog dialog =
        new MaterialAlertDialogBuilder(this)
            .setTitle(isEditing
                ? "Редактирование заметки"
        : "Новая заметка")
        .setView(dialogView)
        .setNegativeButton("Отмена", null)
        .setPositiveButton("Сохранить", null)
        .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> {

        String title = editTitle.getText() == null
        ? ""
        : editTitle.getText().toString().trim();

        String description =
        editDescription.getText() == null
        ? ""
        : editDescription.getText()
        .toString().trim();

        // Проверка заголовка
        if (title.isEmpty()) {

            editTitle.setError("Введите заголовок");
            return;
        }

        if (isEditing) {

            Note note = notes.get(position);

            note.setTitle(title);
            note.setDescription(description);
            note.setDate(getCurrentDate());

            adapter.notifyItemChanged(position);

            showMessage("Заметка изменена");

        } else {

            Note note = new Note(
                title,
                description,
                getCurrentDate()
            );

            notes.add(0, note);

            adapter.notifyItemInserted(0);

            recyclerView.scrollToPosition(0);

            showMessage("Заметка добавлена");
        }

        storage.saveNotes(notes);

        updateEmptyState();

        dialog.dismiss();
    });
    }

    // Диалог удаления заметки
    private void showDeleteDialog(int position) {

        Note note = notes.get(position);

        new MaterialAlertDialogBuilder(this)

            .setTitle("Удаление заметки")

            .setMessage(
                "Удалить заметку \"" +
                        note.getTitle() + "\"?"
            )

            .setNegativeButton("Отмена", null)

            .setPositiveButton("Удалить", (dialog, which) -> {

        notes.remove(position);

        adapter.notifyItemRemoved(position);

        storage.saveNotes(notes);

        updateEmptyState();

        showMessage("Заметка удалена");
    })

        .show();
    }

    // Проверка наличия заметок
    private void updateEmptyState() {

        if (notes.isEmpty()) {

            emptyText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);

        } else {

            emptyText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    // Получение текущей даты
    private String getCurrentDate() {

        SimpleDateFormat format =
        new SimpleDateFormat(
                "dd.MM.yyyy HH:mm",
        Locale.getDefault()
        );

        return format.format(new Date());
    }

    // Вывод уведомления Material Design
    private void showMessage(String message) {

        Snackbar.make(
            rootLayout,
            message,
            Snackbar.LENGTH_SHORT
        ).setAnchorView(R.id.fabAdd).show();
    }
}