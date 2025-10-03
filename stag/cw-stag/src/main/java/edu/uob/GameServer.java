package edu.uob;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Paths;


public final class GameServer {

    private static final char END_OF_TRANSMISSION = 4;
    private GameState gameState;

    public static void main(String[] args) throws IOException {
        StringBuilder entitiesFileString = new StringBuilder("config").append(File.separator).append("extended-entities.dot");
        File entitiesFile = Paths.get(entitiesFileString.toString()).toAbsolutePath().toFile();
        StringBuilder actionsFileString = new StringBuilder("config").append(File.separator).append("extended-actions.xml");
        File actionsFile = Paths.get(actionsFileString.toString()).toAbsolutePath().toFile();
        GameServer server = new GameServer(entitiesFile, actionsFile);
        server.blockingListenOn(8888);
    }

    /**
    * Instanciates a new server instance, specifying a game with some configuration files
    *
    * @param entitiesFile The game configuration file containing all game entities to use in your game
    * @param actionsFile The game configuration file containing all game actions to use in your game
    */
    public GameServer(File entitiesFile, File actionsFile) {
        this.gameState = new GameState(entitiesFile.getAbsolutePath(), actionsFile.getAbsolutePath());
        try {
            this.gameState.initialiseGame();
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }
    }

    /**
    * This method handles all incoming game commands and carries out the corresponding actions.</p>
    *
    * @param command The incoming command to be processed
    */
    public String handleCommand(String command) {
        // TODO implement your server logic here
        // Instantiate a new GameController which has access to the GameState
        GameController gameController = new GameController(this.gameState);
        return gameController.executeCommand(command);
    }


    // For testing
    public GameState getGameState() {
        return this.gameState;
    }



    /**
    * Starts a *blocking* socket server listening for new connections.
    *
    * @param portNumber The port to listen on.
    * @throws IOException If any IO related operation fails.
    */
    public void blockingListenOn(int portNumber) throws IOException {
        try (ServerSocket s = new ServerSocket(portNumber)) {
            System.out.println(new StringBuilder("Server listening on port ").append(portNumber));
            while (!Thread.interrupted()) {
                try {
                    this.blockingHandleConnection(s);
                } catch (IOException e) {
                    System.out.println("Connection closed");
                }
            }
        }
    }

    /**
    * Handles an incoming connection from the socket server.
    *
    * @param serverSocket The client socket to read/write from.
    * @throws IOException If any IO related operation fails.
    */
    private void blockingHandleConnection(ServerSocket serverSocket) throws IOException {
        try (Socket s = serverSocket.accept();
        BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream()));
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()))) {
            System.out.println("Connection established");
            String incomingCommand = reader.readLine();
            if(incomingCommand != null) {
                System.out.println(new StringBuilder("Received message from ").append(incomingCommand));
                String result = this.handleCommand(incomingCommand);
                writer.write(result);
                writer.write(new StringBuilder("\n").append(END_OF_TRANSMISSION).append("\n").toString());
                writer.flush();
            }
        }
    }
}
