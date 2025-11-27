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


public class EnemyRocketExplosion extends AnimatedSprite {

    public EnemyRocketExplosion(final double x, final double y, final double vX, final double vY, final double scale) {
        super(x, y, vX, vY, 4, 7, scale);
    }


    @Override public void update() {
        x += vX;
        y += vY;

        countX++;
        if (countX == maxFrameX) {
            countY++;
            if (countX == maxFrameX && countY == maxFrameY) {
                toBeRemoved = true;
            }
            countX = 0;
            if (countY == maxFrameY) {
                countY = 0;
            }
        }
    }
}

