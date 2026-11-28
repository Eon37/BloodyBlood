package com.eon37_dev.bloodyblood.calendar;

import android.content.SharedPreferences;

import com.eon37_dev.bloodyblood.StringConstants;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class DateUtilsTest {
    @Test
    public void saveHistory_savesEndDateWhenHistoryIsEmpty() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();

        DateUtils.saveHistory(prefs, LocalDate.of(2026, 5, 10), false);

        assertEquals(
                new TreeSet<>(Collections.singleton("2026-05-10")),
                new TreeSet<>(prefs.getStringSet(StringConstants.HISTORY_SET, Collections.emptySet())));
    }

    @Test
    public void saveHistory_fillsDatesThroughEndDate() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        prefs.edit()
                .putStringSet(StringConstants.HISTORY_SET, Collections.singleton("2026-05-10"))
                .apply();

        DateUtils.saveHistory(prefs, LocalDate.of(2026, 5, 12), false);

        TreeSet<String> expected = new TreeSet<>();
        expected.add("2026-05-10");
        expected.add("2026-05-11");
        expected.add("2026-05-12");
        assertEquals(expected, new TreeSet<>(prefs.getStringSet(StringConstants.HISTORY_SET, Collections.emptySet())));
    }

    @Test
    public void fillHistory_addsOnlyTheSpecifiedRange() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        prefs.edit()
                .putStringSet(StringConstants.HISTORY_SET, new TreeSet<>(Arrays.asList("2026-11-01", "2026-11-30")))
                .apply();

        DateUtils.fillHistory(prefs, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 24));

        TreeSet<String> expected = new TreeSet<>(Arrays.asList(
                "2026-11-01", "2026-11-20", "2026-11-21", "2026-11-22", "2026-11-23", "2026-11-24", "2026-11-30"));
        assertEquals(expected, new TreeSet<>(prefs.getStringSet(StringConstants.HISTORY_SET, Collections.emptySet())));
    }

    @Test
    public void extractHistoryDays_capsActivePeriodAtExpectedEnd() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        prefs.edit()
                .putBoolean(StringConstants.IS_CALM_BG, false)
                .putString(StringConstants.LAST_PERIOD_END, "2026-11-24")
                .apply();

        TreeSet<String> history = new TreeSet<>(Collections.singleton("2026-11-20"));

        assertEquals(5, DateUtils.extractHistoryDays(prefs, history).size());
        assertFalse(history.contains("2026-11-25"));
    }

    private static class FakeSharedPreferences implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Set<String> value = (Set<String>) values.get(key);
            return value == null ? defValues : new HashSet<>(value);
        }

        @Override
        public Editor edit() {
            return new FakeEditor();
        }

        @Override
        public Map<String, ?> getAll() {
            return values;
        }

        @Override
        public String getString(String key, String defValue) {
            Object value = values.get(key);
            return value instanceof String ? (String) value : defValue;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object value = values.get(key);
            return value instanceof Integer ? (Integer) value : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object value = values.get(key);
            return value instanceof Long ? (Long) value : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object value = values.get(key);
            return value instanceof Float ? (Float) value : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object value = values.get(key);
            return value instanceof Boolean ? (Boolean) value : defValue;
        }

        @Override
        public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        private class FakeEditor implements Editor {
            private final Map<String, Object> pending = new HashMap<>();

            @Override
            public Editor putStringSet(String key, Set<String> value) {
                pending.put(key, new HashSet<>(value));
                return this;
            }

            @Override
            public void apply() {
                values.putAll(pending);
            }

            @Override
            public boolean commit() {
                apply();
                return true;
            }

            @Override
            public Editor putString(String key, String value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor putInt(String key, int value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor putLong(String key, long value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor putFloat(String key, float value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor putBoolean(String key, boolean value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor remove(String key) {
                pending.remove(key);
                values.remove(key);
                return this;
            }

            @Override
            public Editor clear() {
                values.clear();
                pending.clear();
                return this;
            }
        }
    }
}
