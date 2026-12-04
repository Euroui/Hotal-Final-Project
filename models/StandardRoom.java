package models;

public class StandardRoom implements Priceable {
    private double pricePerNight;
    private int roomNumber;
    private int floor;
    private boolean active;
    private String roomType;
    private int bedCount;
    private int maxGuests;

    public StandardRoom(double price, int roomNumber, int floor, boolean active, String roomType, int bedCount) {
        this(price, roomNumber, floor, active, roomType, bedCount, Math.max(1, bedCount * 2));
    }

    public StandardRoom(double price, int roomNumber, int floor, boolean active,
                        String roomType, int bedCount, int maxGuests) {
        if (roomNumber <= 0 || floor <= 0 || bedCount <= 0 || maxGuests <= 0 || price <= 0
                || roomType == null || roomType.isBlank()) {
            throw new IllegalArgumentException("Room details, capacity, and price must be valid and positive.");
        }
        this.pricePerNight = price;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.active = active;
        this.roomType = roomType.trim();
        this.bedCount = bedCount;
        this.maxGuests = maxGuests;
    }


    public void setFloor(int floor) {
        if (floor <= 0) throw new IllegalArgumentException("Floor must be positive.");
        this.floor = floor;
    }

    

    public void setMaxGuests(int maxGuests) {
        if (maxGuests <= 0) throw new IllegalArgumentException("Maximum guests must be positive.");
        this.maxGuests = maxGuests;
    }

    
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Price must be greater than zero.");
        this.pricePerNight = price;
    }

    @Override public double calculatePrice() { 
        return pricePerNight; 
    }

    public String getRoomDetails() {
        return String.format("%-8d %-12s %-7d PHP %-9.2f %-9s %-6d %-6d",
                roomNumber, roomType, floor, calculatePrice(), active ? "Active" : "Inactive",
                maxGuests, bedCount);
    }

    public boolean isActive() { 
        return active; 
    }

    public void setActive(boolean active) { 
        this.active = active; 
    }

    public String getRoomType() { 
        return roomType; 
    }

    public int getBedCount() { 
        return bedCount; 
    }

    public int getMaxGuests() { 
        return maxGuests; 
    }
    
    public double getPrice() { 
        return pricePerNight; 
    }

    public int getRoomNumber() { 
        return roomNumber; 
    }

    public int getFloor() { 
        return floor; 
    }
}
