package models;

public class SuiteRoom extends DeluxeRoom {
    private String extraRoom1;
    private String extraRoom2;

    public SuiteRoom(int roomNumber, int floor, int bedCount, Boolean balconyAccess,
                     String roomType, int basePrice, String extraRoom1) {
        this(basePrice, roomNumber, floor, true, roomType, bedCount, Math.max(3, bedCount * 3),
                balconyAccess, extraRoom1, "");
    }

    public SuiteRoom(int roomNumber, int floor, String roomType, Boolean balconyAccess,
                     int bedCount, int basePrice, String extraRoom1, String extraRoom2) {
        this(basePrice, roomNumber, floor, true, roomType, bedCount, Math.max(3, bedCount * 3),
                balconyAccess, extraRoom1, extraRoom2);
    }

    public SuiteRoom(double price, int roomNumber, int floor, boolean active, String roomType,
                     int bedCount, int maxGuests, Boolean balconyAccess, String extraRoom1, String extraRoom2) {
        super(price, roomNumber, floor, active, roomType, bedCount, maxGuests,
                Boolean.TRUE.equals(balconyAccess));
        this.extraRoom1 = extraRoom1 == null ? "" : extraRoom1.trim();
        this.extraRoom2 = extraRoom2 == null ? "" : extraRoom2.trim();
    }

    @Override public String getRoomDetails() {
        return super.getRoomDetails() + String.format(" Extra rooms: %s / %s",
                extraRoom1.isEmpty() ? "N/A" : extraRoom1, extraRoom2.isEmpty() ? "N/A" : extraRoom2);
    }
}
