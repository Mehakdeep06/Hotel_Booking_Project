import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Scanner;

class Room {
    private int roomNumber;
    private String roomType;
    private double pricePerNight;
    private boolean booked;

    public Room(int roomNumber, String roomType, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.booked = false;
    }
    public int getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }
}

class Booking {
    private int bookingId;
    private Room room;
    private String customerName;
    private String phoneNumber;
    private int nights;

    public Booking(int bookingId, Room room, String customerName, String phoneNumber, int nights) {
        this.bookingId = bookingId;
        this.room = room;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.nights = nights;
    }
    public int getBookingId() { return bookingId; }
    public Room getRoom() { return room; }
    public String getCustomerName() { return customerName; }
    public String getPhoneNumber() { return phoneNumber; }
    public int getNights() { return nights; }
    public double getTotalCharge() { return room.getPricePerNight() * nights; }

    public void display() {
        System.out.println("Booking ID: " + bookingId
                + " | Room: " + room.getRoomNumber()
                + " (" + room.getRoomType() + ")"
                + " | Customer: " + customerName
                + " | Phone: " + phoneNumber
                + " | Nights: " + nights
                + " | Total: Rs. " + String.format("%.2f", getTotalCharge()));
    }
}

public class HotelRoomBookingSystem {
    // Change these values to match your local MySQL account.
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/hotel_booking_db?createDatabaseIfNotExist=true";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Mehakdeep@06";

    private static final Scanner input = new Scanner(System.in);
    private static final ArrayList<Room> rooms = new ArrayList<Room>();
    private static final ArrayList<Booking> bookings = new ArrayList<Booking>();
    private static int nextBookingId = 1001;

