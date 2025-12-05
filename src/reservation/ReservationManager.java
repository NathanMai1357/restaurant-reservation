package reservation;

import database.Database;
import database.RestaurantConfig;
import user.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import seating.AvailabilityManager;
import seating.Table;

/**
 * Reservation Manager - Manages reservations from user
 * <p>
 * Creates new reservations (validates availability through AvailabilityManager).
 * Cancels existing reservations. Retrieves user's reservation.
 * Calculates pricing based on table and restaurant configuration.
 * Communicates with Database to store/retrieve reservation data and other things.
 * will be used with GUI to create and delete reservations
 *
 * @author Nathan Mai mai49
 * @version 1.0
 */
public class ReservationManager implements ReservationManagerInterface {
    private final Database database;
    private final RestaurantConfig config;
    private final AvailabilityManager availability;

    /**
     * Constructor for Reservation Manager
     *
     * @param database The database for getting reservations
     * @param config   The restaurant configuration
     * @param avail    The availability manager
     */
    public ReservationManager(Database database, RestaurantConfig config, AvailabilityManager avail) {
        this.database = database;
        this.config = config;
        this.availability = avail;
    }

    /**
     * Creates a new Reservation
     *
     * @param user      The user who created this reservation
     * @param start     the start date and time for this reservation
     * @param end       The end time for this reservation
     * @param partySize the number of people for this reservation
     * @param tableId   the table being booked
     * @param section   - used to calculate the price of the table? //Maybe unecessary
     * @return true if reservation created successfully, false if table is unavailable at this time
     */
    public boolean createReservation(User user, LocalDate date, LocalTime start, LocalTime end,
                                     int partySize, String tableId, String section) {
        //creates a reservation id
        if (user == null) {
            System.out.println("Error: User not found.");
            return false;
        }
        if (tableId == null || date == null || start == null || end == null) {
            return false;
        }

        Table table = database.getTableByID(tableId);
        if (table == null) {
            return false;
        }
        if (partySize > table.getCapacity()) {
            System.out.println("Party size exceeds table capacity.");
            return false;
        }

        if (!availability.isTableAvailable(tableId, date, start, end)) {
            return false;
        }
        double price = calculatePrice(section, partySize);
        if (!availability.markTableUnavailable(tableId, date, start, end)) {
            return false;
        }

        Reservation newReservation = new Reservation(UUID.randomUUID().toString(),
                user, date, start, end, partySize, tableId);
        newReservation.setSecurityDeposit(price);
        database.addReservation(newReservation);
        return true;
    }

    /**
     * Cancels a current Reservation
     *
     * @param reservationId The id for the reservation
     * @return true if reservation cancelled successfully, false if reservation not found
     */
    public boolean cancelReservation(String reservationId) {
        Reservation reservation = database.getReservationByID(reservationId);
        if (reservation == null) {
            return false;
        }

        User user = reservation.getUser();
        // Refund deposit if necessary
        if (reservation.getSecurityDeposit() > 0) {
            refundDeposit(user, reservation.getSecurityDeposit());
        }

        availability.markTableAvailable(reservation.getTableId(), reservation.getDate(),
                reservation.getStartTime(), reservation.getEndTime());
        database.removeReservation(reservationId);
        //GUI would call cancel reservation
        System.out.println("Reservation canceled for " + user.getUsername());
        return true;
    }

    /**
     * Calculates the price of a given reservation
     *
     * @param section   - where the table is a price multiplier
     * @param partySize - number of people is a price multiplier
     * @return the price of booking this table
     */
    public double calculatePrice(String section, int partySize) {
        double base = config.getBasePricePerPerson();
        return (base * partySize * config.getPriceMultiplierForSection(section));
    }

    /**
     * Refunds a Deposit - I am unsure if we need more implementation on this
     * should it be done elsewhere?
     *
     * @param user   - who to refund deposit to
     * @param amount - amount to be refunded
     */
    public void refundDeposit(User user, double amount) {
        System.out.println("Refunded $" + amount + " to " + user.getUsername());
    }

    /**
     * Gets all reservations from user
     *
     * @param user - the user who checked
     */
    public List<Reservation> getUserReservations(User user) {
        return database.getReservationsByUser(user);
    }

    /**
     * Gets all reservations
     */
    public List<Reservation> getAllReservations() {
        return database.getAllReservations();
    }

    /**
     * gets the Reservation object from reservationID
     *
     * @param id - the reservation id
     * @return Reservation - the reservation
     */
    public Reservation getReservationByID(String id) {
        return database.getReservationByID(id);
    }

    /**
     * Gets all reservations from a date
     *
     * @param date - the date to check reservations
     */
    public List<Reservation> getReservationsByDate(LocalDate date) {
        return database.getReservationsByDate(date);
    }
}