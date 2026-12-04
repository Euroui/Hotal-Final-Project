package models;

/** One room and its guest allocation within a multi-room reservation. */
public class RoomBooking {
    private StandardRoom room;
    private int guestCount;
    private double agreedPricePerNight;

    public RoomBooking(StandardRoom room, int guestCount) {
        if (room == null) throw new IllegalArgumentException("Room is required.");
        if (guestCount <= 0 || guestCount > room.getMaxGuests())
            throw new IllegalArgumentException("Guest count must be between 1 and the room capacity.");
        this.room = room;
        this.guestCount = guestCount;
        this.agreedPricePerNight = room.calculatePrice();
    }
    
    public StandardRoom getRoom() { 
        return room; 
    }

    public int getGuestCount() { 
        return guestCount; 
    }

    public double getAgreedPricePerNight() { 
        return agreedPricePerNight; 
    }

    public double calculateTotal(long nights) { 
        return agreedPricePerNight * nights; 
    }
}
