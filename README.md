# PacMan Game

A classic PacMan game implementation in Java using Swing.

## Features

- Classic PacMan gameplay
- 4 ghosts with AI movement
- Power pellets that make ghosts vulnerable
- Score system
- Lives system (3 lives)
- Win/lose conditions
- Smooth movement and collision detection

## How to Run

### Prerequisites
- Java JDK 8 or higher installed
- All image files in the `images/` folder

### Running the Game

1. **Compile the Java files:**
   ```bash
   javac *.java
   ```

2. **Run the game:**
   ```bash
   java App
   ```

### Alternative: Using an IDE

1. Open the project in your IDE (IntelliJ IDEA, Eclipse, VS Code, etc.)
2. Make sure `App.java` is set as the main class
3. Run the project

## Controls

- **Arrow Keys** or **WASD**: Move PacMan
  - Left Arrow / A: Move left
  - Right Arrow / D: Move right
  - Up Arrow / W: Move up
  - Down Arrow / S: Move down

## Game Rules

- Collect all food pellets (cherries) and power pellets (large dots) to win
- Avoid ghosts - they will take a life if they catch you
- Eat power pellets to make ghosts vulnerable (blue) - then you can eat them for bonus points
- You have 3 lives
- Score points:
  - Regular food: 10 points
  - Power pellet: 50 points
  - Scared ghost: 200 points

## Project Structure

```
PacMan/
├── App.java              # Main entry point
├── PacMan.java           # Game logic and rendering
├── images/               # Game assets
│   ├── wall.png
│   ├── pacmanUp.png
│   ├── pacmanDown.png
│   ├── pacmanLeft.png
│   ├── pacmanRight.png
│   ├── redGhost.png
│   ├── blueGhost.png
│   ├── pinkGhost.png
│   ├── orangeGhost.png
│   ├── scaredGhost.png
│   ├── cherry.png
│   └── powerFood.png
└── README.md
```

## Troubleshooting

If you get an error about missing images:
- Make sure all image files are in the `images/` folder
- Run the program from the project root directory (where `App.java` is located)

If the game doesn't respond to keyboard input:
- Click on the game window to give it focus
- Make sure the game window is active

Enjoy playing PacMan!

