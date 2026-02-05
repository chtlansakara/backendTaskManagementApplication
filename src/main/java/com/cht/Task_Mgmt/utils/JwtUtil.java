package com.cht.Task_Mgmt.utils;

import com.cht.Task_Mgmt.entities.User;
import com.cht.Task_Mgmt.repositories.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Component
public class JwtUtil {
    //inject with User repository - to find user by id - to find the logged user
    private UserRepository userRepository;

    public JwtUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    //    JWT related code ----------------------------------------------------------
//= "4261656C64756E67548A4261656C64756E67548A4261656C64756E67548A"
    //the secret string
    @Value("${jwt.secret}")
    private String jwtSecret;

    //public method to get a token for the user
    public String generateToken(UserDetails userDetails){
        return generateToken(new HashMap<>(), userDetails);
    }

    //private method to generate token for the user
    private String generateToken(Map<String, Object> extraClaims, UserDetails userDetails){
        return Jwts.builder().setClaims(extraClaims).setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+1000*60*60*24))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    //method called by above method to generate a token
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(this.jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    //checking token validity
    public boolean isTokenValid(String token, UserDetails userDetails){
        final String userName =  extractUserName(token);
        return (userName.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    public String extractUserName(String token){
        return extractClaim(token, Claims::getSubject);
    }

    private boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token){
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims,T> claimsResolvers){
        final Claims claims = extractAllClaims(token);
        return claimsResolvers.apply(claims);
    }

    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
    }

    //  End of JWT related code ----------------------------------------------------------


    //method to get logged in User object
    public User getLoggedInUser(){
       Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
       if(authentication != null && authentication.isAuthenticated()){
           User user = (User) authentication.getPrincipal();
           //finding the user from database using the id
           Optional<User> optionalUser = userRepository.findById(user.getId());
           //return the User object OR null - if the user is not found in the database
           return optionalUser.orElse(null);
       }

       //return null if no user is logged in
        return null;
    }
}
