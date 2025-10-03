package edu.uob;

import org.junit.jupiter.api.BeforeEach;


import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;

public abstract class UnitTesting {
    protected GameServer server;
    protected GameState gameState;
    protected GameController gameController;

    File entitiesFile = Paths.get("config" + File.separator + "more-extended-entities.dot").toAbsolutePath().toFile();
    File actionsFile = Paths.get("config" + File.separator + "more-extended-actions.xml").toAbsolutePath().toFile();


    // Create a new server _before_ every @Test
    @BeforeEach
    protected void setup() {
        this.server = new GameServer(entitiesFile, actionsFile);
        this.gameState = server.getGameState();
        this.gameController = new GameController(this.gameState);
        this.addPlayer("frodo");
    }


    protected void addPlayer(String playerName) {
        try {
            this.gameState.addPlayer(playerName);
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }
    }


    public Player getPlayer() {
        try {
            return this.gameState.getPlayer("frodo");
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
            return null;
        }
    }

    public String getItemNames(HashMap<String, GameEntity> inventoryItems) {
        StringBuilder itemList = new StringBuilder();
        for (String item : inventoryItems.keySet()) {
            itemList.append(item).append(", ");
        }
        return itemList.toString();
    }

    public GameCommand newGameCommand(String command) {
        try {
            // Just a shortcut that saves me having to specify frodo as the player every single time
            // I create a new GameCommand
            //String fullCommand = new StringBuilder("frodo: ").append(command).toString();
            if (this.gameState.getPlayer("frodo") == null) this.gameState.addPlayer("frodo");
            return new GameCommand(this.gameState, this.gameState.getPlayer("frodo"), command);
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
            return null;
        }
    }

    public void addItemToPlayerInventory(String entityName) {
        try {
            this.getPlayer().getItem(this.gameState.getGameEntities().get(entityName));
        } catch (GameException exception) {
            String errorMessage = new StringBuilder("An error was caught while adding ").append(entityName).append(" to the player's inventory. Item was not added. Error message: ").append(exception.getMessage()).toString();
            System.out.println(errorMessage);
        }
    }


    public String getPlayerCurrentLocation() {
        return this.getPlayer().getCurrentLocation().getName();
    }


    public boolean searchCurrentLocation(String entityName) {
        return this.getPlayer().getCurrentLocation().searchForEntity(entityName);
    }


    public HashSet<GameAction> getTriggerActions(String actionTrigger) {
        return this.gameState.getGameActions().get(actionTrigger.toLowerCase());
    }

}
