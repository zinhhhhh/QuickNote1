package com.pro.quicknote1;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import androidx.appcompat.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.pro.quicknote1.data.Note;
import com.pro.quicknote1.databinding.ActivityMainBinding;
import com.pro.quicknote1.ui.NoteAdapter;
import com.pro.quicknote1.ui.NoteEditorActivity;
import com.pro.quicknote1.ui.NoteViewModel;
import com.pro.quicknote1.ui.SettingsManager;


public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding b;
    private NoteViewModel vm;
    private NoteAdapter adapter;
    private SettingsManager settings;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);

        settings = new SettingsManager(this);
        vm = new ViewModelProvider(this).get(NoteViewModel.class);
        vm.setSortDesc(settings.isSortDesc());

        adapter = new NoteAdapter(
                note -> NoteEditorActivity.start(this, note),
                note -> confirmDelete(note)
        );

        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        b.recycler.setAdapter(adapter);

        vm.getNotes().observe(this, notes -> adapter.submitList(notes));

        b.fab.setOnClickListener(v -> NoteEditorActivity.start(this, null));

        // Swipe to delete
        ItemTouchHelper helper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) { return false; }
            @Override public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                int pos = vh.getBindingAdapterPosition();
                Note n = adapter.getCurrentList().get(pos);
                vm.delete(n);
                Snackbar.make(b.getRoot(), R.string.deleted, Snackbar.LENGTH_LONG)
                        .setAction(R.string.undo, v -> vm.insert(n)).show();
            }
        });
        helper.attachToRecyclerView(b.recycler);
    }

    private void confirmDelete(Note note) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete)
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.delete, (d, w) -> vm.delete(note))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView sv = (SearchView) searchItem.getActionView();
        sv.setIconifiedByDefault(false);
        sv.setSubmitButtonEnabled(true);
        sv.setQueryRefinementEnabled(true);
        sv.setMaxWidth(Integer.MAX_VALUE);
        sv.setQueryHint(getString(R.string.search_hint));

        EditText et = sv.findViewById(androidx.appcompat.R.id.search_src_text);

        // 1) Tắt auto-correct/gợi ý để tránh sửa từ & phá Telex
        et.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                        | InputType.TYPE_TEXT_VARIATION_NORMAL
        );
        et.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        et.setSingleLine(true);
        et.setMaxLines(1);

        // 2) Debounce + BỎ QUA khi đang composing (đặt dấu)
        Handler h = new Handler(Looper.getMainLooper());
        final Runnable[] r = new Runnable[1];

        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) {
                vm.setQuery(q);
                sv.clearFocus(); // đóng IME sau khi search
                return true;
            }
            @Override public boolean onQueryTextChange(String q) {
                if (isComposing(et)) {
                    // Đang gõ dấu -> đừng động vào (tránh commit sớm làm sai tiếng Việt)
                    return true;
                }
                if (r[0] != null) h.removeCallbacks(r[0]);
                r[0] = () -> vm.setQuery(q);
                h.postDelayed(r[0], 220);
                return true;
            }
        });

        // Sort icon state
        MenuItem sortItem = menu.findItem(R.id.action_sort);
        sortItem.setIcon(settings.isSortDesc() ? R.drawable.ic_sort_newest : R.drawable.ic_sort_oldest);
        return true;
    }

    // Helper: kiểm tra đang composing (đặt dấu) hay không
    private static boolean isComposing(EditText et) {
        if (et == null) return false;
        CharSequence cs = et.getText();
        if (!(cs instanceof android.text.Editable)) return false;
        android.text.Editable e = (android.text.Editable) cs;
        int s = android.view.inputmethod.BaseInputConnection.getComposingSpanStart(e);
        int ePos = android.view.inputmethod.BaseInputConnection.getComposingSpanEnd(e);
        return s != -1 && ePos != -1 && s != ePos;
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_sort) {
            boolean newDesc = !settings.isSortDesc();
            settings.setSortDesc(newDesc);
            vm.setSortDesc(newDesc);
            item.setIcon(newDesc ? R.drawable.ic_sort_newest : R.drawable.ic_sort_oldest);
            Snackbar.make(b.getRoot(), newDesc ? R.string.sort_newest : R.string.sort_oldest, Snackbar.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
