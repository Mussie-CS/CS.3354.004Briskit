
# Briskit Chess

## CS 3354 - Software Engineering Project

Briskit Chess is a Java-based chess application developed
using object-oriented programming and Java Swing. The
application combines a chess movement engine with an
interactive graphical user interface and a computer-controlled
opponent.

## Project Contributors

- Mussie Wade
- Kerrie Mean

This project was collaboratively developed as part of
the CS 3354 Software Engineering course at Texas State
University. The project demonstrates object-oriented
programming, software design, graphical user interface
development, artificial intelligence, and collaborative
software development using Git and GitHub.

## Features

- Interactive 8x8 chessboard
- Unicode chess piece symbols
- Player vs. Player mode
- Player vs. Computer mode
- Three AI difficulty levels
- Legal movement validation
- Legal move highlighting
- Automatic turn management
- Piece captures
- Check and checkmate detection
- Stalemate detection
- Move and capture history
- Undo functionality
- Restart functionality
- Customizable board colors and sizes

## Project Development

### Phase 1 - Backend Logic

Developed the core chess engine using object-oriented
programming. Each chess piece has its own class and
movement rules. The board manages piece positions,
movement validation, and captures.

### Phase 2 - Graphical User Interface

Developed an interactive graphical interface using Java
Swing. Added chess piece symbols, board customization,
game history, and user controls.

### Phase 3 - Integration

Integrated the backend chess engine with the graphical
interface. Added legal move enforcement, alternating turns,
king safety validation, checkmate detection, stalemate,
and undo functionality.

### Extra Credit - Artificial Intelligence

Implemented a computer-controlled opponent that uses
the existing chess engine to generate and execute legal
moves.

## AI Difficulty Levels

| Difficulty | Description |
|------------|-------------|
| Easy | Randomly selects a legal move. |
| Medium | Prioritizes captures based on piece values. |
| Hard | Uses minimax with alpha-beta pruning. |

Hard difficulty evaluates future board positions using
piece values and positional advantages to determine
stronger moves.

## Technologies Used

- Java
- Java Swing
- Object-Oriented Programming
- Git
- GitHub
- Visual Studio Code
- Minimax Algorithm
- Alpha-Beta Pruning

## Project Structure

```text
ChessGame/
└── ChessGame/
    └── src/
        ├── ai/
        │   └── ChessAI.java
        ├── board/
        │   ├── board.java
        │   └── position.java
        ├── gui/
        │   ├── ChessGUI.java
        │   ├── ChessPanel.java
        │   └── GameHistory.java
        └── pieces/
            ├── piece.java
            ├── pawn.java
            ├── rook.java
            ├── knight.java
            ├── bishop.java
            ├── queen.java
            └── king.java
```

## Installation and Running

### Requirements

- Java Development Kit (JDK)
- Git

### Clone the Repository

```bash
git clone https://github.com/Mussie-CS/CS.3354.004Briskit.git
cd CS.3354.004Briskit
```

### Compile the Project

```bash
cd ChessGame/ChessGame
mkdir -p bin
javac -encoding UTF-8 -d bin $(find src -name "*.java")
```

### Run the Application

```bash
java -cp bin gui.ChessGUI
```

## How to Play

1. Launch the application.
2. Select a chess piece.
3. Select a highlighted destination square.
4. Players alternate turns until checkmate or stalemate.
5. Use the Undo option to reverse previous moves.
6. Select New Game to restart the board.

### Playing Against the Computer

1. Open the Game Mode menu.
2. Select Player vs. Computer.
3. Open the AI Difficulty menu.
4. Select Easy, Medium, or Hard.
5. Play as White while the computer controls Black.

## Game Preview

![Briskit Chess GUI](screenshots/chess-gui.png)

## Known Limitations

- Castling is not currently implemented.
- En passant is not currently implemented.
- Pawn promotion is not currently implemented.
- Hard AI difficulty uses a limited search depth.
- Changing the game mode or difficulty restarts the game.

## Future Improvements

- Castling
- En passant
- Pawn promotion
- Improved AI board evaluation
- Online multiplayer
- Save and load games
- Chess clocks

## AI Usage Documentation

ChatGPT was used as a development assistant throughout
the integration and AI implementation process.

AI assistance included:

- Connecting backend chess logic to the Swing GUI.
- Implementing legal move validation and king safety.
- Improving checkmate and stalemate detection.
- Developing the computer opponent.
- Implementing minimax and alpha-beta pruning.
- Integrating AI difficulty settings.
- Troubleshooting Java compilation errors.
- Preparing project documentation.

AI usage is also documented in the relevant Git commit
messages.

## Course Information

- University: Texas State University
- Course: CS 3354 - Software Engineering
- Project: Briskit Chess
- Semester: Fall 2026
