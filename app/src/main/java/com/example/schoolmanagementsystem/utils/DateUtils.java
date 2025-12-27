package com.example.schoolmanagementsystem.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for date and time operations
 */
public class DateUtils {

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm";
    public static final String DISPLAY_DATE_FORMAT = "dd MMM yyyy";
    public static final String DISPLAY_TIME_FORMAT = "hh:mm a";
    public static final String DISPLAY_DATETIME_FORMAT = "dd MMM yyyy, hh:mm a";

    public static String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }

    public static String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }

    public static String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }

    public static String formatDate(String dateString) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat(DISPLAY_DATE_FORMAT, Locale.getDefault());
            Date date = inputFormat.parse(dateString);
            return date != null ? outputFormat.format(date) : dateString;
        } catch (ParseException e) {
            return dateString;
        }
    }

    public static String formatTime(String timeString) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat(DISPLAY_TIME_FORMAT, Locale.getDefault());
            Date date = inputFormat.parse(timeString);
            return date != null ? outputFormat.format(date) : timeString;
        } catch (ParseException e) {
            return timeString;
        }
    }

    public static String formatDateTime(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat(DISPLAY_DATETIME_FORMAT, Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    public static String getRelativeTime(String timestamp) {
        try {
            long time = Long.parseLong(timestamp);
            long now = System.currentTimeMillis();
            long diff = now - time;

            if (diff < TimeUnit.MINUTES.toMillis(1)) {
                return "Just now";
            } else if (diff < TimeUnit.HOURS.toMillis(1)) {
                long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
                return minutes + " min ago";
            } else if (diff < TimeUnit.DAYS.toMillis(1)) {
                long hours = TimeUnit.MILLISECONDS.toHours(diff);
                return hours + " hr ago";
            } else if (diff < TimeUnit.DAYS.toMillis(7)) {
                long days = TimeUnit.MILLISECONDS.toDays(diff);
                return days + " day" + (days > 1 ? "s" : "") + " ago";
            } else {
                return formatDateTime(time);
            }
        } catch (NumberFormatException e) {
            return timestamp;
        }
    }

    public static String getDayOfWeek() {
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        switch (day) {
            case Calendar.MONDAY: return "monday";
            case Calendar.TUESDAY: return "tuesday";
            case Calendar.WEDNESDAY: return "wednesday";
            case Calendar.THURSDAY: return "thursday";
            case Calendar.FRIDAY: return "friday";
            case Calendar.SATURDAY: return "saturday";
            case Calendar.SUNDAY: return "sunday";
            default: return "";
        }
    }

    public static String getDayOfWeekDisplay(String day) {
        if (day == null) return "";
        switch (day.toLowerCase()) {
            case "monday": return "Monday";
            case "tuesday": return "Tuesday";
            case "wednesday": return "Wednesday";
            case "thursday": return "Thursday";
            case "friday": return "Friday";
            case "saturday": return "Saturday";
            case "sunday": return "Sunday";
            default: return day;
        }
    }

    public static boolean isToday(String dateString) {
        return getCurrentDate().equals(dateString);
    }

    public static boolean isPast(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            Date date = sdf.parse(dateString);
            Date today = sdf.parse(getCurrentDate());
            return date != null && today != null && date.before(today);
        } catch (ParseException e) {
            return false;
        }
    }

    public static boolean isFuture(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            Date date = sdf.parse(dateString);
            Date today = sdf.parse(getCurrentDate());
            return date != null && today != null && date.after(today);
        } catch (ParseException e) {
            return false;
        }
    }

    public static long getDaysUntil(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            Date date = sdf.parse(dateString);
            Date today = sdf.parse(getCurrentDate());
            if (date != null && today != null) {
                long diff = date.getTime() - today.getTime();
                return TimeUnit.MILLISECONDS.toDays(diff);
            }
        } catch (ParseException e) {
            // ignore
        }
        return 0;
    }
}

