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

import eu.hansolo.spacefx.WaveType;
import eu.hansolo.spacefx.effect.Explosion;
import eu.hansolo.spacefx.effect.RocketExplosion;
import eu.hansolo.spacefx.effect.SpaceShipExplosion;
import eu.hansolo.spacefx.manager.CollisionManager;
import eu.hansolo.spacefx.manager.GameStateManager;
import eu.hansolo.spacefx.manager.ResourceManager;
import eu.hansolo.spacefx.weapon.BigTorpedo;
import eu.hansolo.spacefx.weapon.Rocket;
import eu.hansolo.spacefx.weapon.Torpedo;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.media.AudioClip;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static eu.hansolo.spacefx.Config.*;

/**
 * Represents a wave of enemies that attack in formation
 */
public class Wave {
    // Callback interface for game events
    public interface WaveEventListener {
        void onEnemyDestroyed(int scoreValue);
        void onSpaceShipHit();
        void onGameOver();
        void playSound(AudioClip sound);
    }
    
    private static final long                ENEMY_SPAWN_INTERVAL = 250_000_000l;
    private static final Random              RND                  = new Random();
    private final        WaveType            waveType1;
    private final        WaveType            waveType2;
    private final        SpaceShip           spaceShip;
    private final        int                 noOfEnemies;
    private final        int                 noOfSmartEnemies;
    private final        Image               image;
    private final        boolean             canFire;
    private final        boolean             canBomb;
    private final        List<Enemy>         enemies;
    private final        List<Enemy>         smartEnemies;
    private final        WaveEventListener   eventListener;
    private final        ResourceManager     resourceManager;
    private final        GameStateManager    gameStateManager;
    private final        CollisionManager    collisionManager;
    private final        double              deflectorShieldRadius;
    private final        SpaceShipExplosion  spaceShipExplosion;
    private final        List<Torpedo>       torpedos;
    private final        List<BigTorpedo>    bigTorpedos;
    private final        List<Rocket>        rockets;
    private final        List<Explosion>     explosions;
    private final        List<RocketExplosion> rocketExplosions;
    private              int                 enemiesSpawned;
    private              long                lastEnemySpawned;
    private              boolean             alternateWaveType;
    private              boolean             toggle;
    private              boolean             isRunning;
    private              boolean             hasBeenHit;


    public Wave(final WaveType waveType, final SpaceShip spaceShip, final int noOfEnemies, final Image image, 
                final boolean canFire, final boolean canBomb, final WaveEventListener eventListener,
                final ResourceManager resourceManager, final GameStateManager gameStateManager,
                final CollisionManager collisionManager, final double deflectorShieldRadius,
                final SpaceShipExplosion spaceShipExplosion,
                final List<Torpedo> torpedos, final List<BigTorpedo> bigTorpedos, final List<Rocket> rockets,
                final List<Explosion> explosions, final List<RocketExplosion> rocketExplosions) {
        this(waveType, null, spaceShip, noOfEnemies, image, canFire, canBomb, eventListener,
             resourceManager, gameStateManager, collisionManager, deflectorShieldRadius,
             spaceShipExplosion, torpedos, bigTorpedos, rockets, explosions, rocketExplosions);
    }
    
    public Wave(final WaveType waveType1, final WaveType waveType2, final SpaceShip spaceShip, final int noOfEnemies, 
                final Image image, final boolean canFire, final boolean canBomb, final WaveEventListener eventListener,
                final ResourceManager resourceManager, final GameStateManager gameStateManager,
                final CollisionManager collisionManager, final double deflectorShieldRadius,
                final SpaceShipExplosion spaceShipExplosion,
                final List<Torpedo> torpedos, final List<BigTorpedo> bigTorpedos, final List<Rocket> rockets,
                final List<Explosion> explosions, final List<RocketExplosion> rocketExplosions) {
        if (null == waveType1) { throw new IllegalArgumentException("You need at least define waveType1."); }
        this.waveType1            = waveType1;
        this.waveType2            = waveType2;
        this.spaceShip            = spaceShip;
        this.noOfEnemies          = noOfEnemies;
        this.noOfSmartEnemies     = gameStateManager.getLevel().getDifficulty().noOfSmartEnemies;
        this.image                = image;
        this.canFire              = canFire;
        this.canBomb              = canBomb;
        this.eventListener        = eventListener;
        this.resourceManager      = resourceManager;
        this.gameStateManager     = gameStateManager;
        this.collisionManager     = collisionManager;
        this.deflectorShieldRadius = deflectorShieldRadius;
        this.spaceShipExplosion   = spaceShipExplosion;
        this.torpedos             = torpedos;
        this.bigTorpedos          = bigTorpedos;
        this.rockets              = rockets;
        this.explosions           = explosions;
        this.rocketExplosions     = rocketExplosions;
        this.enemies              = new ArrayList<>(noOfEnemies);
        this.smartEnemies         = new ArrayList<>();
        this.enemiesSpawned       = 0;
        this.alternateWaveType    = null == waveType2 ? false : true;
        this.toggle               = true;
        this.isRunning            = true;
        this.hasBeenHit           = false;
    }


