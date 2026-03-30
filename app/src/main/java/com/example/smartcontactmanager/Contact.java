package com.example.smartcontactmanager;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "contacts_table", indices = {@Index(value = {"phone"}, unique = true)})
public class Contact {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String phone;

    public Contact(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }
}