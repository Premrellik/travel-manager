package com.example.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WeeklyGroupingUtils {

    public interface TimestampExtractor<T> {
        long getCreatedAtTimestamp(T item);
    }

    /**
     * Calculates the Monday 00:00:00.000 timestamp for the week containing the given timeMs.
     */
    public static long getWeekStartMonday(long timeMs) {
        if (timeMs <= 0) return 0;
        Calendar cal = Calendar.getInstance(Locale.getDefault());
        cal.setTimeInMillis(timeMs);
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Formats the week heading title e.g. "This Week · 12 Oct – 18 Oct" or "Last Week · 05 Oct – 11 Oct".
     */
    public static String formatWeekHeaderTitle(long weekStartMs) {
        if (weekStartMs <= 0) {
            return "Earlier Records";
        }

        Calendar nowCal = Calendar.getInstance(Locale.getDefault());
        long currentWeekStart = getWeekStartMonday(nowCal.getTimeInMillis());

        Calendar prevWeekCal = Calendar.getInstance(Locale.getDefault());
        prevWeekCal.setTimeInMillis(currentWeekStart);
        prevWeekCal.add(Calendar.WEEK_OF_YEAR, -1);
        long lastWeekStart = prevWeekCal.getTimeInMillis();

        Calendar startCal = Calendar.getInstance(Locale.getDefault());
        startCal.setTimeInMillis(weekStartMs);

        Calendar endCal = Calendar.getInstance(Locale.getDefault());
        endCal.setTimeInMillis(weekStartMs);
        endCal.add(Calendar.DAY_OF_WEEK, 6); // Sunday

        SimpleDateFormat dayMonthFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());
        SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy", Locale.getDefault());

        String startDateStr = dayMonthFormat.format(startCal.getTime());
        String endDateStr = dayMonthFormat.format(endCal.getTime());

        String dateRange;
        if (startCal.get(Calendar.YEAR) != nowCal.get(Calendar.YEAR)) {
            dateRange = startDateStr + " – " + endDateStr + " " + yearFormat.format(startCal.getTime());
        } else {
            dateRange = startDateStr + " – " + endDateStr;
        }

        if (weekStartMs == currentWeekStart) {
            return "This Week · " + dateRange;
        } else if (weekStartMs == lastWeekStart) {
            return "Last Week · " + dateRange;
        } else {
            return dateRange;
        }
    }

    /**
     * Groups a raw list of items into weekly section headers and items sorted newest first.
     */
    public static <T> List<WeeklySectionItem<T>> groupAndFlatten(List<T> rawItems, TimestampExtractor<T> extractor) {
        if (rawItems == null || rawItems.isEmpty()) {
            return new ArrayList<>();
        }

        // Sort items by createdAt DESC (newest first)
        List<T> sortedItems = new ArrayList<>(rawItems);
        sortedItems.sort((a, b) -> Long.compare(extractor.getCreatedAtTimestamp(b), extractor.getCreatedAtTimestamp(a)));

        // Group by weekStartMs preserving order
        Map<Long, List<T>> weekGroups = new LinkedHashMap<>();
        for (T item : sortedItems) {
            long ts = extractor.getCreatedAtTimestamp(item);
            long weekStart = getWeekStartMonday(ts);
            weekGroups.computeIfAbsent(weekStart, k -> new ArrayList<>()).add(item);
        }

        // Build flattened heterogenous list
        List<WeeklySectionItem<T>> result = new ArrayList<>();
        for (Map.Entry<Long, List<T>> entry : weekGroups.entrySet()) {
            long weekStartMs = entry.getKey();
            List<T> itemsInWeek = entry.getValue();
            String headerTitle = formatWeekHeaderTitle(weekStartMs);

            result.add(new WeeklySectionItem<>(headerTitle, itemsInWeek.size(), weekStartMs));
            for (T item : itemsInWeek) {
                result.add(new WeeklySectionItem<>(item));
            }
        }

        return result;
    }
}
