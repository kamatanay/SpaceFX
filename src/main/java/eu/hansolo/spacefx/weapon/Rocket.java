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

import eu.hansolo.spacefx.entity.Sprite;
import javafx.scene.image.Image;

import static eu.hansolo.spacefx.Config.ROCKET_SPEED;


public class Rocket extends Sprite {
    public double halfWidth;
    public double halfHeight;


    public Rocket(final Image image, final double x, final double y) {
        super(image, x, y - image.getHeight(), 0, ROCKET_SPEED);
        halfWidth  = width * 0.5;
        halfHeight = height * 0.5;
    }


    @Override public void update() {
        y -= vY;
        if (y < -size) {
            toBeRemoved = true;
        }
    }
}

