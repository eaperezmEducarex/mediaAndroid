package com.example.moviesandseries.data.room;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "media_table")
public class MediaEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "tmdb_id")
    public int tmdbId;

    public String title;
    public String posterPath;
    public String mediaType;

    @ColumnInfo(name = "is_pending")
    public boolean isPending;

    public String dateWatched;
    public float userRating;

    @ColumnInfo(typeAffinity = ColumnInfo.BLOB)
    public byte[] userImage;

    public String userId;

    public MediaEntity() {
    }

    public MediaEntity(int tmdbId, String title, String posterPath, String mediaType,
                       boolean isPending, String dateWatched, float userRating,
                       byte[] userImage, String userId) {
        this.tmdbId = tmdbId;
        this.title = title;
        this.posterPath = posterPath;
        this.mediaType = mediaType;
        this.isPending = isPending;
        this.dateWatched = dateWatched;
        this.userRating = userRating;
        this.userImage = userImage;
        this.userId = userId;
    }
}