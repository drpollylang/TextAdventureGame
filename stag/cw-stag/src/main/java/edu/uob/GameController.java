package edu.uob;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import edu.uob.GameException.*;

public class GameController {
    private GameState gameState;
    private Player currentPlayer;
    private String currentCommand;

    public GameController(GameState gameState) {
        this.gameState = gameState;
    }

    public String executeCommand(String command) {
        try {
            // Check that command is formatted correctly, in the format playerName: command
            this.isPlayerInCommand(command);
            // Check that command is not a composite command (contains a basic command AND an action)
            this.isCompositeCommand(command);
            // Extract player name and command
            this.parseCommand(command);
            // If the input command is one of the pre-set basic commands, execute it
            GameCommand basicCommand = new GameCommand(this.gameState, this.currentPlayer, this.currentCommand);
            if (basicCommand.isCommand()) return basicCommand.executeCommand();
            // ...if not, try executing a gameState action
            return this.executeAction();
        } catch (GameException exception) {
            return exception.getMessage();
        }
    }

    private void parseCommand(String command) throws GameException {
        String playerName = Arrays.asList(command.split(":")).get(0).trim();
        if (!this.gameState.isPlayerInGame(playerName)) {
            this.gameState.addPlayer(playerName);
        }
        this.currentPlayer = this.gameState.getPlayer(playerName);
        this.currentCommand = Arrays.asList(command.split(":")).get(1).toLowerCase().trim();
    }

    public String executeAction() throws GameException {
        // Extract matching action from the command
        GameAction commandAction = this.findMatchingAction(this.currentCommand.toLowerCase());
        // Ensure that all the subjects of the action are available to the player.
        for (String actionSubject : commandAction.getSubjects()) {
            if (!this.currentPlayer.isItemAvailable(actionSubject)) {
                throw new entityUnavailableException(actionSubject);
            }
        }
        // Consumed entities are removed from current location and added to storeroom
        this.consumeEntities(commandAction);
        // Produced entities are removed from current location and added to inventory
        this.produceEntities(commandAction);
        // Return the narration
        return commandAction.getNarration();
    }

    protected void isPlayerInCommand(String command)  throws GameException {
        // If no player name at all (i.e. command not in the format playerName: command,
        // throw exception
        if (!(command.contains(":"))) throw new noPlayerNameInCommandException();
        String playerName = Arrays.asList(command.split(":")).get(0).trim();
        // If player name is present but invalid, throw new exception
        if (this.gameState.isPlayerNameInvalid(playerName)) {
            throw new invalidPlayerNameException();
        }
    }

    protected void isCompositeCommand(String command) throws GameException {
        // HashSet of all basic command keywords
        HashSet<String> basicCommandWords = new HashSet<>();
        basicCommandWords.addAll(Set.of("inventory", "inv", "get", "drop", "goto", "look", "health"));
        // HashSet of all trigger words in game state
        HashSet<String> gameTriggers = new HashSet<>(this.gameState.getGameActions().keySet());
        // If the command contains BOTH a basic command AND a trigger word, it is a composite command
        // and returns a warning to the player rather than executing
        boolean containsBasicCommand = this.containsKeyword(basicCommandWords, command);
        boolean containsTrigger = this.containsKeyword(gameTriggers, command);
        if (containsBasicCommand && containsTrigger) {
            throw new compositeCommandException();
        }
    }

    private boolean containsKeyword(HashSet<String> keywordSet, String command) {
        // Loop through all the keywords. If any of the words in the command is the same as
        // one of the keywords, return true. Else return false.
        for (String keyword : keywordSet) {
            for (String commandWord : command.split(" ")) {
                if (commandWord.equals(keyword)) return true;
            }
        }
        return false;
    }

    private void consumeEntities(GameAction gameAction) throws GameException {
        for (String consumedItem : gameAction.getConsumed()) {
            if (consumedItem.equals("health")) {
                this.consumeHealth();
            } else if (this.gameState.getGameEntities().get(consumedItem) instanceof Location){
                this.consumeLocation(consumedItem);
            } else if (this.gameState.isEntityInGame(consumedItem)){
                this.consumeItem(consumedItem);
            } else {
                throw new entityDoesNotExistException(consumedItem);
            }
        }
    }

    protected void consumeLocation(String consumedLocationName) throws GameException {
        // If consumed Entity is a Location, remove the path from the current location to the
        // consumed location
        if (!this.currentPlayer.getCurrentLocation().searchForPath(consumedLocationName)) {
            throw new entityUnavailableException(consumedLocationName);
        }
        Location consumedLocation = this.gameState.getGameLocations().get(consumedLocationName);
        this.currentPlayer.getCurrentLocation().removePath(consumedLocation);
    }


    private void consumeItem(String consumedItem) throws GameException {
        // If the consumedItem is an Entity other than a location, remove it from the 
        // inventory/its current location and place it in the storeroom
        GameEntity consumedEntity = this.gameState.getGameEntities().get(consumedItem);
        // If consumed item is in player's inventory, remove it
        if (this.currentPlayer.searchInventory(consumedItem)) {
            this.currentPlayer.removeItem(consumedEntity, false);
        }
        // Otherwise, find the location of consumed item and remove it
        else {
            Location consumedItemLocation = this.gameState.findItemLocation(consumedItem);
            if (consumedItemLocation == null) throw new entityUnavailableException(consumedItem);
            consumedItemLocation.removeEntity(consumedEntity);
        }
        // Add consumed item to storeroom
        this.gameState.getGameLocations().get("storeroom").addEntity(consumedEntity);
    }



    private void consumeHealth() throws GameException {
        // If consumedItem is 'health', decrement player health
        this.currentPlayer.decreaseHealth();
        if (this.currentPlayer.getHealth() == 0) {
            // When health is zero, player 'dies'
            this.playerDies();
        }
    }

