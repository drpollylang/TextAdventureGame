package edu.uob;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.nio.file.Paths;
import java.time.Duration;


public class IntegrationTesting {
    protected GameServer server;
    protected GameState gameState;

    File entitiesFile = Paths.get("config" + File.separator + "more-extended-entities.dot").toAbsolutePath().toFile();
    File actionsFile = Paths.get("config" + File.separator + "more-extended-actions.xml").toAbsolutePath().toFile();


    // Create a new server _before_ every @Test
    @BeforeEach
    protected void setup() {
        this.server = new GameServer(entitiesFile, actionsFile);
        this.gameState = server.getGameState();
        this.addPlayer("frodo");
    }

    String sendCommandToServer(String command) {
        // Try to send a command to the server - this call will timeout if it takes too long (in case the server enters an infinite loop)
        return assertTimeoutPreemptively(Duration.ofMillis(10000), () -> { return server.handleCommand(command);},
                "Server took too long to respond (probably stuck in an infinite loop)");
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

    @Test
    void testLook() {
        String response;
        String expectedResponse;
        String failureMessage;

        assertTrue(this.gameState.isEntityInGame("frodo")); // check player frodo exists

        // Look at starting location
        response = this.sendCommandToServer("frodo: look");
        expectedResponse = "You are in A log cabin in the woods. You can see:\nA bottle of magic potion\nA magic wand that allows you to use the teleport power\nA locked wooden trapdoor in the floor\nA razor sharp axe\nA silver coin\nA terrifying monster\nYou can access from here:\nA deep dark forest";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Change environment (pick up object) and look again
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("frodo: look");
        expectedResponse = "You are in A log cabin in the woods. You can see:\nA bottle of magic potion\nA magic wand that allows you to use the teleport power\nA locked wooden trapdoor in the floor\nA silver coin\nA terrifying monster\nYou can access from here:\nA deep dark forest";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Move to forest and look again
        response = this.sendCommandToServer("frodo: goto forest");
        response = this.sendCommandToServer("frodo: look");
        expectedResponse = "You are in A deep dark forest. You can see:\nA Black Knight who says 'You shall not pass'\nA tall pine tree\nA lever\nA rusty old key\nYou can access from here:\nA log cabin in the woods\nA grassy riverbank";
        assertEquals(expectedResponse, response, failureMessage);

        // Change environment (add path) and look again
        response = this.sendCommandToServer("frodo: get key");
        response = this.sendCommandToServer("frodo: goto cabin");
        response = this.sendCommandToServer("frodo: unlock trapdoor");
        response = this.sendCommandToServer("frodo: look");
        expectedResponse = "You are in A log cabin in the woods. You can see:\nA bottle of magic potion\nA magic wand that allows you to use the teleport power\nA locked wooden trapdoor in the floor\nA silver coin\nA terrifying monster\nYou can access from here:\nA deep dark forest\nA dusty cellar";
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testThatItemNotInStoreroomProduced() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test that an item can be produced from a location other than the
        // storeroom. E.g. the key can be produced from the forest
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("key"), "Key was in cabin at start of game");

        expectedResponse = "With the power of your mind, you teleported the key to your current location";
        response = this.sendCommandToServer("frodo: teleport using magicwand");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("key"), "Key was not in cabin after teleporting key to cabin");

