# Inside the Mist

**Java / JavaFX • Modular Architecture • Tested Systems**

Inside the Mist is a 2D tile-based exploration game built in **Java (17+)** using **JavaFX**, developed as a team project under a Scrum workflow. The project focuses on clean system boundaries, predictable game state management, and comprehensive automated testing.

I primarily worked on core game systems, architecture, and testing infrastructure.

---

## What This Project Demonstrates

- **System design**: clear separation between game logic, rendering, and UI
- **State management**: deterministic transitions across menu, gameplay, and end states
- **AI & algorithms**: enemy pathfinding using A* on a tile grid
- **Testability**: unit, integration, and black-box testing without UI coupling
- **Team development**: Scrum-based collaboration and SDLC best practices

---

## Technical Overview

### Core Architecture
- Central **game loop** and state system managing menu → gameplay → win/loss flow
- Tile-based **Board** system with collision and spatial queries
- Entity hierarchy for players, enemies, objectives, and collectibles
- Event-driven interface decoupling game logic from UI

### AI & Gameplay Systems
- Enemy behavior managed through a dedicated system
- A* pathfinding for grid-based navigation
- Collision and interaction systems for pickups, hazards, and objectives

### Rendering & UI
- Layered, camera-relative rendering using JavaFX `Canvas`
- Independent UI screens for menus, pause, win/loss states
- Sound manager for music and effects

### Testing
- **Extensive automated test suite**:
  - Unit tests for entities and mechanics
  - Integration tests for map loading and game flow
  - Black-box tests for win/loss and failure conditions
- Fake event listeners used to test logic without JavaFX dependencies

---

## How to Run

### Requirements
- Java 17+
- Maven 3.9+

### Run the Game
```bash
mvn clean javafx:run
