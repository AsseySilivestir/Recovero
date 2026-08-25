package com.recovero.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.recovero.app.R;
import com.recovero.app.adapter.RecoverableItemAdapter;
import com.recovero.app.model.RecoverableItem;
import com.recovero.app.scanner.RecoveryEngine;
import com.recovero.app.scanner.ScanEngine;
import com.recovero.app.util.FormatUtil;

import java.util.List;

public class ScanResultActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_KEY = "extra_category_key";
    public static final String EXTRA_TYPE_ORDINAL = "extra_type_ordinal";
    public static final String EXTRA_TITLE_RES    = "extra_title_res";

    private MaterialToolbar toolbar;
    private ProgressBar progressBar;
    private TextView emptyView;
    private TextView statusView;
    private RecyclerView recyclerView;
    private MaterialButton btnSelectAll;
    private MaterialButton btnRecover;
    private RecoverableItemAdapter adapter;
    private RecoverableItem.Type type;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_result);

        int typeOrd = getIntent().getIntExtra(EXTRA_TYPE_ORDINAL, 0);
        type = RecoverableItem.Type.values()[typeOrd];
        int titleRes = getIntent().getIntExtra(EXTRA_TITLE_RES, R.string.app_name);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(titleRes);
        setSupportActionBar(toolbar);
        //noinspection ConstantConditions
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        progressBar = findViewById(R.id.progress);
        emptyView   = findViewById(R.id.empty);
        statusView  = findViewById(R.id.status);
        recyclerView = findViewById(R.id.recycler);
        btnSelectAll = findViewById(R.id.btn_select_all);
        btnRecover   = findViewById(R.id.btn_recover);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecoverableItemAdapter(this, pos -> updateStatus());
        recyclerView.setAdapter(adapter);

        btnSelectAll.setOnClickListener(v -> {
            boolean anySelected = false;
            for (RecoverableItem it : adapter.getItems()) {
                if (it.isSelected()) { anySelected = true; break; }
            }
            boolean next = !anySelected;
            for (RecoverableItem it : adapter.getItems()) it.setSelected(next);
            adapter.notifyDataSetChanged();
            updateStatus();
        });

        btnRecover.setOnClickListener(v -> {
            int sel = 0;
            for (RecoverableItem it : adapter.getItems()) if (it.isSelected()) sel++;
            if (sel == 0) {
                Snackbar.make(v, "Select at least one item", Snackbar.LENGTH_SHORT).show();
                return;
            }
            startRecovery();
        });

        startScan();
    }

    private void startScan() {
        progressBar.setVisibility(View.VISIBLE);
        statusView.setText(R.string.status_scanning);
        emptyView.setVisibility(View.GONE);
        btnRecover.setEnabled(false);

        ScanEngine.scan(getApplicationContext(), type, new ScanEngine.ScanListener() {
            @Override
            public void onProgress(String message) {
                runOnUiThread(() -> statusView.setText(message));
            }
            @Override
            public void onComplete(List<RecoverableItem> items, RecoverableItem.Type type) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    adapter.setItems(items);
                    if (items.isEmpty()) {
                        emptyView.setVisibility(View.VISIBLE);
                        statusView.setText(R.string.status_empty);
                        btnRecover.setEnabled(false);
                    } else {
                        emptyView.setVisibility(View.GONE);
                        statusView.setText(getString(R.string.label_count, items.size()));
                        btnRecover.setEnabled(true);
                    }
                    updateStatus();
                });
            }
        });
    }

    private void startRecovery() {
        List<RecoverableItem> selected = new java.util.ArrayList<>();
        for (RecoverableItem it : adapter.getItems()) {
            if (it.isSelected()) selected.add(it);
        }
        progressBar.setVisibility(View.VISIBLE);
        btnRecover.setEnabled(false);
        btnSelectAll.setEnabled(false);

        RecoveryEngine.recover(getApplicationContext(), selected,
                new RecoveryEngine.RecoveryListener() {
                    @Override
                    public void onProgress(int done, int total) {
                        runOnUiThread(() -> statusView.setText(
                                getString(R.string.status_recovering, done, total)));
                    }
                    @Override
                    public void onComplete(int recoveredCount, String targetDir) {
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            btnRecover.setEnabled(true);
                            btnSelectAll.setEnabled(true);
                            Snackbar.make(recyclerView,
                                    getString(R.string.status_recovered, recoveredCount, targetDir),
                                    Snackbar.LENGTH_INDEFINITE)
                                    .setAction("OK", v -> {})
                                    .show();
                            statusView.setText(getString(R.string.status_recovered,
                                    recoveredCount, targetDir));
                        });
                    }
                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            btnRecover.setEnabled(true);
                            btnSelectAll.setEnabled(true);
                            Snackbar.make(recyclerView, message, Snackbar.LENGTH_LONG).show();
                        });
                    }
                });
    }

    private void updateStatus() {
        int total = adapter.getItemCount();
        int sel = 0;
        long bytes = 0;
        for (RecoverableItem it : adapter.getItems()) {
            if (it.isSelected()) { sel++; bytes += it.getSizeBytes(); }
        }
        if (sel == 0) {
            statusView.setText(getString(R.string.label_count, total));
        } else {
            statusView.setText(getString(R.string.label_total, sel,
                    FormatUtil.humanReadableSize(bytes)));
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
