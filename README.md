# Makni Memancing — Terminal Fishing Game with Weighted Graph Travel & Persistence

## Group Information
- **Course:** Data Structure and Algorithms
- **Class:** Class D
- **Group Members:**
  1. **Mike Jordan Marchocellino Kurliando** - `5026251036`
  2. **Danindra Dimitri Prabasatya** - `5026251139`
  3. **Muhammad Naufal Akmal Ali Fanri** - `5026251191`
  4. **Eka Setiawan Tjandra** - `5026251092`

## Project Description
**Makni Memancing** is a text-based fishing simulation and economy game built in Java for the command-line terminal. Players cast their lines across distinct fishing locations, catch fish of varying rarities and weights, upgrade their fishing rods, and travel across a world map modeled as an **undirected weighted graph**. All player progress—including current gold, cumulative gold earned, equipped gear, location, and sorted fish inventory—is saved locally between sessions.

## Features
- **Undirected Weighted Graph World Map:** 10 fishing locations (`Keputih` to `Bojonegoro`) connected by 13 two-way weighted routes stored in an **Adjacency List** (`Map<Location, List<Route>>`) loaded from `resources/location.txt`.
- **BFS Reachability & Dijkstra Shortest-Path Travel:** Validates island reachability using **Breadth-First Search (BFS)** and computes the shortest multi-hop distance and cheapest gold fare using **Dijkstra's Algorithm**.
- **40 Fish Species & Rarity RNG:** Loads 40 fish species (4 per location: `COMMON`, `UNCOMMON`, `RARE`, `LEGENDARY`) from `resources/fish.txt` with rod-influenced rarity rolls and weight-scaled gold values.
- **Interactive Stable Insertion Sort Inventory:** View and sort caught fish by **Catch Order (ID)**, **Rarity**, **Weight**, or **Value (Gold)** using manual **Insertion Sort**, with **Ascending ↑ / Descending ↓** toggle when selecting the active sort option again.
- **Shop & Rod Progression:** Sell individual fish, sell all fish (with confirmation), and upgrade across 4 fishing rod tiers.
- **3 Save Slots & Event-Based Auto-Save:** Plain-text CSV persistence (`data/save_slot_1.txt` to `data/save_slot_3.txt`) using `FileWriter` and `Scanner` (no `Serializable`), supporting slot previews, overwriting, double-confirmed deletion, and automatic saving after catching, selling, upgrading, sorting, and traveling.
- **Clean Terminal UI & Safe Input Validation:** Formatted ASCII tables, ANSI screen clearing, and crash-safe `Scanner` input wrappers.

## Game Mechanics
1. **Fishing & Rarity Probabilities**
   - Base rarity drop weights: **Common (60%)**, **Uncommon (25%)**, **Rare (12%)**, **Legendary (3%)**.
   - Higher rod `luckBonus` shifts probability from Common toward rarer fish.
   - Caught fish weight is randomized between the species' `minWeight` and `maxWeight`, scaled by the rod's `weightMultiplier`. Gold value scales proportionally to `(caughtWeight / averageWeight) * baseGold`.
2. **Fishing Rod Upgrade Tiers**

   | Level | Rod Name | Luck Bonus | Weight Multiplier | Upgrade Cost |
   | :---: | :--- | :---: | :---: | :---: |
   | 1 | Wooden Rod | `+0.0` | `x1.00` | `100 Gold` |
   | 2 | Bamboo Rod | `+5.0` | `x1.25` | `300 Gold` |
   | 3 | Carbon Rod | `+12.0` | `x1.60` | `750 Gold` |
   | 4 | Golden Rod | `+20.0` | `x2.00` | `MAX` |

3. **Graph Travel & Fare Calculation**
   - Players start in **Keputih** and can travel to any reachable island on the map.
   - **BFS** lists reachable destinations, and **Dijkstra's Algorithm** finds the shortest distance in meters.
   - Travel fare is calculated at **1 Gold per 10 meters** (rounded up).
4. **Inventory Sorting**
   - Newly caught fish are appended in **Catch Order** using an auto-incrementing `Fish.id`.
   - Players can sort by **Catch Order**, **Rarity**, **Weight**, or **Value**. Selecting the currently active option again reverses the direction (`Ascending ↑` ↔ `Descending ↓`).

