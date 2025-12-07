package Client;


import Client.gui.LoginScreen;

import java.io.*;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalTime;
// Not error checking because this will be handled in the GUI

//USING PORT 4231
/**
 * ClientMain - handles the basic operations a client can perform
 * <p>
 * This class connected to a server, send requests,
 * receive responses, and disconnect from the server
 *
 * @author Jack McCormick mccorm98
 * @version 2.0
 */
public class ClientMain {

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    /**
     * Attempts to connect the client to the server using the specified host
     * and port number.
     *
     * @param host the server hostname or IP address
     * @param port the port number on which the server is listening
     * @return true if the connection was established successfull
     */
    public boolean connect(String host, int port) {
        try {
            socket = new Socket(host, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Disconnects the client from the server
     */
    public void disconnect() {
        try {
            if (out != null) {
                out.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing output");
        }

        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing input");
        }

        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing socket");
        }

    }

    /**
     * Sends a Request object to the server and waits for a
     * Response object in return.
     *
     * @param request the request containing the intended server action and data
     * @return the server's response to the request
     */
    public Response sendRequest(Request request) {
        try {
            out.writeObject(request);
            out.flush();
            return (Response) in.readObject();
        } catch (Exception e) {
            return new Response(false, "Error");
        }
    }

    /**
     * Starts the Login Screen
     */
    public static void main(String[] args) {
        ClientMain client = new ClientMain();
        boolean connected = client.connect("LocalHost", 4231);

        if (!connected) {
            System.err.println("Unable to connect to server");
        }

        LoginScreen loginScreen = new LoginScreen(client);
        loginScreen.setVisible(true);
    }

}
