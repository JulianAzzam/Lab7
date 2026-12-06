package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import il.cshaifasweng.OCSFMediatorExample.client.SimpleClient.Disconnected;
import il.cshaifasweng.OCSFMediatorExample.client.SimpleClient.MessageReceived;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState.Phase;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRejected;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class PrimaryController {
    @FXML private VBox connectionScreen;
    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private Button connectButton;
    @FXML private Label connectionStatus;

    @FXML private VBox gameScreen;
    @FXML private Label symbolLabel;
    @FXML private Label gameStatus;
    @FXML private Label moveStatus;
    @FXML private GridPane boardGrid;

    private final Button[] cells = new Button[9];
    private SimpleClient client;
    private GameState state;
    private boolean movePending;
    private boolean serverFull;

    @FXML
    private void initialize() {
        for (var node : boardGrid.getChildren()) {
            Button button = (Button) node;
            cells[cellIndex(button)] = button;
        }
    }

    void subscribe() {
        EventBus.getDefault().register(this);
    }

    void dispose() {
        EventBus.getDefault().unregister(this);
        if (client != null && client.isConnected()) {
            client.disconnect();
        }
        client = null;
    }

    @FXML
    private void connect() {
        if (client != null) {
            return;
        }
        String host = hostField.getText().trim();
        if (host.isEmpty()) {
            connectionStatus.setText("Enter the server address.");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            connectionStatus.setText("Enter a port from 1 to 65535.");
            return;
        }

        serverFull = false;
        connectButton.setDisable(true);
        connectionStatus.setText("Connecting...");
        client = new SimpleClient(host, port);
        client.connect();
    }

    @FXML
    private void playCell(ActionEvent event) {
        Button button = (Button) event.getSource();
        if (button.isDisabled()) {
            return;
        }
        movePending = true;
        moveStatus.setText("");
        renderBoard();
        try {
            client.sendToServer(new Move(cellIndex(button)));
        } catch (IOException e) {
            SimpleClient failed = client;
            client = null;
            failed.disconnect();
            moveStatus.setText("Could not send the move. Return to the connection screen.");
        }
    }

    @FXML
    private void returnToConnection() {
        if (client != null) {
            client.disconnect();
            client = null;
        }
        state = null;
        movePending = false;
        showGame(false);
        connectionStatus.setText("");
        connectButton.setDisable(false);
    }

    @Subscribe
    public void onMessage(MessageReceived event) {
        Platform.runLater(() -> {
            if (event.client() != client) {
                return;
            }
            movePending = false;
            if (event.message() instanceof GameState update) {
                if (update.phase() == Phase.FULL) {
                    serverFull = true;
                    connectionStatus.setText("The server already has a game.");
                    return;
                }
                state = update;
                showGame(true);
                moveStatus.setText("");
                gameStatus.setText(switch (state.phase()) {
                    case WAITING -> "Waiting for the second player...";
                    case PLAYING -> state.turn() == state.yourMark()
                            ? "Your turn (" + state.turn() + ")"
                            : "Opponent's turn (" + state.turn() + ")";
                    case WON -> state.winner() == state.yourMark() ? "Victory!" : "Defeat.";
                    case DRAW -> "Draw.";
                    case ABANDONED -> "The other player disconnected.";
                    case FULL -> throw new IllegalStateException();
                });
                symbolLabel.setText(state.yourMark() == null ? "" : "You are " + state.yourMark());
            } else if (event.message() instanceof MoveRejected rejection) {
                moveStatus.setText(rejection.reason());
            }
            if (state != null) {
                renderBoard();
            }
        });
    }

    @Subscribe
    public void onDisconnected(Disconnected event) {
        Platform.runLater(() -> {
            if (event.client() != client) {
                return;
            }
            client = null;
            connectButton.setDisable(false);
            if (gameScreen.isVisible()) {
                renderBoard();
                moveStatus.setText(event.reason());
            } else if (!serverFull) {
                connectionStatus.setText(event.reason());
            }
        });
    }

    private void showGame(boolean show) {
        connectionScreen.setVisible(!show);
        connectionScreen.setManaged(!show);
        gameScreen.setVisible(show);
        gameScreen.setManaged(show);
    }

    private void renderBoard() {
        boolean canPlay = client != null && state.phase() == Phase.PLAYING
                && state.turn() == state.yourMark() && !movePending;
        for (int index = 0; index < cells.length; index++) {
            char value = state.board().charAt(index);
            cells[index].setText(value == ' ' ? "" : String.valueOf(value));
            cells[index].setDisable(!canPlay || value != ' ');
        }
    }

    private static int cellIndex(Button button) {
        return GridPane.getRowIndex(button) * 3 + GridPane.getColumnIndex(button);
    }
}
