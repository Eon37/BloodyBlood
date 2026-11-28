package com.eon37_dev.bloodyblood.calendar;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class PeriodDateCalculatorTest {
    @Test
    public void calculateNextStartDate_clampsStartDayToShortCurrentMonth() {
        LocalDate result = PeriodDateCalculator.calculateNextStartDate(
                LocalDate.of(2026, 4, 10),
                31,
                28);

        assertEquals(LocalDate.of(2026, 4, 30), result);
    }

    @Test
    public void calculateNextStartDate_keepsTodayWhenClampedStartDayIsToday() {
        LocalDate result = PeriodDateCalculator.calculateNextStartDate(
                LocalDate.of(2026, 4, 30),
                31,
                28);

        assertEquals(LocalDate.of(2026, 4, 30), result);
    }

    @Test
    public void calculateNextStartDate_addsPeriodFromPastStartDate() {
        LocalDate result = PeriodDateCalculator.calculateNextStartDate(
                LocalDate.of(2026, 4, 20),
                10,
                28);

        assertEquals(LocalDate.of(2026, 5, 8), result);
    }

    @Test
    public void calculateNextStartDate_handlesDecemberRollover() {
        LocalDate result = PeriodDateCalculator.calculateNextStartDate(
                LocalDate.of(2026, 12, 20),
                10,
                31);

        assertEquals(LocalDate.of(2027, 1, 10), result);
    }

    @Test
    public void calculateNextStartDate_rollsForwardWhenOneCycleIsNotEnough() {
        LocalDate result = PeriodDateCalculator.calculateNextStartDate(
                LocalDate.of(2026, 11, 28),
                1,
                15);

        assertEquals(LocalDate.of(2026, 12, 1), result);
    }

    @Test
    public void calculateNextStartDateAfter_usesExactStartPlusOneCycle() {
        LocalDate result = PeriodDateCalculator.calculateNextStartDateAfter(
                LocalDate.of(2026, 11, 20),
                31,
                LocalDate.of(2026, 11, 27));

        assertEquals(LocalDate.of(2026, 12, 21), result);
    }

    @Test
    public void calculateNextStartDateAfter_rollsForwardPastToday() {
        LocalDate result = PeriodDateCalculator.calculateNextStartDateAfter(
                LocalDate.of(2026, 11, 20),
                5,
                LocalDate.of(2026, 11, 27));

        assertEquals(LocalDate.of(2026, 11, 30), result);
    }

    @Test
    public void calculateEndDate_countsTheStartDay() {
        LocalDate result = PeriodDateCalculator.calculateEndDate(LocalDate.of(2026, 11, 20), 5);

        assertEquals(LocalDate.of(2026, 11, 24), result);
    }

    @Test
    public void resolveExactDate_usesCurrentMonthWhenDayIsNotInFuture() {
        Optional<LocalDate> result = PeriodDateCalculator.resolveExactDate(
                LocalDate.of(2026, 5, 30),
                "15");

        assertEquals(Optional.of(LocalDate.of(2026, 5, 15)), result);
    }

    @Test
    public void resolveExactDate_usesPreviousMonthWhenDayIsInFuture() {
        Optional<LocalDate> result = PeriodDateCalculator.resolveExactDate(
                LocalDate.of(2026, 5, 10),
                "30");

        assertEquals(Optional.of(LocalDate.of(2026, 4, 30)), result);
    }

    @Test
    public void resolveExactDate_handlesJanuaryPreviousMonth() {
        Optional<LocalDate> result = PeriodDateCalculator.resolveExactDate(
                LocalDate.of(2026, 1, 10),
                "31");

        assertEquals(Optional.of(LocalDate.of(2025, 12, 31)), result);
    }

    @Test
    public void resolveExactDate_rejectsInvalidDayForTargetMonth() {
        Optional<LocalDate> result = PeriodDateCalculator.resolveExactDate(
                LocalDate.of(2026, 3, 10),
                "31");

        assertFalse(result.isPresent());
    }

    @Test
    public void resolveExactDate_rejectsNonNumericInput() {
        Optional<LocalDate> result = PeriodDateCalculator.resolveExactDate(
                LocalDate.of(2026, 5, 10),
                "soon");

        assertFalse(result.isPresent());
    }
}
