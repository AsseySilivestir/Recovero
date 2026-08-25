package com.recovero.app.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FormatUtil {

    public static String humanReadableSize(long bytes) {
        if (bytes <= 0) return "0 B";
        final String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIdx = (int) (Math.log10(bytes) / Math.log10(1024));
        if (unitIdx >= units.length) unitIdx = units.length - 1;
        double val = bytes / Math.pow(1024, unitIdx);
        return String.format(Locale.US, "%.1f %s", val, units[unitIdx]);
    }

    public static String formatDate(long epochMs) {
        if (epochMs <= 0) return "—";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        return sdf.format(new Date(epochMs));
    }
}
