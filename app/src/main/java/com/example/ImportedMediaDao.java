package com.example;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ImportedMediaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ImportedMedia media);

    @Update
    void update(ImportedMedia media);

    @Delete
    void delete(ImportedMedia media);

    @Query("SELECT * FROM imported_media ORDER BY dateImported DESC")
    LiveData<List<ImportedMedia>> getAllMedia();

    @Query("SELECT * FROM imported_media WHERE isFavorite = 1 ORDER BY dateImported DESC")
    LiveData<List<ImportedMedia>> getFavorites();

    @Query("SELECT * FROM imported_media WHERE isEdited = 1 ORDER BY lastEdited DESC LIMIT 10")
    LiveData<List<ImportedMedia>> getRecentEdits();

    @Query("SELECT * FROM imported_media WHERE id = :id")
    ImportedMedia getById(int id);
}
