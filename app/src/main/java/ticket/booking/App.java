package ticket.booking;

import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.service.UserBookingService;
import ticket.booking.util.UserServiceUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public class App {

    public static void main(String[] args) {
        System.out.println("Running Train Booking System");
        Scanner scanner = new Scanner(System.in);
        int option = 0;
        UserBookingService userBookingService;
        User loggedInUser = null; // track logged-in user
        Train trainSelectedForBooking = null;

        try {
            userBookingService = new UserBookingService();
        } catch (IOException ex) {
            System.out.println("There is something wrong with loading users");
            return;
        }

        while (option != 7) {
            System.out.println("Choose option");
            System.out.println("1. Sign up");
            System.out.println("2. Login");
            System.out.println("3. Fetch Bookings");
            System.out.println("4. Search Trains");
            System.out.println("5. Book a Seat");
            System.out.println("6. Cancel my Booking");
            System.out.println("7. Exit the App");
            option = scanner.nextInt();

            switch (option) {
                case 1: // SIGNUP
                    System.out.println("Enter the username to signup");
                    String nameToSignUp = scanner.next();
                    System.out.println("Enter the password to signup");
                    String passwordToSignUp = scanner.next();
                    User userToSignup = new User(
                            nameToSignUp,
                            passwordToSignUp,
                            UserServiceUtil.hashPassword(passwordToSignUp),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );
                    if (userBookingService.signUp(userToSignup)) {
                        System.out.println("Signup successful!");
                    } else {
                        System.out.println("Signup failed!");
                    }
                    break;

                case 2: // LOGIN
                    System.out.println("Enter the username to login");
                    String nameToLogin = scanner.next();
                    System.out.println("Enter the password to login");
                    String passwordToLogin = scanner.next();

                    loggedInUser = new User(nameToLogin, passwordToLogin, null, null, null);
                    try {
                        userBookingService = new UserBookingService(loggedInUser);
                        if (userBookingService.loginUser()) {
                            System.out.println("Login successful!");
                        } else {
                            System.out.println("Login failed! Check username/password.");
                            loggedInUser = null;
                        }
                    } catch (IOException ex) {
                        System.out.println("Something went wrong");
                        loggedInUser = null;
                    }
                    break;

                case 3: // FETCH BOOKINGS
                    if (loggedInUser != null) {
                        System.out.println("Fetching your bookings");
                        userBookingService.fetchBookings();
                    } else {
                        System.out.println("Please login first!");
                    }
                    break;

                case 4: // SEARCH TRAINS
                    System.out.println("Type your source station");
                    String source = scanner.next();
                    System.out.println("Type your destination station");
                    String dest = scanner.next();

                    List<Train> trains = userBookingService.getTrains(source, dest);
                    if (trains.isEmpty()) {
                        System.out.println("No trains found!");
                        break;
                    }

                    int index = 1;
                    for (Train t : trains) {
                        System.out.println(index + ". Train id: " + t.getTrainId());
                        for (Map.Entry<String, String> entry : t.getStationTimes().entrySet()) {
                            System.out.println("   station " + entry.getKey() + " time: " + entry.getValue());
                        }
                        index++;
                    }

                    System.out.println("Select a train by typing the number (1-" + trains.size() + ")");
                    int trainChoice = scanner.nextInt();
                    if (trainChoice < 1 || trainChoice > trains.size()) {
                        System.out.println("Invalid choice");
                        break;
                    }
                    trainSelectedForBooking = trains.get(trainChoice - 1); // FIX index
                    break;

                case 5: // BOOK SEAT
                    if (loggedInUser == null) {
                        System.out.println("Please login first!");
                        break;
                    }
                    if (trainSelectedForBooking == null) {
                        System.out.println("Please search and select a train first!");
                        break;
                    }

                    List<List<Integer>> seats = userBookingService.fetchSeats(trainSelectedForBooking);
                    if (seats == null || seats.isEmpty()) {
                        System.out.println("No seats available!");
                        break;
                    }

                    System.out.println("Available seats (0 = free, 1 = booked):");
                    for (int r = 0; r < seats.size(); r++) {
                        for (int c = 0; c < seats.get(r).size(); c++) {
                            System.out.print(seats.get(r).get(c) + " ");
                        }
                        System.out.println();
                    }

                    System.out.println("Select the seat by typing row and column");
                    System.out.print("Enter the row: ");
                    int row = scanner.nextInt();
                    System.out.print("Enter the column: ");
                    int col = scanner.nextInt();

                    if (userBookingService.bookTrainSeat(trainSelectedForBooking, row, col)) {
                        System.out.println("Booked! Enjoy your journey");
                    } else {
                        System.out.println("Can't book this seat");
                    }
                    break;

                default:
                    break;
            }
        }
        scanner.close();
    }
}
