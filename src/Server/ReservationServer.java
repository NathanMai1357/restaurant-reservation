package Server;

import database.Database;
import database.RestaurantConfig;
import reservation.ReservationManager;
import seating.AvailabilityManager;
import user.UserManager;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

//USING PORT 4231
/**
 * ReservationServer - The main server responsible for handling
 * client connections. Also supports lifecycle synchronization and
 * shutdown with atomic boolean.
 *
 * @author Nathan Mai
 * @version 1.0
 */
public class ReservationServer implements Runnable, ReservationServerInterface {

    private final int port;
    private final ExecutorService clientPool;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final Object lifecycleLock = new Object();

    private final UserManager userManager;
    private final ReservationManager reservationManager;
    private final AvailabilityManager availabilityManager;
    private final Database database;
    private final RestaurantConfig restaurantConfig;

    private ServerSocket serverSocket;
    private Thread serverThread;
    /**
     * Represents a ReservationServer- used to open
     * a new Server Socket on specific ports
     *
     * @param port                the TCP port to listen on
     * @param userManager         manages user authentication and registration
     * @param reservationManager  handles all reservation operations
     * @param availabilityManager handles table/seat availability lookups
     * @param database            persistent storage backend
     * @param restaurantConfig    configuration settings such as hours and seating
     */
    public ReservationServer(int port,
                             UserManager userManager,
                             ReservationManager reservationManager,
                             AvailabilityManager availabilityManager,
                             Database database,
                             RestaurantConfig restaurantConfig) {
        this.port = port;
        this.userManager = userManager;
        this.reservationManager = reservationManager;
        this.availabilityManager = availabilityManager;
        this.database = database;
        this.restaurantConfig = restaurantConfig;
        this.clientPool = Executors.newCachedThreadPool();
    }

    /**
     * Returns the port the server listens on.
     *
     * @return the server's port number
     */
    @Override
    public int getPort() {
        return port;
    }
    /**
     * Starts the server if it is not already running.
     */
    @Override
    public void start() {
        synchronized (lifecycleLock) {
            if (running.get()) {
                return;
            }
            running.set(true);
            serverThread = new Thread(this, "ReservationServer-" + port);
            serverThread.start();
        }
    }
    /**
     * Stops the server and releases all resources.
     */
    @Override
    public void stop() {
        synchronized (lifecycleLock) {
            running.set(false);
            if (serverSocket != null && !serverSocket.isClosed()) {
                try {
                    serverSocket.close();
                } catch (IOException ignored) {
                    System.err.println("Could not close server socket");
                }
            }
            clientPool.shutdownNow();
        }
    }

    /**
     * Waits for the server thread to finish processing.
     *
     * @param timeout how long to wait
     * @param unit    timeout unit
     * @return true if server stopped within timeout
     * @throws InterruptedException if interrupted while waiting
     */
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        Thread threadSnapshot;
        synchronized (lifecycleLock) {
            threadSnapshot = serverThread;
        }
        if (threadSnapshot == null) {
            return true;
        }
        threadSnapshot.join(unit.toMillis(timeout));
        return !threadSnapshot.isAlive();
    }
    /**
     * Main server loop to create Server Sockets and a new
     * Client Handler.
     * If the ServerSocket is closed, the loop will exit.
     */
    @Override
    public void run() {
        try {
            if (serverSocket == null || serverSocket.isClosed()) {
                serverSocket = new ServerSocket(port);
            }
            while (running.get()) {
                try {
                    Socket client = serverSocket.accept();
                    clientPool.submit(new ClientHandler(
                            client,
                            database,
                            userManager,
                            reservationManager,
                            availabilityManager,
                            restaurantConfig));
                } catch (IOException acceptFailure) {
                    if (running.get()) {
                        System.err.println("Error accepting client: " + acceptFailure.getMessage());
                    }
                    break;
                }
            }
        } catch (IOException e) {
            if (running.get()) {
                System.err.println("Unable to start server: " + e.getMessage());
            }
        } finally {
            stop();
        }
    }
    /**
     * Creates database-backed managers, constructs the ReservationServer,
     *  * and starts it. Also registers a shutdown hook to ensure the server stops
     *  * cleanly if the JVM is terminated.
     */
    public static void main(String[] args) {
        int port = 4231;

        Database database = new Database();
        UserManager userManager = new UserManager(database);
        AvailabilityManager availabilityManager = new AvailabilityManager(database);
        RestaurantConfig config = database.getRestaurantConfig();
        ReservationManager reservationManager = new ReservationManager(database, config, availabilityManager);

        ReservationServer server = new ReservationServer(port, userManager,
                reservationManager, availabilityManager, database, config);
        server.start();

        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
    }
}