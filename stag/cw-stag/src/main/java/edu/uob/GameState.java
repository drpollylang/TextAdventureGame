package edu.uob;

import com.alexmerz.graphviz.Parser;
import com.alexmerz.graphviz.objects.Graph;
import com.alexmerz.graphviz.objects.Node;
import com.alexmerz.graphviz.objects.Edge;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.FileReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import edu.uob.GameException.*;

public class GameState {
    // Stores the state of the game: all entities and actions
    private HashMap<String, Location> gameLocations;
    private HashMap<String, GameEntity> gameEntities;
    private HashMap<String, HashSet<GameAction>> gameActions;
    private Location startingLocation;
    private String entitiesFileName;
    private String actionsFileName;

    public GameState(String entitiesFileName, String actionsFileName) {
        this.entitiesFileName = entitiesFileName;
        this.actionsFileName = actionsFileName;
        this.gameLocations = new HashMap<>();
        this.gameEntities = new HashMap<>();
        this.gameActions = new HashMap<>();
    }

    public void initialiseGame() throws GameException {
        // Read in entitiesFile, parse, and initialise entity objects within file.
        this.readEntitiesFile(entitiesFileName);
        // Read in actionsFile, parse, and initialise actions objects within file.
        this.readActionsFile(actionsFileName);
    }

