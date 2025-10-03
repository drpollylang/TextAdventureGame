package edu.uob;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
import edu.uob.GameException.*;


public class UnitTestingGameState extends UnitTesting {

    @Test
    void testInitialiseGame() {
        // Test with valid files (non-valid files will not be in testing suite)
        // This also tests that readActionsFile, addAction, readEntitiesFile, addAllEntities,
        // addLocations, addStartingLocation, addArtefacts, addCharacters, addFurniture, addPaths
        // methods work
        assertNotNull(this.gameState);

        // Check actions are initialised
        assertTrue(this.gameState.isTriggerValid("open"));
        assertTrue(this.gameState.isTriggerValid("unlock"));
        assertTrue(this.gameState.isTriggerValid("chop"));
        assertTrue(this.gameState.isTriggerValid("cut"));
        assertTrue(this.gameState.isTriggerValid("cut down"));
        assertTrue(this.gameState.isTriggerValid("drink"));
        assertTrue(this.gameState.isTriggerValid("fight"));
        assertTrue(this.gameState.isTriggerValid("hit"));
        assertTrue(this.gameState.isTriggerValid("attack"));
        assertTrue(this.gameState.isTriggerValid("pay"));
        assertTrue(this.gameState.isTriggerValid("bridge"));
        assertTrue(this.gameState.isTriggerValid("dig"));
        assertTrue(this.gameState.isTriggerValid("blow"));
        // Check the open/unlock action
        HashSet<GameAction> openAction = this.getTriggerActions("open");
        assertEquals(1, openAction.size());
        for (GameAction action : openAction) {
            assertEquals(2, action.getSubjects().size());
            assertTrue(action.getSubjects().contains("key") && action.getSubjects().contains("trapdoor"));
            assertEquals(1, action.getConsumed().size());
            assertTrue(action.getConsumed().contains("key"));
            assertEquals(1, action.getProduced().size());
            assertTrue(action.getProduced().contains("cellar"));
            assertTrue(action.getNarration().equals("You unlock the door and see steps leading down into a cellar"));
        }
        // Check that the actions stored under the trigger 'unlock' is the same as for 'open'
        assertEquals(openAction, this.getTriggerActions("unlock"));

        // Check the chop action
        HashSet<GameAction> chopAction = this.getTriggerActions("chop");
        assertEquals(2, chopAction.size());

        // Check that the actions stored under the triggers 'cut' and 'cut down' are the same as 'chop'
        assertEquals(chopAction, this.getTriggerActions("cut"));
        assertEquals(chopAction, this.getTriggerActions("cut down"));

        // Check entities are initialised correctly
        assertTrue(this.gameState.isLocationInGame("cabin"));
        assertTrue(this.gameState.getGameEntities().containsKey("axe"));
        assertTrue(this.gameState.getGameEntities().containsKey("potion"));
        assertTrue(this.gameState.getGameEntities().containsKey("trapdoor"));
        assertTrue(this.gameState.getGameEntities().containsKey("forest"));
        assertTrue(this.gameState.getGameEntities().containsKey("key"));
        assertTrue(this.gameState.getGameEntities().containsKey("tree"));
        assertTrue(this.gameState.getGameEntities().containsKey("cellar"));
        assertTrue(this.gameState.getGameEntities().containsKey("elf"));
        assertTrue(this.gameState.getGameEntities().containsKey("storeroom"));
        assertTrue(this.gameState.getGameEntities().containsKey("log"));
        assertEquals(26, this.gameState.getGameEntities().size());
        // Check starting location is cabin
        assertEquals("cabin", this.gameState.getStartingLocation().getName());
    }