    public static void main(String[] args) {
        try {
            initializeDatabase();
            loadData();
        } catch (SQLException exception) {
            System.out.println("Could not connect to MySQL: " + exception.getMessage());
            System.out.println("Make sure MySQL is running, the JDBC driver is on the classpath,");
            System.out.println("and DB_USER / DB_PASSWORD are correct.");
            return;
        }

        System.out.println("=================================");
        System.out.println("   HOTEL ROOM BOOKING SYSTEM");
        System.out.println("=================================");
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInteger("Choose an option: ");
            switch (choice) {
                case 1: displayAvailableRooms(); break;
                case 2: bookRoom(); break;
                case 3: displayBookings(); break;
                case 4: cancelBooking(); break;
                case 5: running = false; System.out.println("Thank you. Goodbye!"); break;
                default: System.out.println("Please choose a number from 1 to 5.");
            }
        }
        input.close();
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void initializeDatabase() throws SQLException {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS rooms ("
                    + "room_number INT PRIMARY KEY, room_type VARCHAR(30) NOT NULL, "
                    + "price DOUBLE NOT NULL, booked BOOLEAN NOT NULL DEFAULT FALSE)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS bookings ("
                    + "booking_id INT PRIMARY KEY, room_number INT NOT NULL, "
                    + "customer_name VARCHAR(100) NOT NULL, phone VARCHAR(30) NOT NULL, "
                    + "nights INT NOT NULL, "
                    + "FOREIGN KEY (room_number) REFERENCES rooms(room_number))");

            statement.executeUpdate("INSERT IGNORE INTO rooms VALUES "
                    + "(101,'Single',2500.00,FALSE),"
                    + "(102,'Single',2500.00,FALSE),"
                    + "(201,'Double',4000.00,FALSE),"
                    + "(202,'Double',4000.00,FALSE),"
                    + "(301,'Suite',6500.00,FALSE)");
        }
    }

    private static void loadData() throws SQLException {
        rooms.clear();
        bookings.clear();
        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT room_number, room_type, price, booked FROM rooms ORDER BY room_number")) {
            while (result.next()) {
                Room room = new Room(result.getInt("room_number"),
                        result.getString("room_type"), result.getDouble("price"));
                room.setBooked(result.getBoolean("booked"));
                rooms.add(room);
            }
        }

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT booking_id, room_number, customer_name, phone, nights "
                             + "FROM bookings ORDER BY booking_id")) {
            while (result.next()) {
                Room room = findRoom(result.getInt("room_number"));
                if (room != null) {
                    Booking booking = new Booking(result.getInt("booking_id"), room,
                            result.getString("customer_name"), result.getString("phone"),
                            result.getInt("nights"));
                    bookings.add(booking);
                    nextBookingId = Math.max(nextBookingId, booking.getBookingId() + 1);
                }
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n1. Display available rooms");
        System.out.println("2. Book a room");
        System.out.println("3. View bookings and charges");
        System.out.println("4. Cancel a booking");
        System.out.println("5. Exit");
    }

    private static void displayAvailableRooms() {
        System.out.println("\nAvailable rooms:");
        boolean found = false;
        for (Room room : rooms) {
            if (!room.isBooked()) {
                System.out.println("Room " + room.getRoomNumber() + " | " + room.getRoomType()
                        + " | Rs. " + String.format("%.2f", room.getPricePerNight()) + " per night");
                found = true;
            }
        }
        if (!found) System.out.println("No rooms are currently available.");
    }

    private static void bookRoom() {
        displayAvailableRooms();
        int roomNumber = readInteger("Enter the room number to book (0 to return): ");
        if (roomNumber == 0) return;

        Room selectedRoom = findRoom(roomNumber);
        if (selectedRoom == null || selectedRoom.isBooked()) {
            System.out.println("That room is not available.");
            return;
        }

        String name = readNonEmptyText("Customer name: ");
        String phone = readNonEmptyText("Phone number: ");
        int nights = readPositiveInteger("Number of nights: ");
        Booking booking = new Booking(nextBookingId, selectedRoom, name, phone, nights);
        try {
            saveBooking(booking);
            nextBookingId++;
            bookings.add(booking);
            selectedRoom.setBooked(true);
            System.out.println("Room booked successfully and saved to MySQL.");
            booking.display();
        } catch (SQLException exception) {
            System.out.println("Could not save booking: " + exception.getMessage());
        }
    }

    private static void saveBooking(Booking booking) throws SQLException {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO bookings (booking_id, room_number, customer_name, phone, nights) "
                            + "VALUES (?, ?, ?, ?, ?)");
                 PreparedStatement update = connection.prepareStatement(
                    "UPDATE rooms SET booked=TRUE WHERE room_number=? AND booked=FALSE")) {
                insert.setInt(1, booking.getBookingId());
                insert.setInt(2, booking.getRoom().getRoomNumber());
                insert.setString(3, booking.getCustomerName());
                insert.setString(4, booking.getPhoneNumber());
                insert.setInt(5, booking.getNights());
                insert.executeUpdate();

                update.setInt(1, booking.getRoom().getRoomNumber());
                if (update.executeUpdate() != 1) {
                    throw new SQLException("The room is no longer available.");
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private static void displayBookings() {
        if (bookings.isEmpty()) {
            System.out.println("\nThere are no current bookings.");
            return;
        }
        System.out.println("\nCurrent bookings:");
        for (Booking booking : bookings) booking.display();
    }

    private static void cancelBooking() {
        if (bookings.isEmpty()) {
            System.out.println("There are no bookings to cancel.");
            return;
        }
        int id = readInteger("Enter booking ID to cancel (0 to return): ");
        if (id == 0) return;

        Booking booking = null;
        for (Booking current : bookings) {
            if (current.getBookingId() == id) {
                booking = current;
                break;
            }
        }
        if (booking == null) {
            System.out.println("Booking ID not found.");
            return;
        }

        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement delete = connection.prepareStatement(
                         "DELETE FROM bookings WHERE booking_id=?");
                 PreparedStatement update = connection.prepareStatement(
                         "UPDATE rooms SET booked=FALSE WHERE room_number=?")) {
                delete.setInt(1, id);
                delete.executeUpdate();
                update.setInt(1, booking.getRoom().getRoomNumber());
                update.executeUpdate();
                connection.commit();

                booking.getRoom().setBooked(false);
                bookings.remove(booking);
                System.out.println("Booking cancelled. Room "
                        + booking.getRoom().getRoomNumber() + " is available again.");
            } catch (SQLException exception) {
                connection.rollback();
                System.out.println("Could not cancel booking: " + exception.getMessage());
            }
        } catch (SQLException exception) {
            System.out.println("Database error: " + exception.getMessage());
        }
    }

    private static Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) return room;
        }
        return null;
    }

    private static int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static int readPositiveInteger(String prompt) {
        while (true) {
            int value = readInteger(prompt);
            if (value > 0) return value;
            System.out.println("Enter a number greater than zero.");
        }
    }

    private static String readNonEmptyText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }
}
//pushing on git
//java -cp ".;lib\mysql-connector-j-26.10.0.jar" HotelRoomBookingSystem

