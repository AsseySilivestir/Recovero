package com.recovero.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.recovero.app.R;
import com.recovero.app.adapter.CategoryAdapter;
import com.recovero.app.model.Category;
import com.recovero.app.model.RecoverableItem;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;

    private final ActivityResultLauncher<String[]> permLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean denied = false;
                        for (Boolean granted : result.values()) {
                            if (!granted) { denied = true; break; }
                        }
                        if (denied) {
                            Snackbar.make(recyclerView, R.string.perm_denied,
                                    Snackbar.LENGTH_LONG).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recycler_categories);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setHasFixedSize(true);

        List<Category> cats = new ArrayList<>();
        cats.add(new Category("images",    R.string.cat_images,    R.string.cat_images_desc,
                getColor(R.color.accent_images),    R.drawable.ic_image,
                RecoverableItem.Type.IMAGE));
        cats.add(new Category("documents", R.string.cat_documents, R.string.cat_documents_desc,
                getColor(R.color.accent_documents), R.drawable.ic_document,
                RecoverableItem.Type.DOCUMENT));
        cats.add(new Category("apks",      R.string.cat_apks,      R.string.cat_apks_desc,
                getColor(R.color.accent_apks),      R.drawable.ic_apk,
                RecoverableItem.Type.APK));
        cats.add(new Category("sms",       R.string.cat_sms,       R.string.cat_sms_desc,
                getColor(R.color.accent_sms),       R.drawable.ic_sms,
                RecoverableItem.Type.SMS));
        cats.add(new Category("videos",    R.string.cat_videos,    R.string.cat_videos_desc,
                getColor(R.color.accent_videos),    R.drawable.ic_video,
                RecoverableItem.Type.VIDEO));
        cats.add(new Category("audio",     R.string.cat_audio,     R.string.cat_audio_desc,
                getColor(R.color.accent_audio),     R.drawable.ic_audio,
                RecoverableItem.Type.AUDIO));

        CategoryAdapter adapter = new CategoryAdapter(this, cats, this::launchCategory);
        recyclerView.setAdapter(adapter);

        requestNeededPermissions();
    }

    private void launchCategory(Category category) {
        Intent intent = new Intent(this, ScanResultActivity.class);
        intent.putExtra(ScanResultActivity.EXTRA_CATEGORY_KEY, category.key);
        intent.putExtra(ScanResultActivity.EXTRA_TYPE_ORDINAL, category.itemType.ordinal());
        intent.putExtra(ScanResultActivity.EXTRA_TITLE_RES, category.titleRes);
        startActivity(intent);
    }

    private void requestNeededPermissions() {
        List<String> needed = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.READ_MEDIA_IMAGES);
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO)
                    != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.READ_MEDIA_VIDEO);
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.READ_MEDIA_AUDIO);
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.READ_SMS);
        if (!needed.isEmpty()) {
            permLauncher.launch(needed.toArray(new String[0]));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
