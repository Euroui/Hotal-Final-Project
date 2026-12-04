package managers;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import models.*;
import utils.InputValidator;

public class ReservationManager {
    private static final double DEFAULT_DOWNPAYMENT_RATE = 0.30;
    private final LinkedList<Reservation> RESERVATIONS = new LinkedList<>();
    private final List<Guest> GUESTS = new ArrayList<>();
    private int nextId = 1;
    private int nextGuestId = 1;
    private int nextPaymentId = 1;
    private double downpaymentRate = DEFAULT_DOWNPAYMENT_RATE;

    public List<Reservation> getReservations() { 
        return Collections.unmodifiableList(RESERVATIONS); 
    }

    public void printMenu() {
        System.out.println("==============================================");
        System.out.println(" HOTEL RESERVATION AND ROOM MANAGEMENT SYSTEM");
        System.out.println("==============================================");
        System.out.println("[1] Room Management");
        System.out.println("[2] Reservation Management");
        System.out.println("[3] Check Room Availability");
        System.out.println("[4] Check-in / Check-out");
        System.out.println("[5] Waiting List");
        System.out.println("[6] Sort Reservations");
        System.out.println("[7] Activity History");
        System.out.println("[8] Reports");
        System.out.println("[0] Exit");
    }

    public void runMenu(Scanner scanner, Hotel hotel, WaitingList waitingList, ActivityHistory history) {
        System.out.println("--- RESERVATION MANAGEMENT ---");
        System.out.println("[1] Create reservation [2] View reservations [3] Update reservation [4] Cancel reservation");
        System.out.println("[0] Back");
        int choice = InputValidator.readInt(scanner, "Choice: ");
        switch (choice) {
            case 1 -> createReservation(scanner, hotel, waitingList, history);
            case 2 -> displayReservations();
            case 3 -> updateReservation(scanner, hotel, history);
            case 4 -> cancelReservation(scanner, history);
            case 0 -> { }
            default -> System.out.println("Invalid reservation menu choice.");
        }
    }

    public void configureDownpaymentRate(Scanner scanner) {
        System.out.printf("Current downpayment rate: %.0f%%%n", downpaymentRate * 100);
        double percentage = InputValidator.readPositiveDouble(scanner, "New downpayment percentage (1-100): ");
        if (percentage > 100) {
            System.out.println("Percentage cannot exceed 100%. Rate unchanged.");
            return;
        }
        downpaymentRate = percentage / 100.0;
        System.out.printf("Downpayment rate updated to %.0f%%.%n", percentage);
    }

    public String generateId() { return String.format("R%03d", nextId++); }
    private String generatePaymentId() { return String.format("P%03d", nextPaymentId++); }

    private Guest findGuestByContact(String contactNumber) {
        for (Guest guest : GUESTS) {
            if (guest.getContactNumber().equalsIgnoreCase(contactNumber.trim())) return guest;
        }
        return null;
    }

    private Guest findGuestById(String guestId) {
        for (Guest guest : GUESTS) {
            if (guest.getGuestId().equalsIgnoreCase(guestId)) return guest;
        }
        return null;
    }

    public void addGuest(Guest guest) {
        if (guest == null) throw new IllegalArgumentException("Guest is required.");
        if (findGuestById(guest.getGuestId()) != null)
            throw new IllegalArgumentException("Guest ID already exists.");
        if (findGuestByContact(guest.getContactNumber()) != null)
            throw new IllegalArgumentException("Guest contact number already exists.");
        GUESTS.add(guest);
    }

    public Reservation findReservation(String id) {
        if (id == null) return null;
        for (Reservation reservation : RESERVATIONS)
            if (reservation.getReservationId().equalsIgnoreCase(id.trim())) return reservation;
        return null;
    }

