package com.personal.expense_api;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.personal.expense_api.model.Category;
import com.personal.expense_api.model.Expense;
import com.personal.expense_api.model.User;
import com.personal.expense_api.repository.CategoryRepository;
import com.personal.expense_api.repository.ExpenseRepository;
import com.personal.expense_api.repository.UserRepository;

@SpringBootTest
@Transactional
class ExpensePersistenceTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Test
    void shouldSaveUserAndExpenseWithSeededCategory() {
        User user = new User("Test User", "test+1@example.com", "password123");
        user = userRepository.save(user);

        Category category = categoryRepository.findByName("Food")
            .orElseThrow(() -> new IllegalStateException("Default category Food not found"));

        Expense expense = new Expense(
            "Lunch",
            new BigDecimal("12.50"),
            LocalDate.now(),
            "Office lunch",
            user,
            category
        );

        expense = expenseRepository.save(expense);

        assertThat(user.getId()).isNotNull();
        assertThat(expense.getId()).isNotNull();
        assertThat(expense.getUser().getId()).isEqualTo(user.getId());
        assertThat(expense.getCategory().getId()).isEqualTo(category.getId());
        assertThat(expenseRepository.findById(expense.getId())).isPresent();
    }
}