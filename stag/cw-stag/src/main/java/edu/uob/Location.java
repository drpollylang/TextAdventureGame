package edu.uob;
import java.util.*;
import edu.uob.GameException.*;

public class Location extends GameEntity {
    HashMap<String, Artefact> artefacts; // ...or Map with HashMap implementation?
    HashMap<String, Character> characters;
    HashMap<String, Furniture> furniture;
    HashMap<String, Location> paths;

    public Location(String name, String description) {
        super(name, description);
        this.artefacts = new HashMap<>();
        this.characters = new HashMap<>();
        this.furniture = new HashMap<>();
        this.paths = new HashMap<>();
    }

    public Location getPath(String locationName) {
        return this.paths.get(locationName);
    }

    public void addArtefact(Artefact artefact) {
        this.artefacts.put(artefact.getName(), artefact);
    }

    public void addCharacter(Character character) {
        this.characters.put(character.getName(), character);
    }

    public void addFurniture(Furniture furniture) {
        this.furniture.put(furniture.getName(), furniture);
    }

    public void addPath(Location toLocation) {
        // Forbid adding path to this location itself (e.g. cabin->cabin). Doesn't error,
        // just does nothing
        if (!toLocation.getName().equals(this.getName())) {
            this.paths.put(toLocation.getName(), toLocation);
        }
    }

    public void removeArtefact(String artefactName) {
        this.artefacts.remove(artefactName);
    }

    public void removeCharacter(String characterName) {
        this.characters.remove(characterName);
    }

    public void removeFurniture(String furnitureName) {
        this.furniture.remove(furnitureName);
    }

    public void addEntity(GameEntity gameEntity) {
        if (gameEntity instanceof Location) {
            this.addPath((Location) gameEntity);
        }
        else if (gameEntity instanceof Artefact) {
            this.addArtefact((Artefact) gameEntity);
        }
        else if (gameEntity instanceof Character) {
            this.addCharacter((Character) gameEntity);
        }
        else if (gameEntity instanceof Furniture) {
            this.addFurniture((Furniture) gameEntity);
        }
    }

    public void removeEntity(GameEntity gameEntity) throws GameException {
        if (!this.searchForEntity(gameEntity.getName())) {
            throw new GameException.itemNotInLocationException(gameEntity.getName(), this.getName());
        }
        if (gameEntity instanceof Location) {
            this.removePath((Location) gameEntity);
        }
        else if (gameEntity instanceof Artefact) {
            this.removeArtefact(gameEntity.getName());
        }
        else if (gameEntity instanceof Character) {
            this.removeCharacter(gameEntity.getName());
        }
        else if (gameEntity instanceof Furniture) {
            this.removeFurniture(gameEntity.getName());
        }
    }

    public void removePath(Location toLocation) {
        this.paths.remove(toLocation.getName());
    }

    public boolean searchForEntity(String entityName) {
        if (this.artefacts.containsKey(entityName)) return true;
        if (this.characters.containsKey(entityName)) return true;
        if (this.furniture.containsKey(entityName)) return true;
        return this.paths.containsKey(entityName);
    }

    public GameEntity getEntity(String entityName) throws GameException {
        if (this.artefacts.containsKey(entityName)) return this.artefacts.get(entityName);
        else if (this.characters.containsKey(entityName)) return this.characters.get(entityName);
        else if (this.furniture.containsKey(entityName)) return this.furniture.get(entityName);
        else if (this.paths.containsKey(entityName)) return this.getPath(entityName);
        else throw new itemNotInLocationException(entityName, this.getName());
    }

    public boolean searchForPath(String toLocationName) {
        return this.paths.containsKey(toLocationName);
    }

    // Returns a HashMap containing all of the Entities in the Location (not including paths)
    public HashMap<String, GameEntity> getAllEntities() {
        HashMap<String, GameEntity> entities = new HashMap<>();
        for (String artefactName : this.artefacts.keySet()) {
            entities.put(artefactName, this.artefacts.get(artefactName));
        }
        for (String characterName : this.characters.keySet()) {
            entities.put(characterName, this.characters.get(characterName));
        }
        for (String furnitureName : this.furniture.keySet()) {
            entities.put(furnitureName, this.furniture.get(furnitureName));
        }
        return entities;
    }

    public HashMap<String, Location> getAllPaths() {
        return this.paths;
    }
}
