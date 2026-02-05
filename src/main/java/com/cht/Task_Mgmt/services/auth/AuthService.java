package com.cht.Task_Mgmt.services.auth;

import com.cht.Task_Mgmt.dto.SignupRequest;
import com.cht.Task_Mgmt.dto.UserDto;

public interface AuthService {

    //method to create new user of EMPLOYEE TYPE
    UserDto signupUser(SignupRequest signupRequest);

    //method to check if the user email already exists
    boolean hasUserWithEmail(String email);

}
