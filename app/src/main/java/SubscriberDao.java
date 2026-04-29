package com.phone.app;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SubscriberDao {

    @Insert
    void insert(Subscriber s);

    @Update
    void update(Subscriber s);

    @Delete
    void delete(Subscriber s);

    @Query("SELECT * FROM subscribers ORDER BY phone ASC")
    LiveData<List<Subscriber>> getAll();

    @Query("SELECT * FROM subscribers WHERE id = :id")
    Subscriber getById(long id);

    @Query("SELECT * FROM subscribers ORDER BY phone ASC")
    List<Subscriber> getAllSync();
}
