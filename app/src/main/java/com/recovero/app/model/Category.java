package com.recovero.app.model;

public class Category {
    public final String key;
    public final int titleRes;
    public final int descRes;
    public final int accentColor;
    public final int iconRes;
    public final RecoverableItem.Type itemType;

    public Category(String key, int titleRes, int descRes, int accentColor,
                    int iconRes, RecoverableItem.Type itemType) {
        this.key = key;
        this.titleRes = titleRes;
        this.descRes = descRes;
        this.accentColor = accentColor;
        this.iconRes = iconRes;
        this.itemType = itemType;
    }
}
