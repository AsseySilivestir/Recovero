package com.recovero.app.scanner;

import android.content.Context;

import com.recovero.app.model.RecoverableItem;
import com.recovero.app.util.FileUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecoveryEngine {

    public interface RecoveryListener {
        void onProgress(int done, int total);
        void onComplete(int recoveredCount, String targetDir);
        void onError(String message);
    }

    public static void recover(final Context ctx,
                               final List<RecoverableItem> selected,
                               final RecoveryListener listener) {
        new Thread(() -> {
            if (selected == null || selected.isEmpty()) {
                listener.onComplete(0, FileUtil.getPublicRecoveryRootPath(ctx));
                return;
            }
            int total = selected.size();
            int done = 0;
            String categoryDir = selected.get(0).getType().name();
            File outDir = FileUtil.getRecoveryDir(ctx, categoryDir);

            for (RecoverableItem item : selected) {
                try {
                    switch (item.getType()) {
                        case SMS:
                            break;
                        case APK:
                            done += copyApk(ctx, item, outDir) ? 1 : 0;
                            break;
                        default:
                            done += copyFile(item, outDir) ? 1 : 0;
                            break;
                    }
                } catch (Exception e) {
                    // skip
                }
                listener.onProgress(done, total);
            }

            int smsCount = 0;
            List<RecoverableItem> smsItems = new ArrayList<>();
            for (RecoverableItem it : selected) {
                if (it.getType() == RecoverableItem.Type.SMS) {
                    smsItems.add(it);
                    smsCount++;
                }
            }
            if (smsCount > 0) {
                try {
                    File json = new File(outDir, "sms_export_" + System.currentTimeMillis() + ".json");
                    StringBuilder sb = new StringBuilder();
                    sb.append("[\n");
                    for (int i = 0; i < smsItems.size(); i++) {
                        RecoverableItem s = smsItems.get(i);
                        sb.append("  {\n");
                        sb.append("    \"id\": ").append(s.getId()).append(",\n");
                        sb.append("    \"address\": ")
                          .append(quote(s.getAddress())).append(",\n");
                        sb.append("    \"date\": ").append(s.getDateModified()).append(",\n");
                        sb.append("    \"type\": ").append(s.getTypeCode()).append(",\n");
                        sb.append("    \"body\": ")
                          .append(quote(s.getBody())).append("\n");
                        sb.append("  }");
                        if (i < smsItems.size() - 1) sb.append(",");
                        sb.append("\n");
                    }
                    sb.append("]\n");
                    try (OutputStream os = new FileOutputStream(json)) {
                        os.write(sb.toString().getBytes("UTF-8"));
                    }
                    done += 1;
                    listener.onProgress(done, total);
                } catch (IOException ignored) { }
            }

            listener.onComplete(done, outDir.getAbsolutePath());
        }).start();
    }

    private static boolean copyFile(RecoverableItem item, File outDir) throws IOException {
        if (item.getPath() == null) return false;
        File src = new File(item.getPath());
        if (!src.exists() || !src.canRead()) return false;
        File dst = uniqueDestination(outDir, item.getDisplayName());
        try (FileInputStream fis = new FileInputStream(src);
             FileOutputStream fos = new FileOutputStream(dst);
             FileChannel in = fis.getChannel();
             FileChannel out = fos.getChannel()) {
            in.transferTo(0, in.size(), out);
        }
        return true;
    }

    private static boolean copyApk(Context ctx, RecoverableItem item, File outDir) throws IOException {
        if (item.getPath() == null) return false;
        File src = new File(item.getPath());
        if (!src.exists() || !src.canRead()) return false;
        File dst = uniqueDestination(outDir, item.getDisplayName());
        try (InputStream in = new FileInputStream(src);
             OutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
        return true;
    }

    private static File uniqueDestination(File dir, String name) {
        if (name == null || name.isEmpty()) name = "recovered_" + System.currentTimeMillis();
        File f = new File(dir, name);
        if (!f.exists()) return f;
        String base = name;
        String ext = "";
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            base = name.substring(0, dot);
            ext = name.substring(dot);
        }
        int i = 1;
        while (f.exists()) {
            f = new File(dir, String.format(Locale.US, "%s_%d%s", base, i, ext));
            i++;
        }
        return f;
    }

    private static String quote(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format(Locale.US, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append("\"");
        return sb.toString();
    }
}
