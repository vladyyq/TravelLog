package com.example.travellog.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class TravelDatabase(context: Context) : SQLiteOpenHelper(context, "travel_log.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE trips (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "destination TEXT NOT NULL, " +
                "start_date TEXT NOT NULL, " +
                "end_date TEXT NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE memories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "trip_id INTEGER NOT NULL, " +
                "memory_date TEXT NOT NULL, " +
                "note TEXT NOT NULL, " +
                "photo_path TEXT, " +
                "location TEXT, " +
                "FOREIGN KEY(trip_id) REFERENCES trips(id) ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX memories_date_index ON memories(memory_date)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    fun insertTrip(trip: Trip): Long {
        val values = ContentValues().apply {
            put("title", trip.title)
            put("destination", trip.destination)
            put("start_date", trip.startDate)
            put("end_date", trip.endDate)
        }
        return writableDatabase.insertOrThrow("trips", null, values)
    }

    fun getTrips(): List<Trip> {
        val result = mutableListOf<Trip>()
        readableDatabase.query(
            "trips",
            arrayOf("id", "title", "destination", "start_date", "end_date"),
            null,
            null,
            null,
            null,
            "start_date DESC, id DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Trip(
                        id = cursor.getLong(0),
                        title = cursor.getString(1),
                        destination = cursor.getString(2),
                        startDate = cursor.getString(3),
                        endDate = cursor.getString(4)
                    )
                )
            }
        }
        return result
    }

    fun getTrip(id: Long): Trip? {
        readableDatabase.query(
            "trips",
            arrayOf("id", "title", "destination", "start_date", "end_date"),
            "id = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return Trip(
                id = cursor.getLong(0),
                title = cursor.getString(1),
                destination = cursor.getString(2),
                startDate = cursor.getString(3),
                endDate = cursor.getString(4)
            )
        }
    }

    fun insertMemory(memory: MemoryRecord): Long {
        val values = ContentValues().apply {
            put("trip_id", memory.tripId)
            put("memory_date", memory.date)
            put("note", memory.note)
            put("photo_path", memory.photoPath)
            put("location", memory.location)
        }
        return writableDatabase.insertOrThrow("memories", null, values)
    }

    fun getMemoriesForTrip(tripId: Long): List<MemoryRecord> = getMemories(
        "WHERE memories.trip_id = ?",
        arrayOf(tripId.toString())
    )

    fun getAllMemories(): List<MemoryRecord> = getMemories("", emptyArray())

    private fun getMemories(selection: String, selectionArgs: Array<String>): List<MemoryRecord> {
        val result = mutableListOf<MemoryRecord>()
        val sql = "SELECT memories.id, memories.trip_id, trips.title, memories.memory_date, " +
            "memories.note, memories.photo_path, memories.location " +
            "FROM memories INNER JOIN trips ON trips.id = memories.trip_id " +
            "$selection ORDER BY memories.memory_date DESC, memories.id DESC"
        readableDatabase.rawQuery(sql, selectionArgs).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    MemoryRecord(
                        id = cursor.getLong(0),
                        tripId = cursor.getLong(1),
                        tripTitle = cursor.getString(2),
                        date = cursor.getString(3),
                        note = cursor.getString(4),
                        photoPath = cursor.getString(5),
                        location = cursor.getString(6)
                    )
                )
            }
        }
        return result
    }
}
