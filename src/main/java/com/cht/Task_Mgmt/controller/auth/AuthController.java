package com.cht.Task_Mgmt.controller.auth;

import com.cht.Task_Mgmt.dto.AuthenticationRequest;
import com.cht.Task_Mgmt.dto.AuthenticationResponse;
import com.cht.Task_Mgmt.dto.SignupRequest;
import com.cht.Task_Mgmt.dto.UserDto;
import com.cht.Task_Mgmt.entities.User;
import com.cht.Task_Mgmt.repositories.UserRepository;
import com.cht.Task_Mgmt.services.auth.AuthService;
import com.cht.Task_Mgmt.services.jwt.UserService;
import com.cht.Task_Mgmt.utils.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    //AuthService needed for both signup and login
    private final AuthService authService;

    //injecting user repository for database connection - for login
    private final UserRepository userRepository;
    //user service - for login
    private final UserService userService;

    //injecting JwtUtil class & AuthenticationManager - to check token for login
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    //all-args constructor
    public AuthController(AuthService authService, UserRepository userRepository,
                          UserService userService, JwtUtil jwtUtil,
                          AuthenticationManager authenticationManager) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }


    //Signup EMPLOYEE API method
    @PostMapping("/signup")
    //method to be call AuthServiceImpl class - to sign up a user
    public ResponseEntity<?> signupUser(@RequestBody SignupRequest signupRequest){
        //check if user email exists
        if(authService.hasUserWithEmail(signupRequest.getEmail())) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Email already exists!");
        }
        //create a new user
        UserDto createdUserDto = authService.signupUser(signupRequest);
        //check if the user is created
        if(createdUserDto== null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not created.");
        }
        //return created userDto
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUserDto);
    }

    @PostMapping("/login")
    //Login API method
    public AuthenticationResponse login(@RequestBody AuthenticationRequest authenticationRequest){
        try{
            //authenticate with user email and password
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    authenticationRequest.getEmail(),
                    authenticationRequest.getPassword()));
        }catch(BadCredentialsException e){
            throw new BadCredentialsException("Incorrect password or username! ");
        }
        //when correct user credentials are provided
        final UserDetails userDetails = userService.userDetailsService().loadUserByUsername(authenticationRequest.getEmail());
        //load user object from database
        Optional<User> optionalUser =  userRepository.findFirstByEmail(authenticationRequest.getEmail());
        //create token for user
        final String jwtToken = jwtUtil.generateToken(userDetails);
        //create authentication response to send back
        AuthenticationResponse authenticationResponse = new AuthenticationResponse();
        //set data in the response only if the user exists
        if(optionalUser.isPresent()){
            authenticationResponse.setJwt(jwtToken);
            authenticationResponse.setUserRole(optionalUser.get().getUserRole());
            authenticationResponse.setUserId(optionalUser.get().getId());
        }

        //return response
        return authenticationResponse;
    }
}
