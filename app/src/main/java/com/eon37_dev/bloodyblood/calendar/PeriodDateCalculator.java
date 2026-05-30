package com.eon37_dev.bloodyblood.calendar;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Optional;

public final class PeriodDateCalculator {
    private PeriodDateCalculator() {
    }

    public static LocalDate calculateNextStartDate(LocalDate currentDate, int startDay, int period) {
        if (startDay < 1 || startDay > 31) {
            throw new IllegalArgumentException("startDay must be between 1 and 31");
        }
        if (period < 1) {
            throw new IllegalArgumentException("period must be positive");
        }

        LocalDate candidate = withClampedDay(currentDate, startDay);
        return currentDate.isAfter(candidate) ? candidate.plusDays(period) : candidate;
    }

    public static Optional<LocalDate> resolveExactDate(LocalDate currentDate, String exactDayInput) {
        int exactDay;
        try {
            exactDay = Integer.parseInt(exactDayInput);
        } catch (NumberFormatException | NullPointerException e) {
            return Optional.empty();
        }

        if (exactDay < 1 || exactDay > 31) {
            return Optional.empty();
        }

        LocalDate targetMonth = exactDay <= currentDate.getDayOfMonth()
                ? currentDate
                : currentDate.minusMonths(1);

        if (exactDay > targetMonth.lengthOfMonth()) {
            return Optional.empty();
        }

        try {
            return Optional.of(targetMonth.withDayOfMonth(exactDay));
        } catch (DateTimeException e) {
            return Optional.empty();
        }
    }

    private static LocalDate withClampedDay(LocalDate date, int day) {
        return date.withDayOfMonth(Math.min(day, date.lengthOfMonth()));
    }
}
