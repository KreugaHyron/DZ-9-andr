package com.example.dz_9_andr.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "shopping_list.db";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_LISTS = "Lists";
    public static final String COLUMN_LIST_ID = "_id";
    public static final String COLUMN_LIST_NAME = "name";
    public static final String COLUMN_LIST_DATE = "date";
    public static final String COLUMN_LIST_DESCRIPTION = "description";

    public static final String TABLE_TYPE = "Type";
    public static final String COLUMN_TYPE_ID = "_id";
    public static final String COLUMN_TYPE_LABEL = "label";
    public static final String COLUMN_TYPE_RULE = "rule";

    public static final String TABLE_PRODUCT = "Product";
    public static final String COLUMN_PRODUCT_ID = "_id";
    public static final String COLUMN_PRODUCT_NAME = "name";
    public static final String COLUMN_PRODUCT_COUNT = "count";
    public static final String COLUMN_PRODUCT_LIST_ID = "list_id";
    public static final String COLUMN_PRODUCT_CHECKED = "checked";
    public static final String COLUMN_PRODUCT_COUNT_TYPE = "count_type";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createListsTable = "CREATE TABLE " + TABLE_LISTS + " (" +
                COLUMN_LIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_LIST_NAME + " TEXT NOT NULL, " +
                COLUMN_LIST_DATE + " INTEGER NOT NULL, " +
                COLUMN_LIST_DESCRIPTION + " TEXT)";

        String createTypeTable = "CREATE TABLE " + TABLE_TYPE + " (" +
                COLUMN_TYPE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TYPE_LABEL + " TEXT NOT NULL, " +
                COLUMN_TYPE_RULE + " TEXT NOT NULL)";

        String createProductTable = "CREATE TABLE " + TABLE_PRODUCT + " (" +
                COLUMN_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
                COLUMN_PRODUCT_COUNT + " REAL NOT NULL, " +
                COLUMN_PRODUCT_LIST_ID + " INTEGER NOT NULL, " +
                COLUMN_PRODUCT_CHECKED + " INTEGER NOT NULL, " +
                COLUMN_PRODUCT_COUNT_TYPE + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_PRODUCT_LIST_ID + ") REFERENCES " + TABLE_LISTS + "(" + COLUMN_LIST_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COLUMN_PRODUCT_COUNT_TYPE + ") REFERENCES " + TABLE_TYPE + "(" + COLUMN_TYPE_ID + "))";

        db.execSQL(createListsTable);
        db.execSQL(createTypeTable);
        db.execSQL(createProductTable);
        db.execSQL("INSERT INTO " + TABLE_TYPE + " (label, rule) VALUES ('шт', 'int')");
        db.execSQL("INSERT INTO " + TABLE_TYPE + " (label, rule) VALUES ('кг', 'float')");
        db.execSQL("INSERT INTO " + TABLE_TYPE + " (label, rule) VALUES ('л', 'float')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TYPE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LISTS);
        onCreate(db);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    public long insertList(String name, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LIST_NAME, name);
        values.put(COLUMN_LIST_DESCRIPTION, description);
        values.put(COLUMN_LIST_DATE, System.currentTimeMillis() / 1000);
        return db.insert(TABLE_LISTS, null, values);
    }

    public List<ShoppingList> getAllLists() {
        List<ShoppingList> lists = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT l.*, " +
                "(SELECT COUNT(*) FROM " + TABLE_PRODUCT + " p WHERE p." + COLUMN_PRODUCT_LIST_ID + " = l." + COLUMN_LIST_ID + ") as total, " +
                "(SELECT COUNT(*) FROM " + TABLE_PRODUCT + " p WHERE p." + COLUMN_PRODUCT_LIST_ID + " = l." + COLUMN_LIST_ID + " AND p." + COLUMN_PRODUCT_CHECKED + " = 1) as bought " +
                "FROM " + TABLE_LISTS + " l ORDER BY l." + COLUMN_LIST_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                ShoppingList list = new ShoppingList(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LIST_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LIST_NAME)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_LIST_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LIST_DESCRIPTION))
                );
                list.setTotalItems(cursor.getInt(cursor.getColumnIndexOrThrow("total")));
                list.setBoughtItems(cursor.getInt(cursor.getColumnIndexOrThrow("bought")));
                lists.add(list);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lists;
    }

    public void deleteList(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_LISTS, COLUMN_LIST_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public long insertProduct(String name, double count, int listId, int countType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_NAME, name);
        values.put(COLUMN_PRODUCT_COUNT, count);
        values.put(COLUMN_PRODUCT_LIST_ID, listId);
        values.put(COLUMN_PRODUCT_CHECKED, 0);
        values.put(COLUMN_PRODUCT_COUNT_TYPE, countType);
        return db.insert(TABLE_PRODUCT, null, values);
    }

    public void updateProduct(int id, String name, double count, int countType, boolean checked) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_NAME, name);
        values.put(COLUMN_PRODUCT_COUNT, count);
        values.put(COLUMN_PRODUCT_COUNT_TYPE, countType);
        values.put(COLUMN_PRODUCT_CHECKED, checked ? 1 : 0);
        db.update(TABLE_PRODUCT, values, COLUMN_PRODUCT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void updateProductChecked(int id, boolean checked) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_CHECKED, checked ? 1 : 0);
        db.update(TABLE_PRODUCT, values, COLUMN_PRODUCT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCT, COLUMN_PRODUCT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public List<Product> getProductsForList(int listId) {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCT, null, COLUMN_PRODUCT_LIST_ID + " = ?",
                new String[]{String.valueOf(listId)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                products.add(new Product(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_COUNT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_LIST_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_CHECKED)) == 1,
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_COUNT_TYPE))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    public List<String> getUniqueProductNames() {
        List<String> names = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(true, TABLE_PRODUCT, new String[]{COLUMN_PRODUCT_NAME},
                null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                names.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return names;
    }
    
    public String getTypeLabel(int typeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TYPE, new String[]{COLUMN_TYPE_LABEL}, COLUMN_TYPE_ID + " = ?",
                new String[]{String.valueOf(typeId)}, null, null, null);
        String label = "";
        if (cursor.moveToFirst()) {
            label = cursor.getString(0);
        }
        cursor.close();
        return label;
    }
}
