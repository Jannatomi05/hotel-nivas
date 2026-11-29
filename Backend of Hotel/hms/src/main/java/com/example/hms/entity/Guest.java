package com.example.hms.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "guest")
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "guest_id")
    private Integer guestId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 25)
    private String phone;

    @Column(length = 120)
    private String email;

    @Column(length = 255)
    private String address;

    @Column(length = 60)
    private String nationality;

    @Column(name = "id_number", nullable = false, unique = true, length = 80)
    private String idNumber;

    // Constructors
    public Guest() {}

    public Guest(String name, String phone, String email, String address, String nationality, String idNumber) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.nationality = nationality;
        this.idNumber = idNumber;
    }

    // Getters and Setters
    public Integer getGuestId() { return guestId; }
    public void setGuestId(Integer guestId) { this.guestId = guestId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }
}