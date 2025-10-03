package edu.uob;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

// Every action has: (1) a trigger (whose presence in a command triggers the action),
// (2) subjects (entities that must be available for the action to be executed), (3)
// consumed entities (which are removed from their current location and put in the storeroom),
// (4) produced entities (which are added to the player's inventory), and (5) narration (which
// is returned as a String to be printed to the player's console
public class GameAction
{
    private List<String> triggers;
    private List<String> subjects;
    private List<String> consumed;
    private List<String> produced;
    private String narration;

    public GameAction() {
        this.triggers = new LinkedList<>();
        this.subjects = new LinkedList<>();
        this.consumed = new LinkedList<>();
        this.produced = new LinkedList<>();
    }

    // Extract action parameters from file elements
    private List<String> getParameters(Element action, String parameter, String entity) {
        List<String> parameterList = new LinkedList<>();
        Element parameters = (Element) action.getElementsByTagName(parameter).item(0);
        NodeList parameterNodes = parameters.getElementsByTagName(entity);
        for (int i = 0; i < parameterNodes.getLength(); i++) {
            parameterList.add(parameterNodes.item(i).getTextContent());
        }
        return parameterList;
    }

    // Extract narration for an action from the file Element
    private String getNarration(Element action) {
        return action.getElementsByTagName("narration").item(0).getTextContent();
    }

    // Populate this GameAction object's attributes with the action parameters
    public void setActionParameters(Element action) {
        this.triggers = this.getParameters(action, "triggers", "keyphrase");
        this.subjects = this.getParameters(action, "subjects", "entity");
        this.consumed = this.getParameters(action, "consumed", "entity");
        this.produced = this.getParameters(action, "produced", "entity");
        this.narration = this.getNarration(action);
    }

    // Getters for all GameAction attributes
    public List<String> getSubjects() {return this.subjects; }

    public List<String> getConsumed() {
        return this.consumed;
    }

    public List<String> getProduced() {
        return this.produced;
    }

    public List<String> getTriggers() {
        return this.triggers;
    }

    public String getNarration() {
        return this.narration;
    }
}