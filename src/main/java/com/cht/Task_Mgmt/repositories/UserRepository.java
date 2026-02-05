package com.cht.Task_Mgmt.repositories;

import com.cht.Task_Mgmt.entities.User;
import com.cht.Task_Mgmt.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findFirstByEmail(String username);

   Optional<User> findByUserRole (UserRole userRole);
}
