package ru.student.bank;

import java.time.LocalDate;
import java.util.List;

/** Общий контракт операций банковского счёта. */
public interface AccountOperations {
    void deposit(long amountKopecks, LocalDate date);
    void withdraw(long amountKopecks, LocalDate date) throws InsufficientFundsException;
    long getBalanceKopecks();
    List<Operation> statement(LocalDate from, LocalDate to);
}
