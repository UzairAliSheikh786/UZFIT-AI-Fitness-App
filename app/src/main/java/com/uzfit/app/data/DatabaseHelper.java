package com.uzfit.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.uzfit.app.models.WorkoutRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * SQLite database helper for UZFIT (Assignment 4B).
 * Stores workout records, exercise history, and user progress locally on device.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "uzfit.db";
    private static final int DATABASE_VERSION = 1;

    // Table 1: workouts
    public static final String TABLE_WORKOUTS = "workouts";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_EXERCISE_NAME = "exercise_name";
    public static final String COL_CATEGORY = "category";
    public static final String COL_SETS = "sets";
    public static final String COL_REPS = "reps";
    public static final String COL_DURATION = "duration_min";
    public static final String COL_CALORIES = "calories";
    public static final String COL_ROM = "avg_rom_deg";
    public static final String COL_NOTES = "notes";
    public static final String COL_CREATED_AT = "created_at";

    // Table 2: exercise_history
    public static final String TABLE_HISTORY = "exercise_history";
    public static final String COL_HIST_EXERCISE = "exercise_name";
    public static final String COL_HIST_SETS = "sets_completed";
    public static final String COL_HIST_REPS = "reps_completed";
    public static final String COL_HIST_ROM = "avg_rom_deg";
    public static final String COL_HIST_DATE = "completed_at";

    // Table 3: user_progress
    public static final String TABLE_PROGRESS = "user_progress";
    public static final String COL_PROG_METRIC = "metric_name";
    public static final String COL_PROG_VALUE = "metric_value";
    public static final String COL_PROG_UNIT = "unit";
    public static final String COL_PROG_DATE = "recorded_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createWorkouts = "CREATE TABLE " + TABLE_WORKOUTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_EXERCISE_NAME + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_SETS + " INTEGER NOT NULL, "
                + COL_REPS + " INTEGER NOT NULL, "
                + COL_DURATION + " INTEGER NOT NULL, "
                + COL_CALORIES + " INTEGER NOT NULL, "
                + COL_ROM + " REAL DEFAULT 0, "
                + COL_NOTES + " TEXT, "
                + COL_CREATED_AT + " TEXT NOT NULL"
                + ")";
        db.execSQL(createWorkouts);

        String createHistory = "CREATE TABLE " + TABLE_HISTORY + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_HIST_EXERCISE + " TEXT NOT NULL, "
                + COL_HIST_SETS + " INTEGER NOT NULL, "
                + COL_HIST_REPS + " INTEGER NOT NULL, "
                + COL_HIST_ROM + " REAL DEFAULT 0, "
                + COL_HIST_DATE + " TEXT NOT NULL"
                + ")";
        db.execSQL(createHistory);

        String createProgress = "CREATE TABLE " + TABLE_PROGRESS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PROG_METRIC + " TEXT NOT NULL, "
                + COL_PROG_VALUE + " REAL NOT NULL, "
                + COL_PROG_UNIT + " TEXT NOT NULL, "
                + COL_PROG_DATE + " TEXT NOT NULL"
                + ")";
        db.execSQL(createProgress);

        seedInitialData(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        String today = currentDateString();

        insertWorkoutInternal(db, "Morning Leg Control", "Bodyweight Squat", "Lower Body",
                3, 36, 18, 108, 72.5, "Paused at parallel for better knee tracking", today);
        insertWorkoutInternal(db, "Upper Push Baseline", "Strict Push-Up", "Push",
                3, 30, 14, 84, 68.0, "Kept hips level across all sets", today);
        insertWorkoutInternal(db, "Arm Hypertrophy Finisher", "Dumbbell Biceps Curl", "Pull",
                3, 32, 12, 72, 98.4, "Slow 2-second lowering phase", today);

        ContentValues prog1 = new ContentValues();
        prog1.put(COL_PROG_METRIC, "Body Weight");
        prog1.put(COL_PROG_VALUE, 72.0);
        prog1.put(COL_PROG_UNIT, "kg");
        prog1.put(COL_PROG_DATE, today);
        db.insert(TABLE_PROGRESS, null, prog1);

        ContentValues prog2 = new ContentValues();
        prog2.put(COL_PROG_METRIC, "Weekly Rep Target");
        prog2.put(COL_PROG_VALUE, 200.0);
        prog2.put(COL_PROG_UNIT, "reps");
        prog2.put(COL_PROG_DATE, today);
        db.insert(TABLE_PROGRESS, null, prog2);
    }

    private void insertWorkoutInternal(SQLiteDatabase db, String title, String exercise,
                                       String category, int sets, int reps, int durationMin,
                                       int calories, double avgRom, String notes, String date) {
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, title);
        cv.put(COL_EXERCISE_NAME, exercise);
        cv.put(COL_CATEGORY, category);
        cv.put(COL_SETS, sets);
        cv.put(COL_REPS, reps);
        cv.put(COL_DURATION, durationMin);
        cv.put(COL_CALORIES, calories);
        cv.put(COL_ROM, avgRom);
        cv.put(COL_NOTES, notes);
        cv.put(COL_CREATED_AT, date);
        db.insert(TABLE_WORKOUTS, null, cv);

        ContentValues hv = new ContentValues();
        hv.put(COL_HIST_EXERCISE, exercise);
        hv.put(COL_HIST_SETS, sets);
        hv.put(COL_HIST_REPS, reps);
        hv.put(COL_HIST_ROM, avgRom);
        hv.put(COL_HIST_DATE, date);
        db.insert(TABLE_HISTORY, null, hv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Preserve user workout and progress data during upgrades.
        // Add explicit, versioned ALTER TABLE migrations here when the schema changes;
        // never drop user tables as a generic upgrade strategy.
    }

    public long insertWorkout(String title, String exerciseName, String category,
                              int sets, int reps, int durationMin,
                              double avgRomDeg, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        String now = currentDateString();
        int estCalories = Math.max(10, durationMin * 6);
        long workoutId = -1L;

        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, title);
        cv.put(COL_EXERCISE_NAME, exerciseName);
        cv.put(COL_CATEGORY, category);
        cv.put(COL_SETS, sets);
        cv.put(COL_REPS, reps);
        cv.put(COL_DURATION, durationMin);
        cv.put(COL_CALORIES, estCalories);
        cv.put(COL_ROM, avgRomDeg);
        cv.put(COL_NOTES, notes);
        cv.put(COL_CREATED_AT, now);

        ContentValues hv = new ContentValues();
        hv.put(COL_HIST_EXERCISE, exerciseName);
        hv.put(COL_HIST_SETS, sets);
        hv.put(COL_HIST_REPS, reps);
        hv.put(COL_HIST_ROM, avgRomDeg);
        hv.put(COL_HIST_DATE, now);

        db.beginTransaction();
        try {
            workoutId = db.insert(TABLE_WORKOUTS, null, cv);
            if (workoutId < 0) return -1L;

            long historyId = db.insert(TABLE_HISTORY, null, hv);
            if (historyId < 0) return -1L;

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return workoutId;
    }

    public List<WorkoutRecord> getAllWorkouts() {
        List<WorkoutRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WORKOUTS + " ORDER BY " + COL_ID + " DESC", null);
        try {
            if (cursor.moveToFirst()) {
                do {
                    list.add(new WorkoutRecord(
                            cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_EXERCISE_NAME)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_SETS)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_REPS)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_DURATION)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_CALORIES)),
                            cursor.getDouble(cursor.getColumnIndexOrThrow(COL_ROM)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT))
                    ));
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    public boolean deleteWorkout(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_WORKOUTS, COL_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public int getTotalSessions() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WORKOUTS, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public int getTotalReps() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COALESCE(SUM(" + COL_REPS + "), 0) FROM " + TABLE_WORKOUTS, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public int getTotalCalories() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COALESCE(SUM(" + COL_CALORIES + "), 0) FROM " + TABLE_WORKOUTS, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public double getAverageRom() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COALESCE(AVG(" + COL_ROM + "), 0) FROM " + TABLE_WORKOUTS
                + " WHERE " + COL_ROM + " > 0", null);
        try {
            double avg = c.moveToFirst() ? c.getDouble(0) : 0;
            return Math.round(avg * 10.0) / 10.0;
        } finally {
            c.close();
        }
    }

    public int getHistoryCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_HISTORY, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public List<String> getRecentProgressEntries() {
        List<String> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_PROGRESS + " ORDER BY " + COL_ID + " DESC LIMIT 10", null);
        try {
            if (c.moveToFirst()) {
                do {
                    String name = c.getString(c.getColumnIndexOrThrow(COL_PROG_METRIC));
                    double val = c.getDouble(c.getColumnIndexOrThrow(COL_PROG_VALUE));
                    String unit = c.getString(c.getColumnIndexOrThrow(COL_PROG_UNIT));
                    String date = c.getString(c.getColumnIndexOrThrow(COL_PROG_DATE));
                    items.add(name + ": " + val + " " + unit + "  (" + date + ")");
                } while (c.moveToNext());
            }
        } finally {
            c.close();
        }
        return items;
    }

    public void insertProgressEntry(String metricName, double value, String unit) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PROG_METRIC, metricName);
        cv.put(COL_PROG_VALUE, value);
        cv.put(COL_PROG_UNIT, unit);
        cv.put(COL_PROG_DATE, currentDateString());
        db.insert(TABLE_PROGRESS, null, cv);
    }

    public static String currentDateString() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}
