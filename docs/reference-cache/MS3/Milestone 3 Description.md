

German University in Cairo
Media Engineering and Technology
Prof. Dr. Slim Abdennadher
Assoc. Prof. Mervat Abu-ElKheir
Dr. Ahmed Abdelfattah


CSEN 401 - Computer Programming Lab, Spring 2025
Jackaroo: A New Game Spin
Milestone 3
Deadline: 21.5.2025 @ 11:59 PM


In this milestone, you are required to implement the GUI to be able to play the game.


# 1 General Guidelines


- The effects of any action performed in the GUI should be reflected in the engine and vice versa.

- The player should be able to view all content at all times without the need to resize/minimize/maximize the window during runtime.

- The action that is currently happening in the game should always be clearly indicated in the GUI.

- Make sure to handle all exceptions and validations for any input or action performed. In case any exception implemented in the second milestone arises the player should be notified and the action should be prohibited. The turns then carry on normally.

- The game should not be stopped/ terminated for any exception thrown. However, clicking the 'X' button on the window must be able to terminate the game at any instant.

- (Optional) Try to adhere to the MVC architectural pattern to organize the codebase, enhancing maintainability and scalability:


- Model: Manages the data, logic, and rules of the application independently
of the user interface.


- View: Represents the GUI which displays game information to the player.
The view should be dynamic and reflect changes made in the model.


1




- Controller: Accepts input, converting it into commands for the model or
view. This ensures that the UI is separated from the data processing.


- You are not allowed to use Swing for the GUI, only JavaFX is allowed.

- You're free to use SceneBuilder when building the GUI.


# 2 GUI Requirements


The requirements that should be covered in the GUI are explained below.
graded based on the requirements detailed in the following checklist:

![Description](Milestone%203%20Description_resources/image_001.jpeg)

You will be


2



![Description](Milestone%203%20Description_resources/image_002.jpeg)

3



## Section 2 checklist text

This checklist summarizes the two images in section 2, on pages 2 and 3.

| When or where | Required behavior |
| --- | --- |
| Start of game | Ask for the human player's name. Auto-assign names to the three CPU players. Initialize the board with all cells and zones, put all marbles in their respective Home Zones, and deal four cards to each player. |
| During the game | Show every player's name, colour, and remaining cards. Show the top card in the Fire Pit. Keep the deck cards hidden. Identify the current player and the next player in turn order. |
| Human player | Let the player view all their cards and details, select a card and marbles, enter a split distance for a Seven, deselect cards or marbles, and play a turn using every card action. |
| CPU players | All three CPU players must take turns with random card actions. Include a delay between each player's turn. |
| Marbles | Show marble colours. Move destroyed marbles off the track and back to their players' Home Zones. |
| Cards | Show the name or rank and suit of each card in the interface. |
| End of turn | Move played or discarded cards from the hand to the Fire Pit. Reflect changes to the board and marbles. Indicate trap activation and clear card and marble selections. At round end, deal four cards to each player and refill the deck when needed. |
| Invalid action | Explain the exception in a dismissible popup. Keep the game running when the exception occurs and when the popup closes. |
| Win | Announce the winner's colour. |
| Shortcut | Provide keyboard shortcuts to field any player's marble. |
| Bonus | Fantastic GUI. |
