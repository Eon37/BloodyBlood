package com.eon37_dev.bloodyblood.notifications;

import android.app.RemoteInput;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.preference.PreferenceManager;

import com.eon37_dev.bloodyblood.StringConstants;
import com.eon37_dev.bloodyblood.calendar.DateUtils;
import com.eon37_dev.bloodyblood.calendar.PeriodDateCalculator;
import com.eon37_dev.bloodyblood.enums.NotificationIds;

import java.time.LocalDate;
import java.util.Optional;

public class ExactDayInputReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        boolean isStart = intent.getBooleanExtra(StringConstants.IS_START_NOTIFICATION, true);

        Bundle remoteInput = RemoteInput.getResultsFromIntent(intent);
        LocalDate now = LocalDate.now();
        String exactDayInput = String.valueOf(now.getDayOfMonth());
        if (remoteInput != null) {
            exactDayInput = remoteInput.getString(StringConstants.INPUT_EXACT_DAYS);
        }

        Optional<LocalDate> resolvedDate = PeriodDateCalculator.resolveExactDate(now, exactDayInput);
        if (!resolvedDate.isPresent()) {
            NotificationUtils.notify(
                    context,
                    NotificationIds.EXACT_DAY_NOTIFICATION,
                    NotificationUtils.constructExactDayNotification(context, isStart, false, 0));
            return;
        }

        LocalDate exactDate = resolvedDate.get();
        if (isStart) {
            int duration = parseDuration(prefs.getString(StringConstants.DURATION_KEY, "5"));
            LocalDate endDate = PeriodDateCalculator.calculateEndDate(exactDate, duration);

            //Stay "bleeding" until the end is confirmed; DateUtils caps the drawn
            //days at endDate, so an old exact start cannot paint up to today.
            prefs.edit().putBoolean(StringConstants.IS_CALM_BG, false).apply();
            DateUtils.saveHistory(prefs, exactDate, true);
            if (!endDate.isAfter(now)) {
                DateUtils.fillHistory(prefs, exactDate.plusDays(1), endDate);
            }
        } else {
            prefs.edit().putBoolean(StringConstants.IS_CALM_BG, true).apply();
            DateUtils.saveHistory(prefs, exactDate, false);
        }

        NotificationUtils.resetNotifications(context, prefs, exactDate, isStart, now);

        NotificationUtils.notify(
                context,
                NotificationIds.EXACT_DAY_NOTIFICATION,
                NotificationUtils.constructExactDayNotification(context, isStart, true, exactDate.getDayOfMonth()));
    }

    private static int parseDuration(String value) {
        try {
            int duration = Integer.parseInt(value);
            return duration < 1 ? 1 : duration;
        } catch (NumberFormatException e) {
            return 5;
        }
    }
}
