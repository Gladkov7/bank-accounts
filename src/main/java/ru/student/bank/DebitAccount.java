package ru.student.bank;

import java.time.LocalDate;

/** Дебетовый счёт: нельзя снять больше текущего остатка. */
public final class DebitAccount extends BankAccount {
    public DebitAccount(String number, long initialBalanceKopecks) { super(number, initialBalanceKopecks); }

    @Override public void withdraw(long amountKopecks, LocalDate date) throws InsufficientFundsException {
        validateAmount(amountKopecks);
        ensureCanWithdraw(amountKopecks, date);
        setBalance(getBalanceKopecks() - amountKopecks);
        addOperation(new Operation(date, amountKopecks, OperationType.WITHDRAWAL, "Снятие"));
    }

    @Override protected void ensureCanWithdraw(long amount, LocalDate date) throws InsufficientFundsException {
        if (amount > getBalanceKopecks()) throw new InsufficientFundsException("Недостаточно средств на дебетовом счёте " + getAccountNumber());
    }
}
