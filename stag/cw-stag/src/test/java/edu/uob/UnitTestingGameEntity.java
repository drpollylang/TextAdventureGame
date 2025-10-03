package edu.uob;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


// GameEntity super-class includes the following sub-classes: Artefact, Furniture, Location, Character
// and Player (sub-class of Character).
// This unit testing class tests all of the above class' methods, except Player, which is tested separately
// in the UnitTestingPlayerInventory class, and Location, which is tested in the UnitTestingLocation class.
public class UnitTestingGameEntity extends UnitTesting {

    @Test
    void testGetName() {
        // Test it works on an Artefact, Character, Furniture and Location
        String entityName = gameState.getGameEntities().get("axe").getName();
        assertEquals("axe", entityName);
        entityName = gameState.getGameEntities().get("tree").getName();
        assertEquals("tree", entityName);
        entityName = gameState.getGameEntities().get("elf").getName();
        assertEquals("elf", entityName);
        entityName = gameState.getGameEntities().get("forest").getName();
        assertEquals("forest", entityName);
    }

    @Test
    void testGetDescription() {
        // Test it works on an Artefact, Character, Furniture and Location
        String entityDescription = gameState.getGameEntities().get("axe").getDescription();
        assertEquals("A razor sharp axe", entityDescription);
        entityDescription = gameState.getGameEntities().get("tree").getDescription();
        assertEquals("A tall pine tree", entityDescription);
        entityDescription = gameState.getGameEntities().get("elf").getDescription();
        assertEquals("An angry looking Elf", entityDescription);
        entityDescription = gameState.getGameEntities().get("forest").getDescription();
        assertEquals("A deep dark forest", entityDescription);
    }
}


