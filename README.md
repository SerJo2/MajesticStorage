# Majestic Storage Mod

**A mod for Mindustry that adds a digital storage network inspired by Applied Energistics 2.**

---

### Description

This mod introduces a centralized storage and distribution system for items. It allows you to connect all your production lines to a single network, store items in a massive 3×3 controller, and retrieve them on demand using buses.

### Features

- **Controller (3×3)** – The heart of your network. Stores up to **10,000 items** for each type. Items are displayed in the standard inventory interface. **Only on controller can be in the network**
- **Cable** – Connects all network nodes.
- **Input Bus** – Accepts items from adjacent conveyors and injects them into the network. **Requires power** to operate.
- **Output Bus** – Extracts items from the controller and outputs them to adjacent blocks. Used **item filtering** – you need to choose which item to output. **Requires power**.
- **Power Dependency** – All buses stop working when power is missing.

### Installation

#### Github
1. Download the latest `.jar` file from the [Releases](../../releases) page.
2. Place it in your Mindustry `mods` folder:
    - Windows: `%APPDATA%\Mindustry\mods`
    - Linux: `~/.local/share/Mindustry/mods`
    - macOS: `~/Library/Application Support/Mindustry/mods`
3. Launch the game and enable the mod in the mods menu.
#### Steam


### Requirements

- Mindustry **v146** or higher.
- Java 17+ (included with the game).

### Building from Source

```bash
git clone https://github.com/your-username/majestic-storage.git
cd majestic-storage
./gradlew jar
```

The built .jar will be in build/libs/.

### License
This mod is released under the GNU General Public License v3.0. See the LICENSE file for details.

### Contributing
Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.

### Support
If you encounter any issues or have questions, please open an issue on GitHub.

# ⭐ If this project helped you, please give it a star on GitHub!