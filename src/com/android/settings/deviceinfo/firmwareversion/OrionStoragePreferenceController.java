/*
 * SPDX-FileCopyrightText: 2024-2026 HorizonDroidLabs
 * SPDX-FileCopyrightText: 2026 The OrionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.firmwareversion;

import android.content.Context;
import android.os.storage.StorageManager;
import android.text.BidiFormatter;
import android.text.format.Formatter;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.core.BasePreferenceController;
import com.android.settingslib.deviceinfo.PrivateStorageInfo;
import com.android.settingslib.deviceinfo.StorageManagerVolumeProvider;
import com.android.settingslib.utils.ThreadUtils;

public class OrionStoragePreferenceController extends BasePreferenceController {

    private OrionStoragePreference mPreference;
    private final StorageManagerVolumeProvider mStorageManagerVolumeProvider;

    public OrionStoragePreferenceController(Context context, String key) {
        super(context, key);
        StorageManager storageManager = mContext.getSystemService(StorageManager.class);
        mStorageManagerVolumeProvider = new StorageManagerVolumeProvider(storageManager);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        mPreference = screen.findPreference(getPreferenceKey());
        updateState(mPreference);
    }

    @Override
    public void updateState(Preference preference) {
        if (!(preference instanceof OrionStoragePreference)) {
            return;
        }
        OrionStoragePreference storagePref = (OrionStoragePreference) preference;
        ThreadUtils.postOnBackgroundThread(() -> {
            final PrivateStorageInfo info =
                    PrivateStorageInfo.getPrivateStorageInfo(mStorageManagerVolumeProvider);
            final long totalBytes = info.totalBytes;
            final long usedBytes = Math.max(0L, totalBytes - info.freeBytes);
            final int progress = totalBytes > 0
                    ? (int) Math.round(((double) usedBytes / (double) totalBytes) * 100.0d)
                    : 0;

            final BidiFormatter bidiFormatter = BidiFormatter.getInstance();
            final String usedSummary =
                    bidiFormatter.unicodeWrap(Formatter.formatShortFileSize(mContext, usedBytes));
            final String totalSummary =
                    bidiFormatter.unicodeWrap(Formatter.formatShortFileSize(mContext, totalBytes));
            final String summary = usedSummary + " / " + totalSummary;

            ThreadUtils.postOnMainThread(() -> {
                storagePref.setProgress(progress);
                storagePref.setSummary(summary);
            });
        });
    }
}
