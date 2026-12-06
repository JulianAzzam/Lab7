[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/F3j_ac3s)

# Lab 7 — Multiplayer Tic-Tac-Toe

## Project overview

This project is a two-player Tic-Tac-Toe game. The server waits for both players, randomly assigns X and O, and independently chooses who goes first. It keeps the authoritative board, enforces turns, rejects illegal moves, and determines wins and draws.

- **OCSF** handles the TCP connections and exchanges serializable messages defined in the `entities` module. The client sends a `Move`, and the server sends an updated `GameState` to both clients after each accepted move.
- **GreenRobot EventBus** passes incoming messages and disconnect events from the OCSF client to the JavaFX controller within each client.
- **JavaFX and FXML** provide the connection screen and game board. The controller uses `Platform.runLater` to update the board, turn indicator, and result on the JavaFX Application Thread.

## Build

Install JDK 25 and Maven. Set `JAVA_HOME` to the JDK 25 installation and make sure `mvn -version` and `java -version` both report Java 25. Run from the project root.

```sh
mvn clean package
```

The executable client JAR is `client/target/client-0.0.1-SNAPSHOT.jar`. It includes the JavaFX native libraries for the build machine's operating system and architecture. Build on the target platform if a client machine uses a different OS or architecture. The executable server JAR is `server/target/server-0.0.1-SNAPSHOT-jar-with-dependencies.jar`. Both JARs need a Java 25 runtime.

## Play on one computer

Run the following server command in one terminal and the client command in each of two other terminals. The server port defaults to 3000 if you omit the argument.

```sh
java -jar server/target/server-0.0.1-SNAPSHOT-jar-with-dependencies.jar 3000
java -jar client/target/client-0.0.1-SNAPSHOT.jar
```

In each client, enter `localhost` and `3000`, then click **Connect**. The first client waits. Once the second connects, the server assigns X and O and independently chooses who goes first. Click an empty square on your turn.

The server hosts one match at a time. If a player leaves during play, the remaining player sees that the match ended. Both players can use **Back to connection** to release the match and then reconnect for a new game.

## Play across a LAN

1. Start the server on one computer. Both computers must be on the same LAN.
2. Find the server computer's LAN IP address, for example by running `ipconfig` on Windows and reading the active adapter's IPv4 address. If a firewall blocks connections, allow inbound TCP on the selected port for the private network.
3. Start a client on each computer. Enter the server's LAN IP address and port in both clients. The client on the server computer can also use `localhost`.
