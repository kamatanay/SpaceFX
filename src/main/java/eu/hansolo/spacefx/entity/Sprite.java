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


public abstract class Sprite {
    protected final Random rnd;
    public          Image   image;
    public          double  x;
    public          double  y;
    public          double  r;
    public          double  vX;
    public          double  vY;
    public          double  vR;
    public          double  width;
    public          double  height;
    public          double  size;
    public          double  radius;
    public          boolean toBeRemoved;


    public Sprite() {
        this(null, 0, 0, 0, 0, 0, 0);
    }
    public Sprite(final Image image) {
        this(image, 0, 0, 0, 0, 0, 0);
    }
    public Sprite(final Image image, final double x, final double y) {
        this(image, x, y, 0, 0, 0, 0);
    }
    public Sprite(final Image image, final double x, final double y, final double vX, final double vY) {
        this(image, x, y, 0, vX, vY, 0);
    }
    public Sprite(final Image image, final double x, final double y, final double r, final double vX, final double vY) {
        this(image, x, y, r, vX, vY, 0);
    }
    public Sprite(final Image image, final double x, final double y, final double r, final double vX, final double vY, final double vR) {
        this.rnd         = new Random();
        this.image       = image;
        this.x           = x;
        this.y           = y;
        this.r           = r;
        this.vX          = vX;
        this.vY          = vY;
        this.vR          = vR;
        this.width       = null == image ? 0 : image.getWidth();
        this.height      = null == image ? 0 : image.getHeight();
        this.size        = this.width > this.height ? width : height;
        this.radius      = this.size * 0.5;
        this.toBeRemoved = false;
    }


    public void init() {};

    public void respawn() {}

    public abstract void update();
    
    // Getters and Setters for proper encapsulation
    public Image getImage() { return image; }
    public void setImage(Image image) { 
        this.image = image;
        if (image != null) {
            this.width = image.getWidth();
            this.height = image.getHeight();
            this.size = this.width > this.height ? width : height;
            this.radius = this.size * 0.5;
        }
    }
    
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    
    public double getR() { return r; }
    public void setR(double r) { this.r = r; }
    
    public double getVX() { return vX; }
    public void setVX(double vX) { this.vX = vX; }
    
    public double getVY() { return vY; }
    public void setVY(double vY) { this.vY = vY; }
    
    public double getVR() { return vR; }
    public void setVR(double vR) { this.vR = vR; }
    
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getSize() { return size; }
    public double getRadius() { return radius; }
    
    public boolean isToBeRemoved() { return toBeRemoved; }
    public void setToBeRemoved(boolean toBeRemoved) { this.toBeRemoved = toBeRemoved; }
}