    public void update(final GraphicsContext ctx) {
        if (isRunning) {
            if (enemiesSpawned < noOfEnemies && System.nanoTime() - lastEnemySpawned > ENEMY_SPAWN_INTERVAL) {
                Enemy enemy = spawnEnemy();
                if (smartEnemies.size() < gameStateManager.getLevel().getDifficulty().noOfSmartEnemies && RND.nextBoolean()) {
                    smartEnemies.add(enemy);
                }
                lastEnemySpawned = System.nanoTime();
            }

            enemies.forEach(enemy -> {
                if (gameStateManager.getLevel().getIndex() > 1 &&
                    !enemy.smart &&
                    enemy.frameCounter > waveType1.totalFrames * 0.35 &&
                    smartEnemies.contains(enemy)) {
                    enemy.smart = RND.nextBoolean();
                }

                enemy.update();

                ctx.save();
                ctx.translate(enemy.x - enemy.radius, enemy.y - enemy.radius);
                ctx.save();
                ctx.translate(enemy.radius, enemy.radius);
                ctx.rotate(enemy.r);
                ctx.translate(-enemy.radius, -enemy.radius);
                ctx.drawImage(enemy.image, 0, 0);
                ctx.restore();
                ctx.restore();

                // Check for torpedo hits
                for (Torpedo torpedo : torpedos) {
                    if (collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, enemy.x, enemy.y, enemy.radius)) {
                        explosions.add(new Explosion(enemy.x - EXPLOSION_FRAME_WIDTH * 0.25, enemy.y - EXPLOSION_FRAME_HEIGHT * 0.25, enemy.vX, enemy.vY, 0.35));
                        eventListener.onEnemyDestroyed(enemy.value);
                        enemy.toBeRemoved = true;
                        torpedo.toBeRemoved = true;
                        eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                    }
                }

                // Check for bigTorpedo hits
                for (BigTorpedo bigTorpedo : bigTorpedos) {
                    if (collisionManager.isHitCircleCircle(bigTorpedo.x, bigTorpedo.y, bigTorpedo.radius, enemy.x, enemy.y, enemy.radius)) {
                        explosions.add(new Explosion(enemy.x - EXPLOSION_FRAME_WIDTH * 0.25, enemy.y - EXPLOSION_FRAME_HEIGHT * 0.25, enemy.vX, enemy.vY, 0.35));
                        eventListener.onEnemyDestroyed(enemy.value);
                        enemy.toBeRemoved = true;
                        bigTorpedo.toBeRemoved = true;
                        eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                    }
                }

                // Check for rocket hits
                for (Rocket rocket : rockets) {
                    if (collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, enemy.x, enemy.y, enemy.radius)) {
                        rocketExplosions.add(new RocketExplosion(enemy.x - ROCKET_EXPLOSION_FRAME_WIDTH * 0.25, enemy.y - ROCKET_EXPLOSION_FRAME_HEIGHT * 0.25, enemy.vX, enemy.vY, 0.5));
                        eventListener.onEnemyDestroyed(enemy.value);
                        enemy.toBeRemoved = true;
                        rocket.toBeRemoved = true;
                        eventListener.playSound(resourceManager.getSound("rocketExplosion"));
                    }
                }

                // Check for space ship hit
                if (spaceShip.isVulnerable && !hasBeenHit) {
                    boolean hit;
                    if (spaceShip.shield) {
                        hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, deflectorShieldRadius, enemy.x, enemy.y, enemy.radius);
                    } else {
                        hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, spaceShip.radius, enemy.x, enemy.y, enemy.radius);
                    }
                    if (hit) {
                        if (spaceShip.shield) {
                            explosions.add(new Explosion(enemy.x - EXPLOSION_FRAME_WIDTH * 0.125, enemy.y - EXPLOSION_FRAME_HEIGHT * 0.125, enemy.vX, enemy.vY, 0.35));
                            eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                        } else {
                            spaceShipExplosion.countX = 0;
                            spaceShipExplosion.countY = 0;
                            spaceShipExplosion.x      = spaceShip.x - SPACESHIP_EXPLOSION_FRAME_WIDTH;
                            spaceShipExplosion.y      = spaceShip.y - SPACESHIP_EXPLOSION_FRAME_HEIGHT;
                            eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                            hasBeenHit = true;  // Set immediately to prevent multiple hits in same frame
                            eventListener.onSpaceShipHit();
                        }
                        enemy.toBeRemoved = true;
                    }
                }
            });

            enemies.removeIf(enemy -> enemy.toBeRemoved);
            if (enemies.isEmpty() && enemiesSpawned == noOfEnemies) { isRunning = false; }
        }
    }

    private Enemy spawnEnemy() {
        Enemy enemy;
        if (alternateWaveType) {
            enemy = new Enemy(toggle ? waveType1 : waveType2, spaceShip, image, canFire, canBomb);
        } else {
            enemy = new Enemy(waveType1, spaceShip, image, canFire, canBomb);
        }
        toggle = !toggle;
        enemies.add(enemy);
        enemiesSpawned++;
        return enemy;
    }
    
    public boolean isRunning() {
        return isRunning;
    }
    
    public void setHasBeenHit(boolean value) {
        this.hasBeenHit = value;
    }
}

