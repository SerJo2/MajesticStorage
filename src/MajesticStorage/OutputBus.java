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

import arc.scene.ui.layout.Table;
import arc.util.Nullable;
import mindustry.content.Items;
import mindustry.gen.Building;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.blocks.ItemSelection;

import static mindustry.Vars.content;
import static mindustry.type.ItemStack.with;

/**
 * Output bus — extracts items from the controller and outputs them
 * to adjacent blocks (conveyors, storage units, etc.).
 * Supports filtering by item type.
 */
public class OutputBus extends Block {

    public OutputBus(String name) {
        super(name);
        update = true;
        solid = false;
        hasItems = false;
        hasPower = true;
        configurable = true;
        saveConfig = true;
        category = Category.distribution;
        requirements(Category.distribution, with(Items.copper, 10, Items.silicon, 10));
        consumePower(0.3f);

        config(Item.class, (OutputBusBuild build, Item item) -> {
            build.filterItem = item;
        });
        configClear((OutputBusBuild build) -> {
            build.filterItem = null;
        });
    }

    public class OutputBusBuild extends NetworkBuilding {
        @Nullable
        public Item filterItem;
        private float timer = 0f;
        private static final float DELAY = 3f; // output interval

        @Override
        public void updateTile() {
            super.updateTile();
            if (!isOperational()) return;

            timer += delta();
            if (timer >= DELAY) {
                timer = 0f;
                tryEjectItem();
            }
        }

        /** Attempts to extract one item from the controller and push it out. */
        private void tryEjectItem() {
            if (!isOperational()) return;
            Controller.ControllerBuild ctrl = controller;

            // We determine which item we will extract
            Item itemToEject = findItemToEject(ctrl);
            if (itemToEject == null) return;

            // Find a neighboring block that can accept the item (not part of the network)
            for (int i = 0; i < 4; i++) {
                Building neighbor = nearby(i);
                if (neighbor == null) continue;
                // Skipping network blocks
                if (neighbor.block instanceof Cable ||
                        neighbor.block instanceof InputBus ||
                        neighbor.block instanceof OutputBus ||
                        neighbor.block instanceof Controller) {
                    continue;
                }
                // Trying to transfer the item
                if (neighbor.acceptItem(this, itemToEject)) {
                    int removed = ctrl.removeItem(itemToEject, 1);
                    if (removed > 0) {
                        neighbor.handleItem(this, itemToEject);
                        return;
                    }
                }
            }
        }

        /**
         * Determines the item to issue:
         * - if a filter is specified, we attempt to issue it (if available)
         * - otherwise, none
         */
        private Item findItemToEject(Controller.ControllerBuild ctrl) {
            if (filterItem != null) {
                return ctrl.getItemCount(filterItem) > 0 ? filterItem : null;
            } else {
                return null;
            }
        }

        // =========== Filter selection interface ==========

        @Override
        public void buildConfiguration(Table table) {
            ItemSelection.buildTable(OutputBus.this, table, content.items(),
                    () -> filterItem, this::configure, selectionRows, selectionColumns);
        }

        @Override
        public void drawSelect() {
            super.drawSelect();
            drawItemSelection(filterItem);
        }

        @Override
        public Item config() {
            return filterItem;
        }

        @Override
        public void draw() {
            super.draw();
            // item color draw on block #DEV
//            if (filterItem != null) {
//                Draw.color(filterItem.color);
//                Fill.square(x, y, tilesize / 2f - 0.00001f);
//                Draw.color();
//            }
        }
    }
}