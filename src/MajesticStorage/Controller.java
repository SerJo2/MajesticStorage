/*
 * Copyright (C) 2026 Onii-Chan <skobochki.ad@mail.ru>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package MajesticStorage;

import mindustry.content.Items;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.world.Block;

import static mindustry.type.ItemStack.with;

/**
 * The controller is the main unit of the network.
 * Stores items and distributes them based on requests.
 */
public class Controller extends Block {

    public int maxCapacity = 10000;

    public Controller(String name) {
        super(name);
        update = true;
        solid = true;
        hasItems = true;
        hasPower = true;
        configurable = true;
        saveConfig = true;
        category = Category.distribution;
        size = 3;

        requirements(Category.distribution, with(Items.silicon, 80, Items.copper, 100, Items.lead, 50));
        consumePower(1f);
        itemCapacity = maxCapacity;
    }

    public class ControllerBuild extends NetworkBuilding {
        // All methods for working with items use the standard Building.items storage.

        public void addItem(Item item, int amount) {
            items.add(item, amount);
        }

        public int removeItem(Item item, int amount) {
            int current = items.get(item);
            int removed = Math.min(amount, current);
            if (removed > 0) {
                items.remove(item, removed);
            }
            return removed;
        }

        public int getTotalItems() {
            return items.total();
        }

        public boolean hasItem(Item item) {
            return items.get(item) > 0;
        }

        public int getItemCount(Item item) {
            return items.get(item);
        }
    }
}