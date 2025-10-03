package edu.uob;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import edu.uob.GameException.*;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;

public class UnitTestingGameController extends UnitTesting {
    // Test helpers

    @Test
    void testConsumeLocation() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test with location (path) in current location - consume forest
        assertEquals(this.gameState.getGameLocations().get("cabin"), this.getPlayer().getCurrentLocation(), "Player not currently in cabin");
        assertTrue(this.getPlayer().getCurrentLocation().searchForPath("forest"), "No path to forest");

        expectedResponse = "You swung the axe and smashed the door, destroying the path to the forest.";
        response = this.gameController.executeCommand("frodo: swing axe");
        failureMessage = new StringBuilder("Action to consume forest path (player in cabin) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertFalse(this.getPlayer().getCurrentLocation().searchForPath("forest"), "Failed to consume path to forest");

        // Test with location (path) not in current location
        this.setup(); // reset game state - re-creates path from cabin to forest
        this.gameController.executeCommand("frodo: get axe");
        this.gameController.executeCommand("frodo: goto forest");
        assertEquals(this.gameState.getGameLocations().get("forest"), this.getPlayer().getCurrentLocation(), "Player not currently in forest");
        assertFalse(this.getPlayer().getCurrentLocation().searchForPath("forest"), "There is a path from forest to forest?");

        expectedResponse = "You do not have access to forest";
        response = this.gameController.executeCommand("frodo: swing axe");
        failureMessage = new StringBuilder("Action to consume forest path (player in forest) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertFalse(this.getPlayer().getCurrentLocation().searchForPath("forest"));

        // Test with invalid location (castle)
        this.setup(); // reset game state - re-creates path from cabin to forest
        this.gameController.executeCommand("frodo: get axe");
        assertFalse(this.gameState.isLocationInGame("castle"), "Castle location erroneously reported as in game.");

        expectedResponse = "castle does not exist in the game.";
        response = this.gameController.executeCommand("frodo: throw axe");
        failureMessage = new StringBuilder("Action to consume castle path (non existent location) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertFalse(this.getPlayer().getCurrentLocation().searchForPath("castle"));
    }

    @Test
    void testConsumeItem() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test with item in inventory
        this.gameController.executeCommand("frodo: goto forest");
        this.gameController.executeCommand("frodo: get key");
        this.gameController.executeCommand("frodo: goto cabin");
        expectedResponse = "You unlock the door and see steps leading down into a cellar";
        response = this.gameController.executeCommand("frodo: open trapdoor");
        failureMessage = new StringBuilder("Action to open trapdoor (with consumed item key in inventory) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertFalse(this.getPlayer().searchInventory("key"), "Key still in inventory after being consumed");
        assertTrue(this.gameState.getGameLocations().get("storeroom").searchForEntity("key"), "Key not in storeroom after being consumed");

        // Test with item in current location - potion
        assertFalse(this.getPlayer().searchInventory("potion"), "Potion in inventory");
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("potion"), "Potion not in cabin (current location)");
        expectedResponse = "You drink the potion and your health improves";
        response = this.gameController.executeCommand("frodo: drink potion");
        failureMessage = new StringBuilder("Action to drink potion (with consumed item potion in current location) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertFalse(this.getPlayer().getCurrentLocation().searchForEntity("potion"), "Potion still in current location after being consumed");
        assertTrue(this.gameState.getGameLocations().get("storeroom").searchForEntity("potion"), "Potion not in storeroom after being consumed");

        // Test with unavailable item (chop tree without axe)
        this.gameController.executeCommand("frodo: goto forest");
        assertFalse(this.getPlayer().searchInventory("axe"), "Axe in inventory");
        expectedResponse = "You do not have access to axe";
        response = this.gameController.executeCommand("frodo: chop tree");
        failureMessage = new StringBuilder("Action to chop tree (axe unavailable) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("tree"), "Tree not in current location after chop action failed");
        assertFalse(this.getPlayer().searchInventory("log"), "Log in inventory after chop action failed");

        // Test with non existent item e.g. sword
        this.gameController.executeCommand("frodo: goto cabin");
        expectedResponse = "sword does not exist in the game.";
        response = this.gameController.executeCommand("frodo: flip coin");
        failureMessage = new StringBuilder("Action to flip coin (consumed sword does not exist) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test with item not in current location (lever-monster vanishes)
        this.gameController.executeCommand("frodo: goto forest");
        expectedResponse = "You pulled the lever and far off, in the cabin, the monster fell through a hidden trap and vanished.";
        response = this.gameController.executeCommand("frodo: pull lever");
        failureMessage = new StringBuilder("Action to pull lever (consume monster in remote location) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertFalse(this.gameState.getGameLocations().get("cabin").searchForEntity("monster"), "Monster still in cabin after being consumed");
        assertTrue(this.gameState.getGameLocations().get("storeroom").searchForEntity("monster"), "Monster not in storeroom after being consumed");

        // Test case insensitivity
        String uppercaseResponse;
        this.setup();
        response = this.gameController.executeCommand("frodo: drink potion");
        this.setup();
        uppercaseResponse = this.gameController.executeCommand("frodo: Drink Potion");
        failureMessage = new StringBuilder("failed on case-insensitivity - with lower case: ").append(response).append("\nwith different case: ").append(uppercaseResponse).toString();
        assertEquals(response, uppercaseResponse, failureMessage);

        this.setup();
        uppercaseResponse = this.gameController.executeCommand("frodo: DRINK POTION");
        failureMessage = new StringBuilder("failed on case-insensitivity - with lower case: ").append(response).append("\nwith different case: ").append(uppercaseResponse).toString();
        assertEquals(response, uppercaseResponse, failureMessage);
    }

    @Test
    void testConsumeHealth() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Test consume health
        this.gameController.executeCommand("frodo: get axe");
        this.gameController.executeCommand("frodo: get coin");
        this.gameController.executeCommand("frodo: get potion");
        this.gameController.executeCommand("frodo: goto forest");
        this.gameController.executeCommand("frodo: get key");
        this.gameController.executeCommand("frodo: goto cabin");
        this.gameController.executeCommand("frodo: unlock trapdoor");
        this.gameController.executeCommand("frodo: goto cellar");
        assertEquals(this.gameState.getGameLocations().get("cellar"), this.getPlayer().getCurrentLocation(), "Player not in cellar");
        expectedResponse = "You attack the elf, but he fights back and you lose some health";
        response = this.gameController.executeCommand("frodo: fight elf");
        failureMessage = new StringBuilder("Action to fight elf (consume health) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Health expected to be 2 but was actually").append(this.getPlayer().getHealth()).toString();
        assertEquals(2, this.getPlayer().getHealth(), failureMessage);

        // Test to health of 0 - also tests playerDies
        this.gameController.executeCommand("frodo: attack elf");
        expectedResponse = "You died and lost all of your items, you must return to the start of the game.";
        response = this.gameController.executeCommand("frodo: fight elf");
        failureMessage = new StringBuilder("Action to fight elf (health falls to 0) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);

        // Test that 'dying' drops all items, transports player to starting location and restores health
        assertEquals(this.gameState.getGameLocations().get("cabin"), this.getPlayer().getCurrentLocation(),
                "Player failed to be transported back to starting location after player dies.");
        assertTrue(this.getPlayer().getInventory().isEmpty(), "Player inventory not empty after player dies.");
        assertEquals(3, this.getPlayer().getHealth(), "Health was not restored to 3 (full) after player died and respawned.");
        this.gameController.executeCommand("frodo: goto cellar");
        assertEquals(this.gameState.getGameLocations().get("cellar"), this.getPlayer().getCurrentLocation(), "Path to cellar was not maintained after re-spawn");
        assertTrue(this.gameState.getGameLocations().get("cellar").searchForEntity("axe") &&
                this.gameState.getGameLocations().get("cellar").searchForEntity("coin") &&
                this.gameState.getGameLocations().get("cellar").searchForEntity("potion"),
                "Dropped items were not in location that player died after respawn");
    }

    @Test
    void testProduceHealthEntity() {
        String response;
        String expectedResponse;
        String failureMessage;

        // Goto cellar, attack elf to reduce health to 1
        this.gameController.executeCommand("frodo: get axe");
        this.gameController.executeCommand("frodo: get coin");
        this.gameController.executeCommand("frodo: get potion");
        this.gameController.executeCommand("frodo: goto forest");
        this.gameController.executeCommand("frodo: get key");
        this.gameController.executeCommand("frodo: goto cabin");
        this.gameController.executeCommand("frodo: unlock trapdoor");
        this.gameController.executeCommand("frodo: goto cellar");
        this.gameController.executeCommand("frodo: attack elf");
        this.gameController.executeCommand("frodo: attack elf");
        assertEquals(1, this.getPlayer().getHealth(), "Health was not 1 after attacking elf twice");
        response = this.gameController.executeCommand("frodo: look");
        this.gameController.executeCommand("frodo: drink potion");
        assertEquals(2, this.getPlayer().getHealth(),
                new StringBuilder("Health was not increased by 1 after drinking potion. Actual health: ").append(this.getPlayer().getHealth()).toString());
        // Other than increasing health, nothing else changed
        assertEquals(this.gameState.getGameLocations().get("cellar"), this.getPlayer().getCurrentLocation(),
                "Player location changed after drinking potion");
        assertEquals(response, this.gameController.executeCommand("frodo: look"),
                "Look response (cellar contents) changed after drinking potion");
    }

    @Test
    void testProduceItemEntity() {
        String priorState;
        String postState;
        String response;
        String expectedResponse;
        String failureMessage;

        // Test with item:
        // Valid item in storeroom added to current location (artefact, character, furniture)
        // Goto cellar, attack elf to reduce health to 1
        this.gameController.executeCommand("frodo: get axe");
        this.gameController.executeCommand("frodo: goto forest");
        assertTrue(this.gameState.getGameLocations().get("storeroom").searchForEntity("log"), "Log not in storeroom initially (before player action)");
        expectedResponse = "You cut down the tree with the axe";
        response = this.gameController.executeCommand("frodo: chop tree");
        failureMessage = new StringBuilder("Action to chop tree (produce log) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertTrue(this.getPlayer().getCurrentLocation().searchForEntity("log"), "Log not in current location after chopping tree (log produced)");
        assertFalse(this.gameState.getGameLocations().get("storeroom").searchForEntity("log"), "Log still in storeroom after it was produced by player action");

        // Invalid item (not in storeoom or game state) -> warning
        priorState = this.gameController.executeCommand("frodo: look");
        response = this.gameController.executeCommand("frodo: testproduce-nonexistent axe");
        postState = this.gameController.executeCommand("frodo: look");
        expectedResponse = "sword does not exist in the game.";
        failureMessage = new StringBuilder("Action to produce a non-existent item (sword) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Action to produce a non-existent item (sword) changed game state despite failing. Prior state: ").append(priorState).append("\nPost state: ").append(postState).toString();
        assertEquals(priorState, postState, failureMessage);

        // Invalid item (not in storeroom but IS in gamestate) -> warning
        priorState = this.gameController.executeCommand("frodo: look");
        response = this.gameController.executeCommand("frodo: testproduce-notinstore axe");
        postState = this.gameController.executeCommand("frodo: look");
        expectedResponse = "You do not have access to axe";
        failureMessage = new StringBuilder("Action to produce a non-existent item (sword) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        failureMessage = new StringBuilder("Action to produce a non-existent item (sword) changed game state despite failing. Prior state: ").append(priorState).append("\nPost state: ").append(postState).toString();
        assertEquals(priorState, postState, failureMessage);
    }

    @Test
    void testProduceLocationEntity() {
        String priorState;
        String postState;
        String response;
        String expectedResponse;
        String failureMessage;

        // Test with valid location (cellar)
        this.gameController.executeCommand("frodo: goto forest");
        this.gameController.executeCommand("frodo: get key");
        this.gameController.executeCommand("frodo: goto cabin");
        response = this.gameController.executeCommand("frodo: unlock trapdoor");
        expectedResponse = "You unlock the door and see steps leading down into a cellar";
        failureMessage = new StringBuilder("Action to open trapdoor (produce cellar) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertTrue(this.getPlayer().getCurrentLocation().searchForPath("cellar"), "Path to cellar not in current location after opening trapdoor (cellar produced)");

        // Invalid location (not in game state) -> warning
        this.gameController.executeCommand("frodo: goto cabin");
        response = this.gameController.executeCommand("frodo: testproducelocation-invalid axe");
        expectedResponse = "castle does not exist in the game.";
        failureMessage = new StringBuilder("Action to produce a path to a non-existent location (castle) failed to return the expected response. Expected: ").append(expectedResponse).append("\nActual: ").append(response).toString();
        assertEquals(expectedResponse, response, failureMessage);
        assertFalse(this.getPlayer().getCurrentLocation().searchForPath("castle"), "Path to non-existent location erroneously produced");

        // Valid location which already has a path from current location
        assertEquals(this.gameState.getGameLocations().get("cabin"), this.getPlayer().getCurrentLocation(), "Player not in cabin");
        response = this.gameController.executeCommand("frodo: testproducelocation-pathalreadyexists axe");
        HashMap<String, Location> allPaths = this.getPlayer().getCurrentLocation().getAllPaths();
        assertTrue(allPaths.containsKey("forest") && allPaths.containsKey("cellar"), "Cabin does not have paths to both forest and cellar");
        assertEquals(2, allPaths.size(), "Cabin has more paths than just to forest and cellar");

        // Current location itself
        this.gameController.executeCommand("frodo: goto forest");
        assertEquals(this.gameState.getGameLocations().get("forest"), this.getPlayer().getCurrentLocation(), "Player not in forest");
        response = this.gameController.executeCommand("frodo: testproducelocation-pathalreadyexists axe");
        allPaths = this.getPlayer().getCurrentLocation().getAllPaths();
        assertTrue(allPaths.containsKey("cabin") && allPaths.containsKey("riverbank"), "Forest does not have paths to both cabin and riverbank");
        assertEquals(2, allPaths.size(), "Forest has more paths than just to cabin and riverbank");

    }

    @Test
    void testFindTriggers() {
        // Test with valid trigger e.g. open, unlock, cut
        String failureMessage;
        failureMessage = "Failed to find valid trigger";
        try {
            assertTrue(this.gameController.findTriggers("open trapdoor").contains("open"), failureMessage);
            assertTrue(this.gameController.findTriggers("unlock trapdoor").contains("unlock"), failureMessage);
            assertTrue(this.gameController.findTriggers("drink the violently-purple potion").contains("drink"), failureMessage);
            assertTrue(this.gameController.findTriggers("pick a fight with the angry elf").contains("fight"), failureMessage);
        } catch (GameException exception) {
            fail(exception.getMessage());
        }
        // Test with/without spaces e.g. cutdown' and 'cut down' all work but 'cut tree down' doesnt
        failureMessage = "Failed to find valid trigger with spaces";
        try {
            assertTrue(this.gameController.findTriggers("cutdown the tree").contains("cut down"), failureMessage);
            assertTrue(this.gameController.findTriggers("cut the tree").contains("cut"), failureMessage);
            assertTrue(this.gameController.findTriggers("cut down the tree").contains("cut down"), failureMessage);
        } catch (GameException exception) {
            fail(exception.getMessage());
        }

        // Test with invalid trigger e.g. break trapdoor
        failureMessage = "Erroneously found invalid trigger";
        assertThrows(invalidActionException.class, ()-> this.gameController.findTriggers("smash trapdoor").contains("cut down"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findTriggers("break tree").contains("cut"), failureMessage);
        assertThrows(invalidActionException.class, ()->this.gameController.findTriggers("fly to the forest").contains("cut down"), failureMessage);

        // Test case insensitivity
        failureMessage = "Failed on case-insensitivity";
        HashSet<String> trueResponse;
        try {
            trueResponse = this.gameController.findTriggers("open trapdoor");
            assertEquals(trueResponse, this.gameController.findTriggers("Open the Trapdoor"), failureMessage);
            assertEquals(trueResponse, this.gameController.findTriggers("OPEN THE TRAPDOOR"), failureMessage);
            assertEquals(trueResponse, this.gameController.findTriggers("OpEn TrApDoOr"), failureMessage);
       } catch (GameException exception) {
            fail(exception.getMessage());
        }
    }


    @Test
    void testFindSubjects() {
        // Test with valid subjects e.g. trapdoor, trapdoor and key
        String failureMessage;
        failureMessage = "Failed to find valid subjects";
        try {
            assertTrue(this.gameController.findSubjects("open trapdoor").contains("trapdoor"), failureMessage);
            assertTrue(this.gameController.findSubjects("unlock trapdoor").contains("trapdoor"), failureMessage);
            assertTrue(this.gameController.findSubjects("cut down tree").contains("tree"), failureMessage);
            assertTrue(this.gameController.findSubjects("pay elf coin").contains("elf") &&
                    this.gameController.findSubjects("pay elf coin").contains("coin"), failureMessage);
            assertTrue(this.gameController.findSubjects("bridge river with log").contains("river") &&
                    this.gameController.findSubjects("bridge river with log").contains("log"), failureMessage);
            assertTrue(this.gameController.findSubjects("dig with shovel").contains("shovel") &&
                    !this.gameController.findSubjects("dig with shovel").contains("ground"), failureMessage);

        } catch (GameException exception) {
            fail(exception.getMessage());
        }

        // Test case insensitivity
        failureMessage = "Failed on case-insensitivity";
        HashSet<String> trueResponse;
        try {
            trueResponse = this.gameController.findSubjects("open trapdoor");
            assertEquals(trueResponse, this.gameController.findSubjects("Open the Trapdoor"), failureMessage);
            assertEquals(trueResponse, this.gameController.findSubjects("OPEN THE TRAPDOOR"), failureMessage);
            assertEquals(trueResponse, this.gameController.findSubjects("OpEn TrApDoOr"), failureMessage);
        } catch (GameException exception) {
            fail(exception.getMessage());
        }

        // Test with no valid subjects e.g. open
        failureMessage = "Erroneously found invalid subjects";
        assertThrows(invalidActionException.class, ()-> this.gameController.findSubjects("open"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findSubjects("unlock door"), failureMessage);
        assertThrows(invalidActionException.class, ()->this.gameController.findSubjects("cut down wood"), failureMessage);

    }

    @Test
    void testFindMatchingActions() {
        String failureMessage;
        GameAction trueAction;
        HashSet<GameAction> trueActionAlt;
        // Valid matching action e.g. unlock trapdoor
        failureMessage = "Failed to find valid subjects";
        try {
            trueAction = this.gameState.getGameActions().get("open").iterator().next();
            assertEquals(trueAction, this.gameController.findMatchingAction("open trapdoor"));
            assertEquals(trueAction, this.gameController.findMatchingAction("insert the key and unlock the trapdoor"));
            trueAction = this.gameState.getGameActions().get("drink").iterator().next();
            assertEquals(trueAction, this.gameController.findMatchingAction("gingerly drink the violently-purple potion"));
            assertEquals(trueAction, this.gameController.findMatchingAction("drink potion"));
            trueActionAlt = this.gameState.getGameActions().get("fight");
            assertTrue(trueActionAlt.contains(this.gameController.findMatchingAction("fight elf")));
            assertTrue(trueActionAlt.contains(this.gameController.findMatchingAction("attack elf")));
            assertTrue(trueActionAlt.contains(this.gameController.findMatchingAction("fight monster")));
            assertTrue(trueActionAlt.contains(this.gameController.findMatchingAction("attack monster")));

        } catch (GameException exception) {
            fail(exception.getMessage());
        }

        // Valid matching action with space
        failureMessage = "Failed to find valid matching action with spaces (cutdown, cut down, cut)";
        //trueAction = this.gameState.getGameActions().get("chop").iterator().next();
        String narrationMessage =  "You cut down the tree with the axe";
        try {
            assertEquals(narrationMessage, this.gameController.findMatchingAction("cutdown the tree").getNarration());
            assertEquals(narrationMessage, this.gameController.findMatchingAction("cut down the tree").getNarration());
            assertEquals(narrationMessage, this.gameController.findMatchingAction("cut the tree").getNarration());
            assertEquals(narrationMessage, this.gameController.findMatchingAction("chop the tree").getNarration());
            assertEquals(narrationMessage, this.gameController.findMatchingAction("chop the tree down").getNarration());
            assertEquals(narrationMessage, this.gameController.findMatchingAction("cut the tree down").getNarration());
        } catch (GameException exception) {
            fail(exception.getMessage());
        }

        // Invalid trigger e.g. break trapdoor -> warning
        failureMessage = "Erroneously found actions from command with invalid triggers";
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("smash trapdoor"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("gulp potion"), failureMessage);
        assertThrows(invalidActionException.class, ()->this.gameController.findMatchingAction("break tree"), failureMessage);

        // Invalid subject e.g. unlock door -> warning
        failureMessage = "Erroneously found actions from command with invalid subjects";
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("open door"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("drink drink"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("bridge stream"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("cut down forest"), failureMessage);

        // No subject e.g. unlock -> warning
        failureMessage = "Erroneously found actions from command with no subjects";
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("open"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("drink"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("bridge"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("cut down"), failureMessage);

        // Extraneous subject e.g. unlock trapdoor tree -> warning
        failureMessage = "Erroneously found actions from command with extraneous subjects";
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("open trapdoor with axe"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("open trapdoor with key and axe"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("cut down tree with axe and potion"), failureMessage);
        
        // >1 trigger e.g. unlock trapdoor and chop tree -> warning
        failureMessage = "Erroneously found actions from command with more than one trigger (composite commands)";

        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("open trapdoor and cut down tree"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("open trapdoor and drink potion"), failureMessage);
        assertThrows(invalidActionException.class, ()-> this.gameController.findMatchingAction("bridge river and fight elf"), failureMessage);

        // Caseinsensitivity e.g. Unlock Trapdoor
        failureMessage = "Failed on case-insensitivity";
        try {
            trueAction = this.gameController.findMatchingAction("open trapdoor");
            assertEquals(trueAction, this.gameController.findMatchingAction("Open the Trapdoor"), failureMessage);
            assertEquals(trueAction, this.gameController.findMatchingAction("OPEN THE TRAPDOOR"), failureMessage);
            assertEquals(trueAction, this.gameController.findMatchingAction("OpEn TrApDoOr"), failureMessage);
        } catch (GameException exception) {
            fail(exception.getMessage());
        }
    }

    @Test
    void testIsCompositeCommand() {
        String failureMessage;
        String response;
        String command;

        // Test that the method throws a compositeCommandException for composite commands
        assertThrows(compositeCommandException.class, ()-> this.gameController.isCompositeCommand("frodo: open trapdoor and look"));
        assertThrows(compositeCommandException.class, ()-> this.gameController.isCompositeCommand("frodo: get axe and open trapdoor"));

        // Test that it does NOT throw a compositeCommandException for valid commands
        try {
            this.gameController.isCompositeCommand("frodo: open trapdoor");
            this.gameController.isCompositeCommand("frodo: look");
            this.gameController.isCompositeCommand("frodo: Using the Brass Key, open the Trapdoor to the cellar.");
        } catch (GameException exception) {
            fail(new StringBuilder("Valid command threw exception. Error message: ").append(exception.getMessage()).toString());
        }
    }

    @Test
    void testIsPlayerInCommand() {
        String failureMessage;
        String response;
        String command;

        // Test that the method throws a noPlayerNameInCommandException for invalid commands
        assertThrows(noPlayerNameInCommandException.class, ()-> this.gameController.isPlayerInCommand("look"));
        assertThrows(noPlayerNameInCommandException.class, ()-> this.gameController.isPlayerInCommand("open trapdoor"));

        // Test that the method throws an invalidPlayerNameException for invalid commands
        assertThrows(invalidPlayerNameException.class, ()-> this.gameController.isPlayerInCommand("frodo2: inventory"));
        assertThrows(invalidPlayerNameException.class, ()-> this.gameController.isPlayerInCommand("frodo!: open trapdoor"));

        // What about if the semi-colon is in a weird place?
        try {
            this.gameController.isPlayerInCommand("look: inventory");
            this.gameController.isPlayerInCommand("with an axe: chop the tree");
        } catch (GameException exception) {
            fail(new StringBuilder("Valid command threw exception. Error message: ").append(exception.getMessage()).toString());
        }

        // Test that it does NOT throw a GameException for valid commands
        try {
            this.gameController.isPlayerInCommand("frodo: open trapdoor");
            this.gameController.isPlayerInCommand("frodo: look");
            this.gameController.isPlayerInCommand("frodo: Using the Brass Key, open the Trapdoor to the cellar.");
        } catch (GameException exception) {
            fail(new StringBuilder("Valid command threw exception. Error message: ").append(exception.getMessage()).toString());
        }
    }
}
