package managers;

import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import models.*;
import utils.InputValidator;

public class Hotel {
    private String hotelName;
    private LinkedList<StandardRoom> rooms = new LinkedList<>();
    private ActivityHistory activityHistory = new ActivityHistory();

    public Hotel(String hotelName) {
        if (hotelName == null || hotelName.isBlank()) throw new IllegalArgumentException("Hotel name is required.");
        this.hotelName = hotelName;
    }

    public String getHotelName() { 
        return hotelName; 
    }

    public ActivityHistory getActivityHistory() { 
        return activityHistory; 
    }

    public List<StandardRoom> getRooms() { 
        return java.util.Collections.unmodifiableList(rooms); 
    }

    public StandardRoom findRoom(int roomNumber) {
        for (StandardRoom room : rooms) if (room.getRoomNumber() == roomNumber) return room;
        return null;
    }

    public void addRoom(StandardRoom room) {
        if (room == null) throw new IllegalArgumentException("Room is required.");
        if (findRoom(room.getRoomNumber()) != null) throw new IllegalArgumentException("Room number already exists.");
        rooms.add(room);
    }

    public void displayRooms() {
        System.out.printf("%-8s %-12s %-7s %-15s %-9s %-6s %-6s %s%n",
                "ROOM", "TYPE", "FLOOR", "PRICE/NIGHT", "STATUS", "PAX", "BEDS", "DETAILS");
        for (StandardRoom room : rooms) System.out.println(room.getRoomDetails());
    }

    public void runRoomMenu(Scanner scanner, ReservationManager reservationManager,
                            ActivityHistory activityHistory) {
        System.out.println("--- ROOM MANAGEMENT ---");
        System.out.println("[1] Add room [2] View rooms [3] Update floor [4] Update price [5] Change active status");
        System.out.println("[6] Delete room [0] Back");
        int choice = InputValidator.readInt(scanner, "Choice: ");
        switch (choice) {
            case 1 -> addRoom(scanner, activityHistory);
            case 2 -> displayRooms();
            case 3 -> updateRoom(scanner, activityHistory);
            case 4 -> updateRoomPrice(scanner, activityHistory);
            case 5 -> changeRoomStatus(scanner, reservationManager, activityHistory);
            case 6 -> deleteRoom(scanner, reservationManager, activityHistory);
            case 0 -> { }
            default -> System.out.println("Invalid room menu choice.");
        }
    }

    public void addRoom(Scanner scanner, ActivityHistory history) {
        int number = InputValidator.readInt(scanner, "Room number: ");
        if (findRoom(number) != null) {
            System.out.println("Operation could not be completed: Room number already exists.");
            return;
        }
        int floor = InputValidator.readInt(scanner, "Floor: ");
        System.out.println("Room type: [1] Standard [2] Deluxe [3] Suite");
        int type = InputValidator.readInt(scanner, "Choose type: ");
        double price = InputValidator.readPositiveDouble(scanner, "Price per night (PHP): ");
        int capacity = InputValidator.readInt(scanner, "Maximum guests (pax): ");
        int beds = InputValidator.readInt(scanner, "Number of beds: ");
        StandardRoom room = switch (type) {
            case 1 -> new StandardRoom(price, number, floor, true, "Standard", beds, capacity);
            case 2 -> new DeluxeRoom(price, number, floor, true, "Deluxe", beds, capacity, false);
            case 3 -> new SuiteRoom(price, number, floor, true, "Suite", beds, capacity, false, "", "");
            default -> throw new IllegalArgumentException("Invalid room type.");
        };
        addRoom(room);
        history.recordActivity("Added " + room.getRoomType() + " room " + number);
        System.out.println("Room added successfully.");
    }

    public void updateRoom(Scanner scanner, ActivityHistory history) {
        int number = InputValidator.readInt(scanner, "Room number: ");
        StandardRoom room = findRoom(number);
        if (room == null) { System.out.println("Room not found."); return; }
        room.setFloor(InputValidator.readInt(scanner, "New floor: "));
        history.recordActivity("Updated floor of room " + number);
        System.out.println("Room floor updated.");
    }

    public void updateRoomPrice(Scanner scanner, ActivityHistory history) {
        int number = InputValidator.readInt(scanner, "Room number: ");
        StandardRoom room = findRoom(number);
        if (room == null) { System.out.println("Room not found."); return; }
        System.out.printf("Room %d | %s | Current price: PHP %.2f/night%n",
                number, room.getRoomType(), room.calculatePrice());
        double newPrice = InputValidator.readPositiveDouble(scanner, "New price (PHP): ");
        room.setPrice(newPrice);
        history.recordActivity("Updated price of room " + number + " to PHP " + String.format("%.2f", newPrice));
        System.out.printf("Price updated. New rate: PHP %.2f/night%n", room.calculatePrice());
    }

    public void changeRoomStatus(Scanner scanner, ReservationManager manager, ActivityHistory history) {
        int number = InputValidator.readInt(scanner, "Room number: ");
        StandardRoom room = findRoom(number);
        if (room == null) { System.out.println("Room not found."); return; }
        System.out.println("Current status: " + (room.isActive() ? "Active" : "Inactive"));
        boolean activate = InputValidator.readYesNo(scanner, "Set this room to Active?");
        if (!activate && manager.hasActiveReservationForRoom(number)) {
            System.out.println("Cannot deactivate: room has an active reservation.");
            return;
        }
        room.setActive(activate);
        history.recordActivity("Changed room " + number + " status to " + (activate ? "Active" : "Inactive"));
        System.out.println("Room status updated.");
    }

    public void deleteRoom(Scanner scanner, ReservationManager manager, ActivityHistory history) {
        int number = InputValidator.readInt(scanner, "Room number to delete: ");
        if (manager.hasAnyReservationForRoom(number)) {
            System.out.println("Cannot delete a room with reservation history. Mark it inactive instead.");
            return;
        }
        if (deleteRoom(number)) {
            history.recordActivity("Deleted room " + number);
            System.out.println("Room deleted.");
        } else System.out.println("Room not found.");
    }

    public boolean deleteRoom(int number) {
        StandardRoom room = findRoom(number);
        return room != null && rooms.remove(room);
    }

    public List<StandardRoom> listRooms() { 
        return getRooms(); 
    }
}
