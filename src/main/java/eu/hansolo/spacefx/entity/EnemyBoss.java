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
import eu.hansolo.spacefx.Level;
import javafx.scene.image.Image;

import static eu.hansolo.spacefx.Config.*;


public class EnemyBoss extends Sprite {
    private static final int       MAX_VALUE            = 100;
    private static final long      TIME_BETWEEN_SHOTS   = 500_000_000l;
    private static final long      TIME_BETWEEN_ROCKETS = 5_000_000_000l;
    private static final double    HALF_ANGLE_OF_SIGHT  = 10;
    private final        SpaceShip spaceShip;
    private              double    dX;
    private              double    dY;
    private              double    dist;
    private              double    factor;
    public               int       value;
    public               int       hits;
    private              long      lastShot;
    private              long      lastRocket;
    private              boolean   hasRockets;
    
    // Callbacks
    private WeaponSpawnCallback weaponSpawnCallback;
    private Level level;


    public EnemyBoss(final SpaceShip spaceShip, final Image image, final boolean hasRockets) {
        super(image);
        this.spaceShip  = spaceShip;
        this.hasRockets = hasRockets;
        init();
    }


    @Override public void init() {
        // Position
        x = rnd.nextDouble() * WIDTH;
        y = -image.getHeight();

        // Value
        value = rnd.nextInt(MAX_VALUE) + 1;

        width  = image.getWidth();
        height = image.getHeight();
        size   = width > height ? width : height;
        radius = size * 0.5;

        // Velocity
        vX = 0;
        vY = ENEMY_BOSS_SPEED;

        // No of hits
        hits = 5;
    }

    @Override public void update() {
        dX     = spaceShip.x - x;
        dY     = spaceShip.y - y;
        dist   = Math.sqrt(dX * dX + dY * dY);
        factor = ENEMY_BOSS_SPEED / dist;
        if (spaceShip.isVulnerable && y < OUT_OF_SENSING_HEIGHT) {
            vX = dX * factor;
            vY = dY * factor;
        }

        x += vX;
        y += vY;

        r = Math.toDegrees(Math.atan2(vY, vX)) - 90;

        long now = System.nanoTime();

        if (hasRockets) {
            if (now - lastRocket > TIME_BETWEEN_ROCKETS) {
                double[] p0 = { x, y };
                double[] p1 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vX, y + HEIGHT * vY, x, y, -HALF_ANGLE_OF_SIGHT);
                double[] p2 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vX, y + HEIGHT * vY, x, y, HALF_ANGLE_OF_SIGHT);

                double area = 0.5 * (-p1[1] * p2[0] + p0[1] * (-p1[0] + p2[0]) + p0[0] * (p1[1] - p2[1]) + p1[0] * p2[1]);
                double s    = 1 / (2 * area) * (p0[1] * p2[0] - p0[0] * p2[1] + (p2[1] - p0[1]) * spaceShip.x + (p0[0] - p2[0]) * spaceShip.y);
                double t    = 1 / (2 * area) * (p0[0] * p1[1] - p0[1] * p1[0] + (p0[1] - p1[1]) * spaceShip.x + (p1[0] - p0[0]) * spaceShip.y);
                if (s > 0 && t > 0 && 1 - s - t > 0) {
                    if (weaponSpawnCallback != null) {
                        weaponSpawnCallback.spawnEnemyBossRocket(x, y);
                    }
                    lastRocket = now;
                }
            }
        } else {
            if (now - lastShot > TIME_BETWEEN_SHOTS) {
                double[] p0 = { x, y };
                double[] p1 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vX, y + HEIGHT * vY, x, y, -HALF_ANGLE_OF_SIGHT);
                double[] p2 = Helper.rotatePointAroundRotationCenter(x + HEIGHT * vX, y + HEIGHT * vY, x, y, HALF_ANGLE_OF_SIGHT);

                double area = 0.5 * (-p1[1] * p2[0] + p0[1] * (-p1[0] + p2[0]) + p0[0] * (p1[1] - p2[1]) + p1[0] * p2[1]);
                double s    = 1 / (2 * area) * (p0[1] * p2[0] - p0[0] * p2[1] + (p2[1] - p0[1]) * spaceShip.x + (p0[0] - p2[0]) * spaceShip.y);
                double t    = 1 / (2 * area) * (p0[0] * p1[1] - p0[1] * p1[0] + (p0[1] - p1[1]) * spaceShip.x + (p1[0] - p0[0]) * spaceShip.y);
                if (s > 0 && t > 0 && 1 - s - t > 0) {
                    if (weaponSpawnCallback != null) {
                        weaponSpawnCallback.spawnEnemyBossTorpedo(x, y, vX, vY);
                    }
                    lastShot = now;
                }
            }
        }

        if (level != null) {
            switch (hits) {
                case 5: image = level.getEnemyBossImg4();break;
                case 4: image = level.getEnemyBossImg3();break;
                case 3: image = level.getEnemyBossImg2();break;
                case 2: image = level.getEnemyBossImg1();break;
                case 1: image = level.getEnemyBossImg0();break;
            }
        }

        // Remove enemy boss
        if(x < -size || x - radius > WIDTH || y - height > HEIGHT) {
            toBeRemoved = true;
        }
    }
    
    public void setWeaponSpawnCallback(WeaponSpawnCallback callback) {
        this.weaponSpawnCallback = callback;
    }
    
    public void setLevel(Level level) {
        this.level = level;
    }
    
    // Callback interface
    public interface WeaponSpawnCallback {
        void spawnEnemyBossTorpedo(double x, double y, double vX, double vY);
        void spawnEnemyBossRocket(double x, double y);
    }
}

