# План пяти осмысленных коммитов

Выполните команды по очереди, добавляя только указанные части на каждом этапе.

1. `git add pom.xml README.md` — `chore: создать Maven-проект и описать требования`
2. `git add src/main/java/ru/student/bank/OperationType.java src/main/java/ru/student/bank/Operation.java src/main/java/ru/student/bank/AccountOperations.java src/main/java/ru/student/bank/InsufficientFundsException.java src/main/java/ru/student/bank/UnsupportedAccountOperationException.java src/main/java/ru/student/bank/BankAccount.java` — `feat: добавить базовую модель счёта и операции`
3. `git add src/main/java/ru/student/bank/DebitAccount.java src/main/java/ru/student/bank/CreditAccount.java src/main/java/ru/student/bank/DepositAccount.java` — `feat: реализовать типы счетов и правила снятия`
4. `git add src/main/java/ru/student/bank/Main.java` — `feat: добавить консольную демонстрацию`
5. `git add src/test GIT_COMMITS.md` — `test: покрыть модель граничными сценариями JUnit 5`

Коммиты должны быть созданы в ходе реальной работы над проектом; не выдавайте задним числом фиктивную историю за коммиты, сделанные в течение срока выполнения.
