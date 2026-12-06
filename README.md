[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/F3j_ac3s)

# Lab 7 — Multiplayer Tic-Tac-Toe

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

## Project structure and protocol

- **entities** defines serializable records shared by both applications. Clients send a `Move` with a cell index from 0 to 8 in row-major order. The server sends a `GameState` snapshot with the board, phase, recipient's symbol, current turn, and winner where applicable. A `MoveRejected` reply goes to the requesting client when the server rejects its request.
- **server** uses OCSF to manage connections. The game model validates moves and determines the result. The server sends each player an updated snapshot after every accepted move.
- **client** uses OCSF for communication. EventBus carries incoming updates to the JavaFX controller, which renders the FXML screens on the JavaFX Application Thread.
