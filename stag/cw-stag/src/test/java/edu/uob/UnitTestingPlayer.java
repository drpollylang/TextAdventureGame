package edu.uob;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import edu.uob.GameException.*;


public class UnitTestingPlayer extends UnitTesting {

    // Player tests
    @Test
    void testSetCurrentLocation() {
        String failureMessage;
        Location cabinLocation = this.gameState.getGameLocations().get("cabin");
        Location forestLocation = this.gameState.getGameLocations().get("forest");
        Location cellarLocation = this.gameState.getGameLocations().get("cellar");

        // Note: player is currently in starting location (cabin)
        assertEquals("cabin", this.getPlayer().getCurrentLocation().getName());

        // Input a location that is not accessible from the player's current location (no path) -> throws error
        // and present location maintained (does not change location)
        failureMessage = "Expected passing an inaccessible location (cabin -> cellar) to throw a pathNotAvailableException, but it didn't";
        assertThrows(pathNotAvailableException.class, ()-> this.getPlayer().setCurrentLocation(cellarLocation), failureMessage);

        String newLocation = this.getPlayer().getCurrentLocation().getName();
        failureMessage = new StringBuilder("Expected passing an inacessible location (cabin -> cellar) to not alter the present location (cabin), but the actual location was: ").append(newLocation).toString();
        assertEquals("cabin", newLocation, failureMessage);

        // Input the same location as the one that the character is currently in (no change)
        failureMessage = "Expected passing the present location (cabin -> cabin) to throw a pathNotAvailableException, but it didn't";
        assertThrows(pathNotAvailableException.class, ()-> this.getPlayer().setCurrentLocation(cabinLocation), failureMessage);

        newLocation = this.getPlayer().getCurrentLocation().getName();
        failureMessage = new StringBuilder("Expected passing the present location (cabin -> cabin) to not alter the present location (cabin), but the actual location was: ").append(newLocation).toString();
        assertEquals("cabin", newLocation, failureMessage);

        // Input a valid location to move to
        try {
            this.getPlayer().setCurrentLocation(forestLocation);
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }
        newLocation = this.getPlayer().getCurrentLocation().getName();
        failureMessage = new StringBuilder("Expected passing a valid accessible (cabin -> forest) to change the location to forest, but the location is actually: ").append(newLocation).toString();
        assertEquals("forest", newLocation, failureMessage);
    }


