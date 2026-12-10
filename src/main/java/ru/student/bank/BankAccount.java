package ru.student.bank;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Базовый банковский счёт. Суммы хранятся в целых копейках. */
public abstract class BankAccount implements AccountOperations {
    private final String accountNumber;
    private long balanceKopecks;
    private final List<Operation> operations = new ArrayList<>();

    protected BankAccount(String accountNumber, long initialBalanceKopecks) {
        this.accountNumber = Objects.requireNonNull(accountNumber, "accountNumber");
        if (accountNumber.isBlank()) throw new IllegalArgumentException("Номер счёта не может быть пустым");
        if (initialBalanceKopecks < 0) throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        this.balanceKopecks = initialBalanceKopecks;
    }

    /** Возвращает номер счёта. */
    public final String getAccountNumber() { return accountNumber; }

    /** Возвращает текущий остаток в копейках. */
    @Override public final long getBalanceKopecks() { return balanceKopecks; }

    /** Возвращает неизменяемую копию истории операций. */
    public final List<Operation> getOperations() { return List.copyOf(operations); }

    /** Пополняет счёт на положительную сумму. */
    @Override public void deposit(long amountKopecks, LocalDate date) {
        validateAmount(amountKopecks);
        Objects.requireNonNull(date, "date");
        balanceKopecks = Math.addExact(balanceKopecks, amountKopecks);
        addOperation(new Operation(date, amountKopecks, OperationType.DEPOSIT, "Пополнение"));
    }

    /** Снимает средства; конкретный тип счёта определяет доступный лимит. */
    @Override public abstract void withdraw(long amountKopecks, LocalDate date) throws InsufficientFundsException;

    /** Переводит средства на другой счёт. */
    public final void transferTo(BankAccount target, long amountKopecks, LocalDate date) throws InsufficientFundsException {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(date, "date");
        if (target == this) throw new IllegalArgumentException("Нельзя переводить деньги на тот же счёт");
        validateAmount(amountKopecks);
        ensureCanWithdraw(amountKopecks, date);
        withdraw(amountKopecks, date);
        target.deposit(amountKopecks, date);
        replaceLastDescription("Перевод на " + target.accountNumber);
        target.replaceLastDescription("Перевод со счёта " + accountNumber);
    }

    /** Выписка по операциям за период включительно. */
    @Override public final List<Operation> statement(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (to.isBefore(from)) throw new IllegalArgumentException("Конец периода раньше начала");
        return operations.stream().filter(o -> !o.date().isBefore(from) && !o.date().isAfter(to)).toList();
    }

    /** Рассчитывает остаток непосредственно перед началом периода. */
    public final long openingBalance(LocalDate from) {
        Objects.requireNonNull(from, "from");
        long result = balanceKopecks;
        for (int i = operations.size() - 1; i >= 0; i--) {
            Operation op = operations.get(i);
            if (!op.date().isBefore(from)) result = reverse(result, op);
        }
        return result;
    }

    /** Рассчитывает остаток на конец периода. */
    public final long closingBalance(LocalDate from, LocalDate to) {
        long result = openingBalance(from);
        for (Operation op : statement(from, to)) result = apply(result, op);
        return result;
    }

    protected abstract void ensureCanWithdraw(long amountKopecks, LocalDate date) throws InsufficientFundsException;
    protected final void setBalance(long value) { balanceKopecks = value; }
    protected final void addOperation(Operation operation) { operations.add(operation); }
    protected static void validateAmount(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть положительной");
    }
    private void replaceLastDescription(String description) {
        Operation old = operations.remove(operations.size() - 1);
        operations.add(new Operation(old.date(), old.amountKopecks(), old.type(), description));
    }
    private static long apply(long balance, Operation op) {
        return switch (op.type()) {
            case DEPOSIT, TRANSFER_IN, INTEREST -> Math.addExact(balance, op.amountKopecks());
            case WITHDRAWAL, TRANSFER_OUT, EARLY_CLOSE -> balance - op.amountKopecks();
        };
    }
    private static long reverse(long balance, Operation op) {
        return switch (op.type()) {
            case DEPOSIT, TRANSFER_IN, INTEREST -> balance - op.amountKopecks();
            case WITHDRAWAL, TRANSFER_OUT, EARLY_CLOSE -> Math.addExact(balance, op.amountKopecks());
        };
    }
}
