/*
 * SPDX-FileCopyrightText: 2025-2026 The OrionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.firmwareversion;

import android.content.Context;
import android.os.SystemProperties;
import android.text.TextUtils;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

public class OrionVersionPreferenceController extends BasePreferenceController {

    private static final String ORION_VERSION_PROPERTY = "ro.orion.version";
    private static final String ORION_CODENAME_PROPERTY = "ro.modversion";
    private static final String ORION_DEVICE_PROPERTY = "ro.product.device";
    private static final String ORION_STATUS_PROPERTY = "ro.orion.build.status";

    public OrionVersionPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        String codename = SystemProperties.get(ORION_CODENAME_PROPERTY);
        String version = SystemProperties.get(ORION_VERSION_PROPERTY);
        return (!TextUtils.isEmpty(codename) || !TextUtils.isEmpty(version))
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public CharSequence getSummary() {
        String version = SystemProperties.get(ORION_VERSION_PROPERTY, "");
        String codename = SystemProperties.get(ORION_CODENAME_PROPERTY, "");
        String device = SystemProperties.get(ORION_DEVICE_PROPERTY, "");
        String status = SystemProperties.get(ORION_STATUS_PROPERTY, "");

        StringBuilder summary = new StringBuilder();
        if (!TextUtils.isEmpty(version)) {
            summary.append("v").append(version);
        }
        if (!TextUtils.isEmpty(codename)) {
            if (summary.length() > 0) summary.append(" | ");
            summary.append(codename);
        }
        if (!TextUtils.isEmpty(device)) {
            if (summary.length() > 0) summary.append(" | ");
            summary.append(device);
        }
        if (!TextUtils.isEmpty(status)) {
            if (summary.length() > 0) summary.append(" | ");
            summary.append(status.toUpperCase());
        }

        return summary.length() > 0
                ? summary.toString()
                : mContext.getString(R.string.device_info_default);
    }
}
