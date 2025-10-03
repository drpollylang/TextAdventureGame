package edu.uob;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import edu.uob.GameException.*;

public class UnitTestingGameCommand extends UnitTesting {

    @Test
    void testIsCommand() {
        String failureMessage;
        // Each of the valid inputs returns true
        try {
            failureMessage = "Valid commands failed to return true";
            assertTrue(this.newGameCommand("inventory").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("inv").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("get axe").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("drop axe").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("goto forest").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("look").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("health").isCommand(), failureMessage);

            // Case insensitive
            failureMessage = "Valid commands failed to return true due to case-sensitivity";
            assertTrue(this.newGameCommand("Inventory").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("INV").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("Get Axe").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("DROP axe").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("GoTo forest").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("looK").isCommand(), failureMessage);
            assertTrue(this.newGameCommand("HeAlTh").isCommand(), failureMessage);

            // Misspelt input returns false
            failureMessage = "Misspelt (invalid) commands failed to return false";
            assertFalse(this.newGameCommand("inventry").isCommand(), failureMessage);
            assertFalse(this.newGameCommand("gt axe").isCommand(), failureMessage);
            assertFalse(this.newGameCommand("drip axe").isCommand(), failureMessage);

            // Invalid command input returns false
            // get, drop, goto on their own return false
            failureMessage = "Invalid commands failed to return false";
            assertFalse(this.newGameCommand("fly").isCommand(), failureMessage);
            assertFalse(this.newGameCommand("pick up axe").isCommand(), failureMessage);
            assertFalse(this.newGameCommand("remove axe").isCommand(), failureMessage);
            assertFalse(this.newGameCommand("see").isCommand(), failureMessage);
        } catch (GameException exception) {
            fail(new StringBuilder("Threw exception. Message: ").append(exception.getMessage()).toString());
        }
        // inventory, inv, look or health with subjects returns false
        //failureMessage = "inv, inventory or look with extra words failed to return false";
        //assertFalse(this.newGameCommand("is axe in the inventory").isCommand(), failureMessage);
        //assertFalse(this.newGameCommand("does inv contain key").isCommand(), failureMessage);
        //assertFalse(this.newGameCommand("look at the forest").isCommand(), failureMessage);
    }

    // Test helpers
    @Test
    void testGetEntityName() {
        String failureMessage;
        String entityName = "";

        // Test with some invalid commands e.g. item that isnt in gamestate e.g. get sword -> throw warning
        failureMessage = "Getting an entity that does not exist in the game failed to throw a GameException";
        assertThrows(GameException.class, ()-> this.newGameCommand("get sword").getEntityName(true), failureMessage);

        // Test with basic valid input e.g. get axe
        try {
            entityName = this.newGameCommand("get axe").getEntityName(true);
        } catch (GameException error) {
            System.out.println(error.getMessage());
        }
        failureMessage = new StringBuilder("Getting a valid entity failed to return the correct String. Expected: axe, Actual: ").append(entityName).toString();
        assertEquals("axe", entityName, failureMessage);

        // Test with one valid entity and one invalid e.g. get key and sword -> should just return the valid one
        try {
            entityName = this.newGameCommand("get key and sword").getEntityName(true);
        } catch (GameException error) {
            System.out.println(error.getMessage());
        }
        failureMessage = "Getting entity names from a command containing one valid entity name and one invalid failed to return the valid entity name";
        assertEquals("key", entityName, failureMessage);
        failureMessage = "Getting entity names from a command containing one valid entity name and one invalid returned the invalid entity name";
        assertNotEquals("sword", entityName, failureMessage);

        // Test with long decorated inputs e.g. get the beautifully polished razor-sharp axe
        failureMessage = "Getting valid entity names from a long decorated command failed to return the valid entity name";
        try {
            entityName = this.newGameCommand("get the razor-sharp axe glittering with menace in the torchlight").getEntityName(true);
        } catch (GameException error) {
            System.out.println(error.getMessage());
        }
        assertEquals("axe", entityName, failureMessage);

        // Test with different case e.g. get AXE, get Axe
        failureMessage = "Failed to be case-insensitive - failed to return a valid entity name that was in a different case";
        try {
            entityName = this.newGameCommand("Drop the Axe").getEntityName(true);
            assertEquals("axe", entityName, failureMessage);
            entityName = this.newGameCommand("GOTO FOREST").getEntityName(true);
            assertEquals("forest", entityName, failureMessage);
        } catch (GameException error) {
            System.out.println(error.getMessage());
        }

        // Test with > 1 valid entity e.g. get axe and potion -> throw warning
        failureMessage = "Getting entity names from a command containing more than one one valid entity name failed to throw a compositeCommandException";
        assertThrows(compositeCommandException.class, ()-> this.newGameCommand("get key and coin").getEntityName(true), failureMessage);
    }

