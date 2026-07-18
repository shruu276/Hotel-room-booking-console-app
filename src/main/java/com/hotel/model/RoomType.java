package com.hotel.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Represents the type of a hotel room, including base rates and occupancy capacity.
 */
public enum RoomType {
    SINGLE("Single", new BigDecimal("2000.00"), new BigDecimal("1.0"), 1),
    DOUBLE("Double", new BigDecimal("2000.00"), new BigDecimal("1.5"), 2),
    DELUXE("Deluxe", new BigDecimal("2000.00"), new BigDecimal("2.2"), 3),
    SUITE("Suite",   new BigDecimal("2000.00"), new BigDecimal("3.5"), 4);

    private final String label;
    private final BigDecimal baseRate;
    private final BigDecimal multiplier;
    private final int maxCapacity;

    RoomType(String label, BigDecimal baseRate, BigDecimal multiplier, int maxCapacity) {
        this.label = label;
        this.baseRate = baseRate;
        this.multiplier = multiplier;
        this.maxCapacity = maxCapacity;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Calculates the final nightly rate for this room type.
     * Formula: baseRate * multiplier
     */
    public BigDecimal nightlyRate() {
        return baseRate.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return label;
    }
}
