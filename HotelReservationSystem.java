import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * TASK 4 – Hotel Reservation System (Single File)
 * Java 8 | Console-based
 */
public class HotelReservationSystem {

    // ══════════════════════════════════════════════════════
    //  ENUM: RoomType
    // ══════════════════════════════════════════════════════
    enum RoomType {
        STANDARD(1000.0, "Standard"),
        DELUXE(2500.0, "Deluxe"),
        SUITE(5000.0, "Suite");

        private final double pricePerNight;
        private final String displayName;

        RoomType(double pricePerNight, String displayName) {
            this.pricePerNight = pricePerNight;
            this.displayName   = displayName;
        }

        public double getPricePerNight() { return pricePerNight; }
        public String getDisplayName()   { return displayName; }
    }

    // ══════════════════════════════════════════════════════
    //  CLASS: Room
    // ══════════════════════════════════════════════════════
    static class Room {
        private final int      roomNumber;
        private final RoomType type;
        private       boolean  available;

        Room(int roomNumber, RoomType type) {
            this.roomNumber = roomNumber;
            this.type       = type;
            this.available  = true;
        }

        int      getRoomNumber() { return roomNumber; }
        RoomType getType()       { return type; }
        boolean  isAvailable()   { return available; }
        void     setAvailable(boolean available) { this.available = available; }

        @Override
        public String toString() {
            return String.format("Room %d | %-8s | Rs %.0f/night | %s",
                    roomNumber, type.getDisplayName(),
                    type.getPricePerNight(),
                    available ? "Available" : "Booked");
        }
    }

    // ══════════════════════════════════════════════════════
    //  CLASS: Booking
    // ══════════════════════════════════════════════════════
    static class Booking {
        private static int idCounter = 1000;

        private final int       bookingId;
        private final String    guestName;
        private final Room      room;
        private final LocalDate checkIn;
        private final LocalDate checkOut;
        private final double    totalAmount;
        private       boolean   active;

        Booking(String guestName, Room room, LocalDate checkIn, LocalDate checkOut) {
            this.bookingId   = ++idCounter;
            this.guestName   = guestName;
            this.room        = room;
            this.checkIn     = checkIn;
            this.checkOut    = checkOut;
            long nights      = ChronoUnit.DAYS.between(checkIn, checkOut);
            this.totalAmount = nights * room.getType().getPricePerNight();
            this.active      = true;
        }

        int       getBookingId()   { return bookingId; }
        String    getGuestName()   { return guestName; }
        Room      getRoom()        { return room; }
        LocalDate getCheckIn()     { return checkIn; }
        LocalDate getCheckOut()    { return checkOut; }
        double    getTotalAmount() { return totalAmount; }
        boolean   isActive()       { return active; }
        void      cancel()         { this.active = false; }

        long getNights() {
            return ChronoUnit.DAYS.between(checkIn, checkOut);
        }

        @Override
        public String toString() {
            return String.format(
                "Booking ID : %d\nGuest      : %s\nRoom       : %d (%s)\n" +
                "Check-In   : %s\nCheck-Out  : %s\nNights     : %d\n" +
                "Total      : Rs %.0f\nStatus     : %s",
                bookingId, guestName,
                room.getRoomNumber(), room.getType().getDisplayName(),
                checkIn, checkOut, getNights(),
                totalAmount, active ? "ACTIVE" : "CANCELLED");
        }
    }

    // ══════════════════════════════════════════════════════
    //  CLASS: Hotel
    // ══════════════════════════════════════════════════════
    static class Hotel {
        private final String        name;
        private final List<Room>    rooms    = new ArrayList<>();
        private final List<Booking> bookings = new ArrayList<>();

        Hotel(String name) {
            this.name = name;
            for (int i = 101; i <= 105; i++) rooms.add(new Room(i, RoomType.STANDARD));
            for (int i = 201; i <= 203; i++) rooms.add(new Room(i, RoomType.DELUXE));
            for (int i = 301; i <= 302; i++) rooms.add(new Room(i, RoomType.SUITE));
        }

        List<Room> getAllRooms() { return rooms; }

        List<Room> searchAvailableRooms(RoomType type) {
            return rooms.stream()
                    .filter(r -> r.isAvailable() && (type == null || r.getType() == type))
                    .collect(Collectors.toList());
        }

        Booking bookRoom(int roomNumber, String guestName,
                         LocalDate checkIn, LocalDate checkOut) {
            if (!checkOut.isAfter(checkIn))
                throw new IllegalArgumentException("Check-out must be after check-in.");
            Room room = findRoom(roomNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Room " + roomNumber + " not found."));
            if (!room.isAvailable())
                throw new IllegalStateException("Room " + roomNumber + " is already booked.");
            room.setAvailable(false);
            Booking b = new Booking(guestName, room, checkIn, checkOut);
            bookings.add(b);
            return b;
        }

        Booking cancelBooking(int bookingId) {
            Booking b = findBooking(bookingId)
                    .orElseThrow(() -> new IllegalArgumentException("Booking ID " + bookingId + " not found."));
            if (!b.isActive())
                throw new IllegalStateException("Booking " + bookingId + " is already cancelled.");
            b.cancel();
            b.getRoom().setAvailable(true);
            return b;
        }

        void simulatePayment(int bookingId) {
            Booking b = findBooking(bookingId)
                    .orElseThrow(() -> new IllegalArgumentException("Booking ID " + bookingId + " not found."));
            if (!b.isActive())
                throw new IllegalStateException("Cannot pay for a cancelled booking.");
            System.out.println("\n========== PAYMENT RECEIPT ==========");
            System.out.printf("Booking ID : %d%n",    b.getBookingId());
            System.out.printf("Guest      : %s%n",    b.getGuestName());
            System.out.printf("Room       : %d (%s)%n", b.getRoom().getRoomNumber(), b.getRoom().getType().getDisplayName());
            System.out.printf("Nights     : %d%n",    b.getNights());
            System.out.printf("Amount     : Rs %.0f%n", b.getTotalAmount());
            System.out.println("Status     : PAYMENT SUCCESSFUL");
            System.out.println("=====================================\n");
        }

        List<Booking> getAllBookings()    { return bookings; }
        List<Booking> getActiveBookings() {
            return bookings.stream().filter(Booking::isActive).collect(Collectors.toList());
        }

        String getName() { return name; }

        private Optional<Room>    findRoom(int n)    { return rooms.stream().filter(r -> r.getRoomNumber() == n).findFirst(); }
        private Optional<Booking> findBooking(int id){ return bookings.stream().filter(b -> b.getBookingId() == id).findFirst(); }
    }

