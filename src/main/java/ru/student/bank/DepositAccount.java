package ru.student.bank;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Депозит без снятия до даты окончания; проценты рассчитываются по ACT/365. */
public final class DepositAccount extends BankAccount {
    private final LocalDate endDate;
    private final int annualRateBasisPoints;
    private boolean closedEarly;

    public DepositAccount(String number, long principalKopecks, LocalDate endDate, int annualRateBasisPoints) {
        super(number, principalKopecks);
        this.endDate = Objects.requireNonNull(endDate, "endDate");
        if (annualRateBasisPoints < 0) throw new IllegalArgumentException("Ставка не может быть отрицательной");
        this.annualRateBasisPoints = annualRateBasisPoints;
    }
    /** Возвращает дату окончания депозита. */
    public LocalDate getEndDate() { return endDate; }

    @Override public void withdraw(long amountKopecks, LocalDate date) {
        throw new UnsupportedAccountOperationException("Снятие с депозита до закрытия запрещено");
    }
    @Override protected void ensureCanWithdraw(long amount, LocalDate date) {
        throw new UnsupportedAccountOperationException("Перевод с депозита запрещён");
    }

    /** Начисляет простые проценты за фактическое число дней хранения до даты окончания. */
    public long accrueInterest(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from); Objects.requireNonNull(to);
        if (closedEarly) throw new UnsupportedAccountOperationException("Досрочно закрытый депозит не приносит проценты");
        if (to.isBefore(from) || to.isAfter(endDate)) throw new IllegalArgumentException("Некорректный период начисления");
        long days = ChronoUnit.DAYS.between(from, to);
        long interest = Math.round((double) getBalanceKopecks() * annualRateBasisPoints / 10_000.0 * days / 365.0);
        if (interest > 0) {
            setBalance(Math.addExact(getBalanceKopecks(), interest));
            addOperation(new Operation(to, interest, OperationType.INTEREST, "Начисление процентов за " + days + " дней"));
        }
        return interest;
    }

    /** Закрывает депозит досрочно; проценты не выплачиваются. */
    public long closeEarly(LocalDate date) {
        Objects.requireNonNull(date);
        if (!date.isBefore(endDate)) throw new IllegalArgumentException("Это не досрочное закрытие");
        if (closedEarly) throw new UnsupportedAccountOperationException("Депозит уже закрыт");
        closedEarly = true;
        long returned = getBalanceKopecks();
        addOperation(new Operation(date, returned, OperationType.EARLY_CLOSE, "Досрочное закрытие без процентов"));
        setBalance(0);
        return returned;
    }
}
