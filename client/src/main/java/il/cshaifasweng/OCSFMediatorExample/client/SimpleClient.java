package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import org.greenrobot.eventbus.EventBus;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRejected;

public class SimpleClient extends AbstractClient {
    private final EventBus events = EventBus.getDefault();

    public SimpleClient(String host, int port) {
        super(host, port);
    }

    void connect() {
        Thread worker = new Thread(() -> {
            try {
                openConnection();
            } catch (IOException e) {
                events.post(new Disconnected(this, "Could not connect: " + e.getMessage()));
            }
        }, "ocsf-connect");
        worker.setDaemon(true);
        worker.start();
    }

    void disconnect() {
        try {
            closeConnection();
        } catch (IOException e) {
            System.err.println("Could not close server connection: " + e.getMessage());
        }
    }

    @Override
    protected void handleMessageFromServer(Object message) {
        if (message instanceof GameState || message instanceof MoveRejected) {
            events.post(new MessageReceived(this, message));
        }
    }

    @Override
    protected void connectionException(Exception exception) {
        System.err.println("Server connection error: " + exception.getMessage());
    }

    @Override
    protected void connectionClosed() {
        events.post(new Disconnected(this, "Connection to server closed."));
    }

    public record MessageReceived(SimpleClient client, Object message) {}

    public record Disconnected(SimpleClient client, String reason) {}
}
