package com.cht.Task_Mgmt.services.auth;

import com.cht.Task_Mgmt.dto.SignupRequest;
import com.cht.Task_Mgmt.dto.UserDto;
import com.cht.Task_Mgmt.entities.User;
import com.cht.Task_Mgmt.enums.UserRole;
import com.cht.Task_Mgmt.repositories.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    //method to create an Admin account - if not already exists in db
    public void createAdminAccount(){
        //find admin account if exists
         Optional<User> optionalUser = userRepository.findByUserRole(UserRole.ADMIN);
         //creating an admin account
        if(optionalUser.isEmpty()){
            //creating an admin account
            User user = new User();
            user.setEmail("admin@test.com");
            user.setName("admin");
            user.setPassword(new BCryptPasswordEncoder().encode("admin"));
            user.setUserRole(UserRole.ADMIN);
            //save to database
            userRepository.save(user);
            System.out.println("Admin account created successfully!");
        }else{
            System.out.println("Admin account already exists!");
        }
    }

    //creating a new user with EMPLOYEE user role
    @Override
    public UserDto signupUser(SignupRequest signupRequest) {
        User user = new User();
        user.setEmail(signupRequest.getEmail());
        user.setName(signupRequest.getName());
        user.setPassword(new BCryptPasswordEncoder().encode(signupRequest.getPassword()));
        user.setUserRole(UserRole.EMPLOYEE);
        //saving to database
        User createdUser = userRepository.save(user);
        //returning the user object created as UserDto
        return createdUser.getUserDto();
    }

    //to check if the user email exists
    @Override
    public boolean hasUserWithEmail(String email) {
        return userRepository.findFirstByEmail(email).isPresent();
    }
}
