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
import mindustry.mod.Mod;

/**
 * The mod's main class.
 * Loads content
 */
public class MajesticStorageMod extends Mod {
    public static String mod_prefix = "majestic-storage-mod-";

    public MajesticStorageMod() {
    }

    @Override
    public void loadContent() {
        Log.info("Loading content...");
        ModBlocks.controller = new Controller("controller");
        ModBlocks.cable = new Cable("cable");
        ModBlocks.inputBus = new InputBus("input-bus");
        ModBlocks.outputBus = new OutputBus("output-bus");
    }
}