    @Test
    void testIsTriggerValid() {
        String failureMessage;

        // Test with valid trigger
        failureMessage = "Failed to return true for valid trigger";
        assertTrue(this.gameState.isTriggerValid("open"));
        assertTrue(this.gameState.isTriggerValid("unlock"));
        assertTrue(this.gameState.isTriggerValid("chop"));
        assertTrue(this.gameState.isTriggerValid("cut"));
        assertTrue(this.gameState.isTriggerValid("cut down"));
        assertTrue(this.gameState.isTriggerValid("drink"));
        assertTrue(this.gameState.isTriggerValid("fight"));
        assertTrue(this.gameState.isTriggerValid("hit"));
        assertTrue(this.gameState.isTriggerValid("attack"));
        assertTrue(this.gameState.isTriggerValid("pay"));
        assertTrue(this.gameState.isTriggerValid("bridge"));
        assertTrue(this.gameState.isTriggerValid("dig"));
        assertTrue(this.gameState.isTriggerValid("blow"));

        // Test with invalid trigger (e.g. break)
        failureMessage = "Failed to return false for invalid trigger";
        assertFalse(this.gameState.isTriggerValid("break"));
        assertFalse(this.gameState.isTriggerValid("fly"));
        assertFalse(this.gameState.isTriggerValid("cutdown"));
        assertFalse(this.gameState.isTriggerValid("open sesame"));
        assertFalse(this.gameState.isTriggerValid("give"));
        assertFalse(this.gameState.isTriggerValid("get"));
        assertFalse(this.gameState.isTriggerValid("drop"));
        assertFalse(this.gameState.isTriggerValid("sip"));
        assertFalse(this.gameState.isTriggerValid("lock"));

        // Test case insensitivity e.g. Open
        failureMessage = "Failed on case-sensitivity - different case in command resulted in different outputs";
        assertEquals(this.gameState.isTriggerValid("open"), this.gameState.isTriggerValid("Open"), failureMessage);
        assertEquals(this.gameState.isTriggerValid("open"), this.gameState.isTriggerValid("OPEN"), failureMessage);
        assertEquals(this.gameState.isTriggerValid("open"), this.gameState.isTriggerValid("OpEn"), failureMessage);
        assertEquals(this.gameState.isTriggerValid("chop"), this.gameState.isTriggerValid("Chop"), failureMessage);
        assertEquals(this.gameState.isTriggerValid("drink"), this.gameState.isTriggerValid("DrinK"), failureMessage);
        assertEquals(this.gameState.isTriggerValid("pay"), this.gameState.isTriggerValid("PAY"), failureMessage);
    }

    @Test
    void testIsLocationInGame() {
        String failureMessage;
        // Test with starting location (cabin), other location
        failureMessage = "Failed to return true for valid locations in the game";
        assertTrue(this.gameState.isLocationInGame("cabin"), failureMessage);
        assertTrue(this.gameState.isLocationInGame("forest"), failureMessage);
        assertTrue(this.gameState.isLocationInGame("cellar"), failureMessage);
        assertTrue(this.gameState.isLocationInGame("storeroom"), failureMessage);
        assertTrue(this.gameState.isLocationInGame("clearing"), failureMessage);
        assertTrue(this.gameState.isLocationInGame("riverbank"), failureMessage);

        // Test with location not in game e.g. maze
        failureMessage = "Failed to return false for invalid locations NOT in the game";
        assertFalse(this.gameState.isLocationInGame("maze"), failureMessage);
        assertFalse(this.gameState.isLocationInGame("castle"), failureMessage);
        assertFalse(this.gameState.isLocationInGame("river"), failureMessage);
        assertFalse(this.gameState.isLocationInGame("hut"), failureMessage);
        assertFalse(this.gameState.isLocationInGame("cleering"), failureMessage);

        // Case-insensitivity e.g. Cabin
        failureMessage = "Failed on case-sensitivity - different case in command resulted in different outputs";
        assertEquals(this.gameState.isLocationInGame("cabin"), this.gameState.isLocationInGame("Cabin"), failureMessage);
        assertEquals(this.gameState.isLocationInGame("cabin"), this.gameState.isLocationInGame("CABIN"), failureMessage);
        assertEquals(this.gameState.isLocationInGame("cabin"), this.gameState.isLocationInGame("CaBiN"), failureMessage);
        assertEquals(this.gameState.isLocationInGame("riverbank"), this.gameState.isLocationInGame("Riverbank"), failureMessage);
        assertEquals(this.gameState.isLocationInGame("forest"), this.gameState.isLocationInGame("Forest"), failureMessage);
        assertEquals(this.gameState.isLocationInGame("cellar"), this.gameState.isLocationInGame("CELLAR"), failureMessage);

    }

