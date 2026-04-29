package com.phone.app;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "calls",
    foreignKeys = {
        @ForeignKey(entity = Subscriber.class, parentColumns = "id", childColumns = "subscriberId", onDelete = ForeignKey.CASCADE),
        @ForeignKey(entity = City.class, parentColumns = "id", childColumns = "cityId", onDelete = ForeignKey.CASCADE)
    }
)
public class Call {

    public static final String DAY = "День";
    public static final String NIGHT = "Ніч";

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long subscriberId;
    public long cityId;
    public String date;
    public int minutes;
    public String timeOfDay;

    public Call() {}

    public Call(long subscriberId, long cityId, String date, int minutes, String timeOfDay) {
        this.subscriberId = subscriberId;
        this.cityId = cityId;
        this.date = date;
        this.minutes = minutes;
        this.timeOfDay = timeOfDay;
    }

    public double getCost(double dayRate, double nightRate) {
        if (DAY.equals(timeOfDay)) {
            return minutes * dayRate;
        }
        return minutes * nightRate;
    }
}
