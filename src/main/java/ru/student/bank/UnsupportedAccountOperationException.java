package ru.student.bank;

/** Непроверяемое исключение для операции, запрещённой правилами конкретного типа счёта. */
public class UnsupportedAccountOperationException extends RuntimeException {
    public UnsupportedAccountOperationException(String message) { super(message); }
}
