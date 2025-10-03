package edu.uob;

import edu.uob.GameException.*;
import java.util.HashMap;

public class Inventory {
    private HashMap<String, GameEntity> inventoryItems;

    public Inventory() {
        this.inventoryItems = new HashMap<>();
    }

    public HashMap<String, GameEntity> getInventoryItems() {
        return this.inventoryItems;
    }

    public void addInventoryItem(GameEntity gameEntity) throws GameException {
        // If gameEntity is an Artefact, add it to inventory. If not, cannot be
        // added to inventory, so throw error (warning)
        if (gameEntity instanceof Artefact) {
            this.inventoryItems.put(gameEntity.getName(), gameEntity);
        }
        else throw new getItemNotArtefactException(gameEntity.getName());
    }

    public void removeInventoryItem(GameEntity gameEntity) throws GameException {
        // If gameEntity is in inventory, remove it. If not, cannot be
        // removed from inventory, so throw error (warning)
        if (this.inventoryItems.containsKey(gameEntity.getName()))  {
            this.inventoryItems.remove(gameEntity.getName());
        } else throw new dropItemNotInInventoryException(gameEntity.getName());
    }

    public boolean searchInventory(String itemName) {
        // Is item in inventory?
        return this.inventoryItems.containsKey(itemName);
    }
}
