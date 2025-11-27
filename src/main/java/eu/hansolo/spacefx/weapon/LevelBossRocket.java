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

package eu.hansolo.spacefx.weapon;

import eu.hansolo.spacefx.entity.SpaceShip;
import eu.hansolo.spacefx.entity.Sprite;
import javafx.scene.image.Image;

import static eu.hansolo.spacefx.Config.ENEMY_BOSS_ROCKET_SPEED;
import static eu.hansolo.spacefx.Config.HEIGHT;
import static eu.hansolo.spacefx.Config.WIDTH;


public class LevelBossRocket extends Sprite {
    public final  long      rocketLifespan = 3_000_000_000l;
    private final SpaceShip spaceShip;
    public        long      born;
    private       double    dX;
    private       double    dY;
    private       double    dist;
    private       double    factor;


    public LevelBossRocket(final SpaceShip spaceShip, final Image image, final double x, final double y) {
        super(image, x - image.getWidth() / 2.0, y, 0, 1);
        this.spaceShip = spaceShip;
        this.born      = System.nanoTime();
    }


    @Override public void update() {
        dX     = spaceShip.x - x;
        dY     = spaceShip.y - y;
        dist   = Math.sqrt(dX * dX + dY * dY);
        factor = ENEMY_BOSS_ROCKET_SPEED / dist;
        if (spaceShip.y > y) {
            vX = dX * factor;
            vY = dY * factor;
        }

        x += vX;
        y += vY;

        r = Math.toDegrees(Math.atan2(vY, vX)) - 90;

        if (x < 0 || x > WIDTH || y < 0 || y > HEIGHT) {
            toBeRemoved = true;
        }
        
        // Note: Lifespan check and explosion spawning handled in SpaceFXView
    }
}

