package com.eon37_dev.bloodyblood;

import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.preference.PreferenceManager;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.eon37_dev.bloodyblood.calendar.CalendarHistoryDecorator;
import com.eon37_dev.bloodyblood.calendar.DateUtils;
import com.eon37_dev.bloodyblood.calendar.OnDateSelectedListenerImpl;
import com.eon37_dev.bloodyblood.settings.SettingsActivity;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_POST_NOTIFICATIONS = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestNotificationPermissionIfNeeded();

        changeColors();

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        enableEditMode(prefs.getBoolean(StringConstants.IS_EDIT_MODE_ENABLED, false));
        configureCalendar();

        boolean startDaySet = Integer.parseInt(prefs.getString(StringConstants.START_DAY_KEY, "-1")) > 0;
        if (!startDaySet) {
            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setIcon(R.drawable.ic_launcher_foreground)
                    .setTitle("Set the period start day")
                    .setMessage("The start day is not set at the moment\n" +
                            "To start using the app specify the approximate start day in settings")
                    .create();
            dialog.show();
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            return;
        }

        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_POST_NOTIFICATIONS);
    }

    private void changeColors() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        boolean isCalmBg = prefs.getBoolean(StringConstants.IS_CALM_BG, true);
        int selectedCalmColor = Color.parseColor(prefs.getString(StringConstants.CALM_COLORS, "#FFFFFF"));

        Drawable calmBGGradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.BLACK, Color.BLACK, selectedCalmColor});

        LinearLayout mainActivityLayout = findViewById(R.id.activity_main_id);
        mainActivityLayout.setBackground(isCalmBg
                ? calmBGGradient
                : ResourcesCompat.getDrawable(getResources(), R.drawable.background_black_red_gradient, null));


        Drawable calmTextBGGradient = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.BLACK, Color.BLACK, selectedCalmColor});

        TextView mainTextView = findViewById(R.id.activity_main_text_view_id);
        mainTextView.setBackground(isCalmBg
                ? calmTextBGGradient
                : ResourcesCompat.getDrawable(getResources(), R.drawable.black_red_gradient, null));

        mainTextView.setTextColor(isCalmBg ? selectedCalmColor : Color.RED);
    }

    @Override
    protected void onResume() {
        super.onResume();

        changeColors();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        enableEditMode(prefs.getBoolean(StringConstants.IS_EDIT_MODE_ENABLED, false));
        configureCalendar();
    }

    private void configureCalendar() {
        MaterialCalendarView calendarView = findViewById(R.id.calendarView);
        calendarView.removeDecorators();
        calendarView.addDecorator(new CalendarHistoryDecorator(this, DateUtils.extractHistoryDays(this)));
        calendarView.setOnDateChangedListener(new OnDateSelectedListenerImpl(this));
    }

    public void settingsBtn_onClick(View view) {
        Intent intent = new Intent(this, SettingsActivity.class);
        startActivity(intent);
    }

    public void editBtn_onClick(View view) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        boolean editModeEnabled = prefs.getBoolean(StringConstants.IS_EDIT_MODE_ENABLED, false);

        prefs.edit().putBoolean(StringConstants.IS_EDIT_MODE_ENABLED, !editModeEnabled).apply();

        enableEditMode(!editModeEnabled);
    }

    private void enableEditMode(boolean editModeEnabled) {
        Button editBtn = findViewById(R.id.editBtn);
        editBtn.setText(editModeEnabled ? "Disable edit mode" : "Enable edit mode");

        MaterialCalendarView calendarView = findViewById(R.id.calendarView);
        calendarView.setSelectionMode(editModeEnabled
                ? MaterialCalendarView.SELECTION_MODE_SINGLE
                : MaterialCalendarView.SELECTION_MODE_NONE);
    }
}