    private void playerDies() throws GameException {
        // Player loses all items in their inventory (items dropped in location where 
        // they ran out of health
        this.currentPlayer.dropAllItems();
        // Player transported to start location of game
        this.currentPlayer.setCurrentLocation(this.gameState.getStartingLocation());
        // Player's health returned to full
        this.currentPlayer.restoreHealth();
        // Message returned to user
        throw new playerDiedMessage();
    }

    private void produceEntities(GameAction gameAction) throws GameException {
        for (String producedItem : gameAction.getProduced()) {
            if (producedItem.equals("health")) {
                this.currentPlayer.increaseHealth();
            } else if (this.gameState.isEntityInGame(producedItem)) {
                this.produceEntity(producedItem);
            } else {
                throw new entityDoesNotExistException(producedItem);
            }
        }
    }

    private void produceEntity(String producedItem) throws GameException {
        GameEntity producedEntity = this.gameState.getGameEntities().get(producedItem);
        if (producedEntity instanceof Artefact) {
            this.produceItem(producedEntity);
        } else if (producedEntity instanceof Location) {
            this.currentPlayer.getCurrentLocation().addPath((Location) producedEntity);
        }
    }

    private void produceItem(GameEntity producedEntity) throws GameException {
        // Remove produced item from its current location
        // If this item is not in the game or in the inventory of another player, throw error
        Location producedItemLocation = this.gameState.findItemLocation(producedEntity.getName());
        // If produced item is in current player's inventory, remove from inv and drop
        if (this.currentPlayer.searchInventory(producedEntity.getName())) {
            this.currentPlayer.removeItem(producedEntity, true);
        }
        else if (producedItemLocation == null) {
            throw new entityUnavailableException(producedEntity.getName());
        } else {
            producedItemLocation.removeEntity(producedEntity);
            // Add produced item to player's current location (if it is an artefact),
            // or add path to location (if it is a location)
            this.currentPlayer.getCurrentLocation().addEntity(producedEntity);
        }
    }

    // Identifies and extracts triggers from the command that are present in the
    // current game state's gameActions set
    protected HashSet<String> findTriggers(String command) throws GameException {
        // Match words in command to game action triggers
        // gameTriggers is the set of triggers of actions currently within the game state
        HashSet<String> gameTriggers = new HashSet<>(this.gameState.getGameActions().keySet());
        return this.matchWords(gameTriggers, command);
    }

    protected HashSet<GameAction> getGameActions() {
        HashSet<GameAction> allGameActions = new HashSet<>();
        for (HashSet<GameAction> gameActions : this.gameState.getGameActions().values()) {
            allGameActions.addAll(gameActions);
        }
        return allGameActions;
    }

    // Identifies and extracts subjects from the command that are present in the
    // current game state's gameActions set
    protected HashSet<String> findSubjects(String command) throws GameException {
        // Generate a Set of subjects that exist within the game state's actions
        HashSet<String> actionSubjects = new HashSet<>();
        for (GameAction gameAction : this.getGameActions()) {
            actionSubjects.addAll(gameAction.getSubjects());
        }
        // Match game action subjects with words in the command
        return this.matchWords(actionSubjects, command);
    }

    // matches trigger and subject words in the command to the triggers and subjects of actions
    // in the game state. handles words with spaces e.g. cutdown === cut down
    private HashSet<String> matchWords(HashSet<String> matchWords, String command) throws
            GameException {
        // Match game action subjects with words in the command
        // Remove spaces - just a long string
        String commandWords = command.toLowerCase().replaceAll("\\s+", "");
        HashSet<String> matchedWords = new HashSet<>();
        // Compare the space-less command string to each match word - if string contains match word,
        // adds to it return hashset
        for (String matchWord : matchWords) {
            if (commandWords.contains(matchWord.toLowerCase().replaceAll("\\s+", ""))) {
                matchedWords.add(matchWord);
            }
        }
        // If no matched triggers/subjects, return warning
        if (matchedWords.isEmpty()) {
            throw new invalidActionException();
        }
        return matchedWords;
    }

    protected GameAction findMatchingAction(String command) throws GameException {
        // The 'command' must contain the matching action's trigger
        // The command must contain a trigger word and at least one subject.
        HashSet<String> matchedTriggers = this.findTriggers(command);
        HashSet<String> matchedSubjects = this.findSubjects(command);
        return this.matchAction(matchedTriggers, matchedSubjects);
    }

    private GameAction matchAction(HashSet<String> matchedTriggers, HashSet<String> matchedSubjects)
            throws GameException {
        HashSet<GameAction> matchedActionsTrigger = new HashSet<>();
        HashSet<GameAction> matchedActions = new HashSet<>();
        // Match game actions to command based on trigger
        for (String matchedTrigger : matchedTriggers) {
            matchedActionsTrigger.addAll(this.gameState.getGameActions().get(matchedTrigger));
        }
        // Check that at least one subject of the trigger matches the command subject(s)
        // ...and that all of the matched subjects are in the action (no extraneous subjects)
        // If not, remove the action
        for (GameAction matchedAction : matchedActionsTrigger) {
            if (matchedAction.getSubjects().containsAll(matchedSubjects)) {
                matchedActions.add(matchedAction);
            }
        }
        if (matchedActions.isEmpty()) throw new invalidActionException();
        // If more than one action matches the command, warn the user
        this.isActionAmbiguous(matchedActions);
        return matchedActions.iterator().next(); // extracts single element from HashSet
    }

    private void isActionAmbiguous(HashSet<GameAction> matchedActions) throws GameException {
        if (matchedActions.size() > 1) {
            throw new ambiguousCommandException();
        }
    }
}