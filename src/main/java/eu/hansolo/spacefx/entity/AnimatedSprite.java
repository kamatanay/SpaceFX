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

package eu.hansolo.spacefx.entity;


public abstract class AnimatedSprite extends Sprite {
    public final int    maxFrameX;
    public final int    maxFrameY;
    public       double scale;
    public       int    countX;
    public       int    countY;


    public AnimatedSprite(final int maxFrameX, final int maxFrameY, final double scale) {
        this(0, 0, 0, 0, 0, 0, maxFrameX, maxFrameY, scale);
    }
    public AnimatedSprite(final double x, final double y, final double vX, final double vY, final int maxFrameX, final int maxFrameY, final double scale) {
        this(x, y, 0, vX, vY, 0, maxFrameX, maxFrameY, scale);
    }
    public AnimatedSprite(final double x, final double y, final double r, final double vX, final double vY, final double vR, final int maxFrameX, final int maxFrameY, final double scale) {
        super(null, x, y, r, vX, vY, vR);
        this.maxFrameX = maxFrameX;
        this.maxFrameY = maxFrameY;
        this.scale     = scale;
        this.countX    = 0;
        this.countY    = 0;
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