    public boolean isRoomAvailable(StandardRoom room, LocalDate checkIn, LocalDate checkOut, String ignoreId) {
        if (room == null || !room.isActive() || checkIn == null || checkOut == null || !checkOut.isAfter(checkIn))
            return false;
        for (Reservation existing : RESERVATIONS) {
            if (existing.getStatus().equalsIgnoreCase("Cancelled")
                    || (ignoreId != null && existing.getReservationId().equalsIgnoreCase(ignoreId))) continue;
            for (RoomBooking booking : existing.getRoomBookings()) {
                if (booking.getRoom().getRoomNumber() == room.getRoomNumber()) {
                    boolean overlaps = checkIn.isBefore(existing.getCheckOutDate())
                            && checkOut.isAfter(existing.getCheckInDate());
                    if (overlaps) return false;
                }
            }
        }
        return true;
    }

    public List<StandardRoom> findAvailableRooms(List<StandardRoom> rooms, LocalDate in, LocalDate out) {
        List<StandardRoom> available = new ArrayList<>();
        for (StandardRoom room : rooms) if (isRoomAvailable(room, in, out, null)) available.add(room);
        return available;
    }

    public boolean hasActiveReservationForRoom(int roomNumber) {
        for (Reservation r : RESERVATIONS) {
            if (r.getStatus().equalsIgnoreCase("Cancelled") || r.getStatus().equalsIgnoreCase("Completed")) continue;
            for (RoomBooking b : r.getRoomBookings()) if (b.getRoom().getRoomNumber() == roomNumber) return true;
        }
        return false;
    }
    public boolean hasAnyReservationForRoom(int roomNumber) {
        for (Reservation r : RESERVATIONS)
            for (RoomBooking b : r.getRoomBookings())
                if (b.getRoom().getRoomNumber() == roomNumber) return true;
        return false;
    }

    public void addReservation(Reservation reservation) {
        if (reservation == null) throw new IllegalArgumentException("Reservation is required.");
        if (findReservation(reservation.getReservationId()) != null)
            throw new IllegalArgumentException("Reservation ID already exists.");
        if (reservation.getRoomBookings().isEmpty())
            throw new IllegalArgumentException("A reservation must contain at least one room.");
        for (RoomBooking booking : reservation.getRoomBookings()) {
            if (!isRoomAvailable(booking.getRoom(), reservation.getCheckInDate(), reservation.getCheckOutDate(), null))
                throw new IllegalArgumentException("Room " + booking.getRoom().getRoomNumber() + " is unavailable.");
        }
        RESERVATIONS.add(reservation);
    }

    public Reservation createReservation(Guest guest, List<RoomBooking> bookings, LocalDate in, LocalDate out) {
        if (guest == null || bookings == null || bookings.isEmpty())
            throw new IllegalArgumentException("Guest and at least one room are required.");
        validateDates(in, out);
        java.util.Set<Integer> selectedRoomNumbers = new java.util.HashSet<>();
        for (RoomBooking booking : bookings) {
            if (booking == null) throw new IllegalArgumentException("Room selection is invalid.");
            int roomNumber = booking.getRoom().getRoomNumber();
            if (!selectedRoomNumbers.add(roomNumber))
                throw new IllegalArgumentException("Room " + roomNumber + " was selected more than once.");
            if (!isRoomAvailable(booking.getRoom(), in, out, null))
                throw new IllegalArgumentException("Room " + roomNumber + " is unavailable.");
        }
        Reservation reservation = new Reservation(generateId(), guest, in, out);
        for (RoomBooking booking : bookings) reservation.addRoom(booking.getRoom(), booking.getGuestCount());
        addReservation(reservation);
        return reservation;
    }

    private void validateDates(LocalDate in, LocalDate out) {
        if (in == null || out == null || !out.isAfter(in))
            throw new IllegalArgumentException("Check-out must be after check-in.");
        if (in.isBefore(LocalDate.now())) throw new IllegalArgumentException("Reservations cannot start in the past.");
    }

