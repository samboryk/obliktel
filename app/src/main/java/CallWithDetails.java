package com.phone.app;

import androidx.room.Embedded;
import androidx.room.Relation;

public class CallWithDetails {

    @Embedded
    public Call call;

    @Relation(parentColumn = "subscriberId", entityColumn = "id")
    public Subscriber subscriber;

    @Relation(parentColumn = "cityId", entityColumn = "id")
    public City city;
}
