package com.phone.app;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CityDao {

    @Insert
    void insert(City c);

    @Update
    void update(City c);

    @Delete
    void delete(City c);

    @Query("SELECT * FROM cities ORDER BY name ASC")
    LiveData<List<City>> getAll();

    @Query("SELECT * FROM cities WHERE id = :id")
    City getById(long id);

    @Query("SELECT * FROM cities ORDER BY name ASC")
    List<City> getAllSync();
}
