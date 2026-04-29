package com.phone.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "subscribers")
public class Subscriber {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String phone;
    public String ipn;
    public String address;

    public Subscriber() {}

    public Subscriber(String phone, String ipn, String address) {
        this.phone = phone;
        this.ipn = ipn;
        this.address = address;
    }
}
