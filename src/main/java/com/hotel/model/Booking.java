package com.hotel.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a booking transaction within the hotel.
 */
public class Booking {
    private final int id;
    private final Guest guest;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final long nights;
    
    private final BigDecimal nightlyRate;
    private final BigDecimal baseAmount;
    private final BigDecimal discount;
    private final BigDecimal tax;
    private final BigDecimal total;
    
    private BookingStatus status;
    private String paymentMethod;
    private String paymentStatus;

    public Booking(int id, Guest guest, Room room, LocalDate checkIn, LocalDate checkOut,
                   BigDecimal nightlyRate, BigDecimal taxRate, BigDecimal discountRateThreshold,
                   String paymentMethod, String paymentStatus) {
        this.id = id;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nightlyRate = nightlyRate.setScale(2, RoundingMode.HALF_UP);
        
        long calculatedNights = ChronoUnit.DAYS.between(checkIn, checkOut);
        this.nights = calculatedNights > 0 ? calculatedNights : 1;
        
        this.baseAmount = this.nightlyRate.multiply(new BigDecimal(this.nights)).setScale(2, RoundingMode.HALF_UP);
        
        // Stay discount rule: if staying more than 5 nights, apply 10% discount
        BigDecimal appliedDiscountRate = this.nights > 5 ? discountRateThreshold : BigDecimal.ZERO;
        this.discount = this.baseAmount.multiply(appliedDiscountRate).setScale(2, RoundingMode.HALF_UP);
        
        BigDecimal taxableAmount = this.baseAmount.subtract(this.discount);
        this.tax = taxableAmount.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        
        this.total = taxableAmount.add(this.tax).setScale(2, RoundingMode.HALF_UP);
        
        this.status = BookingStatus.RESERVED;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    // Full constructor for loading from file persistence
    public Booking(int id, Guest guest, Room room, LocalDate checkIn, LocalDate checkOut,
                   long nights, BigDecimal nightlyRate, BigDecimal baseAmount, BigDecimal discount,
                   BigDecimal tax, BigDecimal total, BookingStatus status,
                   String paymentMethod, String paymentStatus) {
        this.id = id;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.nightlyRate = nightlyRate;
        this.baseAmount = baseAmount;
        this.discount = discount;
        this.tax = tax;
        this.total = total;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public int getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public long getNights() {
        return nights;
    }

    public BigDecimal getNightlyRate() {
        return nightlyRate;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", guest=" + guest.getName() +
                ", room=" + room.getRoomNumber() +
                ", status=" + status +
                ", total=" + total +
                '}';
    }
}
