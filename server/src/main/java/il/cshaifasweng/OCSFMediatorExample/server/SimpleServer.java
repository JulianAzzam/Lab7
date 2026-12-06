package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState.Mark;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState.Phase;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRejected;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

public class SimpleServer extends AbstractServer {
    private final List<ConnectionToClient> players = new ArrayList<>(2);
    private TicTacToeGame game = new TicTacToeGame();
    private boolean matchStarted;

    public SimpleServer(int port) {
        super(port);
    }

    // OCSF also uses this monitor when dispatching moves and disconnects.
    @Override
    protected synchronized void clientConnected(ConnectionToClient client) {
        if (matchStarted) {
            send(client, new GameState("         ", Phase.FULL, null, null, null));
            closeClient(client);
            return;
        }
        players.add(client);
        if (players.size() == 1) {
            send(client, game.snapshot(null));
            return;
        }

        var random = ThreadLocalRandom.current();
        Mark firstPlayerMark = random.nextBoolean() ? Mark.X : Mark.O;
        players.getFirst().setInfo("mark", firstPlayerMark);
        client.setInfo("mark", firstPlayerMark.opposite());
        matchStarted = true;
        game.start(random.nextBoolean() ? Mark.X : Mark.O);
        broadcast();
    }

    @Override
    protected synchronized void handleMessageFromClient(Object message, ConnectionToClient client) {
        if (!players.contains(client)) {
            return;
        }
        String error = message instanceof Move move
                ? game.play(markOf(client), move.cell())
                : "Unknown request.";
        if (error == null) {
            broadcast();
        } else {
            send(client, new MoveRejected(error));
        }
    }

    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        if (!players.remove(client)) {
            return;
        }
        if (players.isEmpty()) {
            game = new TicTacToeGame();
            matchStarted = false;
        } else {
            game.abandon();
            broadcast();
        }
    }

    private Mark markOf(ConnectionToClient client) {
        // Store the assignment on the connection so it survives the other player's departure.
        return (Mark) client.getInfo("mark");
    }

    private void broadcast() {
        for (ConnectionToClient player : players) {
            send(player, game.snapshot(markOf(player)));
        }
    }

    private void send(ConnectionToClient client, Object message) {
        try {
            client.sendToClient(message);
        } catch (IOException e) {
            closeClient(client);
        }
    }

    private void closeClient(ConnectionToClient client) {
        try {
            client.close();
        } catch (IOException e) {
            System.err.println("Could not close client connection: " + e.getMessage());
        }
    }
}
