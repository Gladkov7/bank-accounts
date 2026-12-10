package ru.student.bank;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BankAccountTest {
    private final LocalDate d = LocalDate.of(2026, 1, 10);

    @Test void depositIncreasesBalance() { var a = new DebitAccount("1", 100); a.deposit(50, d); assertEquals(150, a.getBalanceKopecks()); }
    @Test void withdrawDecreasesBalance() throws Exception { var a = new DebitAccount("2", 100); a.withdraw(40, d); assertEquals(60, a.getBalanceKopecks()); }
    @Test void debitCannotOverdraw() { var a = new DebitAccount("3", 100); assertThrows(InsufficientFundsException.class, () -> a.withdraw(101, d)); }
    @Test void zeroDepositRejected() { var a = new DebitAccount("4", 100); assertThrows(IllegalArgumentException.class, () -> a.deposit(0, d)); }
    @Test void negativeWithdrawalRejected() { var a = new DebitAccount("5", 100); assertThrows(IllegalArgumentException.class, () -> a.withdraw(-1, d)); }
    @Test void creditCanUseLimit() throws Exception { var a = new CreditAccount("6", 100, 200); a.withdraw(250, d); assertEquals(-150, a.getBalanceKopecks()); }
    @Test void creditLimitCannotBeExceeded() { var a = new CreditAccount("7", 100, 200); assertThrows(InsufficientFundsException.class, () -> a.withdraw(301, d)); }
    @Test void transferChangesBothBalances() throws Exception { var a = new DebitAccount("8", 500); var b = new DebitAccount("9", 100); a.transferTo(b, 200, d); assertEquals(300, a.getBalanceKopecks()); assertEquals(300, b.getBalanceKopecks()); }
    @Test void transferToSelfRejected() { var a = new DebitAccount("10", 500); assertThrows(IllegalArgumentException.class, () -> a.transferTo(a, 100, d)); }
    @Test void transferInsufficientFundsDoesNotChangeTarget() { var a = new DebitAccount("11", 50); var b = new DebitAccount("12", 20); assertThrows(InsufficientFundsException.class, () -> a.transferTo(b, 100, d)); assertEquals(20, b.getBalanceKopecks()); }
    @Test void statementFiltersInclusiveDates() { var a = new DebitAccount("13", 0); a.deposit(10, d); a.deposit(20, d.plusDays(2)); List<Operation> s = a.statement(d, d); assertEquals(1, s.size()); }
    @Test void statementRejectsReversedRange() { var a = new DebitAccount("14", 0); assertThrows(IllegalArgumentException.class, () -> a.statement(d.plusDays(1), d)); }
    @Test void operationRecordRejectsNonPositiveAmount() { assertThrows(IllegalArgumentException.class, () -> new Operation(d, 0, OperationType.DEPOSIT, "x")); }
    @Test void operationRecordEqualityAndHashCodeContract() { var x = new Operation(d, 10, OperationType.DEPOSIT, "test"); var y = new Operation(d, 10, OperationType.DEPOSIT, "test"); assertEquals(x, y); assertEquals(x.hashCode(), y.hashCode()); }
    @Test void returnedOperationsAreImmutable() { var a = new DebitAccount("15", 0); a.deposit(10, d); assertThrows(UnsupportedOperationException.class, () -> a.getOperations().clear()); }
    @Test void depositDoesNotAllowWithdrawal() { var a = new DepositAccount("16", 10_000, d.plusDays(90), 1000); assertThrows(UnsupportedAccountOperationException.class, () -> a.withdraw(1, d)); }
    @Test void depositInterestUsesActualDays() { var a = new DepositAccount("17", 365_000, d.plusDays(365), 1000); assertEquals(36_500, a.accrueInterest(d, d.plusDays(365))); }
    @Test void earlyCloseReturnsPrincipalAndZeroesBalance() { var a = new DepositAccount("18", 10_000, d.plusDays(90), 1000); assertEquals(10_000, a.closeEarly(d.plusDays(10))); assertEquals(0, a.getBalanceKopecks()); }
    @Test void earlyClosePreventsFurtherInterest() { var a = new DepositAccount("19", 10_000, d.plusDays(90), 1000); a.closeEarly(d.plusDays(1)); assertThrows(UnsupportedAccountOperationException.class, () -> a.accrueInterest(d, d.plusDays(2))); }
    @Test void invalidInitialBalanceRejected() { assertThrows(IllegalArgumentException.class, () -> new DebitAccount("20", -1)); }
}
