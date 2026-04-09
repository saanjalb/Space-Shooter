# 🎮 2D Space Shooter — Java Swing Game

An interactive 2D desktop game built with Java Swing where the player controls a spaceship, shoots enemies, and survives as long as possible. Features real-time keyboard controls, custom graphics rendering, and health-based game-over logic.

## 🧠 DSA & CS Concepts Used
- **Collision Detection** — Geometric intersection algorithms using `Rectangle.intersects()`
- **Arrays** — Used to manage multiple enemies and bullets with variable speeds
- **OOP** — Encapsulated game logic in clean Java classes
- **Game Loop** — Implemented using `javax.swing.Timer` for ~60 FPS rendering

## 🕹️ How to Play
| Key | Action |
|-----|--------|
| Arrow Keys / WASD | Move the spaceship |
| SPACE | Shoot bullets |
| R | Restart after Game Over / Win |

- 🎯 **Goal:** Reach a score of **100 points** to win
- ❤️ **Lives:** You have **3 lives** — lose them all and it's Game Over
- 👾 **Enemies:** 6 enemies with **variable speeds** chase and bounce across the screen
- 💥 **Shooting:** Destroy enemies to earn **10 points** each

## 🛠️ Tech Stack
- **Language:** Java
- **UI Framework:** Swing, AWT
- **Concepts:** OOP, DSA (Arrays, Collision Algorithms)

## ▶️ How to Run

### Option 1 — Command Line
```bash
cd src
javac Main.java GamePanel.java
java Main
```

### Option 2 — VS Code
1. Install the **Java Extension Pack**
2. Open the `src/` folder
3. Run `Main.java`

### Option 3 — IntelliJ IDEA / Eclipse
1. Import the project
2. Set `Main.java` as the run configuration
3. Click Run ▶️

## 📁 Project Structure
```
JavaGame/
│
└── src/
    ├── Main.java         # Entry point — sets up the JFrame window
    └── GamePanel.java    # Game logic, rendering, input handling
```

## 👩‍💻 Developed by
Saanjal Bhende
