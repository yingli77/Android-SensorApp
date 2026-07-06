package com.example.sensoreazy;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class SensorDatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "sensor_data.db";
    private static final int DB_VERSION = 1;
    public static final String TABLE = "sensor_data";
    public static final String COL_ID = "_id";
    public static final String COL_TIME = "timestamp";
    public static final String COL_TYPE = "sensor_type";
    public static final String COL_VALUE = "value";

    public SensorDatabaseHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TIME + " TEXT, " +
                COL_TYPE + " TEXT, " +
                COL_VALUE + " REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long insert(String time, String type, double value) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TIME, time);
        cv.put(COL_TYPE, type);
        cv.put(COL_VALUE, value);
        long id = db.insert(TABLE, null, cv);
        db.close();
        return id;
    }

    public List<SensorData> getAll() {
        return query(null, null);
    }

    public List<SensorData> getByType(String type) {
        return query(COL_TYPE + "=?", new String[]{type});
    }

    private List<SensorData> query(String selection, String[] args) {
        List<SensorData> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, selection, args, null, null, COL_TIME + " DESC");
        while (c.moveToNext()) {
            SensorData d = new SensorData();
            d.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
            d.setTimestamp(c.getString(c.getColumnIndexOrThrow(COL_TIME)));
            d.setSensorType(c.getString(c.getColumnIndexOrThrow(COL_TYPE)));
            d.setValue(c.getDouble(c.getColumnIndexOrThrow(COL_VALUE)));
            list.add(d);
        }
        c.close();
        db.close();
        return list;
    }
}
