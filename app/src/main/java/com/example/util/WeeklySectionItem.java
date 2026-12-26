package com.example.util;

public class WeeklySectionItem<T> {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_RECORD = 1;

    private final int viewType;
    private final String headerTitle;
    private final int itemCount;
    private final T record;
    private final long weekStartMs;

    // Header Item
    public WeeklySectionItem(String headerTitle, int itemCount, long weekStartMs) {
        this.viewType = TYPE_HEADER;
        this.headerTitle = headerTitle != null ? headerTitle : "";
        this.itemCount = itemCount;
        this.weekStartMs = weekStartMs;
        this.record = null;
    }

    // Record Item
    public WeeklySectionItem(T record) {
        this.viewType = TYPE_RECORD;
        this.record = record;
        this.headerTitle = null;
        this.itemCount = 0;
        this.weekStartMs = 0;
    }

    public int getViewType() {
        return viewType;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public int getItemCount() {
        return itemCount;
    }

    public T getRecord() {
        return record;
    }

    public long getWeekStartMs() {
        return weekStartMs;
    }
}
