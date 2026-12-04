package models;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Reservation {
    private String reservationId;
    private Guest guest;
    private List<RoomBooking> roomBookings = new ArrayList<>();
    private List<Payment> payments = new ArrayList<>();
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String status = "Confirmed";

    public Reservation(String reservationId, Guest guest, LocalDate checkInDate, LocalDate checkOutDate) {
        if (reservationId == null || reservationId.isBlank()) throw new IllegalArgumentException("Reservation ID is required.");
        if (guest == null) throw new IllegalArgumentException("Guest is required.");
        this.reservationId = reservationId;
        this.guest = guest;
        setDates(checkInDate, checkOutDate);
        guest.addReservation(this);
    }

    public void addRoom(StandardRoom room, int guestCount) {
        if (room == null) throw new IllegalArgumentException("Room is required.");
        for (RoomBooking booking : roomBookings) {
            if (booking.getRoom().getRoomNumber() == room.getRoomNumber())
                throw new IllegalArgumentException("A room cannot be selected twice.");
        }
        roomBookings.add(new RoomBooking(room, guestCount));
    }

    public String getReservationId() { 
        return reservationId; 
    
    }
    public Guest getGuest() { 
        return guest; 
    }

    public List<RoomBooking> getRoomBookings() { 
        return Collections.unmodifiableList(roomBookings); 
    }

    public List<Payment> getPayments() { 
        return Collections.unmodifiableList(payments); 
    }

    public StandardRoom getRoom() { 
        return roomBookings.isEmpty() ? null : roomBookings.get(0).getRoom(); 
    }

    public boolean hasPoolAccess() { 
        return getRoom() instanceof DeluxeRoom; 
    }

    public void setRoom(StandardRoom room) {
        roomBookings.clear();
        addRoom(room, 1);
    }

    public LocalDate getCheckInDate() { 
        return checkInDate; 
    }

    public LocalDate getCheckOutDate() { 
        return checkOutDate; 
    }

    public void setDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn))
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        this.checkInDate = checkIn;
        this.checkOutDate = checkOut;
    }

    public String getStatus() { 
        return status; 
    }

    public void setStatus(String status) {
        if (status == null || status.isBlank()) throw new IllegalArgumentException("Status is required.");
        this.status = status;
    }

    /** Compatibility method: returns the most recent payment, if any. */
    public Payment getPayment() { 
        return payments.isEmpty() ? null : payments.get(payments.size() - 1); 
    }

    public void setPayment(Payment payment) {
        if (payment == null) return;
        if (payment.getAmount() > getBalance() + 0.009)
            throw new IllegalArgumentException("Payment cannot exceed the remaining balance.");
        payments.add(payment);
    }

    public long getNights() { 
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate); 
    }

    public double calculateTotal() {
        return roomBookings.stream().mapToDouble(b -> b.calculateTotal(getNights())).sum();
    }

    public double getAmountPaid() { 
        return payments.stream().mapToDouble(Payment::getAmount).sum(); 
    }

    public double getBalance() { 
        return Math.max(0, calculateTotal() - getAmountPaid()); 
    }

    public String getPaymentStatus() {
        if (getAmountPaid() <= 0) return "Unpaid";
        if (getBalance() <= 0.009) return "Fully Paid";
        return "Partially Paid";
    }

    public String getRoomNumbers() {
        StringBuilder result = new StringBuilder();
        for (RoomBooking booking : roomBookings) {
            if (result.length() > 0) result.append(", ");
            result.append(booking.getRoom().getRoomNumber()).append(" (").append(booking.getGuestCount()).append(" pax)");
        }
        return result.toString();
    }

    public String display() {
        return String.format("%-7s %-18s %-22s %-11s %-11s %-13s %-12s PHP %.2f",
                reservationId, guest.getFullName(), getRoomNumbers(), checkInDate, checkOutDate,
                status, getPaymentStatus(), calculateTotal());
    }
}