    public void createReservation(Scanner scanner, Hotel hotel, WaitingList waitingList, ActivityHistory history) {
        String name = InputValidator.readRequired(scanner, "Guest full name: ");
        String contact = InputValidator.readRequired(scanner, "Contact number: ");
        Guest guest = findGuestByContact(contact);
        if (guest != null) {
            System.out.println("Existing guest profile found: " + guest.getFullName());
            if (!InputValidator.readYesNo(scanner, "Use this guest profile?")) guest = null;
        }
        if (guest == null) {
            String guestId;
            do {
                guestId = String.format("G%03d", nextGuestId++);
            } while (findGuestById(guestId) != null);
            guest = new Guest(guestId, name, contact);
            addGuest(guest);
        }
        LocalDate in = InputValidator.readDate(scanner, "Check-in");
        LocalDate out = InputValidator.readDate(scanner, "Check-out");
        validateDates(in, out);

        List<StandardRoom> available = findAvailableRooms(hotel.listRooms(), in, out);
        if (available.isEmpty()) {
            System.out.println("No active rooms are available for those dates.");
            if (InputValidator.readYesNo(scanner, "Add guest to waiting list?")) {
                waitingList.addGuest(guest);
                history.recordActivity("Added " + name + " to waiting list");
                System.out.println("Guest added to waiting list.");
            }
            return;
        }

        List<RoomBooking> selected = new ArrayList<>();
        boolean selecting = true;
        while (selecting) {
           System.out.printf("%-10s %-12s %-8s %-15s %-10s %-8s %-8s%n",
            "ROOM NO.",
            "TYPE",
            "FLOOR",
            "PRICE/NIGHT",
            "STATUS",
            "CAPACITY",
            "BEDS",
            "ADDITIONAL FEATURES");

            System.out.println("--------------------------------------------------------------------------------");
            for (StandardRoom room : available) {
                boolean alreadySelected = selected.stream().anyMatch(b -> b.getRoom().getRoomNumber() == room.getRoomNumber());
                if (!alreadySelected) System.out.println(room.getRoomDetails());
            }
            int roomNumber = InputValidator.readInt(scanner, "Room number to add (0 to finish): ");
            if (roomNumber == 0) {
                selecting = false;
                continue;
            }
            StandardRoom room = hotel.findRoom(roomNumber);
            boolean alreadySelected = selected.stream().anyMatch(b -> b.getRoom().getRoomNumber() == roomNumber);
            if (room == null || !available.contains(room) || alreadySelected) {
                System.out.println("Choose an available room that has not already been selected.");
                continue;
            }
            int pax = InputValidator.readInt(scanner, "Number of guests for room " + roomNumber + ": ");
            if (pax <= 0 || pax > room.getMaxGuests()) {
                System.out.println("Guest count must be between 1 and " + room.getMaxGuests() + ".");
                continue;
            }
            selected.add(new RoomBooking(room, pax));
            System.out.println("Room added to this reservation.");
        }
        if (selected.isEmpty()) {
            System.out.println("No rooms selected. Reservation cancelled.");
            return;
        }

        Reservation reservation = createReservation(guest, selected, in, out);
        displayReservationDetails(reservation);
        System.out.printf("Total reservation amount: PHP %.2f%n", reservation.calculateTotal());
        System.out.printf("Downpayment (%.0f%%): PHP %.2f%n", downpaymentRate * 100,
                reservation.calculateTotal() * downpaymentRate);
        System.out.println("Booking policy: Downpayments are nonrefundable.");
        if (!InputValidator.readYesNo(scanner, "Confirm this reservation?")) {
            RESERVATIONS.remove(reservation);
            guest.removeReservation(reservation);
            System.out.println("Reservation was not saved.");
            return;
        }
        history.recordActivity("Created reservation " + reservation.getReservationId());
        System.out.println("Reservation confirmed: " + reservation.getReservationId());
        System.out.println("[1] Pay in full [2] Pay downpayment [3] Pay later");
        int paymentChoice = InputValidator.readInt(scanner, "Payment option: ");
        double amount = paymentChoice == 1 ? reservation.calculateTotal()
                : paymentChoice == 2 ? reservation.calculateTotal() * downpaymentRate : 0;
        if (amount > 0) {
            reservation.setPayment(new Payment(generatePaymentId(), amount));
            System.out.printf("Payment recorded: PHP %.2f | Balance: PHP %.2f | Status: %s%n",
                    amount, reservation.getBalance(), reservation.getPaymentStatus());
            history.recordActivity("Recorded payment for " + reservation.getReservationId());
        } else if (paymentChoice != 3) System.out.println("Invalid payment option. Reservation remains unpaid.");
    }

