package managers;

import models.Guest;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;
import utils.InputValidator;

public class WaitingList {
    private Queue<Guest> guests = new LinkedList<>();

    public void addGuest(Guest guest) {
        if (guest == null) throw new IllegalArgumentException("Guest is required.");
        guests.offer(guest);
    }

    public Guest processNextGuest() { 
        return guests.poll(); 
    }

    public void display() {
        if (guests.isEmpty()) { System.out.println("Waiting list is empty."); return; }
        System.out.println("--- WAITING GUESTS (FIFO) ---");
        for (Guest guest : guests) System.out.println(guest.getGuestId() + " - " + guest.getFullName());
    }

    public void runMenu(Scanner scanner) {
        System.out.println("[1] View waiting list [2] Process next guest");
        int choice = InputValidator.readInt(scanner, "Choice: ");
        if (choice == 1) display();
        else if (choice == 2) {
            Guest guest = processNextGuest();
            if (guest == null) System.out.println("Waiting list is empty.");
            else System.out.println("Next guest: " + guest.getFullName()
                    + ". Create a reservation when a suitable room/date is available.");
        } else System.out.println("Invalid choice.");
    }

    public boolean isEmpty() { 
        return guests.isEmpty(); 
    }
}
