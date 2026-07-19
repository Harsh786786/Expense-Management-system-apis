package com.personal.expense_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.personal.expense_api.model.Expense;


public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUserId(Long userId); 
}
