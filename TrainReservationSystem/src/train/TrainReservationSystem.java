package train;

import java.sql.*;
import java.util.Scanner;

public class TrainReservationSystem {

    private static final String url = "jdbc:mysql://localhost:3306/train_db";
    private static final String username = "root";
    private static final String password = "Nivedha@27";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        try {
            Connection connection = DriverManager.getConnection(url, username, password);

            while (true) {
                System.out.println();
                System.out.println("TRAIN RESERVATION SYSTEM");
                Scanner scanner = new Scanner(System.in);
                System.out.println("1. Book a Ticket");
                System.out.println("2. View All Bookings");
                System.out.println("3. Get Seat Number");
                System.out.println("4. Update Booking");
                System.out.println("5. Cancel Booking");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");
                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        bookTicket(connection, scanner);
                        break;
                    case 2:
                        viewBookings(connection);
                        break;
                    case 3:
                        getSeatNumber(connection, scanner);
                        break;
                    case 4:
                        updateBooking(connection, scanner);
                        break;
                    case 5:
                        cancelBooking(connection, scanner);
                        break;
                    case 0:
                        exit();
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }

        } catch (SQLException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // ----------------------------------------------------------------------------------------
    // BOOK TICKET
    // ----------------------------------------------------------------------------------------
    private static void bookTicket(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter passenger name: ");
            String passengerName = scanner.next();
            scanner.nextLine();

            System.out.print("Enter train number: ");
            int trainNumber = scanner.nextInt();

            System.out.print("Enter seat number: ");
            int seatNumber = scanner.nextInt();

            System.out.print("Enter contact number: ");
            String contactNumber = scanner.next();

            String sql = "INSERT INTO bookings (passenger_name, train_number, seat_number, contact_number) " +
                    "VALUES ('" + passengerName + "', " + trainNumber + ", " + seatNumber + ", '" + contactNumber + "')";

            Statement statement = connection.createStatement();
            int affectedRows = statement.executeUpdate(sql);

            if (affectedRows > 0) {
                System.out.println("Ticket booked successfully!");
            } else {
                System.out.println("Ticket booking failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ----------------------------------------------------------------------------------------
    // VIEW ALL BOOKINGS
    // ----------------------------------------------------------------------------------------
    private static void viewBookings(Connection connection) throws SQLException {

        String sql = "SELECT booking_id, passenger_name, train_number, seat_number, contact_number, booking_date FROM bookings";

        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(sql);

        System.out.println("All Train Bookings:");
        System.out.println("+-------------+-----------------+--------------+---------------+----------------------+--------------------------+");
        System.out.println("| Booking ID  | Passenger Name  | Train Number | Seat Number   | Contact Number      | Booking Date             |");
        System.out.println("+-------------+-----------------+--------------+---------------+----------------------+--------------------------+");

        while (resultSet.next()) {
            int bookingId = resultSet.getInt("booking_id");
            String passengerName = resultSet.getString("passenger_name");
            int trainNumber = resultSet.getInt("train_number");
            int seatNumber = resultSet.getInt("seat_number");
            String contactNumber = resultSet.getString("contact_number");
            String bookingDate = resultSet.getTimestamp("booking_date").toString();

            System.out.printf("| %-11d | %-15s | %-12d | %-13d | %-20s | %-24s |\n",
                    bookingId, passengerName, trainNumber, seatNumber, contactNumber, bookingDate);
        }

        System.out.println("+-------------+-----------------+--------------+---------------+----------------------+--------------------------+");
    }

    // ----------------------------------------------------------------------------------------
    // GET SEAT NUMBER USING BOOKING ID + PASSENGER NAME
    // ----------------------------------------------------------------------------------------
    private static void getSeatNumber(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter booking ID: ");
            int bookingId = scanner.nextInt();

            System.out.print("Enter passenger name: ");
            String name = scanner.next();

            String sql = "SELECT seat_number FROM bookings " +
                    "WHERE booking_id = " + bookingId + " AND passenger_name = '" + name + "'";

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);

            if (resultSet.next()) {
                int seatNumber = resultSet.getInt("seat_number");
                System.out.println("Seat Number: " + seatNumber);
            } else {
                System.out.println("Booking not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ----------------------------------------------------------------------------------------
    // UPDATE BOOKING
    // ----------------------------------------------------------------------------------------
    private static void updateBooking(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter booking ID to update: ");
            int bookingId = scanner.nextInt();
            scanner.nextLine();

            if (!bookingExists(connection, bookingId)) {
                System.out.println("No booking found for this ID.");
                return;
            }

            System.out.print("Enter new passenger name: ");
            String newName = scanner.nextLine();

            System.out.print("Enter new train number: ");
            int newTrainNumber = scanner.nextInt();

            System.out.print("Enter new seat number: ");
            int newSeatNumber = scanner.nextInt();

            System.out.print("Enter new contact number: ");
            String newContactNumber = scanner.next();

            String sql = "UPDATE bookings SET passenger_name = '" + newName +
                    "', train_number = " + newTrainNumber +
                    ", seat_number = " + newSeatNumber +
                    ", contact_number = '" + newContactNumber +
                    "' WHERE booking_id = " + bookingId;

            Statement statement = connection.createStatement();
            int rows = statement.executeUpdate(sql);

            if (rows > 0) {
                System.out.println("Booking updated successfully!");
            } else {
                System.out.println("Update failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ----------------------------------------------------------------------------------------
    // DELETE / CANCEL BOOKING
    // ----------------------------------------------------------------------------------------
    private static void cancelBooking(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter booking ID to cancel: ");
            int bookingId = scanner.nextInt();

            if (!bookingExists(connection, bookingId)) {
                System.out.println("Booking not found.");
                return;
            }

            String sql = "DELETE FROM bookings WHERE booking_id = " + bookingId;

            Statement statement = connection.createStatement();
            int rows = statement.executeUpdate(sql);

            if (rows > 0) {
                System.out.println("Booking canceled successfully!");
            } else {
                System.out.println("Cancellation failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ----------------------------------------------------------------------------------------
    // CHECK IF BOOKING EXISTS
    // ----------------------------------------------------------------------------------------
    private static boolean bookingExists(Connection connection, int bookingId) {
        try {
            String sql = "SELECT booking_id FROM bookings WHERE booking_id = " + bookingId;

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);

            return resultSet.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ----------------------------------------------------------------------------------------
    // EXIT FUNCTION
    // ----------------------------------------------------------------------------------------
    public static void exit() throws InterruptedException {
        System.out.print("Exiting System");
        int i = 5;
        while (i != 0) {
            System.out.print(".");
            Thread.sleep(1000);
            i--;
        }
        System.out.println();
        System.out.println("Thank You for Using Train Reservation System!");
    }
}