    private void readActionsFile(String actionsFileName) throws GameException {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document document = builder.parse(actionsFileName);
            Element root = document.getDocumentElement();
            NodeList actions = root.getChildNodes();
            // Get the first action (only the odd items are actually actions - 1, 3, 5 etc.)
            for (int i = 1; i < actions.getLength(); i = i+2) {
                this.addAction((Element) actions.item(i));
            }
        } catch (Exception exception) {
            throw new readingFileException(actionsFileName + exception.getMessage());
        }
    }

    private void addAction(Element action) {
        GameAction newAction = new GameAction();
        // Get the trigger, subject, consumed/produced and narration of action
        newAction.setActionParameters(action);
        // Add each action to the actionSet (hashset of actions where keys are triggers)
        HashSet<String> actionTriggers = new HashSet<>(newAction.getTriggers());
        for (String actionTrigger : actionTriggers) {
            HashSet<GameAction> actionSet;
            if (this.isTriggerValid(actionTrigger)) {
                actionSet = this.gameActions.get(actionTrigger);
            } else {
                actionSet = new HashSet<>();
            }
            actionSet.add(newAction);
            this.gameActions.put(actionTrigger, actionSet);
        }
    }

    public void readEntitiesFile(String entitiesFileName) throws GameException {
        try {
            Parser parser = new Parser();
            FileReader reader = new FileReader(entitiesFileName);
            parser.parse(reader);
            Graph wholeDocument = parser.getGraphs().get(0);
            HashMap<String, Graph> entitiesFileSections = new HashMap<>();
            entitiesFileSections.put("locations", wholeDocument.getSubgraphs().get(0));
            entitiesFileSections.put("paths", wholeDocument.getSubgraphs().get(1));
            // First Subgraph contains locations - create a hashmap
            this.addLocations(entitiesFileSections.get("locations"));
            this.addStartingLocation(entitiesFileSections.get("locations"));
            // Second Subgraph contains paths - create a hashmap
            this.addPaths(entitiesFileSections.get("paths"));
            this.addAllEntities();
        } catch (Exception exception) {
            throw new readingFileException(entitiesFileName);
        }
    }

    private void addAllEntities() {
        for (Location location : this.gameLocations.values()) {
            this.gameEntities.put(location.getName(), location);
            HashMap<String, GameEntity> allLocationEntities = location.getAllEntities();
            for (GameEntity locationEntity: allLocationEntities.values()) {
                this.gameEntities.put(locationEntity.getName(), locationEntity);
            }
        }
    }

    private void addLocations(Graph locationSection) {
        // For each location in graph, create a new Location object in GameState
        for (Graph location : locationSection.getSubgraphs()) {
            this.createLocation(location);
        }
    }

    private void createLocation(Graph location) {
        String locationName = location.getNodes(false).get(0).getId().getId();
        String locationDescription = location.getNodes(false).get(0).getAttribute("description");
        // Add subgraphs of location (entities within it) to new Location object
        Location newLocation = new Location(locationName, locationDescription);
        this.addEntities(location, newLocation, "artefacts");
        this.addEntities(location, newLocation, "characters");
        this.addEntities(location, newLocation, "furniture");
        // If location not already in game, add it to set of locations
        if (!this.isLocationInGame(locationName)) {
            gameLocations.put(locationName, newLocation);
        }
    }

    private void addStartingLocation(Graph locationSection) {
        // Starting location is first one in the locations graph
        String firstLocationName = locationSection.getSubgraphs().get(0).getNodes(false)
                .get(0).getId().getId();
        this.startingLocation = this.gameLocations.get(firstLocationName);
    }

    // Utility function - extracts all entities (subgraphs) from a location graph
    private HashMap<String, String> findEntitiesInLocation(Graph locationGraph, String entityType) {
        HashMap<String, String> entitiesInLocation = new HashMap<>();
        for (Graph entityGraph : locationGraph.getSubgraphs()) {
            if (entityGraph.getId().getId().equals(entityType)) {
                for (Node entity : entityGraph.getNodes(false)) {
                    String entityId = entity.getId().getId();
                    String entityDescription = entity.getAttribute("description");
                    entitiesInLocation.put(entityId, entityDescription);
                }
            }
        }
        return entitiesInLocation;
    }

    private void addEntities(Graph location, Location locationEntity, String entityType) {
        HashMap<String, String> entityInLocation = this.findEntitiesInLocation(location, entityType);
        for (String entityName : entityInLocation.keySet()) {
            GameEntity newEntity;
            switch (entityType) {
                case "artefacts":
                    newEntity = new Artefact(entityName, entityInLocation.get(entityName));
                    break;
                case "characters":
                    newEntity = new Character(entityName, entityInLocation.get(entityName));
                    break;
                case "furniture":
                    newEntity = new Furniture(entityName, entityInLocation.get(entityName));
                    break;
                default:
                    newEntity = null;
            };
            locationEntity.addEntity(newEntity);
        }
    }

    private void addPaths(Graph pathsSection) throws GameException {
        // HashMap key is 'from' location, value is 'to' location
        HashMap<String, String> paths = new HashMap<>();
        for (Edge path : pathsSection.getEdges()) {
            String fromLocation = path.getSource().getNode().getId().getId();
            String toLocation = path.getTarget().getNode().getId().getId();
            paths.put(fromLocation, toLocation);
            // Add path to the 'from' Location object in the gameLocations HashMap
            this.addPath(fromLocation, toLocation);
        }
    }

    private void addPath(String fromLocation, String toLocation) throws GameException {
        if (this.isLocationInGame(fromLocation) && this.isLocationInGame(toLocation)) {
            Location fromLocationEntity = this.gameLocations.get(fromLocation);
            Location toLocationEntity = this.gameLocations.get(toLocation);
            fromLocationEntity.addPath(toLocationEntity);
            this.gameLocations.put(fromLocation, fromLocationEntity);
        } else {
            throw new GameException(new StringBuilder("Error initialising entities: ")
                    .append("Locations in the path are not defined in the locations subgraph").toString());
        }
    }

    // Is the given trigger in the HashSet gameActions? 
    // I.e. is it a valid trigger for an action?
    public boolean isTriggerValid(String trigger) {
        return this.gameActions.containsKey(trigger.toLowerCase());
    }

    // Returns a boolean indicating whether the location currently exists in the game
    public boolean isLocationInGame(String locationName) {
        return this.gameLocations.containsKey(locationName.toLowerCase());
    }
    
    // Returns a boolean indicating whether the entity currently exists in the game
    public boolean isEntityInGame(String entityName) {
        return this.gameEntities.containsKey(entityName.toLowerCase());
    }

    // Game state getters
    public HashMap<String, Location> getGameLocations() {
        return this.gameLocations;
    }

    public HashMap<String, GameEntity> getGameEntities() {
        return this.gameEntities;
    }

    public HashMap<String, HashSet<GameAction>> getGameActions() {
        return gameActions;
    }

    public Location getStartingLocation() {
        return this.startingLocation;
    }

    // Searches all locations within the gameState to find (and return) 
    // the given item's location
    public Location findItemLocation(String itemName) {
        for (Location location : this.gameLocations.values()) {
            if (location.searchForEntity(itemName.toLowerCase())) return location;
        }
        return null; // if item not found in any location, returns null
    }

    public void addPlayer(String playerName) throws GameException {
        // Check playerName is valid
        if (this.isPlayerNameInvalid(playerName)) {
            throw new invalidPlayerNameException();
        }
        Player newPlayer = new Player(playerName, new StringBuilder("Player ")
                .append(playerName).toString());
        newPlayer.setCurrentLocation(this.startingLocation);
        this.gameEntities.put(playerName, newPlayer);
    }


    protected boolean isPlayerNameInvalid(String playerName) {
        // Check if player name contains any invalid characters
        Pattern regex = Pattern.compile("[^a-zA-Z\\s'-]");
        Matcher matcher = regex.matcher(playerName);
        return matcher.find();
    }

    public boolean isPlayerInGame(String playerName) {
        return this.gameEntities.containsKey(playerName) && 
            this.gameEntities.get(playerName) instanceof Player;
    }

    public Player getPlayer(String playerName) throws GameException {
        if (this.isPlayerInGame(playerName)) {
            return (Player) this.gameEntities.get(playerName);
        }
        // If player does not exist, throw warning message back
        throw new playerDoesNotExistException(playerName);
    }
}