    public void displayReservationDetails(Reservation r) {
        System.out.println("--- RESERVATION SUMMARY ---");
        System.out.println("Reservation ID: " + r.getReservationId());
        System.out.println("Guest: " + r.getGuest().getFullName());
        System.out.println("Rooms: " + r.getRoomNumbers());
        System.out.println("Check-in: " + r.getCheckInDate());
        System.out.println("Check-out: " + r.getCheckOutDate());
        System.out.println("Nights: " + r.getNights());
        System.out.printf("Total: PHP %.2f | Paid: PHP %.2f | Balance: PHP %.2f%n",
                r.calculateTotal(), r.getAmountPaid(), r.getBalance());
        System.out.println("Payment status: " + r.getPaymentStatus() + " | Reservation status: " + r.getStatus());
    }

    public boolean cancelReservation(String id) {
        Reservation r = findReservation(id);
        if (r == null || r.getStatus().equalsIgnoreCase("Checked In")
                || r.getStatus().equalsIgnoreCase("Completed")) return false;
        r.setStatus("Cancelled");
        return true;
    }
    public void updateReservation(Scanner scanner, Hotel hotel, ActivityHistory history) {
        String id = InputValidator.readRequired(scanner, "Reservation ID: ");
        Reservation r = findReservation(id);
        if (r == null) { System.out.println("Reservation not found."); return; }
        if (!r.getStatus().equalsIgnoreCase("Confirmed")) {
            System.out.println("Only confirmed reservations can be updated."); return;
        }
        LocalDate in = InputValidator.readDate(scanner, "New check-in");
        LocalDate out = InputValidator.readDate(scanner, "New check-out");
        validateDates(in, out);
        for (RoomBooking b : r.getRoomBookings()) {
            if (!isRoomAvailable(b.getRoom(), in, out, id)) {
                System.out.println("Room " + b.getRoom().getRoomNumber() + " is unavailable for those dates."); return;
            }
        }
        r.setDates(in, out);
        history.recordActivity("Updated dates for reservation " + id);
        System.out.println("Reservation dates updated. Original agreed room rates remain unchanged.");
    }
    public void cancelReservation(Scanner scanner, ActivityHistory history) {
        String id = InputValidator.readRequired(scanner, "Reservation ID to cancel: ");
        if (cancelReservation(id)) {
            history.recordActivity("Cancelled reservation " + id);
            System.out.println("Reservation cancelled.");
        } else System.out.println("Reservation not found or cannot be cancelled in its current status.");
    }
    
