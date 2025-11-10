package com.bank.fdsimulator.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public enum Currency {
    USD("USD", "$", 2, "US Dollar"),
    INR("INR", "₹", 2, "Indian Rupee"),
    KWD("KWD", "د.ك", 3, "Kuwaiti Dinar"),
    JPY("JPY", "¥", 0, "Japanese Yen");
    
    private final String code;
    private final String symbol;
    private final int decimalPlaces;
    private final String description;
    
    Currency(String code, String symbol, int decimalPlaces, String description) {
        this.code = code;
        this.symbol = symbol;
        this.decimalPlaces = decimalPlaces;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public int getDecimalPlaces() {
        return decimalPlaces;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Format a BigDecimal amount according to this currency's decimal places
     */
    public BigDecimal formatAmount(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO.setScale(decimalPlaces, RoundingMode.HALF_UP);
        }
        return amount.setScale(decimalPlaces, RoundingMode.HALF_UP);
    }
    
    public static Currency fromCode(String code) {
        if (code == null) {
            return USD; // Default to USD
        }
        for (Currency currency : values()) {
            if (currency.code.equalsIgnoreCase(code)) {
                return currency;
            }
        }
        // Default to USD if code not found
        return USD;
    }
}
