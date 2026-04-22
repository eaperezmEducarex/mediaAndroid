package com.example.moviesandseries.data.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MediaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MediaEntity media);

    @Delete
    void delete(MediaEntity media);


    @Query("SELECT * FROM media_table WHERE is_pending = 1 AND userId = :userId")
    LiveData<List<MediaEntity>> getPendingMedia(String userId);

    @Query("SELECT * FROM media_table WHERE is_pending = 0 AND userId = :userId")
    LiveData<List<MediaEntity>> getFollowsMedia(String userId);
}