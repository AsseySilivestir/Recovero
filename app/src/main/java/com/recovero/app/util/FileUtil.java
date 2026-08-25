package com.recovero.app.util;

import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.io.IOException;

public class FileUtil {

    public static File getRecoveryDir(Context ctx, String category) {
        File base = new File(ctx.getExternalFilesDir(null), "Recovered" + File.separator + category);
        if (!base.exists()) {
            //noinspection ResultOfMethodCallIgnored
            base.mkdirs();
        }
        try {
            //noinspection ResultOfMethodCallIgnored
            new File(base, ".nomedia").createNewFile();
        } catch (IOException ignored) { }
        return base;
    }

    public static String getPublicRecoveryRootPath(Context ctx) {
        return getRecoveryDir(ctx, "").getAbsolutePath();
    }

    public static boolean isExternalStorageWritable() {
        return Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }
}
