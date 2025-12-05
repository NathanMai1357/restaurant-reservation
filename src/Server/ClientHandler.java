package Server;

import Client.Request;
import Client.Response;
import database.Database;
import database.RestaurantConfig;
import reservation.Reservation;
import reservation.ReservationManager;
import seating.AvailabilityManager;
import seating.SeatingChart;
import seating.Table;
import user.User;
import user.UserManager;

import java.io.*;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * ClientHandler - Handles one client connection to the server.
 * <p>
 * This class takes requests from clients and talks to the database
 * to do things like create users and make reservations.
 * Each client gets their own ClientHandler that runs in a thread.
 *
 * @author Ajay Bharanidhar abharan
 * @version 2.0
 */
public class ClientHandler implements Runnable, ClientHandlerInterface {

    private Socket socket;
    private Database database;
    private UserManager userManager;
    private ReservationManager reservationManager;
    private AvailabilityManager availabilityManager;
    private RestaurantConfig restaurantConfig;

    private ObjectInputStream in;
    private ObjectOutputStream out;
    private User currentUser;

    /**
     * Creates a ClientHandler for one client.
     *
     * @param socket              the connection to the client
     * @param database            the database
     * @param userManager         manages users
     * @param reservationManager  manages reservations
     * @param availabilityManager checks table availability
     * @param restaurantConfig    restaurant settings
     */
    public ClientHandler(Socket socket,
            Database database,
            UserManager userManager,
            ReservationManager reservationManager,
            AvailabilityManager availabilityManager,
            RestaurantConfig restaurantConfig) {
        this.socket = socket;
        this.database = database;
        this.userManager = userManager;
        this.reservationManager = reservationManager;
        this.availabilityManager = availabilityManager;
        this.restaurantConfig = restaurantConfig;
    }

    /**
     * // core logic for processing commands
     */

    @Override
    public void handleClient() {
        run();
    }

    /**
     * Runs the handler to process client requests.
     * <p>
     * Reads requests from the client, handles them, and sends back responses.
     * Keeps running until the client disconnects or sends EXIT.
     */
    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            // Using Object instead of Buffered Writer because request is an object
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                Request request = (Request) in.readObject();
                String action = request.getAction();

                if (action == null) {
                    Response errorResponse = new Response(false, "Invalid request: no action specified");
                    out.writeObject(errorResponse);
                    out.flush();
                    continue;
                }

                Response response = handleRequest(request);
                out.writeObject(response);
                out.flush();

