package com.example.contact;

public class Person {
    public long id;
    public String name;
    public String dob;
    public String email;
    public String avatarUri;

    public Person(long id, String name, String dob, String email, String avatarUri) {
        this.id = id;
        this.name = name;
        this.dob = dob;
        this.email = email;
        this.avatarUri = avatarUri;
    }
}
