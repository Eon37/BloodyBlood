package com.eon37_dev.bloodyblood.notifications;

import android.app.Notification;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import com.eon37_dev.bloodyblood.StringConstants;
import com.eon37_dev.bloodyblood.enums.NotificationIds;

public class YesNoNotificationDisplayReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        boolean isCalmBg = sharedPreferences.getBoolean(StringConstants.IS_CALM_BG, true);
        boolean isStart = intent.getBooleanExtra(StringConstants.IS_START_NOTIFICATION, true);

        Notification notification = NotificationUtils.constructYesNoNotification(context, isStart, isCalmBg);
        NotificationUtils.notify(context, NotificationIds.YES_NO_NOTIFICATION, notification);
    }
}
