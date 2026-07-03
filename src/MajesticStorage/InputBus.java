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

import arc.util.Log;
import mindustry.content.Items;
import mindustry.gen.Building;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.world.Block;

import static mindustry.type.ItemStack.with;

/**
 * input bus - receives items from adjacent blocks (e.g., conveyors)
 * and sends them to the network controller.
 */
public class InputBus extends Block {

    public InputBus(String name) {
        super(name);
        update = true;
        solid = false;
        hasItems = false;
        hasPower = true;
        category = Category.distribution;
        requirements(Category.distribution, with(Items.copper, 10, Items.silicon, 5));
        consumePower(0.2f);
    }

    public class InputBusBuild extends NetworkBuilding {

        @Override
        public void updateTile() {
            super.updateTile();
            // We don't do anything in updateTile , we just check that it's working (the parent does this)
        }

        @Override
        public boolean acceptItem(Building source, Item item) {
            // We accept the item only if the network is operational and there is space in the controller.
            if (!isOperational()) return false;
            Controller.ControllerBuild ctrl = controller;
            return ctrl.items.total() < ((Controller) ctrl.block).maxCapacity;
        }

        @Override
        public void handleItem(Building source, Item item) {
            if (!isOperational()) {
                Log.warn("[InputBus] Cannot handle item – network not operational");
                return;
            }
            controller.addItem(item, 1);
        }
    }
}