    @Test
    void testGetGameLocations() {
        String failureMessage;
        // Test
        failureMessage = "Failed to return the location: ";
        HashMap<String, Location> gameLocations = this.gameState.getGameLocations();

        assertTrue(gameLocations.containsKey("cabin"), new StringBuilder(failureMessage).append("cabin").toString());
        assertTrue(gameLocations.containsValue(this.gameState.getGameLocations().get("cabin")),
                new StringBuilder(failureMessage).append("cabin").toString());

        assertTrue(gameLocations.containsKey("forest"), new StringBuilder(failureMessage).append("forest").toString());
        assertTrue(gameLocations.containsValue(this.gameState.getGameLocations().get("forest")),
                new StringBuilder(failureMessage).append("forest").toString());

        assertTrue(gameLocations.containsKey("cellar"), new StringBuilder(failureMessage).append("cellar").toString());
        assertTrue(gameLocations.containsValue(this.gameState.getGameLocations().get("cellar")),
                new StringBuilder(failureMessage).append("cellar").toString());

        assertTrue(gameLocations.containsKey("riverbank"), new StringBuilder(failureMessage).append("riverbank").toString());
        assertTrue(gameLocations.containsValue(this.gameState.getGameLocations().get("riverbank")),
                new StringBuilder(failureMessage).append("riverbank").toString());

        assertTrue(gameLocations.containsKey("clearing"), new StringBuilder(failureMessage).append("clearing").toString());
        assertTrue(gameLocations.containsValue(this.gameState.getGameLocations().get("clearing")),
                new StringBuilder(failureMessage).append("clearing").toString());

        assertTrue(gameLocations.containsKey("storeroom"), new StringBuilder(failureMessage).append("storeroom").toString());
        assertTrue(gameLocations.containsValue(this.gameState.getGameLocations().get("storeroom")),
                new StringBuilder(failureMessage).append("storeroom").toString());
    }


    @Test
    void testFindItemLocation() {
        // Item not in game (sword) -> return null
        assertNull(this.gameState.findItemLocation("sword"), "Failed to return null for item not in game");

        // Item in game (key) -> returns location
        assertEquals(this.gameState.getGameLocations().get("cabin"), this.gameState.findItemLocation("axe"), "Failed to find axe in cabin");
        assertEquals(this.gameState.getGameLocations().get("forest"), this.gameState.findItemLocation("key"), "Failed to find key in forest");
        assertEquals(this.gameState.getGameLocations().get("cellar"), this.gameState.findItemLocation("elf"), "Failed to find elf in cellar");
        assertEquals(this.gameState.getGameLocations().get("cabin"), this.gameState.findItemLocation("frodo"), "Failed to find player frodo in cabin");
        assertEquals(this.gameState.getGameLocations().get("riverbank"), this.gameState.findItemLocation("river"), "Failed to find river in riverbank");

        // Case insensitivity e.g. Key
        String failureMessage = "Failed on case-insensitivity - returned different outputs for items strings in different cases";
        assertEquals(this.gameState.findItemLocation("axe"), this.gameState.findItemLocation("Axe"), failureMessage);
        assertEquals(this.gameState.findItemLocation("axe"), this.gameState.findItemLocation("AXE"), failureMessage);
        assertEquals(this.gameState.findItemLocation("frodo"), this.gameState.findItemLocation("Frodo"), failureMessage);
        assertEquals(this.gameState.findItemLocation("river"), this.gameState.findItemLocation("RiveR"), failureMessage);
    }

/*
    @Test
    void testGetReservedWords() {
        // Test it returns: all command words
        HashSet<String> reservedWords = this.gameState.getReservedWords();
        assertTrue(reservedWords.contains("inventory") && reservedWords.contains("inv") &&
                reservedWords.contains("drop") && reservedWords.contains("get") &&
                reservedWords.contains("goto") && reservedWords.contains("look"),
                "Reserved words failed to contain all of the command keywords.");
    }
 */

