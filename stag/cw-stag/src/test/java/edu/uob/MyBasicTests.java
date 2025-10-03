package edu.uob;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.time.Duration;
import java.io.File;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;


public class MyBasicTests {
    private GameServer server;

    File entitiesFile = Paths.get("config" + File.separator + "basic-entities.dot").toAbsolutePath().toFile();
    File actionsFile = Paths.get("config" + File.separator + "basic-actions.xml").toAbsolutePath().toFile();
    String entitiesFileName = entitiesFile.getAbsolutePath();
    String actionsFileName = actionsFile.getAbsolutePath();

    // Create a new server _before_ every @Test
    @BeforeEach
    void setup() {
        server = new GameServer(entitiesFile, actionsFile);
    }

    String sendCommandToServer(String command) {
        // Try to send a command to the server - this call will timeout if it takes too long (in case the server enters an infinite loop)
        return assertTimeoutPreemptively(Duration.ofMillis(1000), () -> { return server.handleCommand(command);},
                "Server took too long to respond (probably stuck in an infinite loop)");
    }



    @Test
    void testBasicCommands() {
        GameState gameState = server.getGameState();
        assertNotNull(gameState);

        // Add a new player to the game.
        // Check their current location is the starting location (cabin)
        // Check that their inventory is empty
        String response = server.handleCommand("simon: inventory");
        System.out.println(response);
        try {
            assertTrue(gameState.getPlayer("simon").getName().equals("simon"));
            assertEquals(0, gameState.getPlayer("simon").getInventory().size());
            assertEquals("cabin", gameState.getPlayer("simon").getCurrentLocation().getName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // look
        response = server.handleCommand("simon: look");
        System.out.println(response);

        // Pick up and drop items
        response = server.handleCommand("simon: get potion");
        System.out.println(response);
        response = server.handleCommand("simon: get axe");
        System.out.println(response);
        // Check inventory
        response = server.handleCommand("simon: inventory");
        System.out.println(response);
        try {
            assertEquals(2, gameState.getPlayer("simon").getInventory().size());
            assertTrue(gameState.getPlayer("simon").searchInventory("potion"));
            assertTrue(gameState.getPlayer("simon").searchInventory("axe"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        response = server.handleCommand("simon: look");
        System.out.println(response);
        response = server.handleCommand("simon: drop potion");
        System.out.println(response);
        response = server.handleCommand("simon: look");
        System.out.println(response);

        // goto
        response = server.handleCommand("simon: goto forest");
        System.out.println(response);
    }


    @Test
    void testBasicActions() {
        GameState gameState = server.getGameState();
        assertNotNull(gameState);
        String response;

        // Player simon performs action to chop down the tree
        response = server.handleCommand("simon: get axe");
        response = server.handleCommand("simon: goto forest");
        response = server.handleCommand("simon: look");
        //System.out.println(response);
        response = server.handleCommand("simon: chop tree with axe");
        //System.out.println(response);
        response = server.handleCommand("simon: inv");
        //System.out.println(response);
        response = server.handleCommand("simon: look");
        //System.out.println(response);
        // This should cause log to be removed from storeroom and added to current location,
        // and tree to be removed from forest and added to storeroom.
        response = server.handleCommand("simon: look");
        assertTrue(response.contains("log"));
        assertFalse(response.contains("tree"));
        assertTrue(gameState.getGameLocations().get("storeroom").getAllEntities().containsKey("tree"));
        assertFalse(gameState.getGameLocations().get("storeroom").getAllEntities().containsKey("log"));
        response = server.handleCommand("simon: get log");
        response = server.handleCommand("simon: inv");
        assertTrue(response.contains("log"));
        //System.out.println(response);

        // Player simon performs action to unlock trapdoor with key
        response = server.handleCommand("simon: get key");
        response = server.handleCommand("simon: goto cabin");
        //System.out.println(server.handleCommand("simon: look"));
        response = server.handleCommand("simon: unlock trapdoor");
        response = server.handleCommand("simon: look");
        assertTrue(response.contains("dusty cellar"));
        // This causes key to be removed from inventory and added to storeroom, and
        // path from cabin to cellar to be produced.
        response = server.handleCommand("simon: INV");
        assertFalse(response.contains("key"));
        //System.out.println(gameState.getGameLocations().get("storeroom").getAllEntities().keySet());
        assertTrue(gameState.getGameLocations().get("storeroom").getAllEntities().keySet().contains("key"));
        assertTrue(gameState.getGameLocations().get("cabin").searchForPath("cellar"));
    }


    @Test
    void testBasicActionsAltPhrasing() {
        GameState gameState = server.getGameState();
        assertNotNull(gameState);
        String response;

        // Player simon performs action to chop down the tree
        response = server.handleCommand("simon: get axe");
        response = server.handleCommand("simon: goto forest");
        response = server.handleCommand("simon: use axe to cutdown tree");
        // This should cause log to be removed from storeroom and added to current location,
        // and tree to be removed from forest and added to storeroom.
        response = server.handleCommand("simon: look");
        assertTrue(response.contains("log"));
        assertFalse(response.contains("tree"));
        assertTrue(gameState.getGameLocations().get("storeroom").getAllEntities().containsKey("tree"));
        assertFalse(gameState.getGameLocations().get("storeroom").getAllEntities().containsKey("log"));

        // Player simon performs action to unlock trapdoor with key
        response = server.handleCommand("simon: get key");
        response = server.handleCommand("simon: get log");
        response = server.handleCommand("simon: goto cabin");
        System.out.println(server.handleCommand("simon: look"));
        response = server.handleCommand("simon: use key to open trapdoor");
        //System.out.println(response);
        // This causes key to be removed from inventory and added to storeroom, and
        // path from cabin to cellar to be produced.
        response = server.handleCommand("simon: look");
        assertTrue(response.contains("dusty cellar"));
        response = server.handleCommand("simon: inv");
        assertFalse(response.contains("key"));
        assertTrue(gameState.getGameLocations().get("storeroom").getAllEntities().keySet().contains("key"));
        assertTrue(gameState.getGameLocations().get("cabin").searchForPath("cellar"));
    }


    @Test
    void testBasicActionsInvalidCommands() {
        GameState gameState = server.getGameState();
        String response;

        // New Player: frodo
        // Decorators on basic command
        response = server.handleCommand("frodo: get the razor-sharp axe");
        response = server.handleCommand("frodo: inv");
        assertTrue(response.contains("axe"));
        response = server.handleCommand("frodo: look");
        //System.out.println(response);
        // Attempt to open the trapdoor without the key available fails with warning
        response = server.handleCommand("frodo: unlock trapdoor");
        assertTrue(response.contains("You do not have access to key"));
        // Attempt to get items that aren't in the location fails with warning
        response = server.handleCommand("frodo: get axe");
        assertTrue(response.contains("axe is not in cabin"));
        // Attempt to drop items that aren't in the inventory fails with warning
        response = server.handleCommand("frodo: drop key");
        assertTrue(response.contains("key is not in the inventory and so cannot be dropped"));

        // Attempt to get items with composite command fails with warning
        response = server.handleCommand("frodo: drop axe");
        response = server.handleCommand("frodo: look");
        //System.out.println(response);
        response = server.handleCommand("frodo: get axe and potion");
        assertTrue(response.contains("Only one action can be performed at a time"));
        response = server.handleCommand("frodo: inventory");
        assertFalse(response.contains("axe") || response.contains("potion"));
        response = server.handleCommand("frodo: get axe and goto forest");
        assertTrue(response.contains("Only one action can be performed at a time"));


        // Attempt to pick up an entity that isn't an artefact fails with warning
        response = server.handleCommand("frodo: get trapdoor");
        assertTrue(response.contains("You cannot pick up trapdoor"));
        response = server.handleCommand("frodo: goto the dark forest");
        response = server.handleCommand("frodo: get tree");
        assertTrue(response.contains("You cannot pick up tree"));

        // Commands with extraneous entities are rejected
        response = server.handleCommand("frodo: get key");
        response = server.handleCommand("frodo: goto cabin");
        response = server.handleCommand("frodo: get axe");
        response = server.handleCommand("frodo: get potion");
        response = server.handleCommand("frodo: open trapdoor with key and axe");
        assertTrue(response.contains("The input command does not match any available action."));
        response = server.handleCommand("frodo: look");
        assertFalse(response.contains("dusty cellar")); // command was not executed.

        /*
        // Trying to create a new player using a reserved keyword for the username fails with warning
        response = server.handleCommand("tree: look");
        assertTrue(response.contains("Player names cannot be reserved words. Please choose a different username") ||
                response.contains("Invalid player name. Player names may consist of uppercase and lowercase letters, spaces, apostrophes, and hyphens. No other characters are allowed. Please choose a different username"));
        response = server.handleCommand("look: look");
        assertTrue(response.contains("Player names cannot be reserved words. Please choose a different username") ||
                response.contains("Invalid player name. Player names may consist of uppercase and lowercase letters, spaces, apostrophes, and hyphens. No other characters are allowed. Please choose a different username"));
        response = server.handleCommand("Forest: look");
        assertTrue(response.contains("Player names cannot be reserved words. Please choose a different username") ||
                response.contains("Invalid player name. Player names may consist of uppercase and lowercase letters, spaces, apostrophes, and hyphens. No other characters are allowed. Please choose a different username"));

         */
    }


    @Test
    void testMultiplePlayers() {
        GameState gameState = server.getGameState();
        String response;

        // New Player: frodo
        response = server.handleCommand("frodo: goto forest");
        response = server.handleCommand("frodo: get key");
        response = server.handleCommand("frodo: look");
        //System.out.println(server.handleCommand("frodo: inv"));
        //System.out.println(response);
        assertTrue(server.handleCommand("frodo: inv").contains("key"));

        // New Player: sam
        // frodo has the key, so sam can't see the key in the forest but he CAN see frodo
        response = server.handleCommand("sam: goto forest");
        response = server.handleCommand("sam: look");
        assertFalse(response.contains("key")); // sam cannot see the key that frodo picked up
        //System.out.println(response);
        response = server.handleCommand("sam: inv");
        assertFalse(response.contains("key")); // sam does not have the key

        // frodo unlocks the trapdoor
        response = server.handleCommand("frodo: goto cabin");
        response = server.handleCommand("frodo: open trapdoor");
        response = server.handleCommand("frodo: look");
        //System.out.println(response);
        response = server.handleCommand("sam: goto cabin");
        response = server.handleCommand("sam: look");
        //System.out.println(response);
        assertTrue(response.contains("A dusty cellar")); // sam can see the unlocked trapdoor that frodo opened
        assertTrue(response.contains("Player frodo")); // sam can see frodo
        assertFalse(response.contains("Player sam")); // sam can't see himself!
    }


    @Test
    void testPlayerHealth() {
        GameState gameState = server.getGameState();
        String response;

        // Test that the 'health' command works
        response = server.handleCommand("frodo: health");
        System.out.println(response);

        response = server.handleCommand("frodo: get axe");
        response = server.handleCommand("frodo: get potion");
        response = server.handleCommand("frodo: goto forest");

        /*
        // Test that manually decreasing health to zero causes player to drop all items
        // and be transported back to starting location with restored health
        gameState.getPlayer("frodo").decreaseHealth();
        response = server.handleCommand("frodo: health");
        System.out.println(response);
        gameState.getPlayer("frodo").decreaseHealth();
        gameState.getPlayer("frodo").decreaseHealth();
        response = server.handleCommand("frodo: health");
        System.out.println(response);
        response = server.handleCommand("frodo: inv");
        System.out.println(response);
        response = server.handleCommand("frodo: look");
        System.out.println(response);

         */
    }
}
