/*
 * SPDX-FileCopyrightText: 2026 The OrionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.aboutphone;

import android.app.ActivityManager;
import android.app.settings.SettingsEnums;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.view.Display;
import android.view.View;
import android.widget.TextView;

import androidx.preference.PreferenceScreen;

import com.android.internal.os.PowerProfile;
import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settings.core.SubSettingLauncher;
import com.android.settings.deviceinfo.firmwareversion.FirmwareVersionSettings;
import com.android.settingslib.widget.LayoutPreference;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Locale;

public class OrionAboutDeviceController extends BasePreferenceController {

    private static final String ORION_VERSION_PROP = "ro.orion.version";
    private static final String ORION_CODENAME_PROP = "ro.modversion";
    private static final String ORION_STATUS_PROP = "ro.orion.build.status";
    private static final String BATTERY_DESIGN_CAPACITY_PATH =
            "/sys/class/power_supply/battery/charge_full_design";

    public OrionAboutDeviceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        final LayoutPreference pref = screen.findPreference(getPreferenceKey());
        if (pref == null) {
            return;
        }

        final View heroCard = pref.findViewById(R.id.orion_about_hero_card);
        if (heroCard != null) {
            heroCard.setOnClickListener(v -> new SubSettingLauncher(mContext)
                    .setDestination(FirmwareVersionSettings.class.getName())
                    .setTitleRes(R.string.firmware_version)
                    .setSourceMetricsCategory(SettingsEnums.DEVICEINFO)
                    .launch());
        }

        final TextView statusBadge = pref.findViewById(R.id.orion_about_status_badge);
        if (statusBadge != null) {
            String status = SystemProperties.get(ORION_STATUS_PROP, "Unofficial");
            statusBadge.setText(status.toUpperCase(Locale.ROOT));
        }

        final TextView versionSubtitle = pref.findViewById(R.id.orion_about_version_subtitle);
        if (versionSubtitle != null) {
            String version = SystemProperties.get(ORION_VERSION_PROP, "17.0");
            String codename = SystemProperties.get(ORION_CODENAME_PROP, "Superoxide");
            versionSubtitle.setText(String.format(Locale.ROOT, "v%s • %s", version, codename));
        }

        final TextView cpuValue = pref.findViewById(R.id.orion_spec_processor_value);
        if (cpuValue != null) {
            cpuValue.setText(getProcessorInfo());
        }

        final TextView ramValue = pref.findViewById(R.id.orion_spec_ram_value);
        if (ramValue != null) {
            ramValue.setText(getRamInfo());
        }

        final TextView displayValue = pref.findViewById(R.id.orion_spec_display_value);
        if (displayValue != null) {
            displayValue.setText(getDisplayInfo());
        }

        final TextView batteryValue = pref.findViewById(R.id.orion_spec_battery_value);
        if (batteryValue != null) {
            batteryValue.setText(getBatteryCapacityInfo());
        }
    }

    private String getProcessorInfo() {
        String socModel = SystemProperties.get("ro.soc.model", "");
        String socManuf = SystemProperties.get("ro.soc.manufacturer", "");
        if (!TextUtils.isEmpty(socModel)) {
            if (!TextUtils.isEmpty(socManuf)
                    && !socModel.toLowerCase(Locale.ROOT)
                            .contains(socManuf.toLowerCase(Locale.ROOT))) {
                return socManuf + " " + socModel;
            }
            return socModel;
        }
        String hardware = readCpuInfoHardware();
        if (!TextUtils.isEmpty(hardware)) {
            return hardware;
        }
        String platform = SystemProperties.get("ro.board.platform", "");
        return !TextUtils.isEmpty(platform)
                ? platform.toUpperCase(Locale.ROOT)
                : Build.HARDWARE;
    }

    private String readCpuInfoHardware() {
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/cpuinfo"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Hardware")) {
                    int idx = line.indexOf(':');
                    if (idx >= 0 && idx + 1 < line.length()) {
                        return line.substring(idx + 1).trim();
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return "";
    }

    private String getRamInfo() {
        ActivityManager am = mContext.getSystemService(ActivityManager.class);
        if (am == null) {
            return mContext.getString(R.string.device_info_default);
        }
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memInfo);
        double totalGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0);
        int[] tiers = {2, 3, 4, 6, 8, 10, 12, 16, 18, 24, 32};
        for (int tier : tiers) {
            if (totalGb <= tier) {
                return tier + " GB";
            }
        }
        return ((int) Math.ceil(totalGb)) + " GB";
    }

    private String getDisplayInfo() {
        DisplayManager dm = mContext.getSystemService(DisplayManager.class);
        if (dm != null) {
            Display display = dm.getDisplay(Display.DEFAULT_DISPLAY);
            if (display != null) {
                Display.Mode mode = display.getMode();
                int w = Math.min(mode.getPhysicalWidth(), mode.getPhysicalHeight());
                int h = Math.max(mode.getPhysicalWidth(), mode.getPhysicalHeight());
                float maxHz = mode.getRefreshRate();
                for (Display.Mode m : display.getSupportedModes()) {
                    if (m.getRefreshRate() > maxHz) {
                        maxHz = m.getRefreshRate();
                    }
                }
                return String.format(Locale.ROOT, "%d×%d • %d Hz", w, h, Math.round(maxHz));
            }
        }
        return mContext.getString(R.string.device_info_default);
    }

    private String getBatteryCapacityInfo() {
        try (BufferedReader reader =
                new BufferedReader(new FileReader(BATTERY_DESIGN_CAPACITY_PATH))) {
            String line = reader.readLine();
            if (!TextUtils.isEmpty(line)) {
                long raw = Long.parseLong(line.trim());
                long mah = raw > 100000 ? raw / 1000 : raw;
                if (mah > 500) {
                    return mah + " mAh";
                }
            }
        } catch (IOException | NumberFormatException ignored) {
        }
        int capacity = (int) Math.round(new PowerProfile(mContext).getBatteryCapacity());
        return capacity > 0
                ? capacity + " mAh"
                : mContext.getString(R.string.device_info_default);
    }
}
