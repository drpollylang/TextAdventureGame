package edu.uob;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class UnitTestingInventory extends UnitTesting {

    // Inventory tests
    @Test
    void testGetInventoryItems() {
        String invItems;
        String failureMessage;
        try {
            // Test with:
            // empty inventory
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            assertTrue(invItems.isEmpty(), "Empty inventory failed to actually be empty");

            // inventory with 1 item
            GameEntity axe = this.gameState.getGameEntities().get("axe");
            this.gameState.getPlayer("frodo").inventory.getInventoryItems().put("axe", axe);
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            failureMessage = new StringBuilder("Inventory should contain: 'axe, ', but actually contained: ").append(invItems).toString();
            assertEquals("axe, ", invItems, failureMessage);

            // inventory with > 1 item
            GameEntity key = this.gameState.getGameEntities().get("key");
            this.gameState.getPlayer("frodo").inventory.getInventoryItems().put("key", key);
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            failureMessage = new StringBuilder("Inventory should contain: key, axe, , but actually contained: ").append(invItems).toString();
            assertEquals("key, axe, ", invItems, failureMessage);

        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }
    }

    @Test
    void testAddInventoryItem() {
        String invItems;
        String failureMessage;
        GameEntity axeArtefact = this.gameState.getGameEntities().get("axe");
        GameEntity keyArtefact = this.gameState.getGameEntities().get("key");
        GameEntity treeFurniture = this.gameState.getGameEntities().get("tree");
        GameEntity elfCharacter = this.gameState.getGameEntities().get("elf");
        GameEntity frodoPlayer = this.gameState.getGameEntities().get("frodo");
        GameEntity forestLocation = this.gameState.getGameEntities().get("forest");

        try {
            // Test with:
            // empty inventory -> add furniture, character, location -> not added
            assertThrows(GameException.getItemNotArtefactException.class, ()-> this.gameState.getPlayer("frodo").inventory.addInventoryItem(treeFurniture));
            assertThrows(GameException.getItemNotArtefactException.class, ()-> this.gameState.getPlayer("frodo").inventory.addInventoryItem(elfCharacter));
            assertThrows(GameException.getItemNotArtefactException.class, ()-> this.gameState.getPlayer("frodo").inventory.addInventoryItem(frodoPlayer));
            assertThrows(GameException.getItemNotArtefactException.class, ()-> this.gameState.getPlayer("frodo").inventory.addInventoryItem(forestLocation));

            // empty inventory -> add artefact
            this.gameState.getPlayer("frodo").inventory.addInventoryItem(axeArtefact);
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            failureMessage = new StringBuilder("Inventory should contain: 'axe, ', but actually contained: ").append(invItems).toString();
            assertEquals("axe, ", invItems, failureMessage);

            // inventory with 1 or more items -> add furniture, character, location -> throw error
            assertThrows(GameException.getItemNotArtefactException.class, ()-> this.gameState.getPlayer("frodo").inventory.addInventoryItem(treeFurniture));
            assertThrows(GameException.getItemNotArtefactException.class, ()-> this.gameState.getPlayer("frodo").inventory.addInventoryItem(elfCharacter));
            assertThrows(GameException.getItemNotArtefactException.class, ()-> this.gameState.getPlayer("frodo").inventory.addInventoryItem(frodoPlayer));
            assertThrows(GameException.getItemNotArtefactException.class, ()-> this.gameState.getPlayer("frodo").inventory.addInventoryItem(forestLocation));

            // inventory with 1 or more items -> add artefact
            this.gameState.getPlayer("frodo").inventory.addInventoryItem(keyArtefact);
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            failureMessage = new StringBuilder("Inventory should contain: key, axe, but actually contained: ").append(invItems).toString();
            assertEquals("key, axe, ", invItems, failureMessage);
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }
    }

    @Test
    void testRemoveInventoryItem() {
        String invItems;
        String failureMessage;
        GameEntity axeArtefact = this.gameState.getGameEntities().get("axe");
        GameEntity keyArtefact = this.gameState.getGameEntities().get("key");
        GameEntity potionArtefact = this.gameState.getGameEntities().get("potion");

        try {
            // Test with:
            // empty inventory
            assertThrows(GameException.dropItemNotInInventoryException.class, ()-> this.gameState.getPlayer("frodo").inventory.removeInventoryItem(axeArtefact));

            // non-empty inventory but given entity not in inventory
            this.gameState.getPlayer("frodo").inventory.addInventoryItem(axeArtefact);
            assertThrows(GameException.dropItemNotInInventoryException.class, ()-> this.gameState.getPlayer("frodo").inventory.removeInventoryItem(keyArtefact));

            // given entity only item in inventory (-> empty)
            this.gameState.getPlayer("frodo").inventory.removeInventoryItem(axeArtefact);
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            failureMessage = "Inventory should be empty, but isn't";
            assertTrue(invItems.isEmpty(), failureMessage);

            // given entity NOT only item in inventory (-> not empty)
            this.gameState.getPlayer("frodo").inventory.addInventoryItem(axeArtefact);
            this.gameState.getPlayer("frodo").inventory.addInventoryItem(keyArtefact);
            this.gameState.getPlayer("frodo").inventory.addInventoryItem(potionArtefact);
            this.gameState.getPlayer("frodo").inventory.removeInventoryItem(potionArtefact);
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            failureMessage = new StringBuilder("Inventory should contain: 'key, axe, ', but actually contained: ").append(invItems).toString();
            assertEquals("key, axe, ", invItems, failureMessage);
            this.gameState.getPlayer("frodo").inventory.removeInventoryItem(axeArtefact);
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            failureMessage = new StringBuilder("Inventory should contain: 'key, ', but actually contained: ").append(invItems).toString();
            assertEquals("key, ", invItems, failureMessage);
            this.gameState.getPlayer("frodo").inventory.removeInventoryItem(keyArtefact);
            invItems = getItemNames(this.gameState.getPlayer("frodo").inventory.getInventoryItems());
            failureMessage = "Inventory should be empty, but isn't";
            assertTrue(invItems.isEmpty(), failureMessage);

        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }

    }

    @Test
    void testSearchInventory() {
        GameEntity axeArtefact = this.gameState.getGameEntities().get("axe");
        GameEntity keyArtefact = this.gameState.getGameEntities().get("key");
        GameEntity potionArtefact = this.gameState.getGameEntities().get("potion");
        String failureMessage;
        try {
            // Search empty inventory -> always return false
            failureMessage = "Searching empty inventory did not return false";
            assertFalse(this.gameState.getPlayer("frodo").inventory.searchInventory("axe"), failureMessage);

            // Search for item that IS in inventory
            this.gameState.getPlayer("frodo").inventory.addInventoryItem(axeArtefact);
            this.gameState.getPlayer("frodo").inventory.addInventoryItem(keyArtefact);
            failureMessage = "Searching inventory for item that IS in inventory failed to return true";

            assertTrue(this.gameState.getPlayer("frodo").inventory.searchInventory("axe"), failureMessage);
            assertTrue(this.gameState.getPlayer("frodo").inventory.searchInventory("key"), failureMessage);

            // Search for item that ISN't in inventory
            failureMessage = "Searching inventory for item that IS NOT in inventory failed to return false";
            assertFalse(this.gameState.getPlayer("frodo").inventory.searchInventory("potion"), failureMessage);
            assertFalse(this.gameState.getPlayer("frodo").inventory.searchInventory("frodo"), failureMessage);

            // Search for non-valid item (e.g. sword - not in game)
            failureMessage = "Searching inventory for non-valid item (not in game) failed to return false";
            assertFalse(this.gameState.getPlayer("frodo").inventory.searchInventory("sword"), failureMessage);

            // Search for empty string
            failureMessage = "Searching inventory for empty string failed to return false";
            assertFalse(this.gameState.getPlayer("frodo").inventory.searchInventory(""), failureMessage);

            // Search for numerical string
            failureMessage = "Searching inventory for numerical string ('12345') failed to return false";
            assertFalse(this.gameState.getPlayer("frodo").inventory.searchInventory("12345"), failureMessage);

        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }
    }

}
