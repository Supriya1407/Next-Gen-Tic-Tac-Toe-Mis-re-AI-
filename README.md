# 🎮 Misère Tic-Tac-Toe (Android Game with AI & Bluetooth Multiplayer)

## 📌 Problem Statement

Traditional Tic-Tac-Toe is a solved game with limited strategic depth, making it trivial for optimal players. The **Misère variant**, where forming three in a row results in a loss, introduces a non-trivial strategic inversion that requires **adaptive decision-making and deeper game-tree exploration**.

The problem addressed in this project is to design a **scalable, real-time interactive Android application** that:

* Implements **optimal AI gameplay** under modified rules
* Supports **multiple gameplay modes** (AI, local multiplayer, Bluetooth P2P)
* Ensures **efficient computation** despite recursive decision algorithms
* Maintains **synchronized state across devices** in multiplayer scenarios

---

## 💡 Solution Approach

This project proposes a **modular Android game system** combining:

* **Game theory algorithms** (Minimax with Alpha–Beta pruning)
* **Reactive UI architecture** (Jetpack Compose)
* **Peer-to-peer communication** (Bluetooth)
* **Persistent gameplay tracking** (DataStore)

The key idea is to integrate **optimal decision-making AI with real-time user interaction and distributed synchronization**, ensuring both performance and usability.

---

## 🏗️ System Architecture

The system is divided into three core modules:

### 1. Frontend Layer (UI & Interaction)

* Built using **Jetpack Compose (declarative UI)**

* State-driven rendering with automatic recomposition

* Screens:

  * Play vs AI
  * Multiplayer (local + Bluetooth)
  * Game History
  * How to Play

* Responsive 3×3 grid layout using composables

* Navigation managed via centralized NavHost

---

### 2. Backend Layer (Game Logic & AI)

#### 🔹 Misère Game Logic

* Inverted rule: forming three-in-a-row results in a **loss**
* Requires modified win-condition evaluation

#### 🔹 AI Engine (Minimax + Alpha-Beta Pruning)

* Recursive game-tree exploration

* Alternating:

  * Maximizing (AI)
  * Minimizing (Player)

* Optimization:

  * **Alpha–Beta pruning** reduces unnecessary branches
  * Ensures optimal decision with minimal computation

* Difficulty Modes:

  * Easy → Random moves
  * Medium → Hybrid (random + optimal)
  * Hard → Fully optimal (unbeatable AI)

---

### 3. Connectivity & Data Layer

#### 🔹 Bluetooth Multiplayer

* Peer-to-peer communication using Android Bluetooth APIs

* JSON-based message exchange for:

  * Board state
  * Turn synchronization
  * Game reset

* Real-time state consistency across devices

#### 🔹 Data Persistence

* Implemented using **Jetpack DataStore**
* Stores:

  * Game history
  * Winner, mode, difficulty, timestamp
* Asynchronous operations using Kotlin coroutines

---

## ⚙️ Key Design Decisions

* **Game-Theoretic AI**:

  * Minimax ensures optimal gameplay
  * Alpha–Beta pruning improves efficiency

* **Reactive UI (Compose)**:

  * Eliminates manual UI updates
  * Ensures consistent state synchronization

* **Modular Architecture**:

  * Separation of UI, logic, and networking
  * Improves scalability and maintainability

* **Lightweight Communication**:

  * JSON messaging for simplicity and debugging

* **Emphasis on Real-Time Interaction**:

  * Immediate feedback and synchronization in multiplayer

---

## 📊 Outcomes

* Successfully implemented:

  * **Unbeatable AI (Hard mode)**
  * **Dynamic difficulty scaling**
  * **Real-time multiplayer over Bluetooth**

* Achieved:

  * Efficient decision-making with reduced computational overhead
  * Stable peer-to-peer synchronization
  * Smooth and responsive UI experience

* Demonstrates integration of:

  * **Game theory + mobile systems + networking** 

---

## ⚠️ Limitations

* Bluetooth connectivity:

  * Limited range and potential instability
  * Device compatibility constraints

* AI scalability:

  * Minimax suitable only for small state spaces

* Data persistence:

  * Local storage only (no cloud sync)

* UI challenges:

  * Complex state handling across screens

---

## 🔮 Future Enhancements

* 🌐 Online multiplayer (Wi-Fi / cloud backend)
* 🤖 Reinforcement learning-based adaptive AI
* ☁️ Cloud-based game history and user profiles
* 📊 Advanced analytics (player performance tracking)
* 🎨 Enhanced UI/UX with animations and themes
* 🔐 Secure and scalable networking layer

---

## 🎯 Summary

This project presents a **complete mobile gaming system** that combines **optimal AI decision-making, reactive UI design, and real-time multiplayer communication**. By integrating **Minimax with Alpha–Beta pruning, modular Android architecture, and Bluetooth-based synchronization**, it demonstrates a robust and extensible approach to building intelligent, interactive mobile applications.