    @Test
    void testAddPlayer() {
        String failureMessage;

        // Add valid player to game with 0 players - see UnitTesting superclass
        // Add valid player to game with 1 player
        failureMessage = "Failed to add a second player to a game with 1 player";
        try {
            this.gameState.addPlayer("sam");
        } catch (GameException exception) {
            fail(new StringBuilder(failureMessage).append(". Error message: ").append(exception.getMessage()).toString());
        }
        assertTrue(this.gameState.getGameEntities().containsKey("sam") &&
                this.gameState.getGameEntities().containsKey("frodo"), failureMessage);

        // Add valid player to game with >1 player
        failureMessage = "Failed to add a third player to a game with 2 players";
        try {
            this.gameState.addPlayer("Merry");
        } catch (GameException exception) {
            fail(new StringBuilder(failureMessage).append(". Error message: ").append(exception.getMessage()).toString());
        }
        assertTrue(this.gameState.getGameEntities().containsKey("sam") &&
                this.gameState.getGameEntities().containsKey("frodo") &&
                this.gameState.getGameEntities().containsKey("Merry"), failureMessage);

        /*
        // Add player with reserved keyword name e.g. Look -> fails
        failureMessage = "Failed to forbid adding a player with a reserved keyword name (Look)";
        assertThrows(invalidPlayerNameException.class, ()-> this.gameState.addPlayer("Look"), failureMessage);
         */

        // name with space e.g. Bilbo Baggins (case preserved)
        failureMessage = "Failed to add a player with a name containing spaces (Bilbo Baggins) to the game";
        try {
            this.gameState.addPlayer("Bilbo Baggins");
        } catch (GameException exception) {
            fail(new StringBuilder(failureMessage).append(". Error message: ").append(exception.getMessage()).toString());
        }
        assertTrue(this.gameState.getGameEntities().containsKey("sam") &&
                this.gameState.getGameEntities().containsKey("frodo") &&
                this.gameState.getGameEntities().containsKey("Merry") &&
                this.gameState.getGameEntities().containsKey("Bilbo Baggins"), failureMessage);

        // name with valid punctuation (apostrophes, hyphens) -> valid
        failureMessage = "Failed to add a player with a name containing valid punctuation (Xyz-beta's cat) to the game";
        try {
            this.gameState.addPlayer("Xyz-beta's cat");
        } catch (GameException exception) {
            fail(new StringBuilder(failureMessage).append(". Error message: ").append(exception.getMessage()).toString());
        }
        assertTrue(this.gameState.getGameEntities().containsKey("Xyz-beta's cat"), failureMessage);

        // name with invalid characters e.g. numbers, punctuation, underscore e.g. frodo2, frodo_baggins, frodo!
        failureMessage = "Failed to forbid adding a player with an invalid name (forbidden chars): ";
        assertThrows(invalidPlayerNameException.class, ()-> this.gameState.addPlayer("frodo2"), new StringBuilder(failureMessage).append("frodo2").toString());
        assertThrows(invalidPlayerNameException.class, ()-> this.gameState.addPlayer("frodo_baggins"), new StringBuilder(failureMessage).append("frodo_baggins").toString());
        assertThrows(invalidPlayerNameException.class, ()-> this.gameState.addPlayer("frodo!"), new StringBuilder(failureMessage).append("frodo!").toString());

        assertFalse(this.gameState.getGameEntities().containsKey("frodo2"), new StringBuilder(failureMessage).append("frodo2").toString());
        assertFalse(this.gameState.getGameEntities().containsKey("frodo_baggins"), new StringBuilder(failureMessage).append("frodo_baggins").toString());
        assertFalse(this.gameState.getGameEntities().containsKey("frodo!"), new StringBuilder(failureMessage).append("frodo!").toString());
    }

    @Test
    void testIsPlayerInGame() {
        String failureMessage;
        // Test with player that is not in game
        failureMessage = "Failed to return true for player that is in game";
        assertFalse(this.gameState.isPlayerInGame("Bilbo Baggins"), failureMessage);
        assertFalse(this.gameState.isPlayerInGame("sam"), failureMessage);
        assertFalse(this.gameState.isPlayerInGame("Frodo"), failureMessage);
        assertFalse(this.gameState.isPlayerInGame("The EYE"), failureMessage);

        // Test with player that is in game
        failureMessage = "Failed to return true for player that is in game";
        try {
            this.gameState.addPlayer("Merry");
            this.gameState.addPlayer("sam");
            this.gameState.addPlayer("Bilbo Baggins");
            this.gameState.addPlayer("Sauron's EYE");
        } catch (GameException exception) {
            fail(new StringBuilder(failureMessage).append(". Error message: ").append(exception.getMessage()).toString());
        }
        assertTrue(this.gameState.isPlayerInGame("frodo"), failureMessage);
        assertTrue(this.gameState.isPlayerInGame("Bilbo Baggins"), failureMessage);
        assertTrue(this.gameState.isPlayerInGame("sam"), failureMessage);
        assertTrue(this.gameState.isPlayerInGame("Merry"), failureMessage);
        assertTrue(this.gameState.isPlayerInGame("Sauron's EYE"), failureMessage);
    }

    @Test
    void testGetPlayer() {
        String failureMessage;
        Player player;
        //this.setup();

        // Test with player not in game e.g. pippin -> warning
        failureMessage = "Failed to throw playerDoesNotExistException for player that does not exist (pippin)";
        assertThrows(playerDoesNotExistException.class, ()-> this.gameState.getPlayer("pippin"), failureMessage);

        // Test with player that is in game -> frodo
         failureMessage = "Failed to get valid player that exists in game (frodo)";
         try {
             assertTrue(this.gameState.isPlayerInGame("frodo"));
             player = this.gameState.getPlayer("frodo");
             assertNotNull(player, failureMessage);
             assertTrue(player.getInventory().isEmpty(), failureMessage);
             assertEquals(this.gameState.getStartingLocation(), player.getCurrentLocation(), failureMessage);
         } catch (GameException exception) {
             fail(new StringBuilder(failureMessage).append(". Error message: ").append(exception.getMessage()).toString());
         }


    }
}



