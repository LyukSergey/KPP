package com.ua.model;

import java.math.BigDecimal;

/**
 * Модель транзакції для порівняння підходу Java 7 та Stream API (Частина 1).
 */
public class Transaction {

    public static final int GROCERY = 1;
    public static final int ELECTRONICS = 2;

    private final int id;
    private final int type;
    private final BigDecimal value;

    public Transaction(int id, int type, BigDecimal value) {
        this.id = id;
        this.type = type;
        this.value = value;
    }

    public int getId() {
        return id;
    }

    public int getType() {
        return type;
    }

    public BigDecimal getValue() {
        return value;
    }

    @Override
    public String toString() {
        return "Transaction(id=" + id + ", type=" + type + ", value=" + value + ")";
    }
}
