// SPDX-FileCopyrightText: 2026 UltimateTunes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetunes.export;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;

/**
 * Test setup of {@link TestDocumentsProvider}. Only the system may call a documents provider, so
 * this one, open and of the same package, passes the calls on. {@link TestDocumentsProvider#GRANT}
 * gives the tree to whoever calls, as the folder picker does.
 */
public class TestDocumentsControl extends ContentProvider {
    public static final String AUTHORITY = "com.alforjadigital.ultimatetunes.test.control";

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        String target = TestDocumentsProvider.GRANT.equals(method) ? getCallingPackage() : arg;
        long identity = Binder.clearCallingIdentity();
        try {
            return getContext()
                    .getContentResolver()
                    .call(
                            Uri.parse("content://" + TestDocumentsProvider.AUTHORITY),
                            method,
                            target,
                            extras);
        } finally {
            Binder.restoreCallingIdentity(identity);
        }
    }

    @Override
    public Cursor query(Uri uri, String[] columns, String where, String[] args, String order) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String where, String[] args) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String where, String[] args) {
        return 0;
    }
}
