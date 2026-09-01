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

        Optional<LocalDate> exactDate = PeriodDateCalculator.resolveExactDate(now, exactDayInput);
        if (!exactDate.isPresent()) {
            NotificationUtils.notify(
                    context,
                    NotificationIds.EXACT_DAY_NOTIFICATION,
                    NotificationUtils.constructExactDayNotification(context, isStart, false, 0));
            return;
        }

        DateUtils.saveHistory(prefs, exactDate.get(), isStart);
        NotificationUtils.resetNotifications(context, prefs, exactDate.get(), isStart);

        NotificationUtils.notify(
                context,
                NotificationIds.EXACT_DAY_NOTIFICATION,
                NotificationUtils.constructExactDayNotification(context, isStart, true, exactDate.get().getDayOfMonth()));
    }
}
