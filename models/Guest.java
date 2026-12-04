package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Guest {
    private final String GUEST_ID;
    private String fullName;
    private String contactNumber;
    private final List<Reservation> RESERVATIONS = new ArrayList<>();

    public Guest(String guestId, String fullName, String contactNumber) {
        if (guestId == null || guestId.isBlank()) throw new IllegalArgumentException("Guest ID is required.");
        this.GUEST_ID = guestId;
        setFullName(fullName);
        setContactNumber(contactNumber);
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Guest name is required.");
        this.fullName = fullName.trim();
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber == null || !contactNumber.trim().matches("[0-9+() -]{7,20}"))
            throw new IllegalArgumentException("Enter a valid contact number (7-20 characters).");
        this.contactNumber = contactNumber.trim();
    }

    public void addReservation(Reservation reservation) {
        if (reservation != null && !RESERVATIONS.contains(reservation)) RESERVATIONS.add(reservation);
    }

    public void removeReservation(Reservation reservation) { 
        RESERVATIONS.remove(reservation); 
    }
    
    public List<Reservation> getReservations() { 
        return Collections.unmodifiableList(RESERVATIONS); 
    }

    public String getGuestId() { 
        return GUEST_ID; 
    }

    public String getFullName() { 
        return fullName; 
    }

    public String getContactNumber() { 
        return contactNumber; 
    }
}