    public void showAvailability(Scanner scanner, Hotel hotel) {
    LocalDate in = InputValidator.readDate(scanner, "Check-in");
    LocalDate out = InputValidator.readDate(scanner, "Check-out");

    try {
        validateDates(in, out);
    } catch (IllegalArgumentException e) {
        System.out.println("Invalid reservation dates: " + e.getMessage());
        return;
    }

    List<StandardRoom> rooms = hotel.listRooms();

    System.out.println();
    System.out.println("============== ROOM AVAILABILITY ==============");
    System.out.println("Check-in date : " + in);
    System.out.println("Check-out date: " + out);
    System.out.println("------------------------------------------------");

    System.out.printf("%-8s %-12s %-15s %-10s %-18s%n",
            "ROOM", "TYPE", "PRICE/NIGHT", "CAPACITY", "STATUS");

    System.out.println("------------------------------------------------");

    if (rooms.isEmpty()) {
        System.out.println("No rooms have been added to the hotel yet.");
        return;
    }

    int availableCount = 0;
    int bookedCount = 0;
    int inactiveCount = 0;

    // Check every room
    for (StandardRoom room : rooms) {

        String status;

        if (!room.isActive()) {
            status = "INACTIVE";
            inactiveCount++;

        } else if (isRoomAvailable(room, in, out, null)) {
            status = "AVAILABLE";
            availableCount++;

        } else {
            status = "NOT AVAILABLE";
            bookedCount++;
        }

        System.out.printf("%-8d %-12s PHP %-11.2f %-10s %-18s%n",
                room.getRoomNumber(),
                room.getRoomType(),
                room.calculatePrice(),
                room.getMaxGuests() + " pax",
                status);
    }

    System.out.println("------------------------------------------------");
    System.out.println("Available rooms    : " + availableCount);
    System.out.println("Booked/unavailable : " + bookedCount);
    System.out.println("Inactive rooms     : " + inactiveCount);
    System.out.println("================================================");

    if (availableCount == 0) {
        System.out.println(
                "There are no available rooms for the selected dates."
        );
    } else {
        System.out.println(
                "Rooms marked AVAILABLE can be selected for reservation."
        );
    }

    System.out.println();
}

    private List<Reservation> searchReservations(Scanner scanner) {
        System.out.println("[1] Search by reservation ID [2] Search by guest name [0] Cancel");
        int choice = InputValidator.readInt(scanner, "Search option: ");
        List<Reservation> matches = new ArrayList<>();
        if (choice == 1) {
            Reservation r = findReservation(InputValidator.readRequired(scanner, "Reservation ID: "));
            if (r != null) matches.add(r);
        } else if (choice == 2) {
            String query = InputValidator.readRequired(scanner, "Guest name (full or partial): ").toLowerCase();
            for (Reservation r : RESERVATIONS)
                if (r.getGuest().getFullName().toLowerCase().contains(query)) matches.add(r);
        }
        return matches;
    }

    public void checkInOut(Scanner scanner, ActivityHistory history) {
        System.out.println("[1] Check in [2] Check out [0] Back");
        int action = InputValidator.readInt(scanner, "Action: ");
        if (action == 0) return;
        if (action != 1 && action != 2) { System.out.println("Invalid action."); return; }
        List<Reservation> matches = searchReservations(scanner);
        if (matches.isEmpty()) { System.out.println("No matching reservations found."); return; }
        System.out.println("--- MATCHING RESERVATIONS ---");
        for (int i = 0; i < matches.size(); i++)
            System.out.println("[" + (i + 1) + "] " + matches.get(i).display());
        int selected = InputValidator.readInt(scanner, "Select reservation number: ");
        if (selected < 1 || selected > matches.size()) { System.out.println("Invalid selection."); return; }
        Reservation r = matches.get(selected - 1);
        displayReservationDetails(r);
        if (!InputValidator.readYesNo(scanner, "Is this the correct reservation?")) {
            System.out.println("Action cancelled. Search again from the menu.");
            return;
        }
        if (action == 1) {
            if (!r.getStatus().equalsIgnoreCase("Confirmed")) {
                System.out.println("Only confirmed reservations can be checked in."); return;
            }
            if (r.getBalance() > 0.009) {
                System.out.printf("Remaining balance: PHP %.2f%n", r.getBalance());
                if (!InputValidator.readYesNo(scanner, "Collect remaining balance now?")) {
                    System.out.println("Check-in cannot proceed until the balance is paid."); return;
                }
                double amount = InputValidator.readPositiveDouble(scanner, "Payment amount (PHP): ");
                if (Math.abs(amount - r.getBalance()) > 0.009) {
                    System.out.println("Payment must equal the remaining balance. No payment recorded."); return;
                }
                r.setPayment(new Payment(generatePaymentId(), amount));
            }
            r.setStatus("Checked In");
            history.recordActivity("Checked in reservation " + r.getReservationId());
            System.out.println("Guest checked in. Payment status: " + r.getPaymentStatus());
        } else {
            if (!r.getStatus().equalsIgnoreCase("Checked In")) {
                System.out.println("Only checked-in reservations can be checked out."); return;
            }
            r.setStatus("Completed");
            history.recordActivity("Checked out reservation " + r.getReservationId());
            System.out.println("Guest checked out successfully.");
        }
    }

