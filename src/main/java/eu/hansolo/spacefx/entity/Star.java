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

import java.util.Random;

import static eu.hansolo.spacefx.Config.HEIGHT;
import static eu.hansolo.spacefx.Config.WIDTH;


public class Star {
    private final Random rnd        = new Random();
    private final double xVariation = 0;
    private final double minSpeedY  = 4;
    public        double x;
    public        double y;
    public        double size;
    private       double vX;
    private       double vY;
    private       double vYVariation;


    public Star() {
        // Random size
        size = rnd.nextInt(2) + 1;

        // Position
        x = (int)(rnd.nextDouble() * WIDTH);
        y = -size;

        // Random Speed
        vYVariation = (rnd.nextDouble() * 0.5) + 0.2;

        // Velocity
        vX = (int) (Math.round((rnd.nextDouble() * xVariation) - xVariation * 0.5));
        vY = (int) (Math.round(((rnd.nextDouble() * 1.5) + minSpeedY) * vYVariation));
    }


    public void respawn() {
        x = (int) (rnd.nextDouble() * WIDTH);
        y = -size;
    }

    public void update() {
        x += vX;
        y += vY;

        // Respawn star
        if(y > HEIGHT + size) {
            respawn();
        }
    }

}

