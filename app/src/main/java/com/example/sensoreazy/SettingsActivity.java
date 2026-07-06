package com.example.sensoreazy;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.SwitchPreferenceCompat;
import androidx.preference.ListPreference;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings_container, new SettingsFragment())
                    .commit();
        }

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) actionBar.setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public static class SettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferences, rootKey);

            ListPreference freq = findPreference("sampling_frequency");
            if (freq != null) {
                freq.setOnPreferenceChangeListener((p, newValue) -> {
                    long f = Long.parseLong((String) newValue);
                    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getContext());
                    prefs.edit().putString("sampling_frequency", String.valueOf(f)).apply();
                    Intent intent = new Intent(getContext(), SensorCollectService.class);
                    intent.putExtra(SensorCollectService.EXTRA_FREQ, f);
                    getContext().startService(intent);
                    return true;
                });
            }

            SwitchPreferenceCompat bg = findPreference("background_collection");
            if (bg != null) {
                bg.setOnPreferenceChangeListener((p, newValue) -> {
                    Intent intent = new Intent(getContext(), SensorCollectService.class);
                    if ((Boolean) newValue) {
                        getContext().startService(intent);
                    } else {
                        getContext().stopService(intent);
                    }
                    return true;
                });
            }
        }
    }
}