    @Test
    void testIsItemAvailable() {
        String failureMessage;

        // Player is currently in the starting location (cabin). Accessible items: axe, potion, coin.
        assertEquals("cabin", this.getPlayer().getCurrentLocation().getName());
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("axe"));
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("coin"));
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("potion"));
        // Inaccessible items: key, shovel
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("key"));
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("shovel"));

        // Test on an item in inventory
        failureMessage = "Failed to return true when the given item is in the player's inventory";
        GameEntity axeArtefact = this.gameState.getGameEntities().get("axe");
        this.getPlayer().inventory.getInventoryItems().put("axe", axeArtefact);
        assertTrue(this.getPlayer().isItemAvailable("axe"), failureMessage);

        // Test on an item in current location
        failureMessage = "Failed to return true when the given item is in the player's current location";
        assertTrue(this.getPlayer().isItemAvailable("coin"), failureMessage);

        // Test on an item in the game state but neither in inventory or current location
        failureMessage = "Failed to return false when the given item is present in the game, but not accessible (neither in the inventory or current location)";
        assertFalse(this.getPlayer().isItemAvailable("key"), failureMessage);

        // Test on an item not in game state (e.g. nonexistentitem)
        failureMessage = "Failed to return false when the given item does not exist in the game (sword)";
        assertFalse(this.getPlayer().isItemAvailable("sword"), failureMessage);
    }


    @Test
    void testGetItem() {
        String failureMessage;
        // Move to forest
        try {
            this.getPlayer().setCurrentLocation(this.gameState.getGameLocations().get("forest"));
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }

        GameEntity treeEntity = this.gameState.getGameEntities().get("tree");
        GameEntity keyEntity = this.gameState.getGameEntities().get("key");
        GameEntity axeEntity = this.gameState.getGameEntities().get("axe");

        // Player is currently in the forest location. Accessible items: key, tree.
        assertEquals("forest", this.getPlayer().getCurrentLocation().getName());
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("key"));
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("tree"));
        // Inaccessible items: axe, coin
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("axe"));
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("coin"));

        // Test on an item that is not get-able (furniture, character, location)
        failureMessage = "Attempting to get a non-artefact entity failed to throw a getItemNotArtefactException.";
        assertThrows(getItemNotArtefactException.class, ()->this.getPlayer().getItem(treeEntity), failureMessage);
        assertFalse(this.getPlayer().searchInventory("tree"), "The furniture entity tree was added to the inventory, but this is forbidden.");

        // Test on an item that is not in the current location
        failureMessage = "Attempting to get an artefact that is not in the current location failed to throw a itemNotInLocationException.";
        assertThrows(itemNotInLocationException.class, ()->this.getPlayer().getItem(axeEntity), failureMessage);
        assertFalse(this.getPlayer().searchInventory("axe"), "The unavailable artefact axe was added to the inventory, despite not being in the player's current location.");

        // Test on an artefact that is in the current location
        failureMessage = "Getting an available artefact threw a GameException";
        assertDoesNotThrow(()-> this.getPlayer().getItem(keyEntity), failureMessage);
        failureMessage = "Attempting to get an artefact that is available failed to add the artefact to the inventory.";
        assertTrue(this.getPlayer().searchInventory("key"), failureMessage);
        failureMessage = "Attempting to get an artefact that is available failed to remove the artefact from the current location.";
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("key"), failureMessage);
    }

    @Test
    void testRemoveItem() {
        String failureMessage;

        // Add some items to the inventory to be dropped
        GameEntity keyEntity = this.gameState.getGameEntities().get("key");
        GameEntity axeEntity = this.gameState.getGameEntities().get("axe");
        GameEntity hornEntity = this.gameState.getGameEntities().get("horn");

        try {
            this.getPlayer().inventory.addInventoryItem(keyEntity);
            this.getPlayer().inventory.addInventoryItem(hornEntity);
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }

        // gameEntity in inventory, dropItem is true -> removed from inv, added to current location
        failureMessage = "Dropping an item in the inventory threw a GameException";
        assertDoesNotThrow(()-> this.getPlayer().removeItem(keyEntity, true), failureMessage);
        failureMessage = "Dropping an item failed to remove the artefact from the inventory.";
        assertFalse(this.getPlayer().searchInventory("key"), failureMessage);
        failureMessage = "Dropping an item (with dropItem set to true) failed to add the item to the current location.";
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("key"), failureMessage);

        // gameEntity in inventory, dropItem is false -> removed from inv
        failureMessage = "Dropping an item in the inventory threw a GameException";
        assertDoesNotThrow(()-> this.getPlayer().removeItem(hornEntity, false), failureMessage);
        failureMessage = "Dropping an item failed to remove the artefact from the inventory.";
        assertFalse(this.getPlayer().searchInventory("horn"), failureMessage);
        failureMessage = "Dropping an item (with dropItem set to false) incorrectly added the item to the current location.";
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("horn"), failureMessage);

        // gameEntity not in inventory, dropItem true -> warning
        failureMessage = "Attempting to drop an item that is not in the inventory failed to throw a dropItemNotInInventoryException";
        assertThrows(dropItemNotInInventoryException.class, ()-> this.getPlayer().removeItem(axeEntity, true), failureMessage);

        // gameEntity not in inventory, dropItem false -> warning
        failureMessage = "Attempting to drop an item that is not in the inventory failed to throw a dropItemNotInInventoryException";
        assertThrows(dropItemNotInInventoryException.class, ()-> this.getPlayer().removeItem(axeEntity, false), failureMessage);
    }

    @Test
    void testDropAllItems() {
        String failureMessage;
        // Inv empty
        assertTrue(this.getPlayer().getInventory().isEmpty());
        // Items currently present in location: axe, potion, coin, monster
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("axe"));
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("coin"));
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("potion"));
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("monster"));
        assertEquals(7, this.getPlayer().getCurrentLocation().getAllEntities().size());

        // Test with empty inv -> nothing happens
        failureMessage = "Dropping empty inventory threw an Exception";
        assertDoesNotThrow(()-> this.getPlayer().dropAllItems(), failureMessage);
        failureMessage = "Dropping empty inventory changed the number of entities in the current location";
        assertEquals(7, this.getPlayer().getCurrentLocation().getAllEntities().size(), failureMessage);
        failureMessage = "Dropping empty inventory changed the number of entities in the inventory";
        assertTrue(this.getPlayer().getInventory().isEmpty(), failureMessage);

        // Test with non-empty inv
        GameEntity coinEntity = this.gameState.getGameEntities().get("coin");
        GameEntity axeEntity = this.gameState.getGameEntities().get("axe");
        GameEntity potionEntity = this.gameState.getGameEntities().get("potion");

        try {
            this.getPlayer().getItem(coinEntity);
            this.getPlayer().getItem(axeEntity);
            this.getPlayer().getItem(potionEntity);
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("potion"));
        assertEquals(4, this.getPlayer().getCurrentLocation().getAllEntities().size());

        failureMessage = "Dropping inventory threw an Exception";
        assertDoesNotThrow(()-> this.getPlayer().dropAllItems(), failureMessage);
        failureMessage = "Dropping inventory failed to add all inventory items to the current location";
        assertEquals(7, this.getPlayer().getCurrentLocation().getAllEntities().size(), failureMessage);
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("axe"));
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("coin"));
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("potion"));
        failureMessage = "Dropping inventory failed to empty inventory";
        assertTrue(this.getPlayer().getInventory().isEmpty(), failureMessage);
    }

    @Test
    void testDecreaseHealth() {
        String failureMessage;
        int playerHealth = this.getPlayer().getHealth();

        // Every player starts with health = 3
        assertEquals(3, playerHealth);

        // Test with 3 health
        failureMessage = "Decreasing health threw an Exception";
        assertDoesNotThrow(()-> this.getPlayer().decreaseHealth(), failureMessage);
        failureMessage = "Decreasing health when health is > 0 failed to decrement health";
        playerHealth = this.getPlayer().getHealth();
        assertEquals(2, playerHealth, failureMessage);

        // Test with 1 health
        failureMessage = "Decreasing health threw an Exception";
        assertDoesNotThrow(()-> this.getPlayer().decreaseHealth(), failureMessage);
        assertDoesNotThrow(()-> this.getPlayer().decreaseHealth(), failureMessage);
        failureMessage = "Decreasing health when health is > 0 failed to decrement health";
        playerHealth = this.getPlayer().getHealth();
        assertEquals(0, playerHealth, failureMessage);

        // Test with 0 health
        failureMessage = "Decreasing health threw an Exception";
        assertDoesNotThrow(()-> this.getPlayer().decreaseHealth(), failureMessage);
        failureMessage = new StringBuilder("Attempting to decrease health when health is zero succeeded. Current health: ").append(playerHealth).toString();
        playerHealth = this.getPlayer().getHealth();
        assertEquals(0, playerHealth, failureMessage);
    }

    @Test
    void testIncreaseHealth() {
        String failureMessage;
        int playerHealth = this.getPlayer().getHealth();

        // Every player starts with health = 3
        assertEquals(3, playerHealth);

        // Test with 3 health
        failureMessage = "Increasing health threw an Exception";
        assertDoesNotThrow(()-> this.getPlayer().increaseHealth(), failureMessage);
        failureMessage = new StringBuilder("Attempting to increase health when health is above 3 succeeded. Current health: ").append(playerHealth).toString();
        playerHealth = this.getPlayer().getHealth();
        assertEquals(3, playerHealth, failureMessage);

        // Test with 1 health
        this.getPlayer().decreaseHealth();
        this.getPlayer().decreaseHealth();
        assertEquals(1, this.getPlayer().getHealth());

        failureMessage = "Increasing health threw an Exception";
        assertDoesNotThrow(()-> this.getPlayer().increaseHealth(), failureMessage);
        failureMessage = "Increasing health when health is < 3 failed to increment health";
        playerHealth = this.getPlayer().getHealth();
        assertEquals(2, playerHealth, failureMessage);

        // Test with 0 health
        this.getPlayer().decreaseHealth();
        this.getPlayer().decreaseHealth();
        assertEquals(0, this.getPlayer().getHealth());

        failureMessage = "Increasing health threw an Exception";
        assertDoesNotThrow(()-> this.getPlayer().increaseHealth(), failureMessage);
        failureMessage = "Increasing health when health is < 3 failed to increment health";
        playerHealth = this.getPlayer().getHealth();
        assertEquals(1, playerHealth, failureMessage);
    }


    @Test
    void testRestoreHealth() {
        String failureMessage;
        int playerHealth = this.getPlayer().getHealth();

        // Every player starts with health = 3
        assertEquals(3, playerHealth);

        // Test with 3 health
        failureMessage = new StringBuilder("Restoring health when health is already 3 failed to maintain the current health of 3. Current health: ").append(this.getPlayer().getHealth()).toString();
        assertDoesNotThrow(()-> this.getPlayer().restoreHealth(), failureMessage);
        assertEquals(3, this.getPlayer().getHealth(), failureMessage);

        // Decrease to 0
        this.getPlayer().decreaseHealth();
        this.getPlayer().decreaseHealth();
        this.getPlayer().decreaseHealth();
        assertEquals(0, this.getPlayer().getHealth());

        // Test with 0 health
        failureMessage = new StringBuilder("Restoring health when health is 0 failed to restore health to 3. Current health: ").append(this.getPlayer().getHealth()).toString();
        assertDoesNotThrow(()-> this.getPlayer().restoreHealth(), failureMessage);
        assertEquals(3, this.getPlayer().getHealth(), failureMessage);
    }
}


