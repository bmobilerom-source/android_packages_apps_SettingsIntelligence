/*
 * Copyright (C) 2025 LineageOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.intelligence.search;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;

import androidx.annotation.Nullable;

/**
 * Query-time search restrictions for non-Parent dashboards.
 *
 * Keep blocked targets in sync with packages/apps/Settings RestrictedDashboardContentHelper.
 */
public final class ChildSafeSearchHelper {

    private static final String DASHBOARD_STYLE = "settings_dashboard_style";
    private static final int PARENT_STYLE = 0;

    private static final String[] BLOCKED_CLASS_PREFIXES = {
            "com.android.settings.applications.",
            "com.android.settings.security.",
            "com.android.settings.privacy.",
            "com.android.settings.safetycenter.",
            "com.android.settings.spa.app.",
    };

    private static final String[] BLOCKED_EXACT_CLASSES = {
            "com.bmobile.fragments.SystemApplicationSettings",
            "com.android.settings.applications.ManageApplications",
            "com.android.settings.applications.appinfo.AppInfoDashboardFragment",
            "com.android.settings.applications.specialaccess.AppSecSettings",
            "com.android.settings.applications.AppDashboardFragment",
            "com.android.settings.privacy.PrivacyDashboardFragment",
            "com.android.settings.privacy.PrivacyControlsFragment",
    };

    private ChildSafeSearchHelper() {}

    public static boolean isSearchRestricted(@Nullable Context context) {
        if (context == null) {
            return false;
        }
        return getDashboardStyle(context.getContentResolver()) != PARENT_STYLE;
    }

    public static boolean isBlockedSearchTarget(@Nullable String className) {
        if (TextUtils.isEmpty(className)) {
            return false;
        }
        for (String prefix : BLOCKED_CLASS_PREFIXES) {
            if (className.startsWith(prefix)) {
                return true;
            }
        }
        for (String exact : BLOCKED_EXACT_CLASSES) {
            if (className.equals(exact)) {
                return true;
            }
        }
        return false;
    }

    private static int getDashboardStyle(ContentResolver resolver) {
        if (resolver == null) {
            return 7;
        }
        try {
            return Settings.System.getInt(resolver, DASHBOARD_STYLE, 7);
        } catch (Exception e) {
            return 7;
        }
    }
}
