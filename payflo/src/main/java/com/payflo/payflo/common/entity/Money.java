package com.payflo.payflo.common.entity;

import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Embeddable
@Getter
@EqualsAndHashCode
public class Money {
    private int amountUnits;
    private String currency;
    
    public Money() {
    }
    
    public Money(int amountUnits, String currency) {
        this.amountUnits = amountUnits;
        this.currency = currency;
    }
    
    public Money of(int amountUnits, String currency) {
        return new Money(amountUnits, currency);
    }
    
    public Money inr() {
        return new Money(this.amountUnits, "INR");
    }
    
    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot add Money with different currencies");
        }
        return new Money(this.amountUnits + other.amountUnits, this.currency);
    }
    
    public Money subtract(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot subtract Money with different currencies");
        }
        return new Money(this.amountUnits - other.amountUnits, this.currency);
    }
}
