package ru.student.bank;

import java.time.LocalDate;
import java.util.Objects;

/** Неизменяемая запись об одной операции. Сумма всегда положительная и выражена в копейках. */
public record Operation(LocalDate date, long amountKopecks, OperationType type, String description) {
    public Operation {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
        if (amountKopecks <= 0) throw new IllegalArgumentException("Сумма операции должна быть положительной");
    }
}
