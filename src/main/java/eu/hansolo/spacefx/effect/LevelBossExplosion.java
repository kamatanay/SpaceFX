/*
 * Copyright (c) 2020 by Gerrit Grunwald
 */

package eu.hansolo.spacefx.effect;

import eu.hansolo.spacefx.entity.AnimatedSprite;

public class LevelBossExplosion extends AnimatedSprite {
    public LevelBossExplosion(final double x, final double y, final double vX, final double vY, final double scale) {
        super(x, y, vX, vY, 8, 3, scale);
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
