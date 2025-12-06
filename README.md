# CS180 - Team Project Restaurant Reservation

## Overview 
This project is a restaurant reservation management system designed for a static seating arrangement. It allows for user account creation, authentication, and basic data persistence. The system architecture is modular, with separate packages managing users, reservations, tables, availability, and database configuration.

## Server

Handles all client connections, processes requests, and manages communication between clients and the database. It ensures that reservations, table availability, and restaurant configurations are properly updated.  

**Classes:**

- **ReservationServer.java**
  Gets client connections on a specified port and dispatches a ClientHandler for each connected client. Manages all procedures. 

- **ReservationServerInterface.java**
  Interface defining methods for starting and stopping the server port.

- **ClientHandler.java**
  Handles one client connection, processes incoming request, and sends responses. Each client runs in its own thread, allowing multiple connections.

- **ClientHandlerInterface.java**
  Interface defining the core method for processing client requests. 

---

## Client 

Handles communication with the server, sends requests, receives responses, and provides basic operations for users. Such as registration, login, making or canceling reservation, and interacting with configurations. 

**GUI:**
- **LoginScreen.java**
  Represents the login where users enter their username and password to access their account or navigate to the registration screen.

- **Registration.java**
  Where users can create a new account, delete an existing account, and enter details such as username, password, email, and payment information. 

- **HomeScreen.java**
  Represents the main menu shown after the user logs in. From this screen the user can manage reservations by opening the seating chart view, cancel one of their existing reservations, or logout. It acts as the central hub of the application.

- **SeatingChartView.java**
  Displays an interactive seating chart for the reservation system. The user selects a date, via the JSpinner, up to 7 days in advance. The user can click an available table to reserve it. Then creates a reservation request. Dialog pops up and checkout screen is now available.   

- **AdminView.java**
  Provides administrative tools for managing the restaurant's configuration and reservation environment. An admin can set the restaurant's opening and closing hours, adjust pricing multipliers, lock of unlock sections. The screen presents all admin functions that are easy to use. 

- **Checkout.java**
  Serves as the final confirmation step before submitting a reservation. It displays a summary of all reservation details, including the date, time range, table, number with its section and the party size. When place reservation is clicked a request is sent and the confirmation screen will be visible. 

- **Confirmation.java**
  Appears immediately after a reservation is successfully created. It provides the user with a simple confirmation message. There is a close button that allows the user to exit the application. 

- **LoginScreenInterface.java**
  Interface defining public methods in Login Screen.

- **RegistrationInterface.java**
  Interface defining public methods for Registration screen.

- **HomeScreenInterface.java**
  Interface defining public methods for Home Screen. 

- **SeatingChartViewInterface.java**
  Interface defining public methods for Seating Chart. 

- **AdminViewInterface.java**
  Interface defining public methods for Admin View.

- **CheckoutInterface.java**
  Interface defining public methods for Checkout screen.

- **ConfirmationInterface.java**
  Interface defining public methods for confirmation screen. 

**Classes:**

- **ClientMain.java**
  Connects to the server, sends requests, receives responses, and manages disconnection. Includes a main method for starting the GUI.

- **ClientMainInterface.java**
  Interface defining the operations a client should support, including connecting, disconnecting, and sending requests. 

- **Request.java**
  Represents a request sent from the client to the server. Contains user data, reservation details, and configuration updates.

- **RequestInterface.java**
  Interface defining all getter and setter methods required for a Request object.

- **Response.java**
  Represents the server's response to a client request. Contains success status, messages, file data, and reservation ID.

- **ResponseInterface.java**
  Interface for the required methods for any server-client response object. 

---

## User Account System

The User Account System manages the creation, authentication, and deletion of user accounts. It ensures that each username is unique and that credentials are securely stored for login. 

**Classes:**

- **User.java**  
  Represents an individual user account. Stores user-related data such as username, password, email, and payment information.

- **UserInterface.java**  
  Interface defining the core operations that a User class must implement.

- **UserManager.java**  
  Manages user creation, login authentication, and account deletion. Interacts with the database to store and retrieve user information.

- **UserManagerInterface.java**  
  Interface defining required methods for managing users and their accounts.

---

## Reservation System

The Reservation System manages the booking, viewing, and cancellation of reservations. It validates reservation availability, party size, and associated user data.

**Classes:**

- **Reservation.java**  
  Represents an individual reservation. Contains details such as user reference, date/time, party size, and table assignment.

- **ReservationInterface.java**  
  Interface defining the properties and methods required for reservation objects.

