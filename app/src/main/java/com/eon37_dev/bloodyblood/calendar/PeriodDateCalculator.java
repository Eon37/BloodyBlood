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
        if (!currentDate.isAfter(candidate)) {
            return candidate;
        }

        return calculateNextStartDateAfter(candidate, period, currentDate);
    }

    /**
     * Returns the first start date in the cycle sequence that is after {@code currentDate}.
     */
    public static LocalDate calculateNextStartDateAfter(LocalDate startDate, int period, LocalDate currentDate) {
        if (period < 1) {
            throw new IllegalArgumentException("period must be positive");
        }

        LocalDate nextDate = startDate.plusDays(period);
        while (!nextDate.isAfter(currentDate)) {
            nextDate = nextDate.plusDays(period);
        }

        return nextDate;
    }

    /**
     * The last bleeding day, with {@code duration} counting the start day itself.
     */
    public static LocalDate calculateEndDate(LocalDate startDate, int duration) {
        if (duration < 1) {
            throw new IllegalArgumentException("duration must be positive");
        }

        return startDate.plusDays(duration - 1L);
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
