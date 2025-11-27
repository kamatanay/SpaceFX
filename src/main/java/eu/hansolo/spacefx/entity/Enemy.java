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

import eu.hansolo.spacefx.Helper;
import eu.hansolo.spacefx.WaveType;
import javafx.scene.image.Image;

import static eu.hansolo.spacefx.Config.*;


public class Enemy extends Sprite {
    public static final  long      TIME_BETWEEN_SHOTS  = 500_000_000l;
    public static final  long      TIME_BETWEEN_BOMBS  = 1_000_000_000l;
    public static final  double    HALF_ANGLE_OF_SIGHT = 5;
    private static final double    BOMB_RANGE          = 10;
    private static final int       MAX_VALUE           = 50;
    private final        WaveType  waveType;
    public               int       frameCounter;
    private              SpaceShip spaceShip;
    public               boolean   canFire;
    public               boolean   canBomb;
    public               boolean   smart;
    private              int       noOfBombs;
    private              double    oldX;
    private              double    oldY;
    private              double    dX;
    private              double    dY;
    private              double    dist;
    private              double    factor;
    public               int       value;
    public               long      lastShot;
    public               long      lastBomb;
    public               boolean   toBeRemoved;
    
    // Callbacks for spawning
    private WeaponSpawnCallback weaponSpawnCallback;
    private BombTimingCallback bombTimingCallback;


    public Enemy(final WaveType waveType, final SpaceShip spaceShip, final Image image, final boolean canFire, final boolean canBomb) {
        this(waveType, spaceShip, image, canFire, canBomb, false);
    }
    public Enemy(final WaveType waveType, final SpaceShip spaceShip, final Image image, final boolean canFire, final boolean canBomb, final boolean smart) {
        super(image);
        this.waveType     = waveType;
        this.frameCounter = 0;
        this.spaceShip    = spaceShip;
        this.canFire      = canFire;
        this.canBomb      = canBomb;
        this.noOfBombs    = NO_OF_ENEMY_BOMBS;
        this.toBeRemoved  = false;
        this.smart        = smart;
        init();
    }


    @Override public void init() {
        x    = waveType.coordinates.get(0).x;
        y    = waveType.coordinates.get(0).y;
        r    = waveType.coordinates.get(0).r;
        oldX = x;
        oldY = y;

        // Value
        value = rnd.nextInt(MAX_VALUE) + 1;

        width  = image.getWidth();
        height = image.getHeight();
        size   = width > height ? width : height;
        radius = size * 0.5;

        // Velocity
        vX = 0;
        vY = 1;

        lastShot = System.nanoTime();
    }

    @Override public void update() {
        if (toBeRemoved) { return; }
        oldX = x;
        oldY = y;
        if (smart) {
            dX     = spaceShip.x - x;
            dY     = spaceShip.y - y;
            dist   = Math.sqrt(dX * dX + dY * dY);
            factor = ENEMY_SPEED / dist;
            if (spaceShip.isVulnerable && spaceShip.y > y && y < OUT_OF_SENSING_HEIGHT) {
                vX = dX * factor;
                vY = dY * factor;
            }
            x += vX;
            y += vY;
            r = Math.toDegrees(Math.atan2(vY, vX)) - 90;
        } else {
            x  = waveType.coordinates.get(frameCounter).x;
            y  = waveType.coordinates.get(frameCounter).y;
            r  = waveType.coordinates.get(frameCounter).r;
            vX = x - oldX;
            vY = y - oldY;
        }

        long now = System.nanoTime();

        if (canFire) {
            if (now - lastShot > TIME_BETWEEN_SHOTS) {
                double[] p0 = { x, y };
                double[] p1 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vX, y + HEIGHT * vY, x, y, -HALF_ANGLE_OF_SIGHT);
                double[] p2 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vX, y + HEIGHT * vY, x, y, HALF_ANGLE_OF_SIGHT);

                double area = 0.5 * (-p1[1] * p2[0] + p0[1] * (-p1[0] + p2[0]) + p0[0] * (p1[1] - p2[1]) + p1[0] * p2[1]);
                double s    = 1 / (2 * area) * (p0[1] * p2[0] - p0[0] * p2[1] + (p2[1] - p0[1]) * spaceShip.x + (p0[0] - p2[0]) * spaceShip.y);
                double t    = 1 / (2 * area) * (p0[0] * p1[1] - p0[1] * p1[0] + (p0[1] - p1[1]) * spaceShip.x + (p1[0] - p0[0]) * spaceShip.y);
                if (s > 0 && t > 0 && 1 - s - t > 0) {
                    if (weaponSpawnCallback != null) {
                        weaponSpawnCallback.spawnEnemyTorpedo(x, y, vX * 2, vY * 2);
                    }
                    lastShot = now;
                }
            }
        }

        if (canBomb && bombTimingCallback != null) {
            long lastBombDropped = bombTimingCallback.getLastBombDropped();
            if (now - lastBombDropped > BOMB_DROP_INTERVAL && noOfBombs > 0) {
                if (now - lastBomb > TIME_BETWEEN_BOMBS && spaceShip.y > y) {
                    if (spaceShip.x > x - BOMB_RANGE && spaceShip.x < x + BOMB_RANGE) {
                        if (weaponSpawnCallback != null) {
                            weaponSpawnCallback.spawnEnemyBomb(x, y);
                        }
                        lastBomb        = now;
                        bombTimingCallback.setLastBombDropped(now);
                        noOfBombs--;
                    }
                }
            }
        }

        // Remove Enemy
        if (smart) {
            if(x < -size || x - radius > WIDTH || y - height > HEIGHT) {
                toBeRemoved = true;
            }
        } else {
            frameCounter++;
            if (frameCounter >= waveType.totalFrames) {
                toBeRemoved = true;
            }
        }
    }
    
    public void setWeaponSpawnCallback(WeaponSpawnCallback callback) {
        this.weaponSpawnCallback = callback;
    }
    
    public void setBombTimingCallback(BombTimingCallback callback) {
        this.bombTimingCallback = callback;
    }
    
    // Callback interfaces
    public interface WeaponSpawnCallback {
        void spawnEnemyTorpedo(double x, double y, double vX, double vY);
        void spawnEnemyBomb(double x, double y);
    }
    
    public interface BombTimingCallback {
        long getLastBombDropped();
        void setLastBombDropped(long time);
    }
}

