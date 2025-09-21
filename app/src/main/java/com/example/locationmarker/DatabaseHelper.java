package com.example.locationmarker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


//Class extended for handling SQLite
public class DatabaseHelper extends SQLiteOpenHelper {
    //Declared database and table variables
    public static final String DATA_BASENAME = "location.db";
    public static final String TABLE_NAME = "location_table";
    //Declared variables for each column in the table
    public static final String COL_1 = "ID";
    public static final String COL_2 = "LONGITUDE";
    public static final String COL_3 = "LATITUDE";
    public static final String COL_4 = "NAME";
    public static final String COL_5 = "NOTES";

    //Constructor creates the database when called
    public DatabaseHelper(Context context) {
        super(context, DATA_BASENAME, null, 1);

    }

    //Method creates the table and its columns inside the database when called
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table " + TABLE_NAME + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, LONGITUDE TEXT, LATITUDE TEXT, NAME TEXT, NOTES TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);

    }

    //Method inserts data into the table
    public boolean insertData(String longitude, String latitude, String name, String notes){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, longitude);
        contentValues.put(COL_3, latitude);
        contentValues.put(COL_4, name);
        contentValues.put(COL_5, notes);
        long result = db.insert(TABLE_NAME, null, contentValues);

        //Checks if the values are inserted into the table
        if(result == -1)
            return false;
        else
            return true;
    }

    //Method retrieves data
    public Cursor getAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor result = db.rawQuery("select * from " + TABLE_NAME, null);
        return result;

    }

    //Method updates a record
    public boolean updateData(String id, String name, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_1, id);
        contentValues.put(COL_4, name);
        contentValues.put(COL_5, notes);
        db.update(TABLE_NAME, contentValues, "ID = ?", new String[] { id });
        return true;

    }

    //Method deletes location records
    public Integer deleteData(String id){
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NAME, "ID = ?", new String[] {id} );
    }

    //Method deletes all location records from the database
    public void deleteAllData(){
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, null, null);
    }
}
