# Inside the Mist
### CMPT 276 – Phase 3 (Implementation)
Simon Fraser University • Group 7 • Fall 2025

---
## Introduction
We built Inside the Mist as part of our CMPT 276 project, working together as Group 7. Our goal was to create a complete Java/JavaFX game that mixes exploration, survival mechanics, and a strong atmospheric style. Throughout development, we focused on smooth gameplay logic, consistent UI transitions, and an overall experience that feels responsive and immersive.

For Phase 3, we expanded the game with a full automated test suite (unit, integration, and black-box tests), persistent background video for the UI, and a stable flow from menu to gameplay and back. This Manual explains exactly how we build, run, and test the project using Maven so anyone can reproduce our results.  

Successful build and execution: October 27, 2025
Fully playable text-based game with interactive controls:
mvn clean compile
mvn exec:java -Dexec.mainClass="ca.sfu.cmpt276.insidethemist.Main"

---
## Introduction video
[https://docs.google.com/document/d/1nvCY4XKTpz4-YGcIb0JwanVBGJQQ26y1GLQL_FsxHmE/edit?usp=sharing](https://docs.google.com/videos/d/1YSga8b-o3M1Iyq7PUJyG-vQjso96AXE1RtTaRmFbKXI/edit?usp=sharing)

---

## Grading / Contributors Note

Note to TA: Please be aware that Ayaan Lalani corresponds to the user aal20 in the commit history. Additionally, some of these commits may not show up in the contribution graph or be properly attributed because the user was not properly authenticated during those sessions.

## Brief overview to benefit from our readme (Manual for README). 

- **Project Context: Review the Introduction and Introduction Video to understand the game's scope and Phase 3 enhancements.**

Execution & Testing: Follow the explicit Maven commands provided to:

- **Generate Javadocs: View code documentation..**

- **Run the Game: Launch the JavaFX application..**

- **Run Tests: Execute the test suite (observing the strict "no mouse movement" warning).**

- **Verification & Navigation: Use the Feature Completion Table and Repository Structure Map to audit the project.**

You'll find two important sections: our Feature Completion Table and our Repository Structure Map. 

We organized these in a straightforward, bash-style tree format so it’s easy to skim through everything we implemented. 

The first table lists every major component of the game core framework, gameplay systems, UI, and all Phase 3 tests along with their completion status. Right after that, the project tree shows exactly where each file lives inside the repository so markers and other developers can quickly locate any class or test. Everything in these sections directly mirrors the actual directory layout in our GitHub repo, so what you see in the README matches the real file structure

---



## Requirements
- **Java 17+**
- **Maven 3.9+**
- **JavaFX dependencies**

## Build, Run, and Test Instructions


The documentation throughout this project follows javadoc conventions with all test classes and game classes.
Scope: Documentation covers all core game logic, entity interaction, and unit tests.

## Generate & Open Javadocs

```bash
# Clean, compile, and generate documentation
mvn clean
mvn compile
mvn javadoc:javadoc

# Open the documentation (Linux/Mac)
open target/site/apidocs/index.html

# On Windows use:
start target/site/apidocs/index.html

```
## Run the Game

```bash

# Build the project
mvn clean compile

# Run the JavaFX game
mvn clean javafx:run
```

## Run Tests & Coverage
Note: When running tests, please do not move your mouse cursor or interact with the keyboard. JavaFX UI tests require focus and external inputs may cause the tests to fail.

```bash

# Run ALL tests (unit, integration, black-box)
mvn clean test

# Generate JaCoCo coverage report
mvn jacoco:report

# Open the coverage report
open target/site/jacoco/index.html

```
------------------------------------------------------------------------

## Repo Structure And Completion Table
```bash

----------------------------------------------------------
### Feature Completion Table

| Area                               | Status        |
|------------------------------------|---------------|
| ### Core Framework                 |               |
| Entity.java                        | Done          |
| Character.java                     | Done          |
| Point.java                         | Done          |
| Direction.java                     | Done          |
|                                    |               |
| ### Player System                  |               |
| Player.java                        | Done          |
|                                    |               |
| ### Environment & Hazards          |               |
| Mist.java                          | Done          |
| Trap.java                          | Done          |
| Barrier.java                       | Done          |
|                                    |               |
| ### Rewards & Collectibles         |               |
| Reward.java                        | Done          |
| Gear.java                          | Done          |
| BonusItem.java                     | Done          |
|                                    |               |
| ### Objectives                     |               |
| Engine.java                        | Done          |
|                                    |               |
| ### Enemies & AI                   |               |
| Enemy.java                         | Done          |
| Killer.java                        | Done          |
|                                    |               |
| ### Game Engine / Logic            |               |
| GameEngine.java                    | Done          |
| GameController.java                | Done          |
| GameDisplay.java                   | Done          |
| TileManager.java                   | Done          |
| Board.java                         | Done          |
|                                    |               |
| ### User Interface                 |               |
| MenuUI.java                        | Done          |
| OptionsUI.java                     | Done          |
| PauseMenuUI.java                   | Done          |
| GameOverUI.java                    | Done          |
| GameWonUI.java                     | Done          |
| HowToPlayUI.java                   | Done          |
| NotificationUI.java                | Done          |
| SoundManager.java                  | Done          |
|                                    |               |
| ===============================================   |
| **Testing**                        | DONE          |
| BarrierTest.java                   | DONE          |
| BoardBoundsTest.java               | DONE          |
| BoardTest.java                     | DONE          |
| BonusItemTest.java                 | DONE          |
| CellTest.java                      | DONE          |
| DirectionTest.java                 | DONE          |
| EnemyBehaviorTest.java             | DONE          |
| EngineTest.java                    | DONE          |
| FailureConditionsBlackBoxTest.java | DONE          |
| FullGameFlowBlackBoxTest.java      | DONE          |
| GameEngineTest.java                | DONE          |
| GameTest.java                      | DONE          |
| GearTest.java                      | DONE          |
| MapFileIntegrationTest.java        | DONE          |
| MapLoaderTest.java                 | DONE          |
| MenuUITest.java                    | DONE          |
| MistTest.java                      | DONE          |
| PickupTest.java                    | DONE          |
| PlayerHealthAndDeathTest.java      | DONE          |
| PlayerMovementTest.java            | DONE          |
| PlayerTest.java                    | DONE          |
| PointTest.java                     | DONE          |
| RewardTest.java                    | DONE          |
| TileManagerTest.java               | DONE          |
| TrapTest.java                      | DONE          |




## Repository Structure

CMPT276F25_Group7/
├── pom.xml                                   # Maven project configuration
│
├── Design/                                   # Phase 1 design deliverables
│   ├── Game Plan.pdf
│   ├── Phase 1 - Use Cases.pdf
│   ├── UML Version 1 (1).pdf
│   └── UI_Submit_Final.pdf
│
├── Documents/                                # Written reports (Phase 2 & 3)
│   ├── Phase2Report.pdf
│   └── Phase3Report.pdf                      # (added for Phase 3 submission)
│
└── src/
    ├── main/
    │   ├── java/ca/sfu/cmpt276/insidethemist/
    │   │   ├── Main.java                     # Application entry point
    │   │   ├── GameLauncher.java             # Game initialization and setup
    │   │   ├── GameController.java           # High-level game control & input
    │   │   ├── GameDisplay.java              # Rendering and display handler
    │   │   ├── GameEngine.java               # Main game loop & update system
    │   │   ├── TileManager.java              # Tile and map tile management
    │   │   │
    │   │   ├── game/                         # Core gameplay logic & entities
    │   │   │   ├── Board.java                # Game board grid & cell state
    │   │   │   ├── Cell.java                 # Grid cell representation
    │   │   │   ├── Point.java                # Coordinate utilities
    │   │   │   ├── Direction.java            # Enum for movement directions
    │   │   │   ├── Entity.java               # Base class for all game objects
    │   │   │   ├── Character.java            # Movable game character base
    │   │   │   ├── Player.java               # Player entity
    │   │   │   ├── Enemy.java                # Enemy entity with AI behavior
    │   │   │   ├── Killer.java               # Killer enemy subtype
    │   │   │   ├── Engine.java               # Engine systems for game state
    │   │   │   ├── Reward.java               # Reward collectibles
    │   │   │   ├── BonusItem.java            # Temporary power-up item
    │   │   │   ├── Gear.java                 # Items enhancing player stats
    │   │   │   ├── Trap.java                 # Trap hazards
    │   │   │   ├── Mist.java                 # Fog hazard logic
    │   │   │   └── Barrier.java              # Environmental blocking tiles
    │   │   │
    │   │   └── ui/                           # User interface components
    │   │       ├── MenuUI.java
    │   │       ├── OptionsUI.java
    │   │       ├── HowToPlayUI.java
    │   │       ├── PauseMenuUI.java
    │   │       ├── GameOverUI.java
    │   │       ├── GameWonUI.java
    │   │       ├── NotificationUI.java
    │   │       └── SoundManager.java
    │   │
    │   └── resources/
    │       ├── assets/tiles/                 # Tile sprites
    │       ├── maps/                         # Map layout files
    │       ├── sounds/                       # Sound effects & music
    │       └── ui/                           # UI visuals & styles
    │           ├── backgrounds/
    │           └── style.css
    │
    └── test/java/ca/sfu/cmpt276/insidethemist/tests/
        │                                       # Full Phase 3 test suite
        ├── BarrierTest.java
        ├── BoardBoundsTest.java
        ├── BoardTest.java
        ├── BonusItemTest.java
        ├── CellTest.java
        ├── DirectionTest.java
        ├── EnemyBehaviorTest.java
        ├── EngineTest.java
        ├── FailureConditionsBlackBoxTest.java
        ├── FullGameFlowBlackBoxTest.java
        ├── GameEngineTest.java
        ├── GameTest.java
        ├── GearTest.java
        ├── GearTest.java
        ├── MapLoaderTest.java
        ├── MapFileIntegrationTest.java
        ├── PlayerHealthAndDeathTest.java
        ├── MistTest.java
        ├── PickupTest.java
        ├── PlayerMovementTest.java
        ├── PlayerTest.java
        ├── PointTest.java
        ├── RewardTest.java
        └── TrapTest.java
        └── MenuUITest.java
