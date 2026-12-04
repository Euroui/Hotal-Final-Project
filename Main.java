
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import managers.*;
import models.*;
import utils.InputValidator;

public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Hotel HOTEL = new Hotel("Hotel Transylvania");
    private static final ReservationManager RESERVATION_MANAGER = new ReservationManager();
    private static final WaitingList WAITING_LIST = new WaitingList();

    static {

        HOTEL.addRoom(new StandardRoom(1500, 101, 1, true, "Standard", 1, 2));
        HOTEL.addRoom(new StandardRoom(1500, 102, 1, true, "Standard", 1, 2));
        HOTEL.addRoom(new StandardRoom(1500, 103, 1, true, "Standard", 1, 2));
        HOTEL.addRoom(new StandardRoom(1500, 104, 1, true, "Standard", 1, 2));
        HOTEL.addRoom(new StandardRoom(1500, 105, 1, true, "Standard", 1, 2));

        HOTEL.addRoom(new DeluxeRoom(2500, 201, 2, true, "Deluxe", 1, 3, false));
        HOTEL.addRoom(new DeluxeRoom(2500, 202, 2, true, "Deluxe", 1, 3, true));
        HOTEL.addRoom(new DeluxeRoom(2500, 203, 2, true, "Deluxe", 1, 3, false));
        HOTEL.addRoom(new DeluxeRoom(2500, 204, 2, true, "Deluxe", 1, 3, true));
        HOTEL.addRoom(new DeluxeRoom(2500, 205, 2, true, "Deluxe", 1, 3, false));

        HOTEL.addRoom(new SuiteRoom(5000, 301, 3, true, "Suite", 2, 6, true, "Living Room", "Mini Bar"));
        HOTEL.addRoom(new SuiteRoom(5000, 302, 3, true, "Suite", 2, 6, false, "Jacuzzi", "Walk-in Closet"));
        HOTEL.addRoom(new SuiteRoom(5000, 303, 3, true, "Suite", 2, 6, true, "Dining Area", "Mini Bar"));
        HOTEL.addRoom(new SuiteRoom(5000, 304, 3, true, "Suite", 2, 6, false, "Theatre", "Jacuzzi"));
        HOTEL.addRoom(new SuiteRoom(5000, 305, 3, true, "Suite", 2, 6, true, "Living Room", "Walk-in Closet"));

        Guest john = new Guest("G001", "John Doe", "09171234567");
        Guest jane = new Guest("G002", "Jane Smith", "09171234568");
        Guest alice = new Guest("G003", "Alice Johnson", "09171234569");

        RESERVATION_MANAGER.addGuest(john);
        RESERVATION_MANAGER.addGuest(jane);
        RESERVATION_MANAGER.addGuest(alice);

        LocalDate firstCheckIn = LocalDate.now().plusDays(1);

        RESERVATION_MANAGER.createReservation(
                john,
                List.of(new RoomBooking(HOTEL.findRoom(101), 2)),
                firstCheckIn,
                firstCheckIn.plusDays(2)
        );

        LocalDate secondCheckIn = firstCheckIn.plusDays(3);

        RESERVATION_MANAGER.createReservation(
                jane,
                List.of(new RoomBooking(HOTEL.findRoom(201), 2)),
                secondCheckIn,
                secondCheckIn.plusDays(2)
        );

        LocalDate thirdCheckIn = secondCheckIn.plusDays(3);

        RESERVATION_MANAGER.createReservation(
                alice,
                List.of(new RoomBooking(HOTEL.findRoom(204), 2)),
                thirdCheckIn,
                thirdCheckIn.plusDays(3)
        );
    }

    public static void main(String[] args) {

        System.out.println("Welcome to " + HOTEL.getHotelName() + "!");

        boolean running = true;

        while (running) {

            RESERVATION_MANAGER.printMenu();

            int choice = InputValidator.readInt(SCANNER, "Enter choice: ");

            try {

                switch (choice) {

                    case 1 -> HOTEL.runRoomMenu(
                            SCANNER,
                            RESERVATION_MANAGER,
                            HOTEL.getActivityHistory()
                    );

                    case 2 -> RESERVATION_MANAGER.runMenu(
                            SCANNER,
                            HOTEL,
                            WAITING_LIST,
                            HOTEL.getActivityHistory()
                    );

                    case 3 -> RESERVATION_MANAGER.showAvailability(SCANNER, HOTEL);

                    case 4 -> RESERVATION_MANAGER.checkInOut(
                            SCANNER,
                            HOTEL.getActivityHistory()
                    );

                    case 5 -> WAITING_LIST.runMenu(SCANNER);

                    case 6 -> RESERVATION_MANAGER.sortAndDisplay(SCANNER);

                    case 7 -> HOTEL.getActivityHistory().displayAll();

                    case 8 -> RESERVATION_MANAGER.displayReport(
                            HOTEL,
                            HOTEL.getActivityHistory()
                    );

                    case 0 -> running = false;

                    default -> System.out.println("Please select a valid menu option.");
                }

            } catch (IllegalArgumentException e) {

                System.out.println("Operation could not be completed: " + e.getMessage());

            } catch (Exception e) {

                System.out.println("Unexpected error: " + e.getMessage());
            }

            System.out.println();
        }

        System.out.println("Thank you for using the Hotel Reservation System.");

        SCANNER.close();
    }
}
