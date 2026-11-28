package com.eon37_dev.bloodyblood.calendar;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import com.eon37_dev.bloodyblood.StringConstants;
import com.prolificinteractive.materialcalendarview.CalendarDay;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class DateUtils {

    public static long millisFromDate(LocalDate date, int hour, int minute) {
        return date.atTime(hour, minute).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static void saveHistory(SharedPreferences prefs, LocalDate dateToSave, boolean isStart) {
        TreeSet<String> set = new TreeSet<>(prefs.getStringSet(StringConstants.HISTORY_SET, new TreeSet<>()));

        if (isStart) {
            set.add(dateToSave.toString());
        } else {
            if (set.isEmpty()) {
                set.add(dateToSave.toString());
                prefs.edit().putStringSet(StringConstants.HISTORY_SET, set).apply();
                return;
            }

            LocalDate lastSaved = LocalDate.parse(set.last());

            if (lastSaved.isAfter(dateToSave)) {
                //this is possible when app draws current period up to today and after that user specifies exact end day prior to today
                for (LocalDate i = dateToSave.plusDays(1); !i.isAfter(lastSaved); i = i.plusDays(1)) {
                    set.remove(i.toString());
                }
            } else {
                for (LocalDate i = lastSaved; !i.isAfter(dateToSave); i = i.plusDays(1)) {
                    set.add(i.toString());
                }
            }
        }

        prefs.edit().putStringSet(StringConstants.HISTORY_SET, set).apply();
    }

    /**
     * Adds every day in the inclusive range to the history without touching other saved dates.
     * Used when an exact start day is specified after the period has already ended: unlike
     * {@link #saveHistory(SharedPreferences, LocalDate, boolean)} this never removes newer history.
     */
    public static void fillHistory(SharedPreferences prefs, LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            return;
        }

        TreeSet<String> set = new TreeSet<>(prefs.getStringSet(StringConstants.HISTORY_SET, new TreeSet<>()));
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            set.add(day.toString());
        }

        prefs.edit().putStringSet(StringConstants.HISTORY_SET, set).apply();
    }

    public static Collection<CalendarDay> extractHistoryDays(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        TreeSet<String> set = new TreeSet<>(prefs.getStringSet(StringConstants.HISTORY_SET, new TreeSet<>()));

        return extractHistoryDays(prefs, set);
    }

    public static Collection<CalendarDay> extractHistoryDays(SharedPreferences prefs, TreeSet<String> history) {
        if (history.isEmpty()) {
            return Collections.emptyList();
        }

        Collection<CalendarDay> extracted = new HashSet<>();
        history.stream()
                .map(org.threeten.bp.LocalDate::parse)
                .map(CalendarDay::from)
                .collect(Collectors.toCollection(() -> extracted));

        boolean isCalmBg = prefs.getBoolean(StringConstants.IS_CALM_BG, true);
        if (!isCalmBg) {
            LocalDate drawUntil = LocalDate.now();
            String savedEnd = prefs.getString(StringConstants.LAST_PERIOD_END, "");
            if (savedEnd != null && !savedEnd.isEmpty()) {
                try {
                    LocalDate expectedEnd = LocalDate.parse(savedEnd);
                    if (expectedEnd.isBefore(drawUntil)) {
                        drawUntil = expectedEnd;
                    }
                } catch (DateTimeException e) {
                    //Ignore a corrupted value and fall back to today.
                }
            }

            for (LocalDate i = LocalDate.parse(history.last()); !i.isAfter(drawUntil); i = i.plusDays(1)) {
                history.add(i.toString());
                extracted.add(CalendarDay.from(org.threeten.bp.LocalDate.parse(i.toString())));
            }

            prefs.edit().putStringSet(StringConstants.HISTORY_SET, history).apply();
        }

        return extracted;
    }
}
