package edu.uob;

import java.util.HashMap;
import java.util.HashSet;
import edu.uob.GameException.*;

public class Player extends Character {
    protected Inventory inventory; // for testing
    private Location currentLocation;
    private Integer health;
    private final Integer maxHealth = 3;

    public Player(String name, String description) {
        super(name, description);
        this.inventory = new Inventory();
        this.health = this.maxHealth;
    }

    public void setCurrentLocation(Location currentLocation) throws GameException {
        // If the player is currently in a location, check there is an accessible path 
        // from current location to new location and, if so, remove it from this location
        if (this.currentLocation != null) {
            // If no path from current location to given location, throw exception 
            // and maintain present location
            if (!this.currentLocation.searchForPath(currentLocation.getName())) {
                throw new pathNotAvailableException(this.currentLocation.getName(), currentLocation.getName());
            }
            this.currentLocation.removeCharacter(this.getName());
        }
        // Reset current location to new location
        this.currentLocation = currentLocation;
        // Add player to the characters in the new location
        this.currentLocation.addCharacter(this);
    }

    public Location getCurrentLocation() {
        return this.currentLocation;
    }

    public boolean isItemAvailable(String itemName) {
        // An entity is available to the Player if it is either in their inventory
        // or in the current location. Or, if it IS a location, it must be the
        // current location
        if (this.currentLocation.getName().equals(itemName)) return true;
        if (this.inventory.searchInventory(itemName)) return true;
        return this.currentLocation.searchForEntity(itemName);
    }

    public boolean searchInventory(String itemName) {
        return this.inventory.searchInventory(itemName);
    }

    public HashMap<String, GameEntity> getInventory() {
        return this.inventory.getInventoryItems();
    }

    public void getItem(GameEntity gameEntity) throws GameException {
        // Only artefacts can be picked up
        if (!(gameEntity instanceof Artefact)) {
            throw new GameException.getItemNotArtefactException(gameEntity.getName());
        }
        // Only artefacts in the current location can be picked up
        if (!(this.currentLocation.searchForEntity(gameEntity.getName()))) {
            throw new itemNotInLocationException(gameEntity.getName(), this.currentLocation.getName());
        }
        this.inventory.addInventoryItem(gameEntity);
        this.currentLocation.removeEntity(gameEntity);
    }

    public void removeItem(GameEntity gameEntity, boolean dropItem) throws GameException {
        // Only items in the inventory can be dropped
        if (!(this.searchInventory(gameEntity.getName()))) {
            throw new GameException.dropItemNotInInventoryException(gameEntity.getName());
        }
        this.inventory.removeInventoryItem(gameEntity);
        // If argument dropItem set to true, add item to current location. If not, don't
        if (dropItem) this.currentLocation.addEntity(gameEntity);
    }

    public void dropAllItems() throws GameException{
        HashSet<GameEntity> inventoryItems = new HashSet<>(this.getInventory().values());
        for (GameEntity gameEntity : inventoryItems) {
            this.inventory.removeInventoryItem(gameEntity);
            this.currentLocation.addEntity(gameEntity);
        }
    }

    public void increaseHealth() {
        // Health cannot increase above 3
        if (this.health < this.maxHealth) {
            this.health++;
        }
    }

    public void decreaseHealth() {
        // Health cannot decrease below zero
        if (this.health > 0) {
            this.health--;
        }
    }

    public void restoreHealth() {
        // Restore health to the maximum
        if (this.health == 0) {
            this.health = this.maxHealth;
        }
    }

    public Integer getHealth() {
        return this.health;
    }
}