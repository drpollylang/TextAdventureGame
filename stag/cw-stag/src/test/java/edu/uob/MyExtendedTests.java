package edu.uob;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.time.Duration;
import java.io.File;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;


public class MyExtendedTests {
    private GameServer server;

    File entitiesFile = Paths.get("config" + File.separator + "extended-entities.dot").toAbsolutePath().toFile();
    File actionsFile = Paths.get("config" + File.separator + "extended-actions.xml").toAbsolutePath().toFile();
    String entitiesFileName = entitiesFile.getAbsolutePath();
    String actionsFileName = actionsFile.getAbsolutePath();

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
    void testExtendedCompletePlaythrough() {
        GameState gameState = server.getGameState();
        String response;

        response = server.handleCommand("frodo: look");
        response = server.handleCommand("frodo: get potion");
        response = server.handleCommand("frodo: get razor sharp axe");
        response = server.handleCommand("frodo: get The silver coin");
        response = server.handleCommand("frodo: goto the deep dark forest");
        response = server.handleCommand("frodo: look");
        response = server.handleCommand("frodo: get rusty key");
        response = server.handleCommand("frodo: goto riverbank");
        response = server.handleCommand("frodo: goto forest");
        response = server.handleCommand("frodo: goto cabin");
        response = server.handleCommand("frodo: unlock trapdoor");
        response = server.handleCommand("frodo: goto dusty cellar");
        response = server.handleCommand("frodo: fight elf");
        response = server.handleCommand("frodo: health");
        response = server.handleCommand("frodo: drink potion");
        response = server.handleCommand("frodo: health");
        response = server.handleCommand("frodo: attack elf");
        response = server.handleCommand("frodo: hit elf");
        response = server.handleCommand("frodo: fight elf");
        System.out.println(response);
        response = server.handleCommand("frodo: look");
        System.out.println(response);
        response = server.handleCommand("frodo: Inventory");
        System.out.println(response);
        response = server.handleCommand("frodo: health");
        System.out.println(response);
        response = server.handleCommand("frodo: goto cellar");
        response = server.handleCommand("frodo: look");
        response = server.handleCommand("frodo: pay elf");
        response = server.handleCommand("frodo: inv");
        response = server.handleCommand("frodo: get axe");
        response = server.handleCommand("frodo: goto cabin");
        response = server.handleCommand("frodo: goto forest");
        response = server.handleCommand("frodo: chop tree");
        response = server.handleCommand("frodo: get log");
        response = server.handleCommand("frodo: goto riverbank");
        response = server.handleCommand("frodo: get horn");
        response = server.handleCommand("frodo: bridge river with log");
        response = server.handleCommand("frodo: look");
        response = server.handleCommand("frodo: goto clearing");
        response = server.handleCommand("frodo: dig with shovel");
        response = server.handleCommand("frodo: blow horn");
        System.out.println(response);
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


