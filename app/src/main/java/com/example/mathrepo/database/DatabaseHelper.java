package com.example.mathrepo.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "mathrepo.db";
    private static final int DATABASE_VERSION = 3;

    private final Context context;

    public DatabaseHelper(Context context) {
        this(context, DATABASE_NAME);
    }

    // A null name lets instrumented tests create an isolated in-memory database.
    DatabaseHelper(Context context, String databaseName) {
        super(context.getApplicationContext(), databaseName, null, DATABASE_VERSION);
        this.context = context.getApplicationContext();
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQLiteOpenHelper wraps onCreate in a transaction.
        runSqlAsset(db, "database/schema.sql");
        runSqlAsset(db, "database/seed.sql");
        runSqlAsset(db, "database/practice.sql");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        int version = oldVersion;
        if (version == 1 && newVersion >= 2) {
            runSqlAsset(db, "database/migrate_v1_to_v2.sql");
            version = 2;
        }
        if (version == 2 && newVersion >= 3) {
            runSqlAsset(db, "database/practice.sql");
            version = 3;
        }
        if (version != newVersion) {
            throw new SQLiteException("No migration from " + oldVersion + " to " + newVersion);
        }
    }

    private void runSqlAsset(SQLiteDatabase db, String path) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open(path), StandardCharsets.UTF_8))) {
            StringBuilder statement = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                statement.append(line).append('\n');
                // Bundled SQL puts the terminating semicolon at the end of a line.
                if (trimmed.endsWith(";")) {
                    db.execSQL(statement.toString());
                    statement.setLength(0);
                }
            }
            if (statement.length() != 0) {
                throw new SQLiteException("Unterminated statement in " + path);
            }
        } catch (IOException e) {
            SQLiteException failure = new SQLiteException("Cannot read " + path);
            failure.initCause(e);
            throw failure;
        }
    }
}
