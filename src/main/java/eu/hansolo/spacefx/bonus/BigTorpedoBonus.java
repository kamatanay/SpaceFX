/*
 * Copyright (c) 2020 by Gerrit Grunwald
 */

package eu.hansolo.spacefx.bonus;

import eu.hansolo.spacefx.entity.Bonus;
import javafx.scene.image.Image;

import static eu.hansolo.spacefx.Config.*;

public class BigTorpedoBonus extends Bonus {

    public BigTorpedoBonus(final Image image) {
        super(image);
        init();
    }

    @Override public void init() {
        x = rnd.nextDouble() * WIDTH;
        y = -image.getHeight();
        rot = 0;

        vYVariation = (rnd.nextDouble() * 0.5) + 0.2;

        width = image.getWidth();
        height = image.getHeight();
        size = width > height ? width : height;
        radius = size * 0.5;
        imgCenterX = image.getWidth() * 0.5;
        imgCenterY = image.getHeight() * 0.5;

        if (x < FIRST_QUARTER_WIDTH) {
            vX = rnd.nextDouble() * VELOCITY_FACTOR_X;
        } else if (x > LAST_QUARTER_WIDTH) {
            vX = -rnd.nextDouble() * VELOCITY_FACTOR_X;
        } else {
            vX = ((rnd.nextDouble() * xVariation) - xVariation * 0.5) * VELOCITY_FACTOR_X;
        }
        vY = (((rnd.nextDouble() * 1.5) + minSpeedY) * vYVariation) * VELOCITY_FACTOR_Y;
        vR = (((rnd.nextDouble()) * 0.5) + minRotationR) * VELOCITY_FACTOR_R;
        rotateRight = rnd.nextBoolean();
    }

    @Override public void update() {
        x += vX;
        y += vY;

        cX = x + imgCenterX;
        cY = y + imgCenterY;

        if (rotateRight) {
            rot += vR;
            if (rot > 360) { rot = 0; }
        } else {
            rot -= vR;
            if (rot < 0) { rot = 360; }
        }

        if (x < -size || x - radius > WIDTH || y - height > HEIGHT) {
            toBeRemoved = true;
        }
    }
}
