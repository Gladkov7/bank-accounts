
package ru.student.bank;

import java.time.LocalDate;

/**
 * Консольная демонстрация работы банковских счетов.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {

        LocalDate today = LocalDate.now();

        // Создаём три вида банковских счетов
        BankAccount debit = new DebitAccount(
                "40817810000000000001", 100_000
        );

        BankAccount credit = new CreditAccount(
                "40817810000000000002", 20_000, 50_000
        );

        DepositAccount deposit = new DepositAccount(
                "40817810000000000003",
                200_000,
                today.plusMonths(3),
                800
        );

        System.out.println("===== БАНКОВСКАЯ СИСТЕМА =====");

        // Пополнение
        System.out.println("\n1. Пополнение дебетового счёта");
        debit.deposit(50_000, today);
        System.out.println("Баланс: " + debit.getBalanceKopecks() + " коп.");

        // Снятие и перевод
        System.out.println("\n2. Снятие и перевод");

        try {
            debit.withdraw(10_000, today);
            System.out.println("Снятие выполнено");

            debit.transferTo(credit, 25_000, today);
            System.out.println("Перевод выполнен");

            debit.withdraw(999_999, today);

        } catch (InsufficientFundsException e) {
            System.out.println("Недостаточно средств: " + e.getMessage());
        }

        // Проверка запрещённой операции
        System.out.println("\n3. Проверка депозитного счёта");

        try {
            deposit.withdraw(1_000, today);

        } catch (UnsupportedAccountOperationException e) {
            System.out.println("Операция запрещена: " + e.getMessage());
        }

        // Начисление процентов
        System.out.println("\n4. Начисление процентов");

        long interest = deposit.accrueInterest(
                today,
                today.plusDays(30)
        );

        System.out.println("Начислено процентов: " + interest + " коп.");

        // Выписка
        System.out.println("\n5. Выписка по дебетовому счёту");

        debit.statement(
                today.minusDays(1),
                today.plusDays(1)
        ).forEach(System.out::println);

        // Остатки
        System.out.println("\n6. Остатки по счёту");

        System.out.println(
                "На начало периода: "
                        + debit.openingBalance(today) + " коп."
        );

        System.out.println(
                "На конец периода: "
                        + debit.closingBalance(today, today) + " коп."
        );

        // Информация обо всех счетах
        System.out.println("\n7. Информация обо всех счетах");

        BankAccount[] accounts = {debit, credit, deposit};

        for (BankAccount account : accounts) {
            System.out.println("-------------------------");

            System.out.println(
                    "Тип: " + account.getClass().getSimpleName()
            );

            System.out.println(
                    "Номер: " + account.getAccountNumber()
            );

            System.out.println(
                    "Баланс: " + account.getBalanceKopecks() + " коп."
            );

            System.out.println(
                    "Количество операций: "
                            + account.getOperations().size()
            );
        }

        // Досрочное закрытие депозита
        System.out.println("\n8. Досрочное закрытие депозита");

        long returned = deposit.closeEarly(today.plusDays(40));

        System.out.println(
                "Возвращено: " + returned + " коп."
        );

        System.out.println(
                "Остаток депозита: "
                        + deposit.getBalanceKopecks() + " коп."
        );

        System.out.println("\n===== ПРОГРАММА ЗАВЕРШЕНА =====");
    }
}
