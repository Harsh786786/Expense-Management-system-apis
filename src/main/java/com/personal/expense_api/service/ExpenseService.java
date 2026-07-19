package com.personal.expense_api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.personal.expense_api.exception.ResourceNotFoundException;
import com.personal.expense_api.exception.UnauthorizedActionException;
import com.personal.expense_api.model.Category;
import com.personal.expense_api.model.Expense;
import com.personal.expense_api.model.User;
import com.personal.expense_api.payload.ExpenseRequest;
import com.personal.expense_api.payload.ExpenseResponse;
import com.personal.expense_api.payload.ExpenseSummaryResponse;
import com.personal.expense_api.repository.CategoryRepository;
import com.personal.expense_api.repository.ExpenseRepository;
import com.personal.expense_api.repository.UserRepository;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ExpenseService(ExpenseRepository expenseRepository,
                           CategoryRepository categoryRepository,
                           UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public ExpenseResponse createExpense(ExpenseRequest request, String userEmail) {
        User user = getUserByEmail(userEmail);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        Expense expense = new Expense(
                request.getTitle(),
                request.getAmount(),
                request.getExpenseDate(),
                request.getDescription(),
                user,
                category
        );

        Expense saved = expenseRepository.save(expense);
        return new ExpenseResponse(saved);
    }

    public List<ExpenseResponse> getAllExpenses(String userEmail) {
        User user = getUserByEmail(userEmail);
        return expenseRepository.findByUserId(user.getId())
                .stream()
                .map(ExpenseResponse::new)
                .collect(Collectors.toList());
    }

    public ExpenseResponse getExpenseById(Long expenseId, String userEmail) {
        Expense expense = getOwnedExpense(expenseId, userEmail);
        return new ExpenseResponse(expense);
    }

    public ExpenseResponse updateExpense(Long expenseId, ExpenseRequest request, String userEmail) {
        Expense expense = getOwnedExpense(expenseId, userEmail);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        expense.setCategory(category);

        Expense updated = expenseRepository.save(expense);
        return new ExpenseResponse(updated);
    }

    public void deleteExpense(Long expenseId, String userEmail) {
        Expense expense = getOwnedExpense(expenseId, userEmail);
        expenseRepository.delete(expense);
    }

    public ExpenseSummaryResponse getMonthlySummary(int month, int year, String userEmail) {
        User user = getUserByEmail(userEmail);
        
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        List<Expense> expenses = expenseRepository.findByUserIdAndExpenseDateBetween(
            user.getId(), startDate, endDate);
        
        BigDecimal total = expenses.stream()
            .map(Expense::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return new ExpenseSummaryResponse(total.doubleValue(), month, year);
    }

    private Expense getOwnedExpense(Long expenseId, String userEmail) {
        User user = getUserByEmail(userEmail);
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + expenseId));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("You are not allowed to access this expense");
        }

        return expense;
    }



    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}