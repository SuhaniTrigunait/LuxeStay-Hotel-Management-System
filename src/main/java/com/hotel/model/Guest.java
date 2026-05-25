package com.hotel.model;

public class Guest {
    private String guestId;
    private String name;
    private String email;
    private String phone;
    private String idType;
    private String idProof;
    private String address;
    private String nationality;

    public Guest() {}

    public Guest(String guestId, String name, String email, String phone,
                 String idType, String idProof, String address, String nationality) {
        this.guestId = guestId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.idType = idType;
        this.idProof = idProof;
        this.address = address;
        this.nationality = nationality;
    }

    public String getGuestId() { return guestId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }

    public String getIdProof() { return idProof; }
    public void setIdProof(String idProof) { this.idProof = idProof; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    @Override
    public String toString() { return name + " (" + guestId + ")"; }
}