[README.md](https://github.com/user-attachments/files/36952161/README.md)
# Unified Esports Tournament System

A console-based Java application for managing esports players, teams and matches. It is built to demonstrate core object-oriented programming principles and file persistence through object serialization.

## Features

- **Player management:** create player profiles and track individual scores.
- **Team building:** form teams from the available players, with aggregated team scores.
- **Match simulation:** play an FPS match between teams, with randomized score increases based on team stats.
- **Standings:** rank tournament teams by score using a lambda-based sort.
- **Data persistence:** save players and teams to disk on exit.
- **User roles:** an account model for administrators and registered players.

## OOP Concepts Demonstrated

| Concept | Where it appears |
|---|---|
| Encapsulation | Private fields in `Player`, `Team`, `User` and other classes |
| Inheritance | `Admin` and `RegisteredPlayer` extend `User` |
| Abstraction | `Playable` interface and abstract `Game` class |
| Polymorphism | `FPSGame` and `MOBAGame` override `startMatch()` and `calculateScore()` |
| Association | `Team` has `Player`s; `Match` uses `Team`s and a `Game` |
| Serialization | `FileManager` reads and writes serializable objects |

## Architecture

```mermaid
classDiagram
    class Playable {
        <<interface>>
        +startMatch()
    }
    class Game {
        <<abstract>>
        -gameName
        +calculateScore(a, b)* double
    }
    Playable <|.. Game
    Game <|-- FPSGame
    Game <|-- MOBAGame
    User <|-- Admin
    User <|-- RegisteredPlayer
    RegisteredPlayer --> Player
    Team o-- Player
    Match --> Team
    Match --> Game
    Tournament o-- Team
```

### Class Overview

| Type | Responsibility |
|---|---|
| `Player` | Stores a player's identity and total score |
| `Team` | Groups players and calculates the team score |
| `User` | Base account class with login |
| `Admin` | System administrator account |
| `RegisteredPlayer` | User account linked to a player profile |
| `Playable` | Contract for anything that can start a match |
| `Game` | Abstract base for game types |
| `FPSGame` / `MOBAGame` | Game-specific match and scoring rules |
| `Match` | Runs a match between two teams and returns the winner |
| `Tournament` | Holds teams and displays standings |
| `FileManager` | Static save and load utilities |
| `Main` | Entry point and menu loop |

## Scoring Rules

| Game | Formula |
|---|---|
| FPS | `kills × 10 + assists × 5` |
| MOBA | `objectives × 50 + assists × 10` |

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 8 or later

### Build and Run

From the directory containing the `.java` files:

```bash
javac *.java
java Main
```

## Usage

The application runs an interactive menu:

| Option | Description |
|---|---|
| Add Player | Enter details to create a new player |
| Create Team | Name a team and choose its members (y/n for each player) |
| Play Match | Simulate an FPS match and announce the winner (requires enough teams) |
| Show Teams | List all teams with their total scores |
| Exit | Save data and close the application |

## Data Storage

On exit, the application serializes its data to two files in the working directory:

- `players.dat`
- `teams.dat`
