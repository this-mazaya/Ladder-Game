🎲 Ladder Board Game – Overview & Algorithm
Ladder Board Game is a Java-based board game that uses a graph structure to represent a spiral board. Players move turn-by-turn based on dice rolls, collect random points, and compete across multiple rounds.

🗺️ Board & Structure
The board is a spiral graph made of connected nodes.
Each node represents a tile and may contain:
Normal connections
Shortcut connections
Random points
The spiral layout is generated mathematically to avoid overlapping nodes.

🎯 Player Movement
A player rolls the dice.
The player moves forward node by node.
Shortcut paths may be encountered:
If allowed, the player jumps to another node.
Otherwise, movement continues normally.
The game ends when a player reaches the final node.

⭐ Random Point System
At the start of each round, several nodes are chosen randomly.
Each selected node receives a random point value.
When a player lands on a point node:
The points are collected.
The node becomes empty and cannot be reused.

📊 Points & Leaderboard
Each player has accumulated total points.
Points carry over between rounds.
At the end of the game:
A winner pop-up appears.
A leaderboard shows all players sorted by total points.
Options:
Next Round → reset board, keep points.
Reset Game → reset everything.

🔁 Round Logic
Player positions reset.
Point nodes and shortcuts are randomized again.
Accumulated points remain unchanged.

🎯 Purpose
This game demonstrates:
Graph-based board design
Randomized game mechanics
Turn-based player logic
Java Swing rendering and interaction
