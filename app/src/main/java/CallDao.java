package com.phone.app;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CallDao {

    @Insert
    void insert(Call c);

    @Update
    void update(Call c);

    @Delete
    void delete(Call c);

    @Transaction
    @Query("SELECT * FROM calls ORDER BY date DESC")
    LiveData<List<CallWithDetails>> getAllWithDetails();

    @Query("SELECT * FROM calls WHERE id = :id")
    Call getById(long id);

    @Transaction
    @Query("SELECT * FROM calls WHERE id = :id")
    CallWithDetails getByIdWithDetails(long id);
}