                if ("EXIT".equalsIgnoreCase(action)) {
                    break;
                }
            }

        } catch (EOFException e) {
            // Client disconnected
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            // Request or Response class not found
        } finally {
            try {
                if (in != null)
                    in.close();
                if (out != null)
                    out.close();
                if (socket != null)
                    socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Sends a request to the right method based on what action it is.
     *
     * @param request the request from the client
     * @return a Response with the result
     */
    private Response handleRequest(Request request) {
        String action = request.getAction();

        try {
            switch (action.toUpperCase()) {
                case "LOGIN":
                    return handleLogin(request);

                case "REGISTER":
                    return handleRegister(request);

                case "UPDATE_USER":
                    return handleUpdateUser(request);

                case "DELETE_USER":
                    return handleDeleteUser(request);

                case "GET_USER":
                    return handleGetUser(request);

                case "CREATE_RESERVATION":
                    return handleCreateReservation(request);

                case "CANCEL_RESERVATION":
                    return handleCancelReservation(request);

                case "GET_RESERVATION":
                    return handleGetReservation(request);

                case "GET_USER_RESERVATIONS":
                    return handleGetUserReservations(request);

                case "GET_RESERVATIONS_BY_DATE":
                    return handleGetReservationsByDate(request);

                case "GET_AVAILABLE_TABLES":
                    return handleGetAvailableTables(request);

                case "CHECK_TABLE_AVAILABILITY":
                    return handleCheckTableAvailability(request);

                case "GET_SEATING_CHART":
                    return handleGetSeatingChart();

                case "GET_TABLE":
                    return handleGetTable(request);

                case "CHANGE_CONFIG":
                case "UPDATE_RESTAURANT_CONFIG":
                    return handleUpdateRestaurantConfig(request);

                case "GET_RESTAURANT_CONFIG":
                    return handleGetRestaurantConfig();

                case "SET_PRICING":
                    return handleSetPricing(request);

                case "SET_HOURS":
                    return handleSetHours(request);

                case "ADD_TABLE":
                    return handleAddTable(request);

                case "REMOVE_TABLE":
                    return handleRemoveTable(request);

                case "LOCK_SECTION":
                    return handleLockSection(request);

                case "UNLOCK_SECTION":
                    return handleUnlockSection(request);

                case "CALCULATE_RESERVATION_PRICE":
                    return handleCalculateReservationPrice(request);

                case "EXIT":
                    return new Response(true, "Goodbye!");

                default:
                    return new Response(false, "Unknown action: " + action);
            }
        } catch (Exception e) {
            return new Response(false, "Error processing request");
        }
    }

    /**
     * Logs in a user.
     * <p>
     * Checks if the username and password are correct.
     *
     * @param request the login request with username and password
     * @return a Response saying if login worked or not
     */
    private Response handleLogin(Request request) {
        String username = request.getUsername();
        String password = request.getPassword();

        if (username == null || password == null) {
            return new Response(false, "Username and password required");
        }

        User user = database.authenticateUser(username, password);
        if (user != null) {
            currentUser = user;
            String message = "Login successful";
            if (user.isAdmin()) {
                message = message + " (Admin access granted)";
            }
            return new Response(true, message);
        } else {
            return new Response(false, "Invalid username or password");
        }
    }

    /**
     * Checks if the current user is logged in and is an admin.
     *
     * @return true if user is logged in and is admin, false otherwise
     */
    private boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    /**
     * Registers a new user.
     * <p>
     * Makes a new account if the username and email are not already used.
     *
     * @param request the request with username, password, email, and credit card
     * @return a Response saying if registration worked or not
     */
    private Response handleRegister(Request request) {
        String username = request.getUsername();
        String password = request.getPassword();
        String email = request.getEmail();
        String creditCard = request.getCreditCard();

        if (username == null || password == null || email == null || creditCard == null) {
            return new Response(false, "Username, password, email, and credit card required");
        }

        if (database.userExists(username)) {
            return new Response(false, "Username already exists");
        }

        if (database.emailExists(email)) {
            return new Response(false, "Email already registered");
        }

        User newUser = new User(username, password, email, creditCard);
        database.addUser(newUser);
        database.saveAllData();

        return new Response(true, "Registration successful");
    }

    /**
     * Updates a user's information.
     * <p>
     * Changes the user's password, email, or credit card if given.
     *
     * @param request the request with username and new info
     * @return a Response saying if update worked or not
     */
    private Response handleUpdateUser(Request request) {
        String username = request.getUsername();
        User user = database.getUserByUsername(username);

        if (user == null) {
            return new Response(false, "User not found");
        }

        if (request.getPassword() != null) {
            user.setPassword(request.getPassword());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getCreditCard() != null) {
            user.setCreditCardNumber(request.getCreditCard());
        }

        database.updateUser(user);
        database.saveAllData();

        return new Response(true, "User updated successfully");
    }

    /**
     * Deletes a user.
     * <p>
     * Removes the user from the database.
     *
     * @param request the request with the username to delete
     * @return a Response saying if deletion worked or not
     */
    private Response handleDeleteUser(Request request) {
        String username = request.getUsername();

        if (!database.userExists(username)) {
            return new Response(false, "User not found");
        }

        database.deleteUser(username);
        database.saveAllData();

        return new Response(true, "User deleted successfully");
    }

    /**
     * Gets user information.
     * <p>
     * Returns the user's info as comma separated values.
     *
     * @param request the request with the username
     * @return a Response with the user data or error message
     */
    private Response handleGetUser(Request request) {
        String username = request.getUsername();
        User user = database.getUserByUsername(username);

        if (user == null) {
            return new Response(false, "User not found");
        }

        String userData = user.getUsername() + "," + user.getPassword() + "," +
                user.getEmail() + "," + user.getCreditCardNumber();
        Response response = new Response(true, "User found");
        response.setFileData(userData);
        return response;
    }

    /**
     * Creates a new reservation.
     * <p>
     * Makes a reservation if the table is free at that time.
     *
     * @param request the request with user, table, date, start time, end time, and
     *                party size
     * @return a Response saying if reservation was created or not
     */
    private Response handleCreateReservation(Request request) {
        String username = request.getUsername();
        String tableId = request.getTableId();
        LocalDate date = request.getDate();
        LocalTime startTime = request.getStartTime();
        LocalTime endTime = request.getEndTime();
        int partySize = request.getPartySize();

        if (username == null || tableId == null || date == null ||
                startTime == null || endTime == null) {
            return new Response(false, "Missing required reservation information");
        }

        User user = database.getUserByUsername(username);
        if (user == null) {
            return new Response(false, "User not found");
        }

        Table table = database.getTableByID(tableId);
        if (table == null) {
            return new Response(false, "Table not found");
        }

        boolean success = reservationManager.createReservation(
                user, date, startTime, endTime, partySize, tableId, table.getSection());

        if (success) {
            database.saveAllData();
            List<Reservation> userReservations = database.getReservationsByUser(user);
            String reservationId = userReservations.get(userReservations.size() - 1).getId();

            Response response = new Response(true, "Reservation created successfully");
            response.setReservationId(reservationId);
            return response;
        } else {
            return new Response(false, "Unable to create reservation");
        }
    }

    /**
     * Cancels a reservation.
     * <p>
     * Removes the reservation from the database.
     *
     * @param request the request with the reservation ID
     * @return a Response saying if cancellation worked or not
     */
    private Response handleCancelReservation(Request request) {
        String reservationId = request.getReservationId();

        if (reservationId == null) {
            return new Response(false, "Reservation ID required");
        }

        boolean success = reservationManager.cancelReservation(reservationId);
        if (success) {
            database.saveAllData();
            return new Response(true, "Reservation cancelled successfully");
        } else {
            return new Response(false, "Reservation not found");
        }
    }

    /**
     * Gets a specific reservation.
     * <p>
     * Returns the reservation details as comma separated values.
     *
     * @param request the request with the reservation ID
     * @return a Response with the reservation data or error message
     */
    private Response handleGetReservation(Request request) {
        String reservationId = request.getReservationId();

        if (reservationId == null) {
            return new Response(false, "Reservation ID required");
        }

        Reservation reservation = database.getReservationByID(reservationId);
        if (reservation == null) {
            return new Response(false, "Reservation not found");
        }

        String resData = reservation.toFileString();
        Response response = new Response(true, "Reservation found");
        response.setFileData(resData);
        return response;
    }

    /**
     * Gets all reservations for a user.
     * <p>
     * Returns all the user's reservations.
     *
     * @param request the request with the username
     * @return a Response with the reservations or error message
     */
    private Response handleGetUserReservations(Request request) {
        String username = request.getUsername();

        if (username == null) {
            return new Response(false, "Username required");
        }

        User user = database.getUserByUsername(username);
        if (user == null) {
            return new Response(false, "User not found");
        }

        List<Reservation> reservations = database.getReservationsByUser(user);
        String data = "";

        for (int i = 0; i < reservations.size(); i++) {
            data = data + reservations.get(i).toFileString();
            if (i < reservations.size() - 1) {
                data = data + "\n";
            }
        }

        String message = "Found " + reservations.size() + " reservations";
        Response response = new Response(true, message);
        response.setFileData(data);
        return response;
    }

    /**
     * Gets all reservations for a date.
     * <p>
     * Returns all reservations on that date.
     *
     * @param request the request with the date
     * @return a Response with the reservations or error message
     */
    private Response handleGetReservationsByDate(Request request) {
        LocalDate date = request.getDate();

        if (date == null) {
            return new Response(false, "Date required");
        }

        List<Reservation> reservations = database.getReservationsByDate(date);
        String data = "";

        for (int i = 0; i < reservations.size(); i++) {
            data = data + reservations.get(i).toFileString();
            if (i < reservations.size() - 1) {
                data = data + "\n";
            }
        }

        String message = "Found " + reservations.size() + " reservations";
        Response response = new Response(true, message);
        response.setFileData(data);
        return response;
    }

    /**
     * Finds available tables.
     * <p>
     * Returns tables that are free during the given time.
     *
     * @param request the request with date, start time, and end time
     * @return a Response with available tables or error message
     */
    private Response handleGetAvailableTables(Request request) {
        LocalDate date = request.getDate();
        LocalTime startTime = request.getStartTime();
        LocalTime endTime = request.getEndTime();

        if (date == null || startTime == null || endTime == null) {
            return new Response(false, "Date, start time, and end time required");
        }

        int partySize = request.getPartySize();
        List<Table> availableTables = availabilityManager.getAvailableTables(
                date, startTime, endTime, partySize);

        StringBuilder dataBuilder = new StringBuilder();
        for (int i = 0; i < availableTables.size(); i++) {
            Table table = availableTables.get(i);
            if (i > 0) {
                dataBuilder.append("\n");
            }
            dataBuilder.append(table.getId()).append(",")
                    .append(table.getCapacity()).append(",")
                    .append(table.getSection()).append(",")
                    .append(table.isLocked());
        }

        String message = "Found " + availableTables.size() + " available tables";
        Response response = new Response(true, message);
        response.setFileData(dataBuilder.toString());
        return response;
    }

    /**
     * Checks if a table is available.
     * <p>
     * Checks if the table is free during the given time.
     *
     * @param request the request with table ID, date, start time, and end time
     * @return a Response saying if the table is available or not
     */
    private Response handleCheckTableAvailability(Request request) {
        String tableId = request.getTableId();
        LocalDate date = request.getDate();
        LocalTime startTime = request.getStartTime();
        LocalTime endTime = request.getEndTime();

        if (tableId == null || date == null || startTime == null || endTime == null) {
            return new Response(false, "Table ID, date, start time, and end time required");
        }

        boolean available = availabilityManager.isTableAvailable(tableId, date, startTime, endTime);

        if (available) {
            return new Response(true, "Table is available");
        } else {
            return new Response(false, "Table is not available");
        }
    }

    /**
     * Gets the seating chart.
     * <p>
     * Returns all tables in the restaurant.
     *
     * @return a Response with the seating chart data
     */
    private Response handleGetSeatingChart() {
        List<Table> tables = database.getSeatingChart().getAllTables();

        String data = "";
        for (int i = 0; i < tables.size(); i++) {
            Table table = tables.get(i);
            data = data + table.getId() + "," + table.getCapacity() + "," +
                    table.getSection() + "," + table.isLocked();
            if (i < tables.size() - 1) {
                data = data + "\n";
            }
        }

        Response response = new Response(true, "Seating chart retrieved");
        response.setFileData(data);
        return response;
    }

    /**
     * Gets information about a table.
     * <p>
     * Returns the table's details.
     *
     * @param request the request with the table ID
     * @return a Response with the table data or error message
     */
    private Response handleGetTable(Request request) {
        String tableId = request.getTableId();

        if (tableId == null) {
            return new Response(false, "Table ID required");
        }

        Table table = database.getTableByID(tableId);
        if (table == null) {
            return new Response(false, "Table not found");
        }

        String tableData = table.getId() + "," + table.getCapacity() + "," +
                table.getSection() + "," + table.isLocked();

        Response response = new Response(true, "Table found");
        response.setFileData(tableData);
        return response;
    }

    /**
     * Updates the restaurant configuration (admin operation).
     *
     * @param request the request containing configuration changes
     * @return a Response indicating success or failure
     */
    private Response handleUpdateRestaurantConfig(Request request) {
        RestaurantConfig config = database.getRestaurantConfig();
        if (config == null) {
            return new Response(false, "Restaurant configuration not available");
        }

        boolean changed = false;
        StringBuilder notes = new StringBuilder();

        LocalTime openTime = request.getConfigOpenTime();
        LocalTime closeTime = request.getConfigCloseTime();
        if (openTime != null || closeTime != null) {
            if (openTime == null || closeTime == null) {
                return new Response(false, "Provide both open and close times");
            }
            if (!closeTime.isAfter(openTime)) {
                return new Response(false, "Close time must be after open time");
            }
            config.setHoursOfOperation(openTime, closeTime);
            notes.append("hours updated; ");
            changed = true;
        }

        Double basePrice = request.getConfigBasePrice();
        if (basePrice != null) {
            if (basePrice <= 0) {
                return new Response(false, "Base price must be positive");
            }
            config.setBasePricePerPerson(basePrice);
            notes.append("base price updated; ");
            changed = true;
        }

        String sectionName = request.getConfigSectionName();
        Double sectionMultiplier = request.getConfigSectionMultiplier();
        if (sectionName != null || sectionMultiplier != null) {
            if (sectionName == null || sectionMultiplier == null) {
                return new Response(false, "Need section name and multiplier together");
            }
            if (sectionMultiplier <= 0) {
                return new Response(false, "Multiplier must be positive");
            }
            config.setPriceMultiplierForSection(sectionName, sectionMultiplier);
            notes.append("multiplier for ").append(sectionName).append("; ");
            changed = true;
        }

        String lockSection = request.getConfigLockSectionName();
        Boolean lock = request.getConfigLockSectionState();
        if (lockSection != null || lock != null) {
            if (lockSection == null || lock == null) {
                return new Response(false, "Need section name and lock flag together");
            }
            if (lock) {
                config.addLockedSection(lockSection);
                notes.append("locked ").append(lockSection).append("; ");
            } else {
                config.removeLockedSection(lockSection);
                notes.append("unlocked ").append(lockSection).append("; ");
            }
            changed = true;
        }

        if (!changed) {
            return new Response(false, "Provide at least one config value");
        }

        database.updateRestaurantConfig(config);

        if (notes.length() >= 2) {
            notes.setLength(notes.length() - 2);
        }
        return new Response(true, notes.length() > 0 ? notes.toString() : "Restaurant configuration updated");
    }

    /**
     * Gets the restaurant configuration.
     * <p>
     * Returns the restaurant settings like hours and prices.
     *
     * @return a Response with the restaurant config data
     */
    private Response handleGetRestaurantConfig() {
        RestaurantConfig config = database.getRestaurantConfig();

        String configData = config.getOpenTime() + "," + config.getCloseTime() + "," +
                config.getBasePricePerPerson();

        Response response = new Response(true, "Restaurant config retrieved");
        response.setFileData(configData);
        return response;
    }

    /**
     * Sets pricing for a section.
     * <p>
     * Updates the price multiplier for a specific restaurant section.
     * Admin access required.
     *
     * @param request the request with section name and price multiplier
     * @return a Response saying if pricing was updated
     */
    private Response handleSetPricing(Request request) {
        if (!isAdmin()) {
            return new Response(false, "Admin access required");
        }

        String section = request.getConfigSectionName();
        Double multiplier = request.getConfigSectionMultiplier();

        if (section == null || section.trim().isEmpty()) {
            return new Response(false, "Section name required");
        }

        if (multiplier == null || multiplier <= 0) {
            return new Response(false, "Price multiplier must be greater than 0");
        }

        RestaurantConfig config = database.getRestaurantConfig();
        config.setPriceMultiplierForSection(section, multiplier);
        database.updateRestaurantConfig(config);
        database.saveAllData();

        return new Response(true, "Pricing updated for section " + section);
    }

    /**
     * Sets restaurant hours.
     * <p>
     * Updates the opening and closing times.
     * Admin access required.
     *
     * @param request the request with opening and closing times
     * @return a Response saying if hours were updated
     */
    private Response handleSetHours(Request request) {
        if (!isAdmin()) {
            return new Response(false, "Admin access required");
        }

        LocalTime openTime = request.getConfigOpenTime();
        LocalTime closeTime = request.getConfigCloseTime();

        if (openTime == null || closeTime == null) {
            return new Response(false, "Opening and closing times required");
        }

        if (!openTime.isBefore(closeTime)) {
            return new Response(false, "Opening time must be before closing time");
        }

        RestaurantConfig config = database.getRestaurantConfig();
        config.setHoursOfOperation(openTime, closeTime);
        database.updateRestaurantConfig(config);
        database.saveAllData();

        return new Response(true, "Restaurant hours updated");
    }

    /**
     * Adds a new table.
     * <p>
     * Creates a new table and adds it to the seating chart.
     * Admin access required.
     *
     * @param request the request with table ID, capacity, and section
     * @return a Response saying if table was added
     */
    private Response handleAddTable(Request request) {
        if (!isAdmin()) {
            return new Response(false, "Admin access required");
        }

        String tableId = request.getTableId();
        Integer capacity = request.getCapacity();
        String section = request.getConfigSectionName();

        if (tableId == null || tableId.trim().isEmpty()) {
            return new Response(false, "Table ID required");
        }

        if (capacity == null || capacity <= 0) {
            return new Response(false, "Capacity must be greater than 0");
        }

        if (section == null || section.trim().isEmpty()) {
            return new Response(false, "Section required");
        }

        if (database.getTableByID(tableId) != null) {
            return new Response(false, "Table ID already exists");
        }

        Table newTable = new Table(tableId, capacity, section);
        database.getSeatingChart().addTable(newTable);
        database.saveAllData();

        return new Response(true, "Table added successfully");
    }

    /**
     * Removes a table.
     * <p>
     * Removes a table from the seating chart.
     * Admin access required.
     *
     * @param request the request with table ID
     * @return a Response saying if table was removed
     */
    private Response handleRemoveTable(Request request) {
        if (!isAdmin()) {
            return new Response(false, "Admin access required");
        }

        String tableId = request.getTableId();

        if (tableId == null || tableId.trim().isEmpty()) {
            return new Response(false, "Table ID required");
        }

        Table table = database.getTableByID(tableId);
        if (table == null) {
            return new Response(false, "Table not found");
        }

        database.getSeatingChart().removeTable(table);
        database.saveAllData();

        return new Response(true, "Table removed successfully");
    }

    /**
     * Locks a section.
     * <p>
     * Makes all tables in a section unavailable.
     * Admin access required.
     *
     * @param request the request with section name
     * @return a Response saying if section was locked
     */
    private Response handleLockSection(Request request) {
        if (!isAdmin()) {
            return new Response(false, "Admin access required");
        }

        String section = request.getConfigSectionName();

        if (section == null || section.trim().isEmpty()) {
            return new Response(false, "Section name required");
        }

        RestaurantConfig config = database.getRestaurantConfig();
        if (config.isSectionLocked(section)) {
            return new Response(false, "Section is already locked");
        }

        config.addLockedSection(section);
        database.updateRestaurantConfig(config);

        SeatingChart seatingChart = database.getSeatingChart();
        List<Table> allTables = seatingChart.getAllTables();
        for (Table table : allTables) {
            if (table != null && section.equals(table.getSection())) {
                table.setLocked(true);
            }
        }

        database.saveAllData();

        return new Response(true, "Section locked successfully");
    }

    /**
     * Unlocks a section.
     * <p>
     * Makes all tables in a section available again.
     * Admin access required.
     *
     * @param request the request with section name
     * @return a Response saying if section was unlocked
     */
    private Response handleUnlockSection(Request request) {
        if (!isAdmin()) {
            return new Response(false, "Admin access required");
        }

        String section = request.getConfigSectionName();

        if (section == null || section.trim().isEmpty()) {
            return new Response(false, "Section name required");
        }

        RestaurantConfig config = database.getRestaurantConfig();
        if (!config.isSectionLocked(section)) {
            return new Response(false, "Section is not locked");
        }

        config.removeLockedSection(section);
        database.updateRestaurantConfig(config);

        // Unlock all tables in this section
        SeatingChart seatingChart = database.getSeatingChart();
        List<Table> allTables = seatingChart.getAllTables();
        for (Table table : allTables) {
            if (table != null && section.equals(table.getSection())) {
                table.setLocked(false);
            }
        }

        database.saveAllData();

        return new Response(true, "Section unlocked successfully");
    }

    /**
     * Calculates the price for a reservation.
     * <p>
     * Uses the same calculation logic as when creating a reservation
     * to ensure consistency.
     *
     * @param request the request with section name and party size
     * @return a Response with the calculated price in fileData
     */
    private Response handleCalculateReservationPrice(Request request) {
        String section = request.getConfigSectionName();
        int partySize = request.getPartySize();

        if (section == null || partySize <= 0) {
            return new Response(false, "Section and party size required");
        }

        double price = reservationManager.calculatePrice(section, partySize);

        Response response = new Response(true, "Price calculated");
        response.setFileData(String.valueOf(price));
        return response;
    }

}