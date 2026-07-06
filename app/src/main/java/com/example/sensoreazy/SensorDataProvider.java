package com.example.sensoreazy;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.net.Uri;

public class SensorDataProvider extends ContentProvider {
    private static final String AUTHORITY = "com.example.sensoreazy.data";
    private static final UriMatcher matcher = new UriMatcher(UriMatcher.NO_MATCH);
    private static final int DATA_ALL = 1;
    private static final int DATA_ID = 2;

    static {
        matcher.addURI(AUTHORITY, "sensor_data", DATA_ALL);
        matcher.addURI(AUTHORITY, "sensor_data/#", DATA_ID);
    }

    private SensorDatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new SensorDatabaseHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        android.database.sqlite.SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;
        switch (matcher.match(uri)) {
            case DATA_ID:
                String id = uri.getLastPathSegment();
                cursor = db.query(SensorDatabaseHelper.TABLE, projection, "_id=?", new String[]{id}, null, null, sortOrder);
                break;
            case DATA_ALL:
            default:
                cursor = db.query(SensorDatabaseHelper.TABLE, projection, selection, selectionArgs, null, null,
                        sortOrder != null ? sortOrder : SensorDatabaseHelper.COL_TIME + " DESC");
                break;
        }
        if (getContext() != null) cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        if (matcher.match(uri) == DATA_ALL) return "vnd.android.cursor.dir/vnd." + AUTHORITY + ".sensor_data";
        return "vnd.android.cursor.item/vnd." + AUTHORITY + ".sensor_data";
    }

    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
