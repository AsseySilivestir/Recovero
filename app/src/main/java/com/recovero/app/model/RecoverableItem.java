package com.recovero.app.model;

/**
 * Generic model representing any recoverable item shown in the result list.
 */
public class RecoverableItem {
    public enum Type { IMAGE, DOCUMENT, APK, VIDEO, AUDIO, SMS }

    private final Type type;
    private final String displayName;
    private final String path;
    private final String mimeType;
    private final long sizeBytes;
    private final long dateModified;
    private final long id;

    private final String address;
    private final String body;
    private final int    typeCode;

    private final String packageName;
    private final String versionName;
    private final int    versionCode;

    private boolean selected;

    public RecoverableItem(Type type, String displayName, String path, String mimeType,
                           long sizeBytes, long dateModified, long id) {
        this(type, displayName, path, mimeType, sizeBytes, dateModified, id,
                null, null, 0, null, null, 0);
    }

    public RecoverableItem(Type type, String displayName, String path, String mimeType,
                           long sizeBytes, long dateModified, long id,
                           String address, String body, int typeCode,
                           String packageName, String versionName, int versionCode) {
        this.type = type;
        this.displayName = displayName;
        this.path = path;
        this.mimeType = mimeType;
        this.sizeBytes = sizeBytes;
        this.dateModified = dateModified;
        this.id = id;
        this.address = address;
        this.body = body;
        this.typeCode = typeCode;
        this.packageName = packageName;
        this.versionName = versionName;
        this.versionCode = versionCode;
        this.selected = false;
    }

    public Type getType() { return type; }
    public String getDisplayName() { return displayName; }
    public String getPath() { return path; }
    public String getMimeType() { return mimeType; }
    public long getSizeBytes() { return sizeBytes; }
    public long getDateModified() { return dateModified; }
    public long getId() { return id; }
    public String getAddress() { return address; }
    public String getBody() { return body; }
    public int getTypeCode() { return typeCode; }
    public String getPackageName() { return packageName; }
    public String getVersionName() { return versionName; }
    public int getVersionCode() { return versionCode; }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}
