package edu.uob;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import edu.uob.GameException.*;

import java.util.HashMap;


public class UnitTestingLocation extends UnitTesting {

    @Test
    void testSearchForEntity() {
        String failureMessage;

        Location cabinLocation = this.gameState.getGameLocations().get("cabin");

        // An (artefact, a character, a player, a furniture, a path) that IS in location
        failureMessage = "Searching for an entity that IS in the cabin failed to return true";
        assertTrue(cabinLocation.searchForEntity("axe"), failureMessage);
        assertTrue(cabinLocation.searchForEntity("trapdoor"), failureMessage);
        assertTrue(cabinLocation.searchForEntity("forest"), failureMessage);
        assertTrue(cabinLocation.searchForEntity("frodo"), failureMessage);

        // An (artefact, a character, a player, a furniture, a path) that is NOT in location
        failureMessage = "Searching for an entity that IS NOT in the cabin failed to return false";
        assertFalse(cabinLocation.searchForEntity("key"), failureMessage);
        assertFalse(cabinLocation.searchForEntity("tree"), failureMessage);
        assertFalse(cabinLocation.searchForEntity("cellar"), failureMessage);
        assertFalse(cabinLocation.searchForEntity("elf"), failureMessage);

        // The Location itself
        failureMessage = "Searching for an the location itself inside the location (cabin) failed to return false";
        assertFalse(cabinLocation.searchForEntity("cabin"), failureMessage);
    }

    @Test
    void testAddEntity() {
        String failureMessage;

        Location forestLocation = this.gameState.getGameLocations().get("forest");

        GameEntity axeEntity = this.gameState.getGameEntities().get("axe");
        GameEntity elfEntity = this.gameState.getGameEntities().get("elf");
        GameEntity trapdoorEntity = this.gameState.getGameEntities().get("trapdoor");
        GameEntity cellarEntity = this.gameState.getGameEntities().get("cellar");
        GameEntity forestEntity = this.gameState.getGameEntities().get("forest");

        // None of the above entities are currently in the forest
        assertFalse(forestLocation.searchForEntity("axe"));
        assertFalse(forestLocation.searchForEntity("elf"));
        assertFalse(forestLocation.searchForEntity("trapdoor"));
        assertFalse(forestLocation.searchForEntity("cellar"));

        GameEntity keyEntity = this.gameState.getGameEntities().get("key");
        GameEntity treeEntity = this.gameState.getGameEntities().get("tree");
        GameEntity cabinEntity = this.gameState.getGameEntities().get("cabin");

        // All of the above entities are currently in the forest
        assertTrue(forestLocation.searchForEntity("key"));
        assertTrue(forestLocation.searchForEntity("tree"));
        assertTrue(forestLocation.searchForEntity("cabin"));

        // This test will also test the setters for the individual adders of different classes
        // Test:
        // adding each of the above that is already in the location changes nothing
        failureMessage = "Adding an entity to the forest location (that is already there) threw an error";
        assertDoesNotThrow(()-> forestLocation.addEntity(keyEntity), failureMessage);
        assertDoesNotThrow(()-> forestLocation.addEntity(treeEntity), failureMessage);
        assertDoesNotThrow(()-> forestLocation.addEntity(cabinEntity), failureMessage);

        assertTrue(forestLocation.searchForEntity("key"));
        assertTrue(forestLocation.searchForEntity("tree"));
        assertTrue(forestLocation.searchForEntity("cabin"));

        // an artefact, a character, a player, a furniture, a path that is in gamestate (valid) and not currently in location
        failureMessage = "Adding an entity to the forest location (that is not currently there) threw an error";
        assertDoesNotThrow(()-> forestLocation.addEntity(axeEntity), failureMessage);
        assertDoesNotThrow(()-> forestLocation.addEntity(elfEntity), failureMessage);
        assertDoesNotThrow(()-> forestLocation.addEntity(trapdoorEntity), failureMessage);
        assertDoesNotThrow(()-> forestLocation.addEntity(cellarEntity), failureMessage);

        failureMessage = "Adding an entity to the forest location (that is not currently there) failed to cause the entity to be in the forest location";
        assertTrue(forestLocation.searchForEntity("axe"), failureMessage);
        assertTrue(forestLocation.searchForEntity("elf"), failureMessage);
        assertTrue(forestLocation.searchForEntity("trapdoor"), failureMessage);
        assertTrue(forestLocation.searchForEntity("cellar"), failureMessage);

        // a path to the location itself e.g. cabin -> cabin
        failureMessage = "Adding a path to the forest location from the forest location threw an error";
        assertDoesNotThrow(()-> forestLocation.addEntity(forestEntity), failureMessage);
        failureMessage = "Adding a path to the forest location from the forest location erroneously added a path to itself";
        assertFalse(forestLocation.searchForEntity(forestEntity.getName()), failureMessage);
    }

