package com.example.homerentalsystem.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.firebase.Timestamp;



public class RentHouse implements Parcelable {

    private String tittle;
    private String imageUrl;
    private String city;
    private String address;
    private String rent;
    private String period;
    private String description;
    private String numOfRooms;
    private String numOfBaths;
    private String name;
    private String contact;
    private String email;
    private Timestamp timeAdded;
    private String username;



    public RentHouse() {
    }



    public RentHouse(Parcel in) {
        this.tittle = ((String) in.readValue((String.class.getClassLoader())));
        this.imageUrl = ((String) in.readValue((String.class.getClassLoader())));
        this.city = ((String) in.readValue((String.class.getClassLoader())));
        this.address = ((String) in.readValue((String.class.getClassLoader())));
        this.rent = ((String) in.readValue((String.class.getClassLoader())));
        this.period = ((String) in.readValue((String.class.getClassLoader())));
        this.description = ((String) in.readValue((String.class.getClassLoader())));
        this.numOfRooms = ((String) in.readValue((String.class.getClassLoader())));
        this.numOfBaths =((String) in.readValue((String.class.getClassLoader())));
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.contact = ((String) in.readValue((String.class.getClassLoader())));
        this.email = ((String) in.readValue((String.class.getClassLoader())));
//        this.timeAdded = in.readParcelable(Timestamp.class.getClassLoader());
        this.username = ((String) in.readValue((String.class.getClassLoader())));
    }


    public static final Creator<RentHouse> CREATOR = new Creator<RentHouse>() {
        @Override
        public RentHouse createFromParcel(Parcel in) {
            return new RentHouse(in);
        }

        @Override
        public RentHouse[] newArray(int size) {
            return new RentHouse[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(tittle);
        dest.writeValue(imageUrl);
        dest.writeValue(city);
        dest.writeValue(address);
        dest.writeValue(rent);
        dest.writeValue(period);
        dest.writeValue(description);
        dest.writeValue(numOfRooms);
        dest.writeValue(numOfBaths);
        dest.writeValue(name);
        dest.writeValue(contact);
        dest.writeValue(email);
//        dest.writeParcelable(timeAdded, flags);
        dest.writeValue(username);
    }

    @Override
    public int describeContents() {
        return 0;
    }


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTittle() {
        return tittle;
    }

    public void setTittle(String tittle) {
        this.tittle = tittle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRent() {
        return rent;
    }

    public void setRent(String rent) {
        this.rent = rent;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNumOfRooms() {
        return numOfRooms;
    }

    public void setNumOfRooms(String numOfRooms) {
        this.numOfRooms = numOfRooms;
    }

    public String getNumOfBaths() {
        return numOfBaths;
    }

    public void setNumOfBaths(String numOfBaths) {
        this.numOfBaths = numOfBaths;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Timestamp getTimeAdded() {
        return timeAdded;
    }

    public void setTimeAdded(Timestamp timeAdded) {
        this.timeAdded = timeAdded;
    }
}
