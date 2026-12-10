package ru.student.bank;

import java.time.LocalDate;

/** Кредитный счёт с разрешённым отрицательным остатком в пределах лимита. */
public final class CreditAccount extends BankAccount {
    private final long creditLimitKopecks;
    public CreditAccount(String number, long initialBalanceKopecks, long creditLimitKopecks) {
        super(number, initialBalanceKopecks);
        if (creditLimitKopecks < 0) throw new IllegalArgumentException("Кредитный лимит не может быть отрицательным");
        this.creditLimitKopecks = creditLimitKopecks;
    }
    /** Возвращает кредитный лимит в копейках. */
    public long getCreditLimitKopecks() { return creditLimitKopecks; }

    @Override public void withdraw(long amountKopecks, LocalDate date) throws InsufficientFundsException {
        validateAmount(amountKopecks); ensureCanWithdraw(amountKopecks, date);
        setBalance(getBalanceKopecks() - amountKopecks);
        addOperation(new Operation(date, amountKopecks, OperationType.WITHDRAWAL, "Снятие"));
    }
    @Override protected void ensureCanWithdraw(long amount, LocalDate date) throws InsufficientFundsException {
        if (amount > getBalanceKopecks() + creditLimitKopecks)
            throw new InsufficientFundsException("Превышен кредитный лимит счёта " + getAccountNumber());
    }
}