    @Test
    void testRemoveEntity() {
        String failureMessage;

        Location cabinLocation = this.gameState.getGameLocations().get("cabin");
        assertTrue(cabinLocation.searchForEntity("axe"));
        assertTrue(cabinLocation.searchForEntity("frodo"));
        assertTrue(cabinLocation.searchForEntity("trapdoor"));
        assertTrue(cabinLocation.searchForEntity("forest"));
        assertFalse(cabinLocation.searchForEntity("key"));
        assertFalse(cabinLocation.searchForEntity("elf"));
        assertFalse(cabinLocation.searchForEntity("tree"));

        GameEntity keyEntity = this.gameState.getGameEntities().get("key");
        GameEntity elfEntity = this.gameState.getGameEntities().get("elf");
        GameEntity treeEntity = this.gameState.getGameEntities().get("tree");
        GameEntity cabinEntity = this.gameState.getGameEntities().get("cabin");

        // An (artefact, a character, a player, a furniture, a path) that IS in location
        failureMessage = "Removing an entity from the cabin location that is present threw an error";
        assertDoesNotThrow(()-> cabinLocation.removeEntity(this.gameState.getGameEntities().get("axe")), failureMessage);
        assertDoesNotThrow(()-> cabinLocation.removeEntity(this.gameState.getGameEntities().get("trapdoor")), failureMessage);
        assertDoesNotThrow(()-> cabinLocation.removeEntity(this.gameState.getGameEntities().get("forest")), failureMessage);
        failureMessage = "Removing the axe from the cabin failed to cause the axe to no longer be in the cabin";
        assertFalse(cabinLocation.searchForEntity("axe"), failureMessage);
        failureMessage = "Removing the trapdoor from the cabin failed to cause the trapdoor to no longer be in the cabin";
        assertFalse(cabinLocation.searchForEntity("trapdoor"), failureMessage);
        failureMessage = "Removing the forest path from the cabin failed to cause the forest path to no longer be in the cabin";
        assertFalse(cabinLocation.searchForEntity("forest"), failureMessage);

        // An (artefact, a character, a player, a furniture, a path) that is NOT in location
        failureMessage = "Attempting to remove an entity that is not in the location failed to throw an itemNotInLocationException";
        assertThrows(itemNotInLocationException.class, ()-> cabinLocation.removeEntity(keyEntity), failureMessage);
        assertThrows(itemNotInLocationException.class, ()-> cabinLocation.removeEntity(treeEntity), failureMessage);
        assertThrows(itemNotInLocationException.class, ()-> cabinLocation.removeEntity(elfEntity), failureMessage);

        // The Location itself
        assertThrows(itemNotInLocationException.class, ()-> cabinLocation.removeEntity(cabinEntity), failureMessage);
    }

