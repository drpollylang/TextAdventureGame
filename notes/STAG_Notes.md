# TODOs

## TODO 1: Entities

- Create data structures to store entities in - attributes include name (unique identifier), description, etc.
  - Entity objects should be unique in the game
- Read in the entity dot file - test class provides example of how to use the JPGD library for parsing dot files
- Use JPGD parser to parse data as a set of GraphViz objects.
- Store data in data structure(s)
  - First location that appears in entities file = starting location
  - locations subgraph is first in file, paths subgraph always appears after locations
  - storeroom - container for entities that have no initial location - if there is not one defined in file, should create one
  
Entities:
- Characters: Various creatures, animals, robots or people involved in game
- Players: A special kind of character that represents the user who is playing the game
- Locations: Rooms, environments or places that are present within the game
- Artefacts: Physical things within the game that can be collected by the player
- Furniture: Physical things that are an integral part of a location (which CANNOT be collected)

Locations' attributes include:
- Paths to other locations (note: it is possible for paths to be one-way !)
- Characters that are currently at a location
- Artefacts that are currently present in a location
- Furniture that belongs within a particular location

Locations can be used as subjects as well as being consumed and produced entities of an action (just like other entities). 
- Consumed locations however are not moved to the storeroom - instead, the path between the current location and consumed location is removed (there may still be other paths to that location in other game locations).
- For produced locations, a new (one-way) path is added from the current location to the "produced" location.


## TODO 2: Actions

Actions have the following elements:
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

Upon receiving action command -> server should attempt to find an appropriate matching action. 
- the action is only valid if ALL subject entities (as specified in the actions file) are available to the player.
- If a valid action is found, your server must undertake the relevant additions/removals (production/consumption).

When an entity is produced, it should:
- be moved from its current location in the game (which might be in the storeroom) to the location in which the action was trigged.
- The entity should NOT automatically appear in a players inventory - it might be furniture (which the player can't carry) or it might be an artefact they don't actually want to pick up !

When an entity is consumed it should:
- be removed from its current location (which could be any location within the game) and moved into the storeroom location.
- If the game writer wants to enforce co-location (i.e. that the consumed entity must be in the same location as the player) then they must include that entity as a subject of the action.


## TODO 3: Commands

`handleCommand()` must:
- receive an incoming command from a client
- process the actions that have been requested
- make changes to any game state that are required
- send a suitable response message back to the client

Command handling must also be:
- case insensitive
- handle decorated commands (extract the relevant keywords)
- be unaffected by word ordering
- support partial commands - each incoming command MUST contain a trigger phrase and at least one subject
- extraneous entities with an incoming command (not in action file) should prevent match -> return an error message to player
- handle ambigous commands - if >1 action matches a command, perform NO action and send a warning message back to user (`there is more than one 'open' action possible - which one do you want to perform ?`)
- composite commands (>1 activity) not supported ->warning message


## TODO 4: Multiple players

- Incoming command messages begin with the username of the player who issued that command
  - E.g. ` simon: open door with key`
-  Valid player names can consist of uppercase and lowercase letters, spaces, apostrophes and hyphens. No other characters are valid and if they occur, a suitable error message should be returned to the user.
-  when the server encounters a command from a previously unseen user, a new player should be created and placed in the start location of the game
-  when an incoming message is received, the command is applied to the correct player.
  -  To achieve this, you will need to maintain some elements of game state separately for each individual player. For example, each player may be in a different location in the game and will carry their own inventory of artefacts.
-  include other players in your description of a location when a look command is issued by a user.


## TODO 5: Player Health

- add a "health level" feature
- implement a new `health` built-in command (Player method?), so that the player can keep track of their current health level.
  - Upon receiving a health command from a user, the server should report back the player's current health level (as a number).
- Each player should start with the maximum health level of 3.
- Consumption of "Poisons & Potions" or interaction with beneficial or dangerous characters will increase or decrease a player's health by one point.
- You will see in the extended actions file the use of the health keyword in the produced and consumed fields. These indicate actions which increase and decrease your health by one unit.
- although a player's health can never increase above the maximum (i.e. 3) actions producing health are still performable but they will have no effect on the player's health level.
- When a player's health runs out (i.e. when it becomes zero) they should:
  - lose all of the items in their inventory (which are dropped in the location where they ran out of health).
  - The player should then be transported to the start location of the game
  - and their health level restored to full (i.e. 3).
  - You might also like to send a suitable message to the user, for example: `you died and lost all of your items, you must return to the start of the game`
- Do not reset the whole game state when one player dies (for example, previously opened location paths should still exist)


Upon server start up, game state should be loaded in from the *original* config files (arguments) NOT preserve state.

