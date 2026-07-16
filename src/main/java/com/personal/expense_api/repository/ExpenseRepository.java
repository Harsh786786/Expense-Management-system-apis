package com.personal.expense_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.personal.expense_api.model.Expense;


public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
}
