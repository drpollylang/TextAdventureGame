package edu.uob;

// The game commands are: inventory (inv), get, drop, goto and look.
// This class implements these commands
// When a user enters a command, it can be either a command or an action.
// First, check if it is a command. If not, go to executeAction

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import edu.uob.GameException.*;

public class GameCommand {
    private GameState gameState;
    private String command;
    private Player player;

    public GameCommand(GameState gameState, Player currentPlayer, String command) throws GameException {
        this.gameState = gameState;
        this.player = currentPlayer;
        this.command = command.toLowerCase().trim();
    }

    public String executeCommand() {
        HashSet<String> splitCommand = this.splitCommand();
        if (splitCommand.contains("inventory") || splitCommand.contains("inv")) {
            return this.executeInventory();
        } else if (splitCommand.contains("get")) {
            return this.executeGet();
        } else if (splitCommand.contains("drop")) {
            return this.executeDrop();
        } else if (splitCommand.contains("goto")) {
            return this.executeGoto();
        } else if (splitCommand.contains("look")) {
            return this.executeLook(false);
        } else if (splitCommand.contains("health")) {
            return this.executeHealth();
        } else {
            return new GameException("Invalid command.").getMessage();
        }
    }

    // Returns whether the user input string is a command
    public boolean isCommand() throws GameException {
        // Count how many command triggers are in the input command
        HashSet<String> commandTriggers = this.getCommandTriggers();
        HashSet<String> splitCommand = this.splitCommand();
        int triggerCounter = 0;
        for (String commandTrigger : commandTriggers) {
            if (splitCommand.contains(commandTrigger)) triggerCounter++;
        }
        // Having inv and inventory is fine, since they are the same command
        if (splitCommand.containsAll(Arrays.asList("inventory", "inv"))) triggerCounter--;
        if (triggerCounter == 1) return true;
        // If >1 trigger in command, send warning message to player
        if (triggerCounter > 1) {
            throw new multipleCommandTriggersException();
        }
        return false; // If no triggers, input is not a basic command
    }

    private HashSet<String> getCommandTriggers() {
        return new HashSet<>(Arrays.asList("inventory", "inv", "get", "drop", "goto", "look", "health"));
    }

    private HashSet<String> splitCommand() {
        return new HashSet<>(Arrays.asList(this.command.split(" ")));
    }

    public String executeInventory() {
        // Check that there is no entity in command
        try {
            this.getEntityName(false);
        } catch (GameException exception) {
            return exception.getMessage();
        }
        HashMap<String, GameEntity> inventoryItems = this.player.getInventory();
        if (inventoryItems.isEmpty()) {
            return "You don't have any items in your inventory.";
        }
        StringBuilder inventoryBuilder = new StringBuilder("Inventory:\n");
        for (String key : inventoryItems.keySet()) {
            inventoryBuilder.append(key).append("\n");
        }
        // Remove last '\n'
        inventoryBuilder.setLength(inventoryBuilder.length() - 1);
        return inventoryBuilder.toString();
    }


    protected String getEntityName(boolean entityExpected) throws GameException {
        // Remove any punctuation
        this.command = this.command.replaceAll("\\p{Punct}", "").toLowerCase();
        String entityName = "";
        int entityCounter = 0;
        // Extract entities from command string - compare each word in command to each game entity
        for (String gameEntity : this.gameState.getGameEntities().keySet()) {
            for (String commandWord : this.command.split(" ")) {
                if (commandWord.equalsIgnoreCase(gameEntity) && !(commandWord.equals(entityName))) {
                    entityName = commandWord;
                    entityCounter++;
                }
            }
        }
        // Check that the correct number of entities are present in the command.
        this.checkEntitiesValid(entityCounter, entityExpected);
        return entityName;
    }

    private void checkEntitiesValid(int entityCounter, boolean entityExpected)
            throws GameException {
        if (entityExpected) {
            if (entityCounter == 0) {
                throw new noEntityInCommandException();
            }
            if (entityCounter > 1) {
                throw new compositeCommandException();
            }
        } else {
            if (entityCounter != 0) {
                throw new entityInCommandException();
            }
        }
    }

    public String executeGet() {
        try {
            String itemName = this.getEntityName(true);
            if (!this.player.getCurrentLocation().searchForEntity(itemName)) {
                throw new itemNotInLocationException(itemName, this.player.getCurrentLocation().getName());
            }
            // If item exists in current location, remove it from the current location and
            // add it to the player's inventory
            GameEntity itemEntity = this.player.getCurrentLocation().getEntity(itemName);
            this.player.getItem(itemEntity);
            StringBuilder getBuilder = new StringBuilder("You picked up a ").append(itemName);
            return getBuilder.toString();
        } catch (GameException exception) {
            return exception.getMessage();
        }
    }

    public String executeDrop() {
        try {
            String itemName = this.getEntityName(true);
            // Puts down the specified artefact from the player's inventory to 
            // the current location
            if (!this.player.searchInventory(itemName)) {
                throw new dropItemNotInInventoryException(itemName);
            }
            GameEntity itemEntity = this.player.getInventory().get(itemName);
            this.player.removeItem(itemEntity, true);
            StringBuilder dropBuilder = new StringBuilder("You dropped the ");
            return dropBuilder.append(itemName).toString();
        } catch (GameException exception) {
            return exception.getMessage();
        }
    }

    public String executeGoto() {
        try {
            String gotoLocation = this.getEntityName(true);
            // Check that there is a path from the current location to the goto location
            if (!this.player.getCurrentLocation().searchForPath(gotoLocation)) {
                throw new pathNotAvailableException(this.player.getCurrentLocation().getName(), gotoLocation);
            }
            // If so, go to the specified location
            this.player.setCurrentLocation(this.player.getCurrentLocation().getPath(gotoLocation));
            // Return a message
            return this.executeLook(true);
        } catch (GameException exception) {
            return exception.getMessage();
        }
    }

    public String executeLook(boolean fromGoto) {
        // Check that there is no entity in command
        if (!fromGoto) {
            try {
                this.getEntityName(false);
            } catch (GameException exception) {
                return exception.getMessage();
            }
        }
        // Print details of the current location and lists all paths to other locations
        StringBuilder lookBuilder = new StringBuilder();
        lookBuilder.append("You are in ").append(this.player.getCurrentLocation().getDescription());
        lookBuilder.append(". You can see:\n");
        for (GameEntity locationEntity : this.player.getCurrentLocation().getAllEntities().values()) {
            // You can't see yourself!
            if (!locationEntity.getName().equals(this.player.getName())) {
                lookBuilder.append(locationEntity.getDescription()).append("\n");
            }
        }
        lookBuilder.append("You can access from here:\n");
        for (Location path : this.player.getCurrentLocation().getAllPaths().values()) {
            lookBuilder.append(path.getDescription()).append("\n");
        }
        // Remove last \n
        lookBuilder.setLength(lookBuilder.length() - 1);
        return lookBuilder.toString();
    }

    public String executeHealth() {
        // Check that there is no entity in command
        try {
            this.getEntityName(false);
        } catch (GameException exception) {
            return exception.getMessage();
        }
        // Report back the current player's current health level (as a number).
        StringBuilder healthBuilder = new StringBuilder();
        healthBuilder.append("Your current health is ").append(this.player.getHealth());
        return healthBuilder.toString();
    }
}