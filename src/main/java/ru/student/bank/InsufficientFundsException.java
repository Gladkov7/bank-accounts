package ru.student.bank;

/** Проверяемое исключение: операция превышает доступный остаток и кредитный лимит. */
public class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) { super(message); }
}