    // ══════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════
    private static final Hotel             hotel = new Hotel("Grand Java Palace");
    private static final Scanner           sc    = new Scanner(System.in);
    private static final DateTimeFormatter FMT   = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1: showAllRooms();       break;
                case 2: searchRooms();        break;
                case 3: makeBooking();        break;
                case 4: cancelBooking();      break;
                case 5: viewBookingDetails(); break;
                case 6: makePayment();        break;
                case 7: viewAllBookings();    break;
                case 0: running = false;      break;
                default: System.out.println("  Invalid choice. Try again.");
            }
        }
        System.out.println("\n  Thank you for using " + hotel.getName() + ". Goodbye!\n");
    }

    private static void printBanner() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║       GRAND JAVA PALACE HOTEL            ║");
        System.out.println("║       Hotel Reservation System           ║");
        System.out.println("╚══════════════════════════════════════════╝\n");
    }

    private static void printMenu() {
        System.out.println("─────────────────────────────────────");
        System.out.println("  MAIN MENU");
        System.out.println("─────────────────────────────────────");
        System.out.println("  1. View All Rooms");
        System.out.println("  2. Search Available Rooms by Type");
        System.out.println("  3. Make a Booking");
        System.out.println("  4. Cancel a Booking");
        System.out.println("  5. View Booking Details");
        System.out.println("  6. Make Payment");
        System.out.println("  7. View All Active Bookings");
        System.out.println("  0. Exit");
        System.out.println("─────────────────────────────────────");
    }

    private static void showAllRooms() {
        System.out.println("\n=== ALL ROOMS ===");
        hotel.getAllRooms().forEach(r -> System.out.println("  " + r));
        System.out.println();
    }

    private static void searchRooms() {
        System.out.println("\nRoom Types: 1-Standard  2-Deluxe  3-Suite  0-All");
        int choice = readInt("Select type: ");
        RoomType type = null;
        if      (choice == 1) type = RoomType.STANDARD;
        else if (choice == 2) type = RoomType.DELUXE;
        else if (choice == 3) type = RoomType.SUITE;

        List<Room> available = hotel.searchAvailableRooms(type);
        if (available.isEmpty()) {
            System.out.println("  No rooms available.\n");
        } else {
            System.out.println("\n=== AVAILABLE ROOMS ===");
            available.forEach(r -> System.out.println("  " + r));
            System.out.println();
        }
    }

    private static void makeBooking() {
        System.out.println("\n=== MAKE A BOOKING ===");
        System.out.println("Available rooms:");
        hotel.searchAvailableRooms(null).forEach(r -> System.out.println("  " + r));
        int roomNo      = readInt("\nEnter room number: ");
        System.out.print("  Enter your name  : ");
        String name     = sc.nextLine().trim();
        LocalDate in    = readDate("Check-in  date (yyyy-MM-dd): ");
        LocalDate out   = readDate("Check-out date (yyyy-MM-dd): ");
        try {
            Booking b = hotel.bookRoom(roomNo, name, in, out);
            System.out.println("\n  Booking confirmed!\n");
            System.out.println(b);
            System.out.println();
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage() + "\n");
        }
    }

    private static void cancelBooking() {
        System.out.println("\n=== CANCEL A BOOKING ===");
        int id = readInt("Enter Booking ID to cancel: ");
        try {
            Booking b = hotel.cancelBooking(id);
            System.out.println("\n  Booking " + b.getBookingId() + " has been cancelled.\n");
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage() + "\n");
        }
    }

    private static void viewBookingDetails() {
        System.out.println("\n=== BOOKING DETAILS ===");
        int id = readInt("Enter Booking ID: ");
        Optional<Booking> found = hotel.getAllBookings().stream()
                .filter(b -> b.getBookingId() == id).findFirst();
        if (found.isPresent()) {
            System.out.println("\n" + found.get() + "\n");
        } else {
            System.out.println("  No booking found with ID " + id + "\n");
        }
    }

    private static void makePayment() {
        System.out.println("\n=== PAYMENT SIMULATION ===");
        int id = readInt("Enter Booking ID to pay: ");
        try {
            hotel.simulatePayment(id);
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage() + "\n");
        }
    }

    private static void viewAllBookings() {
        List<Booking> active = hotel.getActiveBookings();
        System.out.println("\n=== ACTIVE BOOKINGS (" + active.size() + ") ===");
        if (active.isEmpty()) {
            System.out.println("  No active bookings.\n");
        } else {
            active.forEach(b -> { System.out.println("─────────────────────────"); System.out.println(b); });
            System.out.println();
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  Please enter a valid number."); }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            try { return LocalDate.parse(sc.nextLine().trim(), FMT); }
            catch (DateTimeParseException e) { System.out.println("  Use format yyyy-MM-dd (e.g. 2026-07-15)."); }
        }
    }
}
