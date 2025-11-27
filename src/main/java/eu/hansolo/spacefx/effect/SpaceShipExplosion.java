/*
 * Copyright (c) 2020 by Gerrit Grunwald
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.hansolo.spacefx.effect;

import eu.hansolo.spacefx.entity.AnimatedSprite;


public class SpaceShipExplosion extends AnimatedSprite {
    
    private SpaceShipRespawnCallback respawnCallback;

    public SpaceShipExplosion(final double x, final double y, final double vX, final double vY) {
        super(x, y, vX, vY, 8, 6, 1.0);
    }
    
    public void setRespawnCallback(SpaceShipRespawnCallback callback) {
        this.respawnCallback = callback;
    }


    @Override public void update() {
        countX++;
        if (countX == maxFrameX) {
            countX = 0;
            countY++;
            if (countY == maxFrameY) {
                countY = 0;
            }
            if (countX == 0 && countY == 0) {
                if (respawnCallback != null) {
                    respawnCallback.onRespawn();
                }
            }
        }
    }
    
    public interface SpaceShipRespawnCallback {
        void onRespawn();
    }
}

