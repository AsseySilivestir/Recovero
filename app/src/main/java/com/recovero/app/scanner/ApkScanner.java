package com.recovero.app.scanner;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageInfo;
import android.os.Build;

import com.recovero.app.model.RecoverableItem;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ApkScanner {

    public static List<RecoverableItem> scanInstalledApks(Context ctx) {
        List<RecoverableItem> out = new ArrayList<>();
        PackageManager pm = ctx.getPackageManager();
        List<PackageInfo> packages;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packages = pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0));
        } else {
            //noinspection deprecation
            packages = pm.getInstalledPackages(0);
        }
        for (PackageInfo pkg : packages) {
            ApplicationInfo ai = pkg.applicationInfo;
            if (ai == null || ai.sourceDir == null) continue;
            File apkFile = new File(ai.sourceDir);
            if (!apkFile.exists()) continue;
            String label = pm.getApplicationLabel(ai).toString();
            String display = label + " " + pkg.versionName + ".apk";
            long lastMod = apkFile.lastModified();
            out.add(new RecoverableItem(RecoverableItem.Type.APK, display, ai.sourceDir,
                    "application/vnd.android.package-archive", apkFile.length(), lastMod,
                    pkg.packageName == null ? 0 : pkg.packageName.hashCode(),
                    null, null, 0, pkg.packageName, pkg.versionName, pkg.versionCode));
        }
        return out;
    }
}
