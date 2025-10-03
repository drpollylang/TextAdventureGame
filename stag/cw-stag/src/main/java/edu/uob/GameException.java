package edu.uob;

import java.io.Serial;

public class GameException extends Exception {

    @Serial
    private static final long serialVersionUID = -11L;

    public GameException(String message) {
        super(message);
    }

    public static class playerDiedMessage extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public playerDiedMessage() {
            super("You died and lost all of your items, you must return to the start of the game.");
        }
    }

    public static class entityUnavailableException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public entityUnavailableException(String itemName) {
            super(new StringBuilder("You do not have access to ").append(itemName)
                    .toString());
        }
    }

    public static class invalidActionException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public invalidActionException() {
            super("The input command does not match any available action.");
        }
    }

    public static class ambiguousCommandException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public ambiguousCommandException() {
            super(new StringBuilder("Command is ambiguous (there is more than one action possible). ")
                    .append("Which one do you want to perform?").toString());
        }
    }

    public static class compositeCommandException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public compositeCommandException() {
            super("Only one action can be performed at a time. Which one do you want to perform?");
        }
    }

    public static class getItemNotArtefactException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public getItemNotArtefactException(String itemName) {
            super(new StringBuilder("You cannot pick up ").append(itemName).toString());
        }
    }

    public static class dropItemNotInInventoryException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public dropItemNotInInventoryException(String itemName) {
            super(new StringBuilder(itemName).append(" is not in the inventory and so cannot be dropped.")
                    .toString());
        }
    }

    public static class itemNotInLocationException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public itemNotInLocationException(String itemName, String locationName) {
            super(new StringBuilder(itemName).append(" is not in ")
                    .append(locationName).toString());
        }
    }

    public static class pathNotAvailableException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public pathNotAvailableException(String fromLocation, String toLocation) {
            super(new StringBuilder("There is no path from ").append(fromLocation)
                    .append(" to ").append(toLocation).toString());
        }
    }

    public static class entityDoesNotExistException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public entityDoesNotExistException(String entityName) {
            super(new StringBuilder(entityName).append(" does not exist in the game.")
                    .toString());
        }
    }

    public static class readingFileException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public readingFileException(String fileName) {
            super(new StringBuilder("There was a problem reading and parsing the ")
                    .append(fileName).append(" file.").toString());
        }
    }

    public static class invalidPlayerNameException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public invalidPlayerNameException() {
            super(new StringBuilder("Invalid player name. Player names may consist of uppercase and ")
                    .append("lowercase letters, spaces, apostrophes, and hyphens. ")
                    .append("No other characters are allowed. ")
                    .append("Please choose a different username").toString());
        }
    }

    public static class noPlayerNameInCommandException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public noPlayerNameInCommandException() {
            super(new StringBuilder("Your command did not include a username. ")
                    .append("Please use the following format: [your-username]: [your-command].")
                    .toString());
        }
    }

    public static class playerDoesNotExistException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public playerDoesNotExistException(String playerName) {
            super(new StringBuilder("Player ").append(playerName)
                    .append(" does not exist in the game.").toString());
        }
    }

    public static class noEntityInCommandException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public noEntityInCommandException() {
            super("No valid entity was specified. Which entity do you want to select?");
        }
    }

    public static class entityInCommandException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public entityInCommandException() {
            super("Invalid command. This command must not contain any entities.");
        }
    }

    public static class multipleCommandTriggersException extends GameException {
        @Serial
        private static final long serialVersionUID = -11L;
        public multipleCommandTriggersException() {
            super("Invalid command. Multiple trigger words in the command.");
        }
    }
}