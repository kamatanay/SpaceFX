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

import static eu.hansolo.spacefx.Config.HEIGHT;
import static eu.hansolo.spacefx.Config.WIDTH;


public class BigTorpedo extends Sprite {

    public BigTorpedo(final Image image, final double x, final double y, final double vX, final double vY, final double r) {
        super(image, x, y, r, vX, vY);
    }


    @Override public void update() {
        x += vX;
        y += vY;
        if (x < -width || x > WIDTH + width || y < -height || y > HEIGHT + height) {
            toBeRemoved = true;
        }
    }
}

