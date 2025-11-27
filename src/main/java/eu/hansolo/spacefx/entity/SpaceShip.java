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
import javafx.scene.shape.Circle;

import static eu.hansolo.spacefx.Config.HEIGHT;
import static eu.hansolo.spacefx.Config.WIDTH;


public class SpaceShip extends Sprite {
    private static final long      INVULNERABLE_TIME = 3_000_000_000l;
    private        final Image     imageUp;
    private        final Image     imageDown;
    private              long      born;
    public               boolean   shield;
    public               boolean   isVulnerable;
    private              Circle    shipTouchArea;


    public SpaceShip(final Image image, final Image imageUp, final Image imageDown) {
        super(image);
        this.imageUp   = imageUp;
        this.imageDown = imageDown;
        init();
    }
    
    public SpaceShip(final Image image, final Image imageUp, final Image imageDown, final Circle shipTouchArea) {
        super(image);
        this.imageUp   = imageUp;
        this.imageDown = imageDown;
        this.shipTouchArea = shipTouchArea;
        init();
    }


    @Override public void init() {
        this.born         = System.nanoTime();
        this.x            = WIDTH * 0.5;
        this.y            = HEIGHT - 2 * image.getHeight();
        this.width        = image.getWidth();
        this.height       = image.getHeight();
        this.size         = width > height ? width : height;
        this.radius       = size * 0.5;
        this.vX           = 0;
        this.vY           = 0;
        this.shield       = false;
        this.isVulnerable = false;
    }

    @Override public void respawn() {
        this.vX           = 0;
        this.vY           = 0;
        this.shield       = false;
        this.born         = System.nanoTime();
        this.isVulnerable = false;
    }

    @Override public void update() {
        if (!isVulnerable && System.nanoTime() - born > INVULNERABLE_TIME) {
            isVulnerable = true;
        }
        x += vX;
        y += vY;
        if (x + width * 0.5 > WIDTH) {
            x = WIDTH - width * 0.5;
        }
        if (x - width * 0.5 < 0) {
            x = width * 0.5;
        }
        if (y + height * 0.5 > HEIGHT) {
            y = HEIGHT - height * 0.5;
        }
        if (y - height * 0.5 < 0) {
            y = height * 0.5;
        }
        if (shipTouchArea != null) {
            shipTouchArea.setCenterX(x);
            shipTouchArea.setCenterY(y);
        }
    }
    
    public void setShipTouchArea(Circle shipTouchArea) {
        this.shipTouchArea = shipTouchArea;
    }
    
    // Getters for the different images
    public Image getImageUp() { return imageUp; }
    public Image getImageDown() { return imageDown; }
}

