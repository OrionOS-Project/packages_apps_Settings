/*
 * SPDX-FileCopyrightText: 2024-2026 HorizonDroidLabs
 * SPDX-FileCopyrightText: 2026 The OrionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.firmwareversion;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ProgressBar;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

public class OrionStoragePreference extends Preference {

    private int mProgress = -1;

    public OrionStoragePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setProgress(int progress) {
        if (mProgress != progress) {
            mProgress = progress;
            notifyChanged();
        }
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        View progressView = holder.findViewById(android.R.id.progress);
        if (progressView instanceof ProgressBar) {
            ProgressBar progressBar = (ProgressBar) progressView;
            if (mProgress < 0) {
                progressBar.setIndeterminate(true);
            } else {
                progressBar.setIndeterminate(false);
                progressBar.setMax(100);
                progressBar.setProgress(mProgress);
            }
        }
    }
}
