/*
 * SPDX-FileCopyrightText: 2025-2026 The OrionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.firmwareversion;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.SystemProperties;
import android.text.TextUtils;

import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

public class OrionMaintainerPreferenceController extends BasePreferenceController {

    private static final String MAINTAINER_PROPERTY = "ro.orion.maintainer";
    private static final String MAINTAINER_LINK_PROPERTY = "ro.orion.maintainer_link";
    private static final String DEFAULT_LINK = "https://www.orionos-project.com";

    public OrionMaintainerPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public CharSequence getSummary() {
        return SystemProperties.get(MAINTAINER_PROPERTY,
                mContext.getString(R.string.device_info_default));
    }

    @Override
    public boolean handlePreferenceTreeClick(Preference preference) {
        if (!TextUtils.equals(preference.getKey(), getPreferenceKey())) {
            return false;
        }
        String url = SystemProperties.get(MAINTAINER_LINK_PROPERTY, DEFAULT_LINK);
        if (TextUtils.isEmpty(url)) {
            url = DEFAULT_LINK;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (intent.resolveActivity(mContext.getPackageManager()) != null) {
            mContext.startActivity(intent);
            return true;
        }
        return false;
    }
}
