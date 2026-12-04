import managers.ReservationManager;
import models.*;
import java.time.LocalDate;
import java.util.List;

/** Simple no-library checks for core reservation rules. Run with java HotelSystemLogicTest. */
public class HotelSystemLogicTest {
    public static void main(String[] args) {
        ReservationManager manager = new ReservationManager();
        StandardRoom room101 = new StandardRoom(1500, 101, 1, true, "Standard", 1, 2);
        StandardRoom room102 = new StandardRoom(2000, 102, 1, true, "Standard", 2, 4);
        Guest guest = new Guest("G001", "Alex Santos", "09123456789");

        LocalDate checkIn = LocalDate.now().plusDays(10);
        LocalDate checkOut = checkIn.plusDays(4);
        Reservation reservation = manager.createReservation(guest,
                List.of(new RoomBooking(room101, 2), new RoomBooking(room102, 3)),
                checkIn, checkOut);

        require(!manager.isRoomAvailable(room101, checkIn.plusDays(1),
                checkIn.plusDays(2), null), "Overlapping dates must be unavailable.");
        require(!manager.isRoomAvailable(room101, checkIn.plusDays(3),
                checkOut.plusDays(1), null), "Overlapping end dates must be unavailable.");
        require(manager.isRoomAvailable(room101, checkOut,
                checkOut.plusDays(1), null), "Checkout date must be exclusive.");

        double originalTotal = reservation.calculateTotal();
        room101.setPrice(1800);
        require(reservation.calculateTotal() == originalTotal,
                "Existing reservation must retain the agreed room rate.");

        Guest nextGuest = new Guest("G002", "Jamie Cruz", "09123456780");
        Reservation nextReservation = manager.createReservation(nextGuest,
                List.of(new RoomBooking(room101, 1)), checkOut, LocalDate.of(2026, 12, 16));
        require(nextReservation.calculateTotal() == 1800,
                "New reservations must use the updated room rate.");

        reservation.setPayment(new Payment("P001", reservation.calculateTotal() * 0.30));
        require(reservation.getPaymentStatus().equals("Partially Paid"), "Downpayment must be partial.");
        reservation.setPayment(new Payment("P002", reservation.getBalance()));
        require(reservation.getPaymentStatus().equals("Fully Paid"), "Remaining balance must complete payment.");

        room101.setActive(false);
        require(!manager.isRoomAvailable(room101, checkOut.plusDays(5),
                checkOut.plusDays(6), null), "Inactive rooms must not be available.");

        expectFailure(() -> new RoomBooking(room102, 5), "Room capacity must be enforced.");
        expectFailure(() -> manager.createReservation(new Guest("G003", "Taylor Lee", "09123456781"),
                List.of(new RoomBooking(room102, 1), new RoomBooking(room102, 1)),
                checkOut.plusDays(5), checkOut.plusDays(6)),
                "Duplicate room selection must be rejected.");
        expectFailure(() -> reservation.setPayment(new Payment("P003", 1)),
                "Payments must not exceed the remaining balance.");

        System.out.println("All Hotel System logic tests passed.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expectFailure(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalArgumentException expected) {
            // Expected validation result.
        }
    }
}
