package com.pro.quicknote1.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.AttrRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;
import com.pro.quicknote1.R;
import com.pro.quicknote1.data.Note;
import com.pro.quicknote1.databinding.ActivityNoteEditorBinding;

public class NoteEditorActivity extends AppCompatActivity {
    private static final String EXTRA_NOTE = "extra_note";

    public static void start(Context ctx, @Nullable Note note) {
        Intent i = new Intent(ctx, NoteEditorActivity.class);
        if (note != null) i.putExtra(EXTRA_NOTE, note);
        ctx.startActivity(i);
    }

    private ActivityNoteEditorBinding b;
    private NoteViewModel vm;
    private Note editing;

    private Uri imageUri;

    private ActivityResultLauncher<PickVisualMediaRequest> pickImage;
    private ActivityResultLauncher<String[]> openDoc;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityNoteEditorBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        vm = new ViewModelProvider(this).get(NoteViewModel.class);
        editing = getIntent().getParcelableExtra(EXTRA_NOTE);


        setupInputs(b.titleEditText, b.contentEditText);


        styleButtons(b.btnPickImage, b.btnClearImage);

        if (editing != null) {
            setTitle(R.string.title_edit_note);
            b.titleEditText.setText(editing.getTitle());
            b.contentEditText.setText(editing.getContent());
            if (!TextUtils.isEmpty(editing.getImageUrl())) {
                imageUri = Uri.parse(editing.getImageUrl());
                loadImage(b.previewImage, imageUri);
            }
        } else {
            setTitle(R.string.title_new_note);
        }

        pickImage = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null) {
                        imageUri = uri;
                        loadImage(b.previewImage, imageUri);
                    }
                }
        );
        openDoc = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        imageUri = uri;
                        loadImage(b.previewImage, imageUri);
                    }
                }
        );

        b.btnPickImage.setOnClickListener(v -> chooseImage());
        b.btnClearImage.setOnClickListener(v -> {
            imageUri = null;
            b.previewImage.setImageDrawable(null);
        });
    }



    private void setupInputs(EditText title, EditText content) {
        title.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS
                        | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        title.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);

        content.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        content.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        content.setMinLines(10);
        content.setGravity(android.view.Gravity.TOP);
    }

    private void styleButtons(MaterialButton pick, MaterialButton clear) {

        int primary  = getThemeColor(androidx.appcompat.R.attr.colorPrimary, 0xFF6750A4);
        int surface  = getThemeColor(android.R.attr.colorBackground, Color.WHITE);
        int outline  = getThemeColor(androidx.appcompat.R.attr.colorControlNormal, primary);


        int tonalBg  = blend(primary, surface, 0.75f);
        int onTonal  = isDark(tonalBg) ? Color.WHITE : Color.BLACK;


        pick.setCornerRadius(dp(28));
        pick.setBackgroundTintList(ColorStateList.valueOf(tonalBg));
        pick.setRippleColor(ColorStateList.valueOf(primary));
        pick.setTextColor(onTonal);


        clear.setCornerRadius(dp(28));
        clear.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
        clear.setStrokeWidth(dp(1));
        clear.setStrokeColor(ColorStateList.valueOf(outline));
        clear.setTextColor(primary);
        clear.setRippleColor(ColorStateList.valueOf(primary));
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private static int blend(int fg, int bg, float bgRatio /*0..1*/) {
        float inv = 1f - bgRatio;
        int r = Math.round(Color.red(fg)   * inv + Color.red(bg)   * bgRatio);
        int g = Math.round(Color.green(fg) * inv + Color.green(bg) * bgRatio);
        int b = Math.round(Color.blue(fg)  * inv + Color.blue(bg)  * bgRatio);
        return Color.rgb(r, g, b);
    }

    private boolean isDark(int color) {
        // luminance rule of thumb
        double y = 0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color);
        return y < 186;
    }

    private int getThemeColor(@AttrRes int attr, int fallback) {
        TypedValue tv = new TypedValue();
        if (getTheme().resolveAttribute(attr, tv, true)) {
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return tv.data;
            } else if (tv.resourceId != 0) {
                return ContextCompat.getColor(this, tv.resourceId);
            }
        }
        return fallback;
    }




    private void chooseImage() {
        if (Build.VERSION.SDK_INT >= 33) {
            pickImage.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        } else {
            openDoc.launch(new String[]{"image/*"});
        }
    }

    private void loadImage(ImageView view, Uri uri) {
        Glide.with(this).load(uri).centerCrop().into(view);
    }



    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_editor, menu);
        return true;
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) { onBackPressed(); return true; }
        if (id == R.id.action_save) { save(); return true; }
        if (id == R.id.action_delete && editing != null) { vm.delete(editing); finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private void save() {
        String title = b.titleEditText.getText() == null ? "" : b.titleEditText.getText().toString().trim();
        String content = b.contentEditText.getText() == null ? "" : b.contentEditText.getText().toString().trim();
        String imageUrl = imageUri != null ? imageUri.toString() : null;

        if (TextUtils.isEmpty(title) && TextUtils.isEmpty(content)) { finish(); return; }

        long now = System.currentTimeMillis();
        if (editing == null) {
            Note n = new Note(title, content, now, imageUrl);
            vm.insert(n);
        } else {
            editing.setTitle(title);
            editing.setContent(content);
            editing.setImageUrl(imageUrl);
            editing.setLastModifiedDate(now);
            vm.update(editing);
        }
        finish();
    }
}
