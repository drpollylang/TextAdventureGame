# Simple Text Adventure Game

A game engine with a server and client that uses input action and entity files (in `.dot` and `.xml` format respectively) to serve a simple text adventure game that can handle multiple players. 

By writing your own actions and entities files (see `stag/cw-stag/config/` for examples), you can create and play any text adventure game you can imagine! (See later for the game rules).


##### Demo
<img src="https://github.com/drpollylang/TextAdventureGame/blob/main/assets/demos/stag-basic-example.gif" alt="Loading gif, please wait..." style="height:55vh;">


# Installation and Setup

Ensure that you have JDK installed and the JAVA_HOME and PATH environment variables correctly set (see the README in my [OXO: Noughts and Crosses repo]() for detailed instructions).

If using VS code, ensure that the `Java` and `Maven for Java` extensions are installed.

Clone the repo using:

```
git clone https://github.com/drpollylang/TextAdventureGame.git
```

## Opening a connection to the server

First, get the server running on port 8888. In a terminal, move into the `stag/cw-stag` directory, then run the following:

```
./mvnw exec:java@server
```

Open a new terminal (*do not close the first one!*) and run the client by typing the following onto the command line, replacing `your-username` with the username you wish to use:

```
./mvnw exec:java@client -Dexec.args="your-username"
```

You will see a prompt starting with `your-username:>`. Type your commands at this prompt.


# Usage

The content and commands of the text adventure game will vary based on the .dot and .xml entities and actions files loaded into the game engine (some examples are stored in the `config/` directory). 

Upon server start up, the game state is loaded in from the *original* config files (arguments) and the state from previous games is not preserved. However, while the server is running, game state is preserved, even if multiple players are playing the game (see the section on Multiple Players for detail).

## Entities

There are four categories of entity in the game, which are specified in the entities `.dot` file:
- Characters (including the player)
- Furniture
- Artefacts
- Locations

Locations' attributes include:
- Paths to other locations (note: it is possible for paths to be one-way !)
- Characters that are currently at a location
- Artefacts that are currently present in a location
- Furniture that belongs within a particular location

## Actions

The actions available to the player are specified in the actions `.xml` file. Each action has the following elements:
- One or more possible trigger phrases (ANY of which can be used to initiate the action)
- One or more subject entities that are acted upon (ALL of which need to be "available" to perform the action)
- An optional set of consumed entities that are all removed ("eaten up") by the action
- An optional set of produced entities that are all created ("generated") by the action
- A narration that provides a human-readable explanation of what happened when the action is performed

An object is available if it is:
- in the player's inventory
- in the room/location where the action is being performed

Actions include:
- Built in commands
- Custom commands defined in the actions config file
  - Read in from XML config file using JAXP - test script provides an example of this
  - Assume all action files are in valid format (error chekcing on files unecessary) 

Upon receiving an action command, the server attempts to find an appropriate matching action. The action is only valid if ALL subject entities (as specified in the actions file) are available to the player.

Entities that are consumed by an action are effectively removed from the game (moved to the storeroom) and cannot be returned. Entities that are produced by an action are moved from their current location (which may be the storeroom) to the location in which the action was triggered. 

Locations can be used as subjects as well as being consumed and produced entities of an action (just like other entities). 
- Consumed locations however are not moved to the storeroom - instead, the path between the current location and consumed location is removed (there may still be other paths to that location in other game locations).
- For produced locations, a new (one-way) path is added from the current location to the "produced" location.

## Core Commands

The core commands central to all games are:
- `look` - prints a list of all entities (characters, furniture, locations and other players) in the player's current location
- `inventory` or `inv` - shows the player their inventory (of items they have picked up)
- `get <entity>` - player picks up the entity, adding it to their inventory and removing it from the current location. This updates the game state for all players for the duration that the server is running. Only artefacts can be picked up, *not* characters, locations or other players. Items cannot be picked up from other players' inventories
- `drop <entity>` - player drops an item from their inventory into their current location. This updates the game state for all players.
- `goto <location>` - player moves from their current location to the specified location. Players can only `goto` locations that are accessible from the current location, as described by `look`.
- `health` - shows the player's current health. Dropping to 0 health causes the player to drop their entire inventory in the current location and return to the starting location. 

Command handling is:
- Case insensitive
- Can handle decorated commands (extracting the relevant keywords), for example, "Get the razor-sharp axe dripping with the blood of many enemies" is as valid as "get axe"
- Is unaffected by word ordering
- Supports partial commands - each incoming command MUST contain a trigger phrase and at least one subject
- Extraneous entities with an incoming command (that is not in the action file) should prevent a match and return an error message to player
- Able to handle ambigous commands. If more than 1 action matches a command, no action is performed and a warning message is sent back to user (`there is more than one 'open' action possible - which one do you want to perform ?`)
- Composite commands (that involve >1 valid activity) are not supported and result in a warning message being sent to the user.


## Multiple Player

The game server supports multiple players, all existing within the game state and therefore able to see each other (with `look`) and be affected by the actions of all other players.

- Incoming command messages begin with the username of the player who issued that command
  - E.g. ` simon: open door with key`
- Valid player names can consist of uppercase and lowercase letters, spaces, apostrophes and hyphens. No other characters are valid and if they occur, a suitable error message should be returned to the user.
- When the server encounters a command from a previously unseen user, a new player is created and placed in the start location of the game
- When an incoming message is received, the command is applied to the correct player.
  - To achieve this, some elements of the game state are maintained separately for each individual player. For example, each player may be in a different location in the game and will carry their own inventory of artefacts.
- Other players are included in the description of a location when a `look` command is issued by a user.


## Player Health

- The `health` command causes the server to report back the player's current health level (as a number).
- Each player starts with the maximum health level of 3.
- Consumption of "Poisons & Potions" or interaction with beneficial or dangerous characters will increase or decrease a player's health by one point.
    - You will see in the extended actions file the use of the health keyword in the produced and consumed fields. These indicate actions which increase and decrease your health by one unit.
- Although a player's health can never increase above the maximum (i.e. 3) actions producing health are still performable but they will have no effect on the player's health level.
- When a player's health runs out (i.e. when it becomes zero) they:
  - lose all of the items in their inventory (which are dropped in the location where they ran out of health).
  - The player is then transported to the start location of the game
  - and their health level restored to full (i.e. 3).
  - A suitable message is displayed to the user: `you died and lost all of your items, you must return to the start of the game`
- The whole game state is *not* reset when one player dies (for example, previously opened location paths still exist)



