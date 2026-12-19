package com.example.sunnotes.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sunnotes.R;
import com.example.sunnotes.model.Note;

import java.util.List;

public class NoteAdapter
        extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private final List<Note> notes;
    private final OnNoteActionListener listener;

    public interface OnNoteActionListener {

        void onEdit(int position);

        void onDelete(int position);
    }

    public NoteAdapter(
            List<Note> notes,
            OnNoteActionListener listener) {

        this.notes = notes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);

        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull NoteViewHolder holder,
            int position) {

        Note note = notes.get(position);

        holder.textTitle.setText(note.getTitle());
        holder.textDescription.setText(note.getDescription());
        holder.textDate.setText(note.getDate());

        // Нажатие на карточку
        holder.itemView.setOnClickListener(v -> {

            int index = holder.getBindingAdapterPosition();

            if (index != RecyclerView.NO_POSITION) {
                listener.onEdit(index);
            }
        });

        // Нажатие на кнопку меню
        holder.buttonMore.setOnClickListener(v -> {

            PopupMenu popupMenu =
                    new PopupMenu(v.getContext(), v);

            popupMenu.getMenu().add(0, 1, 0, "Редактировать");
            popupMenu.getMenu().add(0, 2, 1, "Удалить");

            popupMenu.setOnMenuItemClickListener(item -> {

                int index = holder.getBindingAdapterPosition();

                if (index == RecyclerView.NO_POSITION) {
                    return false;
                }

                if (item.getItemId() == 1) {

                    listener.onEdit(index);
                    return true;

                } else if (item.getItemId() == 2) {

                    listener.onDelete(index);
                    return true;
                }

                return false;
            });

            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteViewHolder
            extends RecyclerView.ViewHolder {

        TextView textTitle;
        TextView textDescription;
        TextView textDate;
        ImageButton buttonMore;

        public NoteViewHolder(@NonNull View itemView) {

            super(itemView);

            textTitle = itemView.findViewById(R.id.textTitle);

            textDescription =
                    itemView.findViewById(R.id.textDescription);

            textDate = itemView.findViewById(R.id.textDate);

            buttonMore = itemView.findViewById(R.id.buttonMore);
        }
    }
}