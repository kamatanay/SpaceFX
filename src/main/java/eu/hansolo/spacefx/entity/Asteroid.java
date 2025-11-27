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

import javafx.scene.image.Image;

import java.util.Random;

import static eu.hansolo.spacefx.Config.*;


public class Asteroid extends Sprite {
    private static final int     MAX_VALUE      = 10;
    private final        Random  rnd            = new Random();
    private final        double  xVariation     = 2;
    private final        double  minSpeedY      = 2;
    private final        double  minRotationR   = 0.1;
    public               double  imgCenterX;
    public               double  imgCenterY;
    public               double  radius;
    public               double  cX;
    public               double  cY;
    public               double  rot;
    private              boolean rotateRight;
    public               double  scale;
    private              double  vYVariation;
    public               int     value;
    public               int     hits;
    
    private Image[] asteroidImages;


    public Asteroid(final Image image) {
        super(image);
        init();
    }
    
    public void setAsteroidImages(Image[] images) {
        this.asteroidImages = images;
    }


    @Override public void init() {
        // Position
        x   = rnd.nextDouble() * WIDTH;
        y   = -image.getHeight();
        rot = 0;

        // Random Size
        scale = (rnd.nextDouble() * 0.4) + 0.4;

        // No of hits (0.2 - 0.8)
        hits = (int) (scale * 5.0);

        // Value
        value = (int) (1 / scale * MAX_VALUE);

        // Random Speed
        vYVariation = (rnd.nextDouble() * 0.5) + 0.2;

        width      = image.getWidth() * scale;
        height     = image.getHeight() * scale;
        size       = width > height ? width : height;
        radius     = size * 0.5;
        imgCenterX = image.getWidth() * 0.5;
        imgCenterY = image.getHeight() * 0.5;

        // Velocity
        vX          = ((rnd.nextDouble() * xVariation) - xVariation * 0.5) * VELOCITY_FACTOR_X;
        vY          = (((rnd.nextDouble() * 1.5) + minSpeedY * 1/scale) * vYVariation) * VELOCITY_FACTOR_Y;
        vR          = ((rnd.nextDouble() * 0.5) + minRotationR) * VELOCITY_FACTOR_R;
        rotateRight = rnd.nextBoolean();
    }

    @Override public void respawn() {
        if (asteroidImages != null && asteroidImages.length > 0) {
            this.image = asteroidImages[rnd.nextInt(asteroidImages.length)];
        }
        init();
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

        // Respawn asteroid
        if(x < -size || x - radius > WIDTH || y - height > HEIGHT) {
            respawn();
        }
    }
}