        // Teleport key from forest to forest
        this.setup();
        response = this.sendCommandToServer("frodo: get magicwand");
        assertTrue(response.contains("You picked up a magicwand"), "Failed to pick up magicwand");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to goto forest");
        expectedResponse = "With the power of your mind, you teleported the key to your current location";
        response = this.sendCommandToServer("frodo: teleport using magicwand");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("key"), "Key was still in forest after teleporting key to forest");
    }

    @Test
    void testLookCaseInsensitive() {
        String response;
        String expectedResponse;
        String failureMessage;

        expectedResponse = this.sendCommandToServer("frodo: look");
        response = this.sendCommandToServer("frodo: Look");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: LOOK");
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: LoOk");
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo:    LoOk    ");
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testLookInvalidSyntax() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Look with extraneous subjects should fail with warning message
        expectedResponse = "Invalid command. This command must not contain any entities.";
        response = this.sendCommandToServer("frodo: look at cabin");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Decorated look is fine
        expectedResponse = this.sendCommandToServer("frodo: look");
        response = this.sendCommandToServer("frodo: look at surroundings");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: stroll around and take a look");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testInventory() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Empty inventory
        response = this.sendCommandToServer("frodo: inventory");
        expectedResponse = "You don't have any items in your inventory.";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertEquals(response, this.sendCommandToServer("frodo: inv"), "Different responses obtained from commands 'inventory' and 'inv'");

        // Inventory contains 3 items
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response);
        response = this.sendCommandToServer("frodo: get coin");
        assertEquals("You picked up a coin", response);
        response = this.sendCommandToServer("frodo: inventory");
        expectedResponse = "Inventory:\npotion\naxe\ncoin";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertEquals(response, this.sendCommandToServer("frodo: inv"), "Different responses obtained from commands 'inventory' and 'inv'");
    }

    @Test
    void testInventoryCaseInsensitive() {
        String response;
        String expectedResponse;
        String failureMessage;

        expectedResponse = this.sendCommandToServer("frodo: inventory");
        response = this.sendCommandToServer("frodo: Inventory");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: INVENTORY");
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: INV");
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo:    InVeNtOrY    ");
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testInventoryInvalidSyntax() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Decorated commands are fine
        expectedResponse = this.sendCommandToServer("frodo: inventory");
        response = this.sendCommandToServer("frodo: take a peek at the inventory");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Look with one or more extraneous words
        expectedResponse = "Invalid command. Multiple trigger words in the command.";
        response = this.sendCommandToServer("frodo: look at inventory");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: inv look");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: get inventory");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testHealth() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Start of game - full health
        response = this.sendCommandToServer("frodo: health");
        expectedResponse = "Your current health is 3";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("Actual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response);
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("forest"));
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response);
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("cabin"));
        response = this.sendCommandToServer("frodo: unlock trapdoor");
        assertEquals("You unlock the door and see steps leading down into a cellar", response);
        response = this.sendCommandToServer("frodo: goto cellar");
        assertTrue(response.contains("cellar"));

        // After fighting elf - health decreased by 1
        response = this.sendCommandToServer("frodo: fight elf");
        assertEquals("You attack the elf, but he fights back and you lose some health", response);

        response = this.sendCommandToServer("frodo: health");
        expectedResponse = "Your current health is 2";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // After drinking potion - health increases by 1
        response = this.sendCommandToServer("frodo: drink potion");
        assertEquals("You drink the potion and your health improves", response);

        response = this.sendCommandToServer("frodo: health");
        expectedResponse = "Your current health is 3";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // After health drops to 0, player does and health is restored after re-spawning
        response = this.sendCommandToServer("frodo: fight elf");
        assertEquals("You attack the elf, but he fights back and you lose some health", response);
        response = this.sendCommandToServer("frodo: fight elf");
        assertEquals("You attack the elf, but he fights back and you lose some health", response);
        response = this.sendCommandToServer("frodo: fight elf");
        assertEquals("You died and lost all of your items, you must return to the start of the game.", response);

        response = this.sendCommandToServer("frodo: health");
        expectedResponse = "Your current health is 3";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testHealthCaseInsensitive() {
        String response;
        String expectedResponse;
        String failureMessage;

        expectedResponse = this.sendCommandToServer("frodo: health");
        response = this.sendCommandToServer("frodo: Health");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: HEALTH");
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: HeAlTh");
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo:    HEALTH    ");
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testHealthInvalidSyntax() {
        String response;
        String expectedResponse;
        String failureMessage;

        expectedResponse = "The input command does not match any available action.";

        // Look with one or more extraneous words
        response = this.sendCommandToServer("frodo: what is my health?");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        expectedResponse = "Invalid command. Multiple trigger words in the command.";
        response = this.sendCommandToServer("frodo: look at health");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: health look");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: get health");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testGet() {
        String response;
        String expectedResponse;
        String failureMessage;

        response = sendCommandToServer("frodo: inventory");
        assertEquals("You don't have any items in your inventory.", response, "Inventory was not initially empty");

        // Get item in current location
        response = this.sendCommandToServer("frodo: get axe");
        expectedResponse = "You picked up a axe";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertTrue(response.contains("axe"), "Inventory did not contain axe after axe was picked up");

        // Attempt to get item NOT in current location e.g. key
        response = this.sendCommandToServer("frodo: get key");
        expectedResponse = "key is not in cabin";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertFalse(response.contains("key"), "Inventory contained key after failing to pick up key");

        // Attempt to get item not in game at all e.g. sword
        response = this.sendCommandToServer("frodo: get sword");
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertFalse(response.contains("sword"), "Inventory contained non-existent item (sword) after failing to pick up sword");

        // Attempt to get item that isn't an artefact (furniture, character, path)
        response = this.sendCommandToServer("frodo: get trapdoor");
        expectedResponse = "You cannot pick up trapdoor";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertFalse(response.contains("trapdoor"), "Inventory contained non-artefact item (trapdoor) after failing to pick up trapdoor");

        response = this.sendCommandToServer("frodo: get monster");
        expectedResponse = "You cannot pick up monster";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertFalse(response.contains("monster"), "Inventory contained non-artefact item (monster) after failing to pick up monster");

        response = this.sendCommandToServer("frodo: get forest");
        expectedResponse = "You cannot pick up forest";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertFalse(response.contains("forest"), "Inventory contained non-artefact item (forest) after failing to pick up forest");

        // Attempting to pick up self
        response = this.sendCommandToServer("frodo: get frodo");
        expectedResponse = "You cannot pick up frodo";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertFalse(response.contains("frodo"), "Inventory contained non-artefact item (self) after failing to pick up self");
    }

    @Test
    void testGetDecorated() {
        String response;
        String expectedResponse;
        String failureMessage;

        expectedResponse = this.sendCommandToServer("frodo: get axe");
        this.setup(); // reset so that axe can be picked up again
        response = this.sendCommandToServer("frodo: get the razor-sharp axe glittering with an air of restrained menace.");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testGetCaseInsensitive() {
        String response;
        String expectedResponse;
        String failureMessage;

        expectedResponse = this.sendCommandToServer("frodo: get axe");
        this.setup(); // reset
        response = this.sendCommandToServer("frodo: Get Axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup(); // reset
        response = this.sendCommandToServer("frodo: GET AXE");
        assertEquals(expectedResponse, response, failureMessage);

        this.setup(); // reset
        response = this.sendCommandToServer("frodo: GeT axE");
        assertEquals(expectedResponse, response, failureMessage);

        this.setup(); // reset
        response = this.sendCommandToServer("frodo:    get AXE    ");
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testGetInvalidSyntax() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test 'get' without subject
        response = this.sendCommandToServer("frodo: get");
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertEquals("You don't have any items in your inventory.", response, "Inventory was not empty after get failed");

        // Test 'get' with >1 subject
        response = this.sendCommandToServer("frodo: get potion and axe");
        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: inventory");
        assertEquals("You don't have any items in your inventory.", response, "Inventory was not empty after get failed");
    }

    @Test
    void testDrop() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Start: inventory is empty
        response = sendCommandToServer("frodo: inventory");
        assertEquals("You don't have any items in your inventory.", response, "Inventory was not initially empty");

        // Drop from empty inventory
        response = this.sendCommandToServer("frodo: drop axe");
        expectedResponse = "axe is not in the inventory and so cannot be dropped.";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Drop item that IS in inventory
        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response);
        response = this.sendCommandToServer("frodo: drop potion");
        expectedResponse = "You dropped the potion";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Drop item that ISN'T in inventory
        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response);
        response = this.sendCommandToServer("frodo: drop coin");
        expectedResponse = "coin is not in the inventory and so cannot be dropped.";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: drop key");
        expectedResponse = "key is not in the inventory and so cannot be dropped.";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("key"), "Key was in current location after player failed to drop key");

        // Drop item that isn't in game
        response = this.sendCommandToServer("frodo: drop sword");
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("sword"), "Non existent entity (sword) was in current location after player failed to drop key");
    }

    @Test
    void testDropDecorated() {
        String response;
        String expectedResponse;
        String failureMessage;

        assertEquals("You picked up a axe", this.sendCommandToServer("frodo: get axe"), "Failed to get axe");
        expectedResponse = this.sendCommandToServer("frodo: drop axe");
        this.setup(); // reset so that axe can be picked up again
        assertEquals("You picked up a axe", this.sendCommandToServer("frodo: get axe"), "Failed to get axe");
        response = this.sendCommandToServer("frodo: drop the razor-sharp axe glittering with an air of restrained menace.");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup(); // reset so that axe can be picked up again
        assertEquals("You picked up a axe", this.sendCommandToServer("frodo: get axe"), "Failed to get axe");
        response = this.sendCommandToServer("frodo: take the razor-sharp axe out of the bag and drop it.");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testDropCaseInsensitive() {
        String response;
        String expectedResponse;
        String failureMessage;

        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);

        expectedResponse = this.sendCommandToServer("frodo: drop axe");

        this.setup(); // reset so that axe is available again
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("frodo: Drop Axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("frodo: DROP AXE");
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("frodo: DrOp AXE");
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("frodo:    DROP aXe    ");
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testDropInvalidSyntax() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Set up - player has potion and axe in the inventory
        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response);
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);

        // Test 'drop' without subject
        response = this.sendCommandToServer("frodo: drop");
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("potion") || response.contains("axe"), "Inventory items were in current location after drop failed");

        // Test 'drop' with >1 subject
        response = this.sendCommandToServer("frodo: drop potion and axe");
        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: look");
        assertFalse(response.contains("potion") || response.contains("axe"), "Inventory items were in current location after drop failed");
    }

    @Test
    void testGoto() {
        String response;
        String expectedResponse;
        String failureMessage;

        String forestLook = "You are in A deep dark forest. You can see:\nA Black Knight who says 'You shall not pass'\nA tall pine tree\nA lever\nA rusty old key\nYou can access from here:\nA log cabin in the woods\nA grassy riverbank";
        String cabinLook = "You are in A log cabin in the woods. You can see:\nA bottle of magic potion\nA magic wand that allows you to use the teleport power\nA locked wooden trapdoor in the floor\nA razor sharp axe\nA silver coin\nA terrifying monster\nYou can access from here:\nA deep dark forest";
        String cellarLook = "You are in A dusty cellar. You can see:\nAn angry looking Elf\nYou can access from here:\nA log cabin in the woods";

        // Start in cabin
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("cabin"), "Failed to start in cabin");

        // Goto location for which there is a path (cabin -> forest)
        response = this.sendCommandToServer("frodo: goto forest");
        expectedResponse = forestLook;
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response);

        // ... and go the other way (forest -> cabin)
        response = this.sendCommandToServer("frodo: goto cabin");
        expectedResponse = cabinLook;
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: unlock trapdoor");
        assertEquals("You unlock the door and see steps leading down into a cellar", response);

        // Goto a path that was created (cabin -> cellar)
        response = this.sendCommandToServer("frodo: goto cellar");
        expectedResponse = cellarLook;
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to go to cabin");

        // Attempt to goto a path that does not exist between two locations (cabin -> riverbank)
        response = this.sendCommandToServer("frodo: goto riverbank");
        expectedResponse = "There is no path from cabin to riverbank";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Attempt to goto a location that does not exist at all in game (cabin -> castle)
        response = this.sendCommandToServer("frodo: goto castle");
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testGotoDecorated() {
        String response;
        String expectedResponse;
        String failureMessage;

        expectedResponse = this.sendCommandToServer("frodo: goto forest");
        assertTrue(expectedResponse.contains("You are in A deep dark forest"), "Failed to go to forest");

        this.setup(); // reset so that player is in cabin
        response = this.sendCommandToServer("frodo: goto the deep dark forest");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup(); // reset so that axe can be picked up again
        response = this.sendCommandToServer("frodo: goto the dark forest filled with eerie noises");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup(); // reset so that axe can be picked up again
        response = this.sendCommandToServer("frodo: the forest looks scary, but goto the forest");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testGotoCaseInsensitive() {
        String response;
        String expectedResponse;
        String failureMessage;

        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("cabin"), "Failed to start in cabin");

        expectedResponse = this.sendCommandToServer("frodo: goto forest");

        this.setup(); // reset so that player is in cabin again
        response = this.sendCommandToServer("frodo: Goto Forest");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        response = this.sendCommandToServer("frodo: GOTO FOREST");
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        response = this.sendCommandToServer("frodo: GoTo FOREST");
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        response = this.sendCommandToServer("frodo:    GOTO forest    ");
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testGotoInvalidSyntax() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Set up - player is in cabin
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to start in cabin");

        // Test 'goto' without subject
        response = this.sendCommandToServer("frodo: goto");
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Current location of player changed from cabin after goto failed");

        // Test 'goto' with >1 subject
        response = this.sendCommandToServer("frodo: goto forest and riverbank");
        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: look");
        assertTrue(response.contains("cabin"), "Current location of player changed from cabin after goto failed");

        response = this.sendCommandToServer("frodo: goto forest and then goto riverbank");
        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: look");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Current location of player changed from cabin after goto failed");
    }

    @Test
    void testActionProducePath() {
        String response;
        String expectedResponse;
        String failureMessage;

        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to pick up key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to go to cabin");

        // Opening trapdoor with key produces path to cellar
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("A dusty cellar"), "Path to cellar exists before trapdoor is unlocked with key");
        response = this.sendCommandToServer("frodo: open trapdoor with key");
        assertEquals("You unlock the door and see steps leading down into a cellar", response,
                "Failed to unlock trapdoor with key");

        // Check that path to cellar exists after action
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("A dusty cellar"), "Unlocking trapdoor with key failed to produce a path to the cellar");

        // Check that you can goto cellar after action performed
        response = this.sendCommandToServer("frodo: goto cellar");
        assertTrue(response.contains("Elf"), "Goto cellar after trapdoor unlocked failed");
    }

    @Test
    void testActionConsumePath() {
        String response;

        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("frodo: swing axe");
        assertEquals("You swung the axe and smashed the door, destroying the path to the forest.", response,
                "Failed to swing axe, consuming the forest path");
        // Forest path is gone
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("forest"), "Path to forest failed to be consumed");
        // Can't goto forest from cabin
        response = this.sendCommandToServer("frodo: goto forest");
        assertEquals("There is no path from cabin to forest", response,
                "Consuming forest path failed to make goto forest from cabin impossible");
    }

    @Test
    void testActionProduceItem() {
        String response;

        // Chopping tree with axe produces log
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to pick up a axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: cut down tree with axe");
        assertEquals("You cut down the tree with the axe", response, "Failed to cut down the tree with the axe");

        // Check that log is now in current location
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("log"), "Log failed to be in current location after being produced by chopping tree");

        // Check that tree is no longer in current location
        assertFalse(response.contains("tree"), "Tree was still in current location after being consumed by chopping tree");

        // Axe is a subject, but not consumed -> check axe is still in inventory
        response = this.sendCommandToServer("frodo: inv");
        assertTrue(response.contains("axe"), "Axe disappeared from inventory after chopping tree");
    }

    @Test
    void testActionConsumeItem() {
        String response;

        // Opening trapdoor with key consumes key
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to pick up a key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to go to cabin");

        response = this.sendCommandToServer("frodo: unlock trapdoor with key");
        assertEquals("You unlock the door and see steps leading down into a cellar", response,
                "Failed to unlock the trapdoor with the key");

        // Key is no longer in inventory
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("key"), "Key was still in inventory after being consumed by the action of unlocking the trapdoor");
    }

    @Test
    void testActionRemoteEffect() {
        String response;
        String priorState;
        String failureMessage;

        // Test that an action that consumes an entity in a remote location (not the player's
        // current location) does so.
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("monster"), "Monster not present in cabin");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        priorState = this.sendCommandToServer("frodo: look");
        response = this.sendCommandToServer("frodo: pull lever");
        assertEquals("You pulled the lever and far off, in the cabin, the monster fell through a hidden trap and vanished.", response, "Failed to pull lever and consume monster");

        // Test that the nothing has changed in the current location
        response = this.sendCommandToServer("frodo: look");
        failureMessage = new StringBuilder("Action failed to preserve the state of the current location (forest). Prior state: ").append(priorState).append("\nCurrent state: ").append(response).toString();
        assertEquals(priorState, response, failureMessage);

        // Test that the monster in the cabin has been consumed
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to go to cabin");
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("monster"), "Monster was still in the cabin after being consumed by the action of pulling the lever");
    }

    @Test
    void testActionDecorated() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Setup
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");

        expectedResponse = "You cut down the tree with the axe";
        response = this.sendCommandToServer("frodo: chop down the tall tree");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("log"), "Decorated command failed to cut down tree");
        assertFalse(response.contains("tree"), "Decorated command failed to cut down tree");

        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");

        expectedResponse = "You cut down the tree with the axe";
        response = this.sendCommandToServer("frodo: Take the Axe in Hand and, with it, cut down the Mighty Tree.");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("log"), "Decorated command failed to cut down tree");
        assertFalse(response.contains("tree"), "Decorated command failed to cut down tree");

        //Setup
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to get key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to go to cabin");

        expectedResponse = "The input command does not match any available action.";
        response = this.sendCommandToServer("frodo: Using the brass Key, unlock the trapdoor to the cellar.");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("cellar"), "Command with extra subject succeeded in opening trapdoor");
        response = this.sendCommandToServer("frodo: inv");
        assertTrue(response.contains("key"), "Command with extra subject succeeded in opening trapdoor");
    }

    @Test
    void testMoreThanOneTrigger() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test more than one trigger -> same action (runs fine)
        // I.e. open and unlock trapdoor
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to get key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin"), "Failed to go to cabin");

        expectedResponse = "You unlock the door and see steps leading down into a cellar";
        response = this.sendCommandToServer("frodo: unlock and open trapdoor");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("cellar"), "Failed to open trapdoor with open and unlock (2 triggers, same action)");

        // Test more than one trigger -> different actions but subject renders
        // action unambiguous -> runs fine
        // i.e. open trapdoor while screaming hiya and executing a karate chop
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to get key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin"), "Failed to go to cabin");

        expectedResponse = "You unlock the door and see steps leading down into a cellar";
        response = this.sendCommandToServer("frodo: open trapdoor while screaming hiyaaaa! and executing a karate chop");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("cellar"), "Failed to open trapdoor with open and unlock (decorated word is a trigger for a different action)");

        // Test more than one trigger -> ambiguous -> fails with warning
        // i.e. open trapdoor and fight monster
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to get key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin"), "Failed to go to cabin");

        expectedResponse = "The input command does not match any available action.";
        response = this.sendCommandToServer("frodo: open trapdoor and fight monster");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("cellar"), "Command with two actions (composite) opened trapdoor despite failing");

    }

    @Test
    void testActionWrongSubject() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Setup
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: get coin");
        assertEquals("You picked up a coin", response, "Failed to get coin");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");

        expectedResponse = "The input command does not match any available action.";
        response = this.sendCommandToServer("frodo: cut down tree with coin");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        failureMessage = "Invalid command (wrong subject) succeeded in cutting down tree";
        assertFalse(response.contains("A heavy wooden log"), failureMessage);
        assertTrue(response.contains("A tall pine tree"), failureMessage);

        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to get key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to go to cabin");

        response = this.sendCommandToServer("frodo: open trapdoor using the axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        failureMessage = "Invalid command (wrong subject) succeeded in opening the trapdoor";
        assertFalse(response.contains("cellar"), failureMessage);
        response = this.sendCommandToServer("frodo: inventory");
        assertTrue(response.contains("key"), failureMessage);
        assertTrue(response.contains("axe"), failureMessage);
    }

    @Test
    void testAmbiguousActions() {
        // Ambiguous action refer to actions with overlapping triggers and subjects that
        // are executed with partial commands.
        // E.g. in this case, I have added a Black Knight to the forest. The user can chop tree
        // with axe or chop knight with axe, but if they just input chop with axe while in the
        // forest location, then the action is ambiguous. Are they chopping the tree or the axe?
        String response;
        String expectedResponse;
        String failureMessage;

        // Setup
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("Black Knight"), "Failed to see knight in forest");

        // Test chop knight
        expectedResponse = "You chop off the Black Knight's arms, and he says 'Tis only a flesh wound!' and then falls over";
        response = this.sendCommandToServer("frodo: chop knight");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("Black Knight"), "Black Knight failed to be consumed by chop knight command.");

        // Test chop tree
        expectedResponse = "You cut down the tree with the axe";
        response = this.sendCommandToServer("frodo: chop tree");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("tree"), "tree failed to be consumed by chop tree command.");

        // Ambiguous command: chop with axe
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("Black Knight"), "Failed to see knight in forest");

        expectedResponse = "Command is ambiguous (there is more than one action possible). Which one do you want to perform?";
        response = this.sendCommandToServer("frodo: chop with axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

    }

    @Test
    void testActionComposite() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Setup
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response, "Failed to get potion");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to get key");

        expectedResponse = "The input command does not match any available action.";
        response = this.sendCommandToServer("frodo: cut down tree and pull lever");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        failureMessage = "Invalid command (composite command) succeeded in cutting down tree";
        assertFalse(response.contains("A heavy wooden log"), failureMessage);
        assertTrue(response.contains("A tall pine tree"), failureMessage);

        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to go to cabin");
        response = this.sendCommandToServer("frodo: drop axe");
        assertEquals("You dropped the axe", response, "Failed to drop axe");

        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        response = this.sendCommandToServer("frodo: open trapdoor and look");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        failureMessage = "Invalid command (composite command) succeeded in opening trapdoor";
        assertFalse(response.contains("cellar"), failureMessage);

        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        response = this.sendCommandToServer("frodo: get axe and open trapdoor");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        failureMessage = "Invalid command (composite command) succeeded in opening trapdoor";
        assertFalse(response.contains("cellar"), failureMessage);
    }

    @Test
    void testActionExtraneousSubject() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Setup
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response, "Failed to get potion");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to get key");

        // One extra subject (potion) in an action with two subjects (tree and axe)
        expectedResponse = "The input command does not match any available action.";
        response = this.sendCommandToServer("frodo: cut down tree using the axe and the potion");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        failureMessage = "Invalid command (extraneous subject) succeeded in cutting down tree";
        assertFalse(response.contains("A heavy wooden log"), failureMessage);
        assertTrue(response.contains("A tall pine tree"), failureMessage);

        // One extra subject (axe) in an action with one subject (lever)
        expectedResponse = "The input command does not match any available action.";
        response = this.sendCommandToServer("frodo: using the axe, pull the lever");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin in the woods"), "Failed to go to cabin");
        response = this.sendCommandToServer("frodo: drop axe");
        assertEquals("You dropped the axe", response, "Failed to drop axe");

        // Extra subject (potion) in action with 2 subjects (trapdoor, key)
        expectedResponse = "The input command does not match any available action.";
        response = this.sendCommandToServer("frodo: using the key and the potion, unlock the trapdoor and go inside");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("frodo: look");
        failureMessage = "Invalid command (extraneous subject) succeeded in opening trapdoor";
        assertFalse(response.contains("cellar"), failureMessage);
    }

    @Test
    void testActionWordOrder() {
        String response;
        String expectedResponse;
        String failureMessage;

        expectedResponse = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", expectedResponse, "Failed to get axe");
        this.setup();
        response = this.sendCommandToServer("frodo: carefully examine the razor-sharp axe and, satisfied with its appearance, get it.");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        expectedResponse = this.sendCommandToServer("frodo: cut down tree with axe");
        assertEquals("You cut down the tree with the axe", expectedResponse, "Failed to cut down tree with axe");

        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: walk up to the tree and, using the axe, chop it down");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testActionSpacesInTrigger() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Cutting down the tree has 3 triggers: chop, cut and cut down. All should work
        // with 'chop'
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        expectedResponse = this.sendCommandToServer("frodo: chop tree");
        assertEquals("You cut down the tree with the axe", expectedResponse, "Failed to cut down tree with axe");

        // with 'cut'
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: cut tree");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // with 'cut down'
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: cut down tree");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // with 'cutdown'
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: cutdown tree");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // with 'cut tree down'
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: cut tree down");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // with 'chop tree down'
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: chop tree down");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testActionCaseInsensitive() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Standard case
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        expectedResponse = this.sendCommandToServer("frodo: chop tree");
        assertEquals("You cut down the tree with the axe", expectedResponse, "Failed to cut down tree with axe");

        // Title case
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: Chop Tree");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Upper case
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: CHOP TREE");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Mixed case
        this.setup();
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("frodo: CuT DoWn TrEe!");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testCommandWithMissingPlayerName() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test that commands with no player name (e.g. look, open trapdoor) return
        // a warning message to the user
        expectedResponse = "Your command did not include a username. Please use the following format: [your-username]: [your-command].";
        response = this.sendCommandToServer("get axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response, "Failed to get axe");
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "Failed to go to forest");
        response = this.sendCommandToServer("chop tree with axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testCommandWithInvalidPlayerName() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test command with invalid player name i.e. spaces, hyphens, aprostrophes
        expectedResponse = "You picked up a coin";
        response = this.sendCommandToServer("Bilbo Baggins: get coin");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        expectedResponse = "You picked up a coin";
        response = this.sendCommandToServer("Xyz-beta's cat: get coin");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test command with invalid player name i.e. numbers, underscores, other punctuation
        this.setup();
        expectedResponse = "Invalid player name. Player names may consist of uppercase and lowercase letters, spaces, apostrophes, and hyphens. No other characters are allowed. Please choose a different username";
        response = this.sendCommandToServer("frodo2: get axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        expectedResponse = "Invalid player name. Player names may consist of uppercase and lowercase letters, spaces, apostrophes, and hyphens. No other characters are allowed. Please choose a different username";
        response = this.sendCommandToServer("frodo!: get axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.setup();
        expectedResponse = "Invalid player name. Player names may consist of uppercase and lowercase letters, spaces, apostrophes, and hyphens. No other characters are allowed. Please choose a different username";
        response = this.sendCommandToServer("frodo_baggins: get axe");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testMultiplePlayers() {
        String response;
        String expectedResponse;
        String failureMessage;

        // First player (frodo) picks up potion and key (from forest)
        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response);
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("forest"));
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response);

        // Second player (sam) spawns in cabin. Cannot see potion because it is in frodo's inv
        // Player 2 (sam) picks up axe and coin
        response = this.sendCommandToServer("sam: look");
        assertFalse(response.contains("potion"), "Player 2 (sam) can still see the potion in the cabin after Player 1 (frodo) has picked it up");
        response = this.sendCommandToServer("sam: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("sam: get coin");
        assertEquals("You picked up a coin", response);

        // Player 2 goes to the forest. He can't see the key (because it is in frodo's inventory),
        // but he CAN see frodo (but not himself)
        response = this.sendCommandToServer("sam: goto forest");
        assertTrue(response.contains("forest"));
        response = this.sendCommandToServer("sam: look");
        assertFalse(response.contains("key"), "Player 2 (sam) can still see the key in the forest after Player 1 (frodo) has picked it up");
        assertTrue(response.contains("frodo"), "Player 2 (sam) cannot see the Player 1 (frodo) in the forest, even though they are both in the forest");
        assertFalse(response.contains("sam"), "Player 2 (sam) can see himself (sam)");

        // frodo can also see sam
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("sam"), "Player 1 (frodo) cannot see the Player 2 (sam) in the forest, even though they are both in the forest");

        // sam cuts down the tree. Both frodo and sam can no longer see the tree and can now see the log
        response = this.sendCommandToServer("sam: cut down tree");
        assertEquals("You cut down the tree with the axe", response);
        response = this.sendCommandToServer("sam: look");
        assertFalse(response.contains("tree"), "Player 2 (sam) can still see the tree in the forest after tree was cut down");
        assertTrue(response.contains("log"), "Player 2 (sam) cannot see the log in the forest after tree was cut down");

        response = this.sendCommandToServer("frodo: look");
        assertFalse(response.contains("tree"), "Player 1 (frodo) can still see the tree in the forest after tree was cut down");
        assertTrue(response.contains("log"), "Player 1 (frodo) cannot see the log in the forest after tree was cut down");

        // First player (frodo) goes to cabin and unlocks the trapdoor
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("cabin"));
        response = this.sendCommandToServer("frodo: unlock trapdoor");
        assertEquals("You unlock the door and see steps leading down into a cellar", response);
        response = this.sendCommandToServer("frodo: goto cellar");
        assertTrue(response.contains("cellar"));

        // Player 2 (sam) goes to cabin and can see the path to the cellar. Sam goes to cellar. Both can see elf
        response = this.sendCommandToServer("sam: goto cabin");
        assertTrue(response.contains("cabin"));
        response = this.sendCommandToServer("sam: look");
        assertTrue(response.contains("cellar"), "Player 2 (sam) cannot see path from cabin to cellar after player 1 (frodo) unlocked the trapdoor");
        response = this.sendCommandToServer("sam: goto cellar");
        assertTrue(response.contains("cellar"), "Player 2 (sam) failed to go to cellar after frodo unlocked the trapdoor");

        response = this.sendCommandToServer("sam: look");
        assertTrue(response.toLowerCase().contains("elf"), "Player 2 (sam) cannot see elf in the cellar");
        assertTrue(response.toLowerCase().contains("frodo"), "Player 2 (sam) cannot see frodo in the cellar");
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.toLowerCase().contains("elf") && response.toLowerCase().contains("sam"),
                "Player 1 (frodo) cannot see elf and sam in the cellar");

        // Frodo cannot pay the elf with the coin because it is in Sam's inventory
        response = this.sendCommandToServer("frodo: pay elf with coin");
        assertEquals("You do not have access to coin", response, "Failed to return the appropriate warning message when frodo attempts to pay elf with the coin when the coin is in sam's inventory");

        response = this.sendCommandToServer("sam: pay elf with coin");
        assertEquals("You pay the elf your silver coin and he produces a shovel", response, "Sam failed to to pay elf with the coin when the coin is in sam's inventory");
        response = this.sendCommandToServer("sam: look");
        assertTrue(response.contains("shovel"), "Shovel failed to be added to current location after paying elf with coin");
        response = this.sendCommandToServer("frodo: look");
        assertTrue(response.contains("shovel"), "Shovel failed to be added to current location after paying elf with coin");
    }

    @Test
    void testPlayerDies() {
        String response;

        // Setup - get to cabin with inventory containing axe, potion, coin
        response = this.sendCommandToServer("frodo: get potion");
        assertEquals("You picked up a potion", response);
        response = this.sendCommandToServer("frodo: get axe");
        assertEquals("You picked up a axe", response);
        response = this.sendCommandToServer("frodo: get coin");
        assertEquals("You picked up a coin", response);
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("forest"));
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response);
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("cabin"));
        response = this.sendCommandToServer("frodo: unlock trapdoor");
        assertEquals("You unlock the door and see steps leading down into a cellar", response);
        response = this.sendCommandToServer("frodo: goto cellar");
        assertTrue(response.contains("cellar"));

        // Fight to the death
        response = this.sendCommandToServer("frodo: fight elf");
        assertEquals("You attack the elf, but he fights back and you lose some health", response);
        response = this.sendCommandToServer("frodo: attack elf");
        assertEquals("You attack the elf, but he fights back and you lose some health", response);
        response = this.sendCommandToServer("frodo: hit elf");

        // Health is zero, player dies
        assertTrue(response.contains("You died and lost all of your items, you must return to the start of the game."));

        // Test that player returned to start of game
        response = server.handleCommand("frodo: look");
        assertTrue(response.contains("You are in A log cabin in the woods"),
                "Player failed to return to starting location after losing all health and dying");

        // Test inventory empty
        response = server.handleCommand("frodo: inv");
        assertTrue(response.contains("You don't have any items in your inventory."),
                "Player's inventory failed to be emptied after losing all health and dying");

        // Test health is restored
        response = server.handleCommand("frodo: health");
        assertTrue(response.contains("Your current health is 3"),
                "Player's health was not restored to 3 after losing all health and dying");

        // Test that game state is preserved i.e. trapdoor is still open
        response = server.handleCommand("frodo: look");
        assertTrue(response.contains("A dusty cellar"),
                "Game state failed to be preserved (path to cellar still accessible after respawning) after losing all health and dying");
        response = server.handleCommand("frodo: goto cellar");

        // Test that inventory items were dropped in the location in which player died.
        response = server.handleCommand("frodo: look");
        assertTrue(response.contains("axe") && response.contains("coin") && response.contains("potion"),
                "Player's inventory items failed to be dropped in the location that the player died in after losing all health and dying");
    }

    protected String generateRandomCommand(int commandLength) {
        String randomCommand = "";
        for(int i = 0; i < commandLength; i++) randomCommand += (char)( 0 + (Math.random() * 255.0));
        return randomCommand;
    }

    @Test
    void testProduceItemInAnotherPlayersInventory() {
        // Cannot produce an item if it is in another player's inventory
        String response;
        String expectedResponse;
        String failureMessage;

        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "failed to goto forest");
        response = server.handleCommand("frodo: get key");
        assertEquals("You picked up a key", response, "Failed to pick up a key");

        response = this.sendCommandToServer("sam: get magicwand");
        assertEquals("You picked up a magicwand", response, "Failed to pick up a magicwand");
        expectedResponse = "You do not have access to key";
        response = this.sendCommandToServer("sam: teleport using magicwand");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = this.sendCommandToServer("sam: look");
        assertFalse(response.contains("key"), "Key in current location after action to produce it failed");
    }

    @Test
    void testServerNeverCrashes() {
        // Randomly generate lots of random commands and pass them to the server
        // Check that it returns the invalidActionException and never crashes
        String randomCommand;
        String failureMessage;
        int numberOfRandomCommandsSentToServer = 10000;

        for (int i = 0; i < numberOfRandomCommandsSentToServer; i++) {
            //System.out.println(this.generateRandomCommand());
            //System.out.println(this.sendCommandToServer(this.generateRandomCommand()));
            randomCommand = this.generateRandomCommand(100);
            try {
                this.sendCommandToServer(randomCommand);
            } catch (Exception exception) {
                failureMessage = new StringBuilder("Server threw an exception with the random input: ").append(randomCommand).append(".\nError message: ").append(exception.getMessage()).toString();
                fail(failureMessage);
            }
        }
    }

    @Test
    void testDoubleTriggerInCommand() {
        // I.e. frodo: look look ought to have the same effect as frodo: look.
        // Additional trigger words in commands are simply ignored.
        String response;
        String expectedResponse;
        String failureMessage;

        // Test frodo: look look same as frodo: look
        expectedResponse = this.sendCommandToServer("frodo: look");
        response = this.sendCommandToServer("frodo: look look");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test frodo: inv inventory same as frodo: inventory
        expectedResponse = this.sendCommandToServer("frodo: inventory");
        response = this.sendCommandToServer("frodo: inv inventory");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test frodo: inventory inv same as frodo: inventory
        expectedResponse = this.sendCommandToServer("frodo: inventory");
        response = this.sendCommandToServer("frodo: inventory inv");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test frodo: health health same as frodo: health
        expectedResponse = this.sendCommandToServer("frodo: health");
        response = this.sendCommandToServer("frodo: health health");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testLocationAsActionSubject() {
        String response;
        String expectedResponse;
        String failureMessage;
        // If a location is a subject of an action, the player must be IN THAT LOCATION
        // when they perform the action, or the action fails

        // Player is in cabin location, which is a subject of the unseal action -> succeeds
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "failed to goto forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "failed to get key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin"), "failed to goto cabin");

        expectedResponse = "You unlock the door and see steps leading down into a cellar";
        response = this.sendCommandToServer("frodo: unseal trapdoor");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Player is in cabin NOT in cellar, whcih is a subject of the unbolt action -> fails
        this.setup();
        response = this.sendCommandToServer("frodo: goto forest");
        assertTrue(response.contains("You are in A deep dark forest"), "failed to goto forest");
        response = this.sendCommandToServer("frodo: get key");
        assertEquals("You picked up a key", response, "failed to get key");
        response = this.sendCommandToServer("frodo: goto cabin");
        assertTrue(response.contains("You are in A log cabin"), "failed to goto cabin");

        expectedResponse = "You do not have access to cellar";
        response = this.sendCommandToServer("frodo: unbolt trapdoor");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testLosingTwoHealth() {
        // When you fight the monster, you lose health TWICE - check this works
        String response;
        String expectedResponse;
        String failureMessage;

        response = this.sendCommandToServer("frodo: fight monster");
        assertEquals("You attack the monster, but he fights back and you lose some health", response, "Failed to fight monster");

        expectedResponse = "Your current health is 1";
        response = this.sendCommandToServer("frodo: health");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testPerformingActionTwicePreserveGameState() {
        // If you perform an action that produces an entity twice, the game state does not change
        // E.g. magicwand to teleport key to you - if you do it again strsight away, nothing
        // changes
        String response;
        String expectedResponse;
        String failureMessage;

        response = this.sendCommandToServer("frodo: look");
        response = this.sendCommandToServer("frodo: get magicwand");

        expectedResponse = "With the power of your mind, you teleported the key to your current location";
        response = this.sendCommandToServer("frodo: teleport using magicwand");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: look");
        assertTrue(response.contains("key"), "Failed to teleport key to current location");

        response = this.sendCommandToServer("frodo: teleport using magicwand");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        response = sendCommandToServer("frodo: look");
        assertTrue(response.contains("key"), "Key disappeared from current location after action performed second time");
    }

    @Test
    void testProduceItemThatIsInPlayersInventory() {
        String response;
        String expectedResponse;
        String failureMessage;

        response = this.sendCommandToServer("frodo: get magicwand");
        response = this.sendCommandToServer("frodo: goto forest");
        response = this.sendCommandToServer("frodo: get key");
        assertTrue(this.sendCommandToServer("frodo: inv").contains("key"), "Failed to get key");

        // Producing an item that is in the player's inventpry is equivalent to drop.
        expectedResponse = "With the power of your mind, you teleported the key to your current location";
        response = this.sendCommandToServer("frodo: teleport with magicwand");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        assertTrue(this.sendCommandToServer("frodo: look").contains("key"), "Failed to drop key");
        assertFalse(this.sendCommandToServer("frodo: inv").contains("key"), "Failed to drop key");

        response = this.sendCommandToServer("frodo: get key");
        response = this.sendCommandToServer("frodo: drop magicwand");

        //...but you CANNOT produce an item that is in another player's inventory! -> warning
        response = this.sendCommandToServer("sam: goto forest");
        response = this.sendCommandToServer("sam: get magicwand");

        expectedResponse = "You do not have access to key";
        response = this.sendCommandToServer("sam: teleport with magicwand");
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }
}