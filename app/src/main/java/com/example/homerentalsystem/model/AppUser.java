package com.example.homerentalsystem.model;

public class AppUser {

    private String username;
    private String uid;
    private String role;

    public AppUser() {
    }

    public AppUser(String username, String uid, String role) {
        this.username = username;
        this.uid = uid;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    private static AppUser instance;
    //following singleton Design pattern


    public static AppUser getInstance(){

        if (instance == null){
            instance = new AppUser();
        }
        return instance;
    }

}
