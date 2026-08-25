package com.recovero.app.scanner;

import android.content.Context;

import com.recovero.app.model.RecoverableItem;
import com.recovero.app.model.RecoverableItem.Type;

import java.util.ArrayList;
import java.util.List;

public class ScanEngine {

    public interface ScanListener {
        void onProgress(String message);
        void onComplete(List<RecoverableItem> items, Type type);
    }

    public static void scan(final Context ctx, final Type type, final ScanListener listener) {
        new Thread(() -> {
            listener.onProgress("Scanning…");
            List<RecoverableItem> items;
            switch (type) {
                case IMAGE:    items = Scanners.scanImages(ctx); break;
                case VIDEO:    items = Scanners.scanVideos(ctx); break;
                case AUDIO:    items = Scanners.scanAudio(ctx); break;
                case DOCUMENT: items = Scanners.scanDocuments(ctx); break;
                case SMS:      items = Scanners.scanSms(ctx); break;
                case APK:      items = ApkScanner.scanInstalledApks(ctx); break;
                default:       items = new ArrayList<>();
            }
            listener.onComplete(items, type);
        }).start();
    }
}
