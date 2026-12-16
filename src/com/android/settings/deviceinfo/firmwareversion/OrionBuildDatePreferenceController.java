/*
 * SPDX-FileCopyrightText: 2026 The OrionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.firmwareversion;

import android.content.Context;
import android.os.SystemProperties;
import android.text.TextUtils;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

public class OrionBuildDatePreferenceController extends BasePreferenceController {

    private static final String BUILD_DATE_PROPERTY = "ro.build.date";

    public OrionBuildDatePreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return !TextUtils.isEmpty(SystemProperties.get(BUILD_DATE_PROPERTY))
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public CharSequence getSummary() {
        return SystemProperties.get(BUILD_DATE_PROPERTY,
                mContext.getString(R.string.device_info_default));
    }
}