    public void sortAndDisplay(Scanner scanner) {
        if (RESERVATIONS.isEmpty()) { System.out.println("No reservations to sort."); return; }
        System.out.println("--- RESERVATION SORTING ---");
        System.out.println("[1] Last name A-Z [2] Last name Z-A");
        System.out.println("[3] Check-in earliest [4] Check-in latest");
        System.out.println("[5] Check-out earliest [6] Reservation ID ascending [7] Reservation ID descending");
        System.out.println("[8] Total lowest-highest [9] Total highest-lowest");
        int choice = InputValidator.readInt(scanner, "Sort by: ");
        Comparator<Reservation> comparator;
        String method;
        switch (choice) {
            case 1 -> { comparator = Comparator.comparing(r -> lastName(r.getGuest().getFullName()), String.CASE_INSENSITIVE_ORDER); method = "Customer last name (A-Z)"; }
            case 2 -> { comparator = Comparator.comparing((Reservation r) -> lastName(r.getGuest().getFullName()), String.CASE_INSENSITIVE_ORDER).reversed(); method = "Customer last name (Z-A)"; }
            case 3 -> { comparator = Comparator.comparing(Reservation::getCheckInDate); method = "Check-in date (earliest first)"; }
            case 4 -> { comparator = Comparator.comparing(Reservation::getCheckInDate).reversed(); method = "Check-in date (latest first)"; }
            case 5 -> { comparator = Comparator.comparing(Reservation::getCheckOutDate); method = "Check-out date (earliest first)"; }
            case 6 -> { comparator = Comparator.comparing(Reservation::getReservationId); method = "Reservation ID (ascending)"; }
            case 7 -> { comparator = Comparator.comparing(Reservation::getReservationId).reversed(); method = "Reservation ID (descending)"; }
            case 8 -> { comparator = Comparator.comparingDouble(Reservation::calculateTotal); method = "Total amount (lowest to highest)"; }
            case 9 -> { comparator = Comparator.comparingDouble(Reservation::calculateTotal).reversed(); method = "Total amount (highest to lowest)"; }
            default -> { System.out.println("Invalid sorting option."); return; }
        }
        System.out.println("--- BEFORE SORTING ---");
        displayReservations();
        List<Reservation> sorted = new ArrayList<>(RESERVATIONS);
        sorted.sort(comparator
                .thenComparing(r -> lastName(r.getGuest().getFullName()), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Reservation::getReservationId));
        System.out.println("--- AFTER SORTING: " + method + " ---");
        displayReservationList(sorted);
    }

    private String lastName(String fullName) {
        String[] parts = fullName.trim().split("\\s+");
        return parts[parts.length - 1];
    }

    private void displayReservationList(List<Reservation> list) {
        if (list.isEmpty()) { System.out.println("No reservations found."); return; }
        for (Reservation r : list) System.out.println(r.display());
    }
    
    public void displayReservations() { 
        displayReservationList(RESERVATIONS); 
    }

    public long getActiveReservationCount() {
        return RESERVATIONS.stream().filter(r -> !r.getStatus().equalsIgnoreCase("Cancelled")
                && !r.getStatus().equalsIgnoreCase("Completed")).count();
    }

    public long getPaidReservationCount() {
        return RESERVATIONS.stream().filter(r -> r.getPaymentStatus().equals("Fully Paid")).count();
    }

    public void displayReport(Hotel hotel, ActivityHistory history) {
        System.out.println("--- HOTEL SUMMARY ---");
        System.out.println("Total rooms: " + hotel.getRooms().size());
        System.out.println("Total reservations: " + RESERVATIONS.size());
        System.out.println("Active reservations: " + getActiveReservationCount());
        System.out.println("Fully paid reservations: " + getPaidReservationCount());
        history.viewLastActivity();
    }
}
