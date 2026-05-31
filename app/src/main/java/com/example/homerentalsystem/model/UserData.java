package com.example.homerentalsystem.model;

public class UserData {

    private String username;
    private String name;
    private String gender;
    private String dateOfBirth;
    private String contact;
    private String address;

    public UserData() {

    }

    public UserData(String username, String name, String gender, String dateOfBirth, String contact, String address) {
        this.username = username;
        this.name = name;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.contact = contact;
        this.address = address;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    private static UserData instance;

    public static UserData getInstance(){

        if (instance == null){

            instance = new UserData();
        }
        return  instance;
    }
}