- **ReservationManager.java**  
  Handles reservation creation and cancellation. Coordinates with the availability manager to confirm table availability and calculates pricing.

- **ReservationManagerInterface.java**  
  Interface defining operations for managing reservations, ensuring consistency across implementations.

---

## Seating and Availability System

This system defines and manages the restaurant’s tables and seating layout. It determines table availability and allows for sections to be locked or unlocked for events.

**Classes:**

- **Table.java**  
  Represents a physical table in the restaurant. Includes properties such as table ID, capacity, section, price, and locked status.

- **TableInterface.java**  
  Interface defining required table properties and behaviors.

- **SeatingChart.java**  
  Manages all tables in the restaurant. Supports adding or removing tables and locking sections for special events.

- **SeatingChartInterface.java**  
  Defines methods and properties that a seating chart must implement.

- **AvailabilityManager.java**  
  Determines which tables are available based on reservation times, capacity, and lock status.

- **AvailabilityManagerInterface.java**  
  Interface outlining required methods for checking and managing table availability.

- **Booking.java**
  Represents a reservation booking with a date, start time, and an end time for that specific reservation.

- **BookingInterface.java**
  Interface defining all required methods for booking a reservation. 

---

# Database and Configuration System

The Database and Configuration System provides data persistence and overall restaurant configuration management. It stores all user, reservation, and seating data, ensuring that information is retained after program termination.

**Classes:**

- **Database.java**  
  Acts as the central storage hub for users, reservations, seating charts, and configuration data. Handles file I/O operations for reading and writing data.

- **DatabaseInterface.java**  
  Interface specifying the required methods for database functionality, including data retrieval, updates, and storage.

- **RestaurantConfiguration.java**  
  Stores restaurant-wide settings such as hours of operation, section locks, and pricing configurations.

- **RestaurantConfigurationInterface.java**  
  Defines operations for accessing and modifying configuration data.

---

# Testing System

The Testing System verifies that each class and interface functions as expected. JUnit is used to ensure the correctness of the core operations.

**Classes:**

- **UserTest.java**  
  Tests user object creation, ensuring that user data such as username and password are correctly stored and retrieved.

- **UserManagerTest.java**  
  Verifies account creation, authentication, and deletion through the UserManager class.

- **ReservationTest.java**  
  Ensures that reservation objects are properly initialized with correct user, date/time, and party size information.

- **ReservationManagerTest.java**  
  Tests reservation creation, cancellation, and retrieval, confirming that the ReservationManager coordinates properly with availability systems.

- **TableTest.java**  
  Validates correct table creation and confirms that properties such as ID, capacity, and section are stored accurately.

- **SeatingChartTest.java**  
  Tests the addition and removal of tables, as well as locking and unlocking seating sections.

- **BookingTest.java**
  Tests and through the bookings. Make sure there if there is an available time and date for your booking

- **AvailabilityManagerTest.java**  
  Confirms that available tables are identified correctly based on capacity, reservation time, and lock status.

- **DatabaseTest.java**  
  Verifies file I/O functionality, ensuring that data persistence and retrieval work as expected across program executions.

- **RestaurantConfigTest.java**  
  Tests restaurant configuration parameters such as hours of operation, locked sections, and other system-wide settings.

- **RequestTest.java**
  Tests that all Request fields (user info, reservation details, table data, and config settings) are correctly stored and retrieved.

- **ResponseTest.java**
  Ensures that Response objects correctly store and return success status, messages, file data, and reservation IDs, including proper handling of null values.

- **ClientHandlerTest.java**
  Verifies that the server correctly processes client request, login, logic, and configuration updates.

- **ReservationServerTest.java**
  Tests that the server initializes with the correct port and that stat, stop and termination works correctly.  

## Instructions to Compile and Run

All tests can be executed through **JUnit** to ensure each component functions correctly.

To launch the Restaurant Reservation Management System, follow these steps:
1.	Start the Server
Navigate to the server directory and run the server file located at:
src/Server/ReservationServer.java
The server must be running before any clients can connect to it.
2.	Start the Client
After the server is running, navigate to the client directory and run:
src/Client/ClientMain.java
This will start the client application and automatically attempt to connect to the server.
3.	Use the Login Screen
Once the client launches, a login screen will appear. From here, follow the on-screen prompts to either log in with an existing account or register a new one.

**Jack McCormick - Submitted Report on Brightspace**

**Jack McCormick - Submitted Vocareum workspace**

**Jack McCormick - Submitted Presentation Link on BrightSpace**