    @Test
    void testGetEntity() {
        String failureMessage;

        Location cabinLocation = this.gameState.getGameLocations().get("cabin");

        GameEntity axeEntity = this.gameState.getGameEntities().get("axe");
        GameEntity trapdoorEntity = this.gameState.getGameEntities().get("trapdoor");
        GameEntity frodoEntity = this.gameState.getGameEntities().get("frodo");
        GameEntity forestEntity = this.gameState.getGameEntities().get("forest");

        // An (artefact, a character, a player, a furniture, a path) that IS in location
        failureMessage = "Failed to get entity that is in cabin location";
        try {
            assertEquals(axeEntity, cabinLocation.getEntity("axe"), failureMessage);
            assertEquals(trapdoorEntity, cabinLocation.getEntity("trapdoor"), failureMessage);
            assertEquals(frodoEntity, cabinLocation.getEntity("frodo"), failureMessage);
            assertEquals(forestEntity, cabinLocation.getEntity("forest"), failureMessage);
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }

        // An (artefact, a character, a player, a furniture, a path) that is NOT in location
        failureMessage = "Attempting to get an entity that is not in cabin location failed to throw error";
        assertThrows(GameException.class, ()-> cabinLocation.getEntity("key"), failureMessage);
        assertThrows(GameException.class, ()-> cabinLocation.getEntity("elf"), failureMessage);
        assertThrows(GameException.class, ()-> cabinLocation.getEntity("tree"), failureMessage);
        assertThrows(GameException.class, ()-> cabinLocation.getEntity("cellar"), failureMessage);

        // The Location itself
        assertThrows(GameException.class, ()-> cabinLocation.getEntity("cabin"), failureMessage);

        // An (artefact, a character, a player, a furniture, a path) that does not exist in the game
        failureMessage = "Attempting to get an entity that is not in the game failed to throw error";
        assertThrows(GameException.class, ()-> cabinLocation.getEntity("sword"), failureMessage);
    }

    @Test
    void testGetAllEntities() {
        String failureMessage;

        Location cabinLocation = this.gameState.getGameLocations().get("cabin");
        Location forestLocation = this.gameState.getGameLocations().get("forest");
        Location cellarLocation = this.gameState.getGameLocations().get("cellar");

        HashMap<String, GameEntity> locationEntities;

        // Location with no paths - 1 entity
        failureMessage = "Failed to return a single entity (elf) from the cellar location";
        locationEntities = cellarLocation.getAllEntities();
        assertFalse(locationEntities.isEmpty(), failureMessage);
        assertEquals(1, locationEntities.size(), failureMessage);
        assertTrue(locationEntities.keySet().contains("elf"), failureMessage);

        // Locations with multiple entities of all kinds
        failureMessage = "Failed to return 5 entities (axe, potion, coin, trapdoor and player) from the cabin location";
        locationEntities = cabinLocation.getAllEntities();
        assertFalse(locationEntities.isEmpty(), failureMessage);
        assertEquals(7, locationEntities.size(), failureMessage);
        assertTrue(locationEntities.keySet().contains("axe") && locationEntities.keySet().contains("potion") &&
                locationEntities.keySet().contains("coin") && locationEntities.keySet().contains("trapdoor") &&
                locationEntities.keySet().contains("frodo") && locationEntities.keySet().contains("monster"),
                failureMessage);

        failureMessage = "Failed to return 2 entities (key and tree) from the forest location";
        locationEntities = forestLocation.getAllEntities();
        assertFalse(locationEntities.isEmpty(), failureMessage);
        assertEquals(4, locationEntities.size(), failureMessage);
        assertTrue(locationEntities.keySet().contains("key") && locationEntities.keySet().contains("tree") &&
                locationEntities.keySet().contains("lever"), failureMessage);

        // Empty location (forest after everything removed)
        try {
            forestLocation.removeEntity(this.gameState.getGameEntities().get("key"));
            forestLocation.removeEntity(this.gameState.getGameEntities().get("tree"));
            forestLocation.removeEntity(this.gameState.getGameEntities().get("lever"));
            forestLocation.removeEntity(this.gameState.getGameEntities().get("knight"));
        } catch (GameException exception) {
            System.out.println(exception.getMessage());
        }
        failureMessage = "Failed to return empty hashmap from empty location";
        locationEntities = forestLocation.getAllEntities();
        assertTrue(locationEntities.isEmpty(), failureMessage);
    }
}