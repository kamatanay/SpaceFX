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
import javafx.scene.image.Image;

import static eu.hansolo.spacefx.Config.*;


public class LevelBoss extends Sprite {
    private static final int       MAX_VALUE            = 500;
    private static final long      TIME_BETWEEN_SHOTS   = 400_000_000l;
    private static final long      TIME_BETWEEN_ROCKETS = 3_500_000_000l;
    private static final long      TIME_BETWEEN_BOMBS   = 2_500_000_000l;
    private static final double    HALF_ANGLE_OF_SIGHT  = 22;
    private static final double    BOMB_RANGE           = 50;
    private static final long      WAITING_PHASE        = 10_000_000_000l;
    private final        SpaceShip spaceShip;
    private              double    dX;
    private              double    dY;
    private              double    dist;
    private              double    factor;
    private              double    weaponSpawnY;
    private              double    vpX;
    private              double    vpY;
    public               int       value;
    public               int       hits;
    private              long      lastShot;
    private              long      lastRocket;
    private              boolean   hasRockets;
    private              boolean   hasBombs;
    private              long      waitingStart;
    
    // Callbacks
    private WeaponSpawnCallback weaponSpawnCallback;
    private LevelChangeCallback levelChangeCallback;
    private BombTimingCallback bombTimingCallback;


    public LevelBoss(final SpaceShip spaceShip, final Image image, final boolean hasRockets, final boolean hasBombs) {
        super(image);
        this.spaceShip  = spaceShip;
        this.hasRockets = hasRockets;
        this.hasBombs   = hasBombs;
        init();
    }


    @Override public void init() {
        // Position
        x = 0.5 * WIDTH;
        y = -image.getHeight();

        // Value
        value = MAX_VALUE;

        width        = image.getWidth();
        height       = image.getHeight();
        weaponSpawnY = height * 0.4;
        size         = width > height ? width : height;
        radius       = size * 0.5;

        // Velocity
        vX = 0;
        vY = LEVEL_BOSS_SPEED;

        // Rotation
        r = 0;

        // No of hits
        hits = 80;

        waitingStart = 0;
    }

    @Override public void update() {
        if (y < height * 0.6) {
            // Approaching
            vY = LEVEL_BOSS_SPEED;
        } else {
            if (waitingStart == 0) {
                waitingStart = System.nanoTime();
            }
            dX     = spaceShip.x - x;
            dY     = spaceShip.y - y;
            dist   = Math.sqrt(dX * dX + dY * dY);
            factor = LEVEL_BOSS_SPEED / dist;
            vpX    = dX * factor;
            vpY    = dY * factor;

            if (System.nanoTime() < waitingStart + WAITING_PHASE) {
                // Waiting
                vX = dX * factor * 10;
                vY = 0;
            } else if (y < OUT_OF_SENSING_HEIGHT) {
                // Attacking
                vX = vpX;
                vY = vpY;
                r  = Math.toDegrees(Math.atan2(vY, vX)) - 90;
            }
        }

        x += vX;
        y += vY;

        long now = System.nanoTime();

        if (hasRockets) {
            if (now - lastRocket > TIME_BETWEEN_ROCKETS) {
                double[] p0 = { x, y };
                double[] p1 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vpX, y + HEIGHT * vpY, x, y, -HALF_ANGLE_OF_SIGHT);
                double[] p2 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vpX, y + HEIGHT * vpY, x, y, HALF_ANGLE_OF_SIGHT);

                double area = 0.5 * (-p1[1] * p2[0] + p0[1] * (-p1[0] + p2[0]) + p0[0] * (p1[1] - p2[1]) + p1[0] * p2[1]);
                double s    = 1 / (2 * area) * (p0[1] * p2[0] - p0[0] * p2[1] + (p2[1] - p0[1]) * spaceShip.x + (p0[0] - p2[0]) * spaceShip.y);
                double t    = 1 / (2 * area) * (p0[0] * p1[1] - p0[1] * p1[0] + (p0[1] - p1[1]) * spaceShip.x + (p1[0] - p0[0]) * spaceShip.y);
                if (s > 0 && t > 0 && 1 - s - t > 0) {
                    if (weaponSpawnCallback != null) {
                        weaponSpawnCallback.spawnLevelBossRocket(x, y + weaponSpawnY);
                    }
                    lastRocket = now;
                }
            }
        }
        if (hasBombs && bombTimingCallback != null) {
            long lastBombDropped = bombTimingCallback.getLastBombDropped();
            if (now - lastBombDropped > TIME_BETWEEN_BOMBS && spaceShip.y > y) {
                if (spaceShip.x > x - BOMB_RANGE && spaceShip.x < x + BOMB_RANGE) {
                    if (weaponSpawnCallback != null) {
                        weaponSpawnCallback.spawnLevelBossBomb(x, y);
                    }
                    bombTimingCallback.setLastBombDropped(now);
                }
            }
        }

        if (now - lastShot > TIME_BETWEEN_SHOTS) {
            double[] p0 = { x, y };
            double[] p1 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vpX, y + HEIGHT * vpY, x, y, -HALF_ANGLE_OF_SIGHT);
            double[] p2 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vpX, y + HEIGHT * vpY, x, y, HALF_ANGLE_OF_SIGHT);

            double area = 0.5 * (-p1[1] * p2[0] + p0[1] * (-p1[0] + p2[0]) + p0[0] * (p1[1] - p2[1]) + p1[0] * p2[1]);
            double s    = 1 / (2 * area) * (p0[1] * p2[0] - p0[0] * p2[1] + (p2[1] - p0[1]) * spaceShip.x + (p0[0] - p2[0]) * spaceShip.y);
            double t    = 1 / (2 * area) * (p0[0] * p1[1] - p0[1] * p1[0] + (p0[1] - p1[1]) * spaceShip.x + (p1[0] - p0[0]) * spaceShip.y);
            if (s > 0 && t > 0 && 1 - s - t > 0) {
                double[] tp = Helper.rotatePointAroundRotationCenter(x, y + radius, x, y, r);
                if (weaponSpawnCallback != null) {
                    weaponSpawnCallback.spawnLevelBossTorpedo(tp[0], tp[1], vX, vY, r);
                }
                lastShot = now;
            }
        }

        // Remove level boss
        if(x < -size || x - radius > WIDTH || y - height > HEIGHT) {
            toBeRemoved = true;
            if (levelChangeCallback != null) {
                levelChangeCallback.nextLevel();
            }
        }
    }
    
    public void setWeaponSpawnCallback(WeaponSpawnCallback callback) {
        this.weaponSpawnCallback = callback;
    }
    
    public void setLevelChangeCallback(LevelChangeCallback callback) {
        this.levelChangeCallback = callback;
    }
    
    public void setBombTimingCallback(BombTimingCallback callback) {
        this.bombTimingCallback = callback;
    }
    
    // Callback interfaces
    public interface WeaponSpawnCallback {
        void spawnLevelBossTorpedo(double x, double y, double vX, double vY, double r);
        void spawnLevelBossRocket(double x, double y);
        void spawnLevelBossBomb(double x, double y);
    }
    
    public interface LevelChangeCallback {
        void nextLevel();
    }
    
    public interface BombTimingCallback {
        long getLastBombDropped();
        void setLastBombDropped(long time);
    }
}

