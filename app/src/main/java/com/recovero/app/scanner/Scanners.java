package com.recovero.app.scanner;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.provider.MediaStore;

import com.recovero.app.model.RecoverableItem;

import java.util.ArrayList;
import java.util.List;

public final class Scanners {

    private Scanners() {}

    private static final String[] IMAGE_PROJECTION = {
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_MODIFIED
    };

    private static final String[] VIDEO_PROJECTION = {
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_MODIFIED
    };

    private static final String[] AUDIO_PROJECTION = {
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_MODIFIED
    };

    private static final String[] FILE_PROJECTION = {
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED
    };

    private static final String[] SMS_PROJECTION = {
            "_id",
            "address",
            "body",
            "date",
            "type"
    };

    public static List<RecoverableItem> scanImages(Context ctx) {
        return scanMedia(ctx, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, IMAGE_PROJECTION,
                RecoverableItem.Type.IMAGE);
    }

    public static List<RecoverableItem> scanVideos(Context ctx) {
        return scanMedia(ctx, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, VIDEO_PROJECTION,
                RecoverableItem.Type.VIDEO);
    }

    public static List<RecoverableItem> scanAudio(Context ctx) {
        return scanMedia(ctx, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, AUDIO_PROJECTION,
                RecoverableItem.Type.AUDIO);
    }

    public static List<RecoverableItem> scanDocuments(Context ctx) {
        List<RecoverableItem> out = new ArrayList<>();
        ContentResolver cr = ctx.getContentResolver();
        String selection = MediaStore.Files.FileColumns.MIME_TYPE + " IN (" +
                "'application/pdf', " +
                "'application/msword', " +
                "'application/vnd.openxmlformats-officedocument.wordprocessingml.document', " +
                "'application/vnd.ms-excel', " +
                "'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', " +
                "'application/vnd.ms-powerpoint', " +
                "'application/vnd.openxmlformats-officedocument.presentationml.presentation', " +
                "'text/plain', 'text/csv', 'application/rtf') OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.pdf' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.doc' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.docx' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.xls' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.xlsx' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.ppt' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.pptx' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.txt' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.csv' OR " +
                MediaStore.Files.FileColumns.DATA + " LIKE '%.rtf'";
        try (Cursor c = cr.query(MediaStore.Files.getContentUri("external"),
                FILE_PROJECTION, selection, null,
                MediaStore.Files.FileColumns.DATE_MODIFIED + " DESC")) {
            if (c == null) return out;
            int idxId = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID);
            int idxName = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME);
            int idxData = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA);
            int idxMime = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE);
            int idxSize = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE);
            int idxDate = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED);
            while (c.moveToNext()) {
                long id = c.getLong(idxId);
                String name = c.getString(idxName);
                String path = c.getString(idxData);
                String mime = c.getString(idxMime);
                long size = c.getLong(idxSize);
                long date = c.getLong(idxDate) * 1000L;
                if (name == null && path != null) name = path.substring(path.lastIndexOf('/') + 1);
                out.add(new RecoverableItem(RecoverableItem.Type.DOCUMENT, name, path, mime,
                        size, date, id));
            }
        } catch (Exception ignored) { }
        return out;
    }

    public static List<RecoverableItem> scanSms(Context ctx) {
        List<RecoverableItem> out = new ArrayList<>();
        ContentResolver cr = ctx.getContentResolver();
        try (Cursor c = cr.query(android.net.Uri.parse("content://sms/"),
                SMS_PROJECTION, null, null, "date DESC")) {
            if (c == null) return out;
            while (c.moveToNext()) {
                long id = c.getLong(0);
                String address = c.getString(1);
                String body = c.getString(2);
                long date = c.getLong(3);
                int type = c.getInt(4);
                String label = (type == 2 ? "To: " : "From: ") + (address == null ? "?" : address);
                out.add(new RecoverableItem(RecoverableItem.Type.SMS, label, null,
                        "text/plain", body == null ? 0 : body.length(), date, id,
                        address, body, type, null, null, 0));
            }
        } catch (Exception ignored) { }
        return out;
    }

    private static List<RecoverableItem> scanMedia(Context ctx, android.net.Uri uri,
                                                   String[] projection,
                                                   RecoverableItem.Type type) {
        List<RecoverableItem> out = new ArrayList<>();
        ContentResolver cr = ctx.getContentResolver();
        try (Cursor c = cr.query(uri, projection, null, null,
                MediaStore.MediaColumns.DATE_MODIFIED + " DESC")) {
            if (c == null) return out;
            while (c.moveToNext()) {
                long id = c.getLong(0);
                String name = c.getString(1);
                String path = c.getString(2);
                String mime = c.getString(3);
                long size = c.getLong(4);
                long date = c.getLong(5) * 1000L;
                if (name == null && path != null) name = path.substring(path.lastIndexOf('/') + 1);
                out.add(new RecoverableItem(type, name, path, mime, size, date, id));
            }
        } catch (Exception ignored) { }
        return out;
    }
}
