package com.carpool.carpool.dto.user;

public class ProfileResponse {

    private final String fullName;
    private final String email;
    private final String phone;
    private final String memberSince;
    private final boolean active;

    public ProfileResponse(String fullName, String email, String phone, String memberSince, boolean active) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.memberSince = memberSince;
        this.active = active;
    }

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getMemberSince() { return memberSince; }
    public boolean isActive() { return active; }
}