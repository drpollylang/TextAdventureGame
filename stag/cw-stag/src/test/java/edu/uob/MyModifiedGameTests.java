package edu.uob;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Paths;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;


public class MyModifiedGameTests {
    private GameServer server;

    File entitiesFile = Paths.get("config" + File.separator + "my-modified-entities.dot").toAbsolutePath().toFile();
    File actionsFile = Paths.get("config" + File.separator + "my-modified-actions.xml").toAbsolutePath().toFile();

    // Create a new server _before_ every @Test
    @BeforeEach
    void setup() {
        server = new GameServer(entitiesFile, actionsFile);
    }

    String sendCommandToServer(String command) {
        // Try to send a command to the server - this call will timeout if it takes too long (in case the server enters an infinite loop)
        return assertTimeoutPreemptively(Duration.ofMillis(1000), () -> {
                    return server.handleCommand(command);
                },
                "Server took too long to respond (probably stuck in an infinite loop)");
    }


    @Test
    void testConsumedLocationsAndRemoteLocations() {
        GameState gameState = server.getGameState();
        String response;

        // Test that consuming a location removes the path from the current location to the
        // consumed location
        // E.g. chopping down the tree causes it to fall across the tunnel entrance, consuming the path from
        // the forest to the tunnel.
        response = sendCommandToServer("frodo: look");
        //System.out.println(response);
        assertTrue(response.contains("trapdoor") && response.contains("monster"));
        response = sendCommandToServer("frodo: get axe");
        response = sendCommandToServer("frodo: goto forest");
        response = sendCommandToServer("frodo: look");
        assertTrue(response.contains("A dark and ominous tunnel"));
        response = sendCommandToServer("frodo: chop tree");
        response = sendCommandToServer("frodo: look");
        assertFalse(response.contains("A dark and ominous tunnel"));
        //System.out.println(response);

        // Test that a consumed entity can be in a location other than the player's current location/inventory
        // E.g. pulling a lever in the forest causes the trapdoor in the cabin to open and consume the
        // monster
        response = sendCommandToServer("frodo: pull lever");
        response = sendCommandToServer("frodo: look");
        assertTrue(response.contains("lever")); // lever is not consumed
        response = sendCommandToServer("frodo: get lever");
        assertTrue(response.contains("You cannot pick up lever")); // you also can't pick it up
        response = sendCommandToServer("frodo: goto cabin");
        response = sendCommandToServer("frodo: look");
        assertFalse(response.contains("eldritch monster")); // monster is no longer in cabin
    }


    @Test
    void testPlayerHealth() {
        GameState gameState = server.getGameState();
        String response;
        // Test that manually decreasing health to zero causes player to drop all items
        // and be transported back to starting location with restored health
        response = server.handleCommand("frodo: get potion");
        response = server.handleCommand("frodo: goto forest");
        response = server.handleCommand("frodo: get key");
        response = server.handleCommand("frodo: goto cabin");
        response = server.handleCommand("frodo: get axe");
        response = server.handleCommand("frodo: unlock trapdoor");
        response = server.handleCommand("frodo: goto cellar");
        response = server.handleCommand("frodo: fight elf");
        response = server.handleCommand("frodo: health");
        // Fighting elf decreases health by 1 point
        assertTrue(response.contains("Your current health is 2"));
        // Drinking potion increases health by 1 point
        response = server.handleCommand("frodo: drink potion");
        response = server.handleCommand("frodo: health");
        assertTrue(response.contains("Your current health is 3"));
        // Fight to the death
        response = server.handleCommand("frodo: attack elf");
        response = server.handleCommand("frodo: hit elf");
        response = server.handleCommand("frodo: fight elf");
        // Health is zero, player dies
        assertTrue(response.contains("You died and lost all of your items, you must return to the start of the game."));
        // Test that player returned to start of game
        response = server.handleCommand("frodo: look");
        assertTrue(response.contains("You are in A log cabin in the woods"));
        // Test inventory empty
        response = server.handleCommand("frodo: inv");
        assertTrue(response.contains("You don't have any items in your inventory."));
        // Test health is restored
        response = server.handleCommand("frodo: health");
        assertTrue(response.contains("Your current health is 3"));
        // Test that game state is preserved i.e. trapdoor is still open
        response = server.handleCommand("frodo: look");
        assertTrue(response.contains("A dusty cellar"));
        response = server.handleCommand("frodo: goto cellar");
        // Test that inventory items were dropped in the location in which player died.
        response = server.handleCommand("frodo: look");
        assertTrue(response.contains("axe"));
    }
}


