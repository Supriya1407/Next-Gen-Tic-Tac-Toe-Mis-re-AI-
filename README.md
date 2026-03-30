# Misere Tic-Tac-Toe Game
CSE 535 Mobile Computing

The goal of this project is to create a Misere Tic-Tac-Toe game on Android that allows an AI agent to play against a human opponent using the Minimax algorithm with alpha-beta pruning, and using peer-to-peer communication to have two people play using different devices.  
Misere Tic-Tac-Toe is a variant of Tic-Tac-Toe where the objective is inverted. A player wins if they force their opponent to complete a line of three (row, column, or diagonal). The player who makes a line of three loses the game.

The project was developed following modular design principles with three teams:
- **Frontend Team** (Supriya Alavala, Reshikesh Puttamreddy): Android UI and player interaction  
- **Backend Team** (Seoyeong (Maia) Oh, Tejal Tripathi): Core game logic and AI engine  
- **Connectivity & Data Team** (Arnav Vijay Rokde, Saumya Ashish Shah): Peer-to-peer communication and data synchronization  

---
## Features
- Misere Tic-Tac-Toe rule reversal  
- Intelligent AI opponent (Minimax + Alpha–Beta)  
- Peer-to-peer multiplayer connectivity  
- Move validation and turn management  
- Game reset and replay functionality  

---
## Technical Requirements
| Category | Requirement |
|-----------|--------------|
| **Language** | Kotlin (JVM 1.8+) |
| **IDE** | Android Studio |
| **Build System** | Gradle |
| **Target Platform** | Android 10.0 (API Level 29) or higher |

---
## Setup and Build Instructions**

### 1. Clone the Repository
```bash
git clone https://github.com/seoyeong643/CSE-535-F25---Project-2.git
cd CSE-535-F25---Project-2
```
2. Open in Android Studio
- Launch Android Studio
- Click File → Open…
- Select the cloned project folder
- Let Gradle sync automatically

---
## Run Instructions
### A. Single Player (vs AI)
1. Open the Android app on your emulator or device.
2. Tap a cell on the 3×3 grid to make a move (you play "X").
3. The AI ("O") automatically responds.
4. The player who forms three-in-a-row loses (Misere rule).
5. Tap “Reset” to start a new match.

### B. Peer-to-Peer Multiplayer
1. Both devices must be connected to the same local Wi-Fi or Bluetooth network.
2. One player selects Host Game, and the other selects Join Game.
3. The GameState is exchanged using JSON over sockets or Bluetooth connection.
4. Moves are synchronized in real time between devices.

---
Generative AI Acknowledgment: Portions of the code in this project were generated with assistance from ChatGPT, an AI tool developed by OpenAI. Reference: OpenAI. (2024). ChatGPT [Large language model]. openai.com/chatgpt

Estimated percentage of code influenced by Generative AI: 13%
