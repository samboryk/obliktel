package com.phone.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cities")
public class City {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public double dayRate;
    public double nightRate;

    public City() {}

    public City(String name, double dayRate, double nightRate) {
        this.name = name;
        this.dayRate = dayRate;
        this.nightRate = nightRate;
    }
}
