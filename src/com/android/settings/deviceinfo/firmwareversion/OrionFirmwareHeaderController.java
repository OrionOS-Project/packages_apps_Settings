/*
 * SPDX-FileCopyrightText: 2026 The OrionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.firmwareversion;

import android.app.Activity;
import android.app.settings.SettingsEnums;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.SystemProperties;
import android.os.storage.StorageManager;
import android.provider.Settings;
import android.text.BidiFormatter;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settings.core.SubSettingLauncher;
import com.android.settings.deviceinfo.aboutphone.MyDeviceInfoFragment;
import com.android.settingslib.deviceinfo.PrivateStorageInfo;
import com.android.settingslib.deviceinfo.StorageManagerVolumeProvider;
import com.android.settingslib.utils.ThreadUtils;
import com.android.settingslib.widget.LayoutPreference;

public class OrionFirmwareHeaderController extends BasePreferenceController {

    private static final String MAINTAINER_PROPERTY = "ro.orion.maintainer";
    private static final String MAINTAINER_LINK_PROPERTY = "ro.orion.maintainer_link";

    private final StorageManagerVolumeProvider mStorageManagerVolumeProvider;

    public OrionFirmwareHeaderController(Context context, String preferenceKey) {
        super(context, preferenceKey);
        StorageManager storageManager = mContext.getSystemService(StorageManager.class);
        mStorageManagerVolumeProvider = storageManager != null
                ? new StorageManagerVolumeProvider(storageManager)
                : null;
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

        // Storage card
        final View storageCard = pref.findViewById(R.id.orion_fw_storage_card);
        if (storageCard != null) {
            storageCard.setOnClickListener(v -> {
                Intent intent = new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
                intent.setPackage(mContext.getPackageName());
                if (!(mContext instanceof Activity)) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                mContext.startActivity(intent);
            });
        }

        final ProgressBar storageProgress = pref.findViewById(R.id.orion_fw_storage_progress);
        final TextView storageSummary = pref.findViewById(R.id.orion_fw_storage_summary);
        if (storageSummary != null) {
            loadStorageInfo(storageProgress, storageSummary);
        }

        // Device name card
        final View deviceCard = pref.findViewById(R.id.orion_fw_device_card);
        if (deviceCard != null) {
            deviceCard.setOnClickListener(v -> new SubSettingLauncher(mContext)
                    .setDestination(MyDeviceInfoFragment.class.getName())
                    .setTitleRes(R.string.my_device_info_device_details_category_title)
                    .setSourceMetricsCategory(SettingsEnums.DIALOG_FIRMWARE_VERSION)
                    .launch());
        }

        final TextView deviceSummary = pref.findViewById(R.id.orion_fw_device_summary);
        if (deviceSummary != null) {
            String deviceName = Settings.Global.getString(
                    mContext.getContentResolver(), Settings.Global.DEVICE_NAME);
            deviceSummary.setText(!TextUtils.isEmpty(deviceName) ? deviceName : Build.MODEL);
        }

        // Maintainer accent card
        final TextView maintainerSummary = pref.findViewById(R.id.orion_fw_maintainer_summary);
        if (maintainerSummary != null) {
            String maintainer = SystemProperties.get(MAINTAINER_PROPERTY, "");
            maintainerSummary.setText(!TextUtils.isEmpty(maintainer)
                    ? maintainer
                    : mContext.getString(R.string.device_info_default));
        }

        final View maintainerCard = pref.findViewById(R.id.orion_fw_maintainer_card);
        if (maintainerCard != null) {
            String link = SystemProperties.get(MAINTAINER_LINK_PROPERTY, "");
            if (!TextUtils.isEmpty(link)) {
                maintainerCard.setOnClickListener(v -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                        if (!(mContext instanceof Activity)) {
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        }
                        mContext.startActivity(intent);
                    } catch (ActivityNotFoundException ignored) {
                    }
                });
            } else {
                maintainerCard.setClickable(false);
            }
        }
    }

    private void loadStorageInfo(ProgressBar progressBar, TextView summaryView) {
        if (mStorageManagerVolumeProvider == null) {
            summaryView.setText(mContext.getString(R.string.device_info_default));
            return;
        }
        ThreadUtils.postOnBackgroundThread(() -> {
            final PrivateStorageInfo info =
                    PrivateStorageInfo.getPrivateStorageInfo(mStorageManagerVolumeProvider);
            final long totalBytes = info.totalBytes;
            final long usedBytes = Math.max(0L, totalBytes - info.freeBytes);
            final int progress = totalBytes > 0
                    ? (int) Math.round(((double) usedBytes / (double) totalBytes) * 100.0d)
                    : 0;

            final BidiFormatter bidiFormatter = BidiFormatter.getInstance();
            final String used =
                    bidiFormatter.unicodeWrap(Formatter.formatShortFileSize(mContext, usedBytes));
            final String total =
                    bidiFormatter.unicodeWrap(Formatter.formatShortFileSize(mContext, totalBytes));
            final String summary = used + " / " + total;

            ThreadUtils.postOnMainThread(() -> {
                if (progressBar != null) {
                    progressBar.setProgress(progress);
                }
                summaryView.setText(summary);
            });
        });
    }
}