    @Test
    void testExecuteInventory() {
        String response;
        String failureMessage;
        String emptyInvMessage = "You don't have any items in your inventory.";

        // Test that 'executeCommand' calls 'executeInventory' if the command is inventory
        // or inv, and these give the same output
        failureMessage = "executeCommand on 'inventory' failed to return same output as 'executeInventory'";
        response = this.newGameCommand("inventory").executeInventory();
        assertEquals(response, this.newGameCommand("inventory").executeCommand(), failureMessage);
        failureMessage = "executeCommand on 'inv' failed to return same output as 'executeInventory'";
        response = this.newGameCommand("inv").executeInventory();
        assertEquals(response, this.newGameCommand("inv").executeCommand(), failureMessage);

        // Test it gives same output with 'inventory' or 'inv'
        failureMessage = "Failed to return same output when given inventory and inv";
        response = this.newGameCommand("inventory").executeCommand();
        assertEquals(response, this.newGameCommand("inv").executeCommand(), failureMessage);

        // Test case insensitivity e.g INV, Inventory
        failureMessage = "Failed on case insensitivity: failed to return same output when command was in a different case";
        response = this.newGameCommand("inventory").executeCommand();
        assertEquals(response, this.newGameCommand("Inventory").executeCommand(), failureMessage);
        assertEquals(response, this.newGameCommand("INVENTORY").executeCommand(), failureMessage);
        assertEquals(response, this.newGameCommand("INV").executeCommand(), failureMessage);

        // Test with empty inventory
        failureMessage = "Failed to return the appropriate message when the inventory is empty";
        response = this.newGameCommand("inventory").executeInventory();
        assertEquals(emptyInvMessage, response, failureMessage);

        // Test with 1 item in inventory
        this.getPlayer().getInventory().put("key", this.gameState.getGameEntities().get("key"));
        response = this.newGameCommand("inventory").executeInventory();
        failureMessage = new StringBuilder("Failed to return key when there is one item (key) in the inventory. Returned: ").append(response).toString();
        assertEquals("Inventory:\nkey", response, failureMessage);

        // Test with > 1 item in inventory
        this.getPlayer().getInventory().put("axe", this.gameState.getGameEntities().get("axe"));
        this.getPlayer().getInventory().put("potion", this.gameState.getGameEntities().get("potion"));
        response = this.newGameCommand("inventory").executeInventory();
        failureMessage = new StringBuilder("Failed to return correct inventory items when there are 3 items (key, axe, potion) in the inventory. Returned: ").append(response).toString();
        assertTrue(response.contains("key") && response.contains("axe") && response.contains("potion"), failureMessage);
        assertFalse(response.contains("coin"), "Returned items that are not in the inventory");

        // Test with misspelt input e.g. inventry
        response = this.newGameCommand("inventry").executeCommand();
        failureMessage = new StringBuilder("Misspelt command failed to return an invalid command message. Returned: ").append(response).toString();
        assertEquals("Invalid command.", response, failureMessage);
    }

    @Test
    void testExecuteGet() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test case insensitivity e.g Get Axe
        failureMessage = "Failed on case insensitivity: failed to return same output when command was in a different case";
        response = this.newGameCommand("get axe").executeCommand();
        // restore factory settings between each command, else outputs will be different (if get axe succeeds on first
        // command, axe is not there to be got on second command...)
        this.setup();
        assertEquals(response, this.newGameCommand("Get Axe").executeCommand(), failureMessage);
        this.setup();
        assertEquals(response, this.newGameCommand("GET AXE").executeCommand(), failureMessage);
        this.setup();
        assertEquals(response, this.newGameCommand("GET axe").executeCommand(), failureMessage);