## Prerequisites
- **Java Development Kit (JDK):** JDK 8 or newer (`javac` and `java` available in `PATH`).
- **Terminal:** Any standard command-line terminal (macOS Terminal, Linux shell, Windows PowerShell/CMD, or VS Code Integrated Terminal).
- No external libraries or build tools are required.

## How to Run
1. Clone or open the project root directory (`Makni-Memancing`).
2. Compile all Java source files:
   ```bash
   javac -d bin src/model/*.java src/graph/*.java src/storage/*.java src/service/*.java src/ui/*.java src/Main.java
   ```
3. Run the game from the project root (so `resources/` and `data/` paths resolve properly):
   ```bash
   java -cp bin src.Main
   ```

## Class Explanation

| Package | Class | Responsibility |
| :--- | :--- | :--- |
| `src` | `Main` | Entry point; wires all modules together, runs the Save Slot startup menu, Main Menu loop, Inventory/Shop/Travel sub-menus, and event-based Auto-Save. |
| `src.model` | `Location` | Represents an island/location vertex (`name`, `requiredRodLevel`) with case-insensitive `equals()` and `hashCode()` for graph maps/sets. |
| `src.model` | `Fish` | Represents both fish species templates (`minWeight`, `maxWeight`, `baseGold`) and caught fish instances (`id`, `name`, `rarity`, `weight`, `goldValue`, `locationName`). |
| `src.model` | `Rarity` | Enum defining `COMMON`, `UNCOMMON`, `RARE`, and `LEGENDARY` with display labels and base drop weights. |
| `src.model` | `FishingRod` | Stores rod stats (`name`, `level`, `luckBonus`, `weightMultiplier`, `upgradeCost`). |
| `src.model` | `Player` | Stores player profile, gold, location, equipped rod, fish inventory, auto-increment `nextFishId`, and stable Insertion Sort methods with Ascending/Descending toggle. |
| `src.graph` | `Route` | Represents a weighted graph edge (`destination`, `distance` in meters). |
| `src.graph` | `WorldMap` | Undirected weighted graph using an Adjacency List (`Map<Location, List<Route>>`), `Scanner` loader for `resources/location.txt`, BFS (`isReachable`, `getReachableLocations`), and Dijkstra's Algorithm (`findShortestDistance`). |
| `src.graph` | `TravelManager` | Validates reachability (BFS), rod level, and gold balance, computes fare from Dijkstra's shortest distance, deducts gold, and updates player location. |
| `src.service` | `FishingEngine` | Handles location-based fish filtering, luck-adjusted rarity RNG, weight/gold calculations, and descending gold Insertion Sort utility. |
| `src.service` | `ShopService` | Manages selling single/all fish, updating `currentGold` and `totalGoldEarned`, and upgrading fishing rods across 4 tiers. |
| `src.storage` | `SaveManager` | Handles plain-text CSV save/load across 3 save slots (`savePlayer`, `loadPlayer`, `getSlotSummary`, `deleteSlot`) and loads fish species from `resources/fish.txt`. |
| `src.ui` | `GameUI` | Renders ASCII banners, Save Slots menu, player status header, formatted inventory & travel tables, shop menu, session summary, and ANSI screen clearing. |
| `src.ui` | `InputHelper` | Provides crash-safe `Scanner` input wrappers (`readInt`, `readString`, `confirmYesNo`, `doubleConfirm`, `pressEnterToContinue`). |

## Documentation
- **World Map Graph (`resources/location.txt`):**
  ```text
  Keputih(0) --300m-- Kejawan(1) --400m-- Dhamarusada(2) --500m-- Rungkut(4) --400m-- Solo(5)
                           \                 /                     /    |                 |
                          300m             200m                 300m  600m              500m
                             \             /                     /      |                 |
                              Mulyosari(3) ---------------------+   Kertajaya(7) --300m-- Gedangan(6)
                                                                        |                 |
                                                                      300m              400m
                                                                        |                 |
                                                                     Waru(8) -------------+
                                                                        |
                                                                      1500m
                                                                        |
                                                                   Bojonegoro(9)
  ```
