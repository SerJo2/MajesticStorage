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

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import mindustry.content.Items;
import mindustry.gen.Building;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;

import static MajesticStorage.MajesticStorageMod.mod_prefix;
import static mindustry.type.ItemStack.with;

/**
 * A cable is the connecting link in a network.
 * Displayed textures change rotate by connections.
 */
public class Cable extends Block {

    private TextureRegion straightH, straightV, corner, tShape, cross, end, isolated;

    public Cable(String name) {
        super(name);
        update = true;
        solid = false;
        hasPower = false;
        category = Category.distribution;
        buildVisibility = BuildVisibility.shown;
        requirements(Category.distribution, with(Items.copper, 5, Items.silicon, 2));
    }

    @Override
    public void load() {
        super.load();
        // sprites/
        straightH = Core.atlas.find(mod_prefix + "cable-straight-h");
        straightV = Core.atlas.find(mod_prefix + "cable-straight-v");
        corner   = Core.atlas.find(mod_prefix + "cable-corner");
        tShape   = Core.atlas.find(mod_prefix + "cable-t");
        cross    = Core.atlas.find(mod_prefix + "cable-cross");
        end      = Core.atlas.find(mod_prefix + "cable-end");
        isolated = Core.atlas.find(mod_prefix + "cable-isolated", end); // fallback

        region = straightH;
    }

    public class CableBuild extends NetworkBuilding {
        private int blendbits = 0; // bit mask (0-right, 1-up, 2-left, 3-bot)

        @Override
        public void updateTile() {
            super.updateTile();
            updateBlending();
        }

        @Override
        public void onProximityUpdate() {
            super.onProximityUpdate();
            updateBlending();
        }

        /** Determines which blocks the cables are connected to. */
        private void updateBlending() {
            int bits = 0;
            for (int i = 0; i < 4; i++) {
                Building other = nearby(i);
                if (other != null && isNetworkBlock(other)) {
                    bits |= (1 << i);
                }
            }
            if (blendbits != bits) {
                blendbits = bits;
            }
        }

        private boolean isNetworkBlock(Building other) {
            return other.block instanceof Cable ||
                    other.block instanceof InputBus ||
                    other.block instanceof OutputBus ||
                    other.block instanceof Controller;
        }

        @Override
        public void draw() {
            TextureRegion region = getRegionForBits(blendbits);
            if (region == null) {
                // Fallback
                Draw.color(Color.red);
                Fill.rect(x, y, 8f, 8f);
                Draw.color();
                return;
            }
            float rotation = getRotationForBits(blendbits);
            Draw.rect(region, x, y, rotation);
        }

        /** Returns a texture based on the number and location of connections. */
        private TextureRegion getRegionForBits(int bits) {
            int count = Integer.bitCount(bits);
            switch (count) {
                case 0: return isolated;
                case 1: return end;
                case 2:
                    // Straights (right<->left или up<->down)
                    if ((bits & 0b0101) == 0b0101) return straightH; // bits 0 и 2
                    if ((bits & 0b1010) == 0b1010) return straightV; // bits 1 и 3
                    return corner;
                case 3: return tShape;
                case 4: return cross;
                default: return isolated;
            }
        }

        /** Returns the texture rotation angle in degrees. */
        private float getRotationForBits(int bits) {
            int count = Integer.bitCount(bits);
            switch (count) {
                case 0:
                case 4:
                    return 0f;

                case 1: {
                    int bit = Integer.numberOfTrailingZeros(bits);
                    switch (bit) {
                        case 0: return 270f; // right
                        case 1: return 0f;   // up
                        case 2: return 90f;  // left
                        case 3: return 180f; // bot
                        default: return 0f;
                    }
                }

                case 2: {
                    // Angle for corner joints
                    int b1 = Integer.numberOfTrailingZeros(bits);
                    int b2 = Integer.numberOfTrailingZeros(bits & ~(1 << b1));
                    for (int r = 0; r < 4; r++) {
                        int rb1 = (b1 - r + 4) % 4;
                        int rb2 = (b2 - r + 4) % 4;
                        if ((rb1 == 1 && rb2 == 0) || (rb1 == 0 && rb2 == 1)) {
                            return r * 90f;
                        }
                    }
                    return 0f;
                }

                case 3: {
                    // For T-shaped: rotate so that the missing connection is at the bottom
                    int missing = 0;
                    for (int i = 0; i < 4; i++) {
                        if ((bits & (1 << i)) == 0) {
                            missing = i;
                            break;
                        }
                    }
                    switch (missing) {
                        case 0: return 180f;
                        case 1: return 270f;
                        case 2: return 0f;
                        case 3: return 90f;
                        default: return 0f;
                    }
                }

                default:
                    return 0f;
            }
        }
    }
}