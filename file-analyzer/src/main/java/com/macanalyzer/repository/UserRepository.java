package com.macanalyzer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.macanalyzer.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // English: This specific name allows Spring to auto-generate the SQL query.
    
    User findByUsername(String username);
}