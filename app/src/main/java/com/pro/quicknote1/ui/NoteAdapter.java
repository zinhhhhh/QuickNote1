package com.pro.quicknote1.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.pro.quicknote1.data.Note;
import com.pro.quicknote1.databinding.ItemNoteBinding;


public class NoteAdapter extends ListAdapter<Note, NoteAdapter.VH> {

    public interface OnItemClickListener { void onClick(Note n); }
    public interface OnItemLongClickListener { void onLongClick(Note n); }

    private final OnItemClickListener clickListener;
    private final OnItemLongClickListener longClickListener;

    public NoteAdapter(OnItemClickListener clickListener, OnItemLongClickListener longClickListener) {
        super(DIFF);
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    private static final DiffUtil.ItemCallback<Note> DIFF = new DiffUtil.ItemCallback<Note>() {
        @Override public boolean areItemsTheSame(@NonNull Note oldItem, @NonNull Note newItem) { return oldItem.getId() == newItem.getId(); }
        @Override public boolean areContentsTheSame(@NonNull Note o, @NonNull Note n) {
            boolean imgEq = (o.getImageUrl()==null && n.getImageUrl()==null) || (o.getImageUrl()!=null && o.getImageUrl().equals(n.getImageUrl()));
            return o.getTitle().equals(n.getTitle()) && o.getContent().equals(n.getContent()) && o.getLastModifiedDate()==n.getLastModifiedDate() && imgEq;
        }
    };

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        ItemNoteBinding b = ItemNoteBinding.inflate(inf, parent, false);
        return new VH(b);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        Note n = getItem(pos);
        h.bind(n, clickListener, longClickListener);
    }

    public static class VH extends RecyclerView.ViewHolder {
        private final ItemNoteBinding b;
        public VH(ItemNoteBinding b) {
            super(b.getRoot());   // getRoot() có khi Data Binding OK
            this.b = b;
        }
        void bind(Note n, OnItemClickListener cl, OnItemLongClickListener ll) {
            b.setNote(n);
            View root = b.getRoot();
            root.setOnClickListener(v -> cl.onClick(n));
            root.setOnLongClickListener(v -> { ll.onLongClick(n); return true; });
            b.executePendingBindings();
        }
    }
}