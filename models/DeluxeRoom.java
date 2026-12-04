package models;

public class DeluxeRoom extends StandardRoom {
    private boolean balconyAccess;

    public DeluxeRoom(int roomNumber, int floor, String roomType, Boolean balconyAccess) {
        this(1500, roomNumber, floor, true, roomType, 2, 4, balconyAccess != null && balconyAccess);
    }
    
    public DeluxeRoom(int roomNumber, int floor, String roomType, Boolean balconyAccess, int bedCount) {
        this(1500, roomNumber, floor, true, roomType, bedCount, Math.max(2, bedCount * 2),
                balconyAccess != null && balconyAccess);
    }

    public DeluxeRoom(int roomNumber, int floor, String roomType, Boolean balconyAccess,
                      int bedCount, int basePrice) {
        this(basePrice, roomNumber, floor, true, roomType, bedCount, Math.max(2, bedCount * 2),
                balconyAccess != null && balconyAccess);
    }
    
    public DeluxeRoom(double price, int roomNumber, int floor, boolean active, String roomType,
                      int bedCount, int maxGuests, boolean balconyAccess) {
        super(price, roomNumber, floor, active, roomType, bedCount, maxGuests);
        this.balconyAccess = balconyAccess;
    }

    public Boolean getBalconyAccess() { 
        return balconyAccess; 
    }

    public void setBalconyAccess(Boolean balconyAccess) { 
        this.balconyAccess = Boolean.TRUE.equals(balconyAccess); 
    }

    @Override public String getRoomDetails() {
        return super.getRoomDetails() + String.format(" Balcony: %s", balconyAccess ? "Yes" : "No");
    }
}
