package com.cht.Task_Mgmt.dto;

import com.cht.Task_Mgmt.enums.UserRole;

public class AuthenticationResponse {
    private String jwt;
    private Long userId;
    private UserRole userRole;

    //getter and setter methods
    public String getJwt() {
        return jwt;
    }

    public void setJwt(String jwt) {
        this.jwt = jwt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }
}
