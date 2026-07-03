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

import arc.struct.ObjectSet;
import arc.struct.Seq;
import mindustry.gen.Building;
import mindustry.world.Tile;

import java.util.ArrayDeque;

/**
 * Base class for all blocks connected to a network.
 * Contains the logic for finding a single controller in the connected area.
 */
public abstract class NetworkBuilding extends Building {
    public Controller.ControllerBuild controller;   // найденный контроллер
    public boolean networkValid = false;            // валидна ли сеть (ровно один контроллер)
    private boolean validating = false;             // флаг для предотвращения рекурсии

    /**
     * Checks that the unit is fully operational:
     * power is present, the network is valid, the controller exists and is enabled.
     */
    protected boolean isOperational() {
        return power.status >= 0.01f && networkValid && controller != null && controller.enabled;
    }

    /**
     * Recalculates the entire network, starting from the current block.
     * Searches for all associated NetworkBuildings and counts the controllers.
     * If exactly one controller is found, the network is considered valid,
     * and all nodes receive a reference to it.
     */
    public void validateNetwork() {
        if (validating) return;
        validating = true;

        Seq<NetworkBuilding> nodes = new Seq<>();
        Controller.ControllerBuild foundController = null;
        int controllerCount = 0;

        // unique Building, cuz 3x3 counts as 9
        ObjectSet<Building> uniqueBuildings = new ObjectSet<>();
        ObjectSet<Tile> visited = new ObjectSet<>();
        ArrayDeque<Tile> queue = new ArrayDeque<>();
        queue.add(tile);
        visited.add(tile);

        while (!queue.isEmpty()) {
            Tile current = queue.poll();
            Building build = current.build;

            if (build instanceof NetworkBuilding) {
                nodes.add((NetworkBuilding) build);
            }

            // check conroller (3x3) Building
            if (build instanceof Controller.ControllerBuild) {
                if (!uniqueBuildings.contains(build)) {
                    uniqueBuildings.add(build);
                    controllerCount++;
                    foundController = (Controller.ControllerBuild) build;
                }
            }

            for (int i = 0; i < 4; i++) {
                Tile neighbor = current.nearby(i);
                if (neighbor == null || visited.contains(neighbor)) continue;
                Building nb = neighbor.build;
                if (nb instanceof NetworkBuilding) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        boolean valid = (controllerCount == 1);
        for (NetworkBuilding node : nodes) {
            node.controller = valid ? foundController : null;
            node.networkValid = valid;
        }

        validating = false;
    }

    @Override
    public void onProximityAdded() {
        super.onProximityAdded();
        // The new block validates its network itself
        validateNetwork();
        // Neighbors should also double-check (maybe they joined a different network)
        notifyNeighbors();
    }

    @Override
    public void onProximityRemoved() {
        super.onProximityRemoved();
        // When a block is deleted, neighbors recalculate their networks
        notifyNeighbors();
    }

    /** Notifies all neighboring NetworkBuildings that revalidation is required. */
    private void notifyNeighbors() {
        for (int i = 0; i < 4; i++) {
            Building neighbor = nearby(i);
            if (neighbor instanceof NetworkBuilding) {
                ((NetworkBuilding) neighbor).validateNetwork();
            }
        }
    }

    @Override
    public void updateTile() {
        super.updateTile();
        // Protection against controller loss
        if (networkValid && controller == null) {
            validateNetwork();
        }
    }
}