        // Invalid item (not in game state e.g. invaliditem) e.g. sword
        this.setup();
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        response = this.newGameCommand("get sword").executeCommand();
        failureMessage = new StringBuilder("Attempting to get an item that is not in the game state failed to return the appropriate warning message.\nExpected response: ").append(expectedResponse).append("Response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertTrue(this.getPlayer().getInventory().isEmpty(), "Inventory was not empty after get command failed");

        // Item in gamestate but not available (not in current location) e.g. get key
        this.setup();
        expectedResponse = "key is not in cabin";
        response = this.newGameCommand("get key").executeCommand();
        failureMessage = new StringBuilder("Attempting to get an item that is not in the current location failed to return the appropriate warning message.\nExpected response: ").append(expectedResponse).append("Response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertTrue(this.getPlayer().getInventory().isEmpty(), "Inventory was not empty after get command failed");

        // Decorated command e.g. get the beautifully polished razor-sharp axe
        this.setup();
        expectedResponse = "You picked up a axe";
        response = this.newGameCommand("get the beautifully polished razor-sharp axe gittering with savage menace").executeCommand();
        failureMessage = new StringBuilder("Failed to handle decorated command\nExpected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertTrue(this.getPlayer().searchInventory("axe"), "Failed to add the axe to the inventory when passed a decorated command.");

        // > 1 item in command e.g. get axe and potion
        this.setup();
        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        response = this.newGameCommand("get axe and coin").executeCommand();
        failureMessage = new StringBuilder("Attempting to more than one item at a time failed to return the appropriate warning message.\nExpected response: ").append(expectedResponse).append("Response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertFalse(this.getPlayer().searchInventory("coin"), "Axe inventory despite throwing error");
        assertFalse(this.getPlayer().searchInventory("axe"), "Coin in inventory despite throwing error");

        // Item that is available
        this.setup();
        failureMessage = "Failed to correctly get an available item and add it to the inventory";
        response = this.newGameCommand("get the coin").executeCommand();
        assertEquals("You picked up a coin", response, failureMessage);
        assertTrue(this.getPlayer().searchInventory("coin"), failureMessage);

        // Test with misspelt input e.g. gett
        this.setup();
        response = this.newGameCommand("gt coin").executeCommand();
        failureMessage = new StringBuilder("Misspelt command failed to return an invalid command message. Returned: ").append(response).toString();
        assertEquals("Invalid command.", response, failureMessage);
    }

    @Test
    void testExecuteDrop() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test that 'executeCommand' calls 'executeDrop' if the first word of the command is drop
        // and these give the same output
        failureMessage = "executeCommand on 'drop' failed to return same output as 'executeDrop'";
        this.addItemToPlayerInventory("axe");
        response = this.newGameCommand("drop axe").executeDrop();
        // restore factory settings between each command
        this.setup();
        this.addItemToPlayerInventory("axe");
        assertEquals(response, this.newGameCommand("drop axe").executeCommand(), failureMessage);

        // Test case insensitivity e.g Drop Axe
        this.setup();
        this.addItemToPlayerInventory("axe");
        failureMessage = "Failed on case insensitivity: failed to return same output when command was in a different case";
        response = this.newGameCommand("drop axe").executeCommand();
        // restore factory settings between each command
        this.setup();
        this.addItemToPlayerInventory("axe");
        assertEquals(response, this.newGameCommand("Drop Axe").executeCommand(), failureMessage);
        this.setup();
        this.addItemToPlayerInventory("axe");
        assertEquals(response, this.newGameCommand("DROP AXE").executeCommand(), failureMessage);
        this.setup();
        this.addItemToPlayerInventory("axe");
        assertEquals(response, this.newGameCommand("DROP axe").executeCommand(), failureMessage);


        // Valid item in inventory -> removed from in inventory and added to current location
        this.setup();
        this.addItemToPlayerInventory("coin");
        assertTrue(this.getPlayer().searchInventory("coin"));
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("coin"));
        response = this.newGameCommand("drop coin").executeCommand();
        expectedResponse = "You dropped the coin";
        failureMessage = new StringBuilder("Dropping the coin failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = "Dropping the coin failed to remove the coin from the player's inventory";
        assertFalse(this.getPlayer().searchInventory("coin"), failureMessage);
        failureMessage = "Dropping the coin failed to add the coin to the current location";
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("coin"), failureMessage);

        // Valid item not in inventory (e.g. key) -> warning, not added to location
        this.setup();
        assertFalse(this.getPlayer().searchInventory("key"));
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("key"));
        response = this.newGameCommand("drop key").executeCommand();
        expectedResponse = "key is not in the inventory and so cannot be dropped.";
        failureMessage = new StringBuilder("Attempting to drop item that is not in inventory (key) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = "After attempting to drop item that is not in inventory (key), item was in the player's inventory";
        assertFalse(this.getPlayer().searchInventory("key"), failureMessage);
        failureMessage = "Attempting to drop item that is not in inventory (key) added the item to the current location";
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("key"), failureMessage);

        // Invalid item (not in game state) e.g. drop sword -> same warning as above
        this.setup();
        assertFalse(this.getPlayer().searchInventory("sword"));
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("sword"));
        response = this.newGameCommand("drop sword").executeCommand();
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        failureMessage = new StringBuilder("Attempting to drop item that does not exist (sword) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = "After attempting to drop item that does not exist (sword), item was in the player's inventory";
        assertFalse(this.getPlayer().searchInventory("sword"), failureMessage);
        failureMessage = "Attempting to drop item that does not exist (sword) added the item to the game";
        assertFalse(this.gameState.getGameEntities().containsKey("sword"), failureMessage);

        // Decorated command e.g. drop the beautifully polished razor-sharp axe
        this.setup();
        this.addItemToPlayerInventory("axe");
        assertTrue(this.getPlayer().searchInventory("axe"));
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("axe"));
        response = this.newGameCommand("drop the beautifully polished razor-sharp axe that glitters with an air of deadly menace").executeCommand();
        expectedResponse = "You dropped the axe";
        failureMessage = new StringBuilder("Dropping the axe (decorated command) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = "Dropping the axe (decorated command) failed to remove the coin from the player's inventory";
        assertFalse(this.getPlayer().searchInventory("axe"), failureMessage);
        failureMessage = "Dropping the axe (decorated command) failed to add the coin to the current location";
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("axe"), failureMessage);

        // > 1 item in command e.g. drop axe and potion
        this.setup();
        this.addItemToPlayerInventory("axe");
        this.addItemToPlayerInventory("potion");
        assertTrue(this.getPlayer().searchInventory("axe") && this.getPlayer().searchInventory("potion"));
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("axe") &&
                this.getPlayer().getCurrentLocation().searchForEntity("potion"));
        response = this.newGameCommand("drop axe and potion").executeCommand();
        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        failureMessage = new StringBuilder("Attempting to drop 2 items from inventory (axe and potion) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = "After attempting to drop 2 items from inventory (axe and potion), items were not in the player's inventory";
        assertTrue(this.getPlayer().searchInventory("axe") && this.getPlayer().searchInventory("potion"), failureMessage);
        failureMessage = "Attempting to drop 2 items from inventory (axe and potion) added the items to the current location";
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("axe") &&
                this.getPlayer().getCurrentLocation().searchForEntity("potion"), failureMessage);

        // Test with misspelt input e.g. drip -> fails and returns warning
        this.setup();
        this.addItemToPlayerInventory("axe");
        assertTrue(this.getPlayer().searchInventory("axe"));
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("axe"));
        response = this.newGameCommand("drip axe").executeCommand();
        expectedResponse = "Invalid command.";
        failureMessage = new StringBuilder("Attempting to drop item using misspelt command failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = "After attempting to drop item using misspelt command, item was not in the player's inventory";
        assertTrue(this.getPlayer().searchInventory("axe"), failureMessage);
        failureMessage = "Attempting to drop item using misspelt command added the item to the current location";
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("axe"), failureMessage);

    }

    @Test
    void testExecuteGoto() {
        String response;
        String expectedResponse;
        String failureMessage;

        String forestLook = "You are in A deep dark forest. You can see:\nA Black Knight who says 'You shall not pass'\nA tall pine tree\nA lever\nA rusty old key\nYou can access from here:\nA log cabin in the woods\nA grassy riverbank";

        // Test that 'executeCommand' calls 'executeGoto' if the first word of the command is goto
        // and these give the same output
        failureMessage = "executeCommand on 'goto' failed to return same output as 'executeGoto'";
        response = this.newGameCommand("goto forest").executeGoto();
        // restore factory settings between each command
        this.setup();
        assertEquals(response, this.newGameCommand("goto forest").executeCommand(), failureMessage);

        // Test case insensitivity
        failureMessage = "Failed on case insensitivity: failed to return same output when command was in a different case";
        this.setup();
        response = this.newGameCommand("goto forest").executeCommand();
        // restore factory settings between each command, else outputs will be different (if get axe succeeds on first
        // command, axe is not there to be got on second command...)
        this.setup();
        assertEquals(response, this.newGameCommand("Goto Forest").executeCommand(), failureMessage);
        this.setup();
        assertEquals(response, this.newGameCommand("GOTO FOREST").executeCommand(), failureMessage);
        this.setup();
        assertEquals(response, this.newGameCommand("GoTo FoReSt").executeCommand(), failureMessage);

        // goto valid location (path available) -> changes player's current location to the path location and
        // returns message
        this.setup();
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("goto forest").executeCommand();
        expectedResponse = forestLook;
        failureMessage = new StringBuilder("Goto forest failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Goto forest failed to change the player's current location from cabin to forest. Actual current location: ").append(this.getPlayerCurrentLocation()).toString();
        assertEquals("forest", this.getPlayerCurrentLocation(), failureMessage);

        // goto location that is not available (no path) e.g. cellar
        this.setup();
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("goto cellar").executeCommand();
        expectedResponse = "There is no path from cabin to cellar";
        failureMessage = new StringBuilder("Goto cellar failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Goto cellar changed the player's current location from cabin, despite there being no available path. Actual current location: ").append(this.getPlayerCurrentLocation()).toString();
        assertEquals("cabin", this.getPlayerCurrentLocation(), failureMessage);

        // goto location that is invalid (not in game state ) e.g. goto berlin
        this.setup();
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("goto berlin").executeCommand();
        expectedResponse = "No valid entity was specified. Which entity do you want to select?";
        failureMessage = new StringBuilder("Goto berlin (location not in game) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Goto berlin (location not in game) changed the player's current location from cabin. Actual current location: ").append(this.getPlayerCurrentLocation()).toString();
        assertEquals("cabin", this.getPlayerCurrentLocation(), failureMessage);

        // Decorated command e.g. goto the mysterious shadowy forest, veiled with skeins of mist
        this.setup();
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("goto the mysterious shadowy forest, veiled with skeins of mist").executeCommand();
        expectedResponse = forestLook;
        failureMessage = new StringBuilder("Goto forest (decorated command) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Goto forest (decorated command) failed to change the player's current location from cabin to forest. Actual current location: ").append(this.getPlayerCurrentLocation()).toString();
        assertEquals("forest", this.getPlayerCurrentLocation(), failureMessage);

        // > 1 location in command e.g. goto forest and cellar
        this.setup();
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("goto forest and cellar").executeCommand();
        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        failureMessage = new StringBuilder("Goto forest and cellar (>1 location) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Goto forest and cellar (>1 location) changed the player's current location from cabin. Actual current location: ").append(this.getPlayerCurrentLocation()).toString();
        assertEquals("cabin", this.getPlayerCurrentLocation(), failureMessage);

        // composite command e.g. goto forest and get key
        this.setup();
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("goto forest and get key").executeCommand();
        expectedResponse = "Only one action can be performed at a time. Which one do you want to perform?";
        failureMessage = new StringBuilder("Goto forest and get key (composite command) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Goto forest and get key (composite command) changed the player's current location from cabin. Actual current location: ").append(this.getPlayerCurrentLocation()).toString();
        assertEquals("cabin", this.getPlayerCurrentLocation(), failureMessage);
        failureMessage = "Goto forest and get key (composite command) erroneously added the key to the player's inventory";
        assertFalse(this.getPlayer().searchInventory("key"), failureMessage);

        // Test with misspelt input e.g. gto forest
        this.setup();
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("gto forest").executeCommand();
        expectedResponse = "Invalid command.";
        failureMessage = new StringBuilder("Gto forest (misspelt command) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Gto forest (misspelt command) changed the player's current location from cabin. Actual current location: ").append(this.getPlayerCurrentLocation()).toString();
        assertEquals("cabin", this.getPlayerCurrentLocation(), failureMessage);

    }

    @Test
    void testExecuteLook() {
        String response;
        String expectedResponse;
        String failureMessage;

        String cabinLook = "You are in A log cabin in the woods. You can see:\nA bottle of magic potion\nA magic wand that allows you to use the teleport power\nA locked wooden trapdoor in the floor\nA razor sharp axe\nA silver coin\nA terrifying monster\nYou can access from here:\nA deep dark forest";
        String forestLook = "You are in A deep dark forest. You can see:\nA Black Knight who says 'You shall not pass'\nA tall pine tree\nA lever\nA rusty old key\nYou can access from here:\nA log cabin in the woods\nA grassy riverbank";

        // Test that 'executeCommand' calls 'executeLook' if the command is look
        // and these give the same output
        failureMessage = "executeCommand on 'look' failed to return same output as 'executeLook'";
        response = this.newGameCommand("look").executeLook(false);
        assertEquals(response, this.newGameCommand("look").executeCommand(), failureMessage);

        // Test case insensitivity
        failureMessage = "Failed on case insensitivity: failed to return same output when command was in a different case";
        response = this.newGameCommand("look").executeCommand();
        assertEquals(response, this.newGameCommand("Look").executeCommand(), failureMessage);
        assertEquals(response, this.newGameCommand("LOOK").executeCommand(), failureMessage);
        assertEquals(response, this.newGameCommand("LoOk").executeCommand(), failureMessage);

        // Basic look works properly - cabin and forest
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("look").executeCommand();
        expectedResponse = cabinLook;
        failureMessage = new StringBuilder("Look (while in cabin) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        this.newGameCommand("goto forest").executeCommand();
        assertEquals("forest", this.getPlayerCurrentLocation(), "Failed to move to forest");
        response = this.newGameCommand("look").executeCommand();
        expectedResponse = forestLook;
        failureMessage = new StringBuilder("Look (while in forest) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Changing state of game is reflected in changes to look output - pick up key from forest
        this.newGameCommand("get key").executeCommand();
        assertEquals("forest", this.getPlayerCurrentLocation(), "Failed to move to forest");
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("key"), "Key still in forest after being picked up");

        response = this.newGameCommand("look").executeCommand();
        expectedResponse = "You are in A deep dark forest. You can see:\nA Black Knight who says 'You shall not pass'\nA tall pine tree\nA lever\nYou can access from here:\nA log cabin in the woods\nA grassy riverbank";
        failureMessage = new StringBuilder("Look (while in forest after picking up key) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Changing state of game is reflected in changes to look output - unlock trapdoor in cabin
        this.newGameCommand("goto cabin").executeCommand();
        this.newGameCommand("get axe").executeCommand();
        this.newGameCommand("get potion").executeCommand();
        this.newGameCommand("get coin").executeCommand();
        this.newGameCommand("drop key").executeCommand();
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to move to cabin");
        assertFalse(this.searchCurrentLocation("axe") && this.searchCurrentLocation("coin") &&
                this.searchCurrentLocation("potion"), "Axe/coin/potion still in cabin after being picked up");
        assertTrue(this.searchCurrentLocation("key"), "Key not in cabin after being dropped there");

        response = this.newGameCommand("look").executeCommand();
        expectedResponse = "You are in A log cabin in the woods. You can see:\nA magic wand that allows you to use the teleport power\nA locked wooden trapdoor in the floor\nA rusty old key\nA terrifying monster\nYou can access from here:\nA deep dark forest";
        failureMessage = new StringBuilder("Look (while in cabin after rearranging items) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test with misspelt input e.g. loook
        this.setup(); //reset game state
        assertEquals("cabin", this.getPlayerCurrentLocation(), "Failed to start in cabin");
        response = this.newGameCommand("loook").executeCommand();
        expectedResponse = "Invalid command.";
        failureMessage = new StringBuilder("Loook (misspelt command) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

    }

    @Test
    void testExecuteHealth() {
        String response;
        String expectedResponse;
        String failureMessage;
        int fullHealth = 3;

        // Test that 'executeCommand' calls 'executeHealth' if the command is health
        // and these give the same output
        failureMessage = "executeCommand on 'health' failed to return same output as 'executeHealth'";
        response = this.newGameCommand("health").executeHealth();
        assertEquals(response, this.newGameCommand("health").executeCommand(), failureMessage);

        // Test case insensitivity
        failureMessage = "Failed on case insensitivity: failed to return same output when command was in a different case";
        response = this.newGameCommand("health").executeCommand();
        assertEquals(response, this.newGameCommand("Health").executeCommand(), failureMessage);
        assertEquals(response, this.newGameCommand("HEALTH").executeCommand(), failureMessage);
        assertEquals(response, this.newGameCommand("HeAlTh").executeCommand(), failureMessage);

        // Test with normal (full) health
        assertEquals(fullHealth, this.getPlayer().getHealth(), "Player failed to start with 3 health");
        response = this.newGameCommand("health").executeCommand();
        expectedResponse = "Your current health is 3";
        failureMessage = new StringBuilder("Health (while player is at full health) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test with 1 health
        this.getPlayer().decreaseHealth();
        this.getPlayer().decreaseHealth();
        assertEquals(1, this.getPlayer().getHealth(), "Player failed to have 1 health after decreasing health twice");
        response = this.newGameCommand("health").executeCommand();
        expectedResponse = "Your current health is 1";
        failureMessage = new StringBuilder("Health (while player is at 1 health) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test after player has 0 health
        this.getPlayer().decreaseHealth();
        assertEquals(0, this.getPlayer().getHealth(), "Player failed to have 0 health after decreasing health to 0");
        response = this.newGameCommand("health").executeCommand();
        expectedResponse = "Your current health is 0";
        failureMessage = new StringBuilder("Health (while player is at 0 health) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test after player has health restored
        this.getPlayer().restoreHealth();
        assertEquals(3, this.getPlayer().getHealth(), "Player failed to have 3 health after health was restored");
        response = this.newGameCommand("health").executeCommand();
        expectedResponse = "Your current health is 3";
        failureMessage = new StringBuilder("Health (after player's health was restored) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test with misspelt input e.g. helth
        response = this.newGameCommand("helth").executeCommand();
        expectedResponse = "Invalid command.";
        failureMessage = new StringBuilder("Helth (misspelt command) failed to produce the expected message back to the user. Expected response: ").append(expectedResponse).append("\nActual response: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }

    @Test
    void testCommandWithSubject() {
        String failureMessage;
        String expectedResponse = "Invalid command. This command must not contain any entities.";

        // inventory, inv, look or health with subjects returns false
        failureMessage = "inv, inventory or look with subjects failed to return false";
        assertEquals(expectedResponse, this.newGameCommand("is axe in the inventory").executeCommand(), failureMessage);
        assertEquals(expectedResponse, this.newGameCommand("does inv contain key").executeCommand(), failureMessage);
        assertEquals(expectedResponse, this.newGameCommand("look at the forest").executeCommand(), failureMessage);
    }

    @Test
    void testCommandWithExtraTriggers() {
        String failureMessage;
        String expectedResponse;
        String response;

        // look look
        expectedResponse = this.newGameCommand("look").executeCommand();
        response = this.newGameCommand("look look").executeCommand();
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // inventory inv
        expectedResponse = this.newGameCommand("inventory").executeCommand();
        response = this.newGameCommand("inventory inv").executeCommand();
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        expectedResponse = this.newGameCommand("inventory").executeCommand();
        response = this.newGameCommand("inv inventory").executeCommand();
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        expectedResponse = this.newGameCommand("health").executeCommand();
        response = this.newGameCommand("health health").executeCommand();
        failureMessage = new StringBuilder("Response differed from expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
    }
}
