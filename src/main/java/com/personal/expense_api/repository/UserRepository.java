package com.personal.expense_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.personal.expense_api.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    
}
