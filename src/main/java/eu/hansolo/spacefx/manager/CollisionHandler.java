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

package eu.hansolo.spacefx.manager;

import eu.hansolo.spacefx.effect.*;
import eu.hansolo.spacefx.entity.*;
import eu.hansolo.spacefx.weapon.*;
import javafx.scene.media.AudioClip;

import java.util.List;

import static eu.hansolo.spacefx.Config.*;

/**
 * CollisionHandler centralizes all collision detection and resolution logic.
 * Handles collisions between all game entities: asteroids, enemies, bosses, weapons, bonuses.
 */
public class CollisionHandler {
    
    // Callback interface for game events
    public interface CollisionEventListener {
        void onScoreIncrease(int points);
        void onKillIncrease();
        void onLevelKillIncrease();
        void onSpaceShipHit();
        void onGameOver();
        void playSound(AudioClip sound);
        void onLifeIncrease();
        void onShieldIncrease();
        void onBigTorpedoEnabled();
        void onStarburstEnabled();
    }
    
    private final CollisionManager collisionManager;
    private final ResourceManager resourceManager;
    private final CollisionEventListener eventListener;
    private final SpaceShip spaceShip;
    private final SpaceShipExplosion spaceShipExplosion;
    private final double deflectorShieldRadius;
    
    // Entity lists
    private final List<Torpedo> torpedos;
    private final List<BigTorpedo> bigTorpedos;
    private final List<Rocket> rockets;
    private final List<EnemyBoss> enemyBosses;
    private final List<LevelBoss> levelBosses;
    private final List<Bonus> bonuses;
    private final List<EnemyBossTorpedo> enemyBossTorpedos;
    private final List<EnemyBossRocket> enemyBossRockets;
    private final List<LevelBossTorpedo> levelBossTorpedos;
    private final List<LevelBossRocket> levelBossRockets;
    private final List<LevelBossBomb> levelBossBombs;
    
    // Effect lists
    private final List<AsteroidExplosion> asteroidExplosions;
    private final List<Explosion> explosions;
    private final List<RocketExplosion> rocketExplosions;
    private final List<EnemyBossExplosion> enemyBossExplosions;
    private final List<LevelBossExplosion> levelBossExplosions;
    private final List<UpExplosion> upExplosions;
    private final List<Hit> hits;
    private final List<EnemyHit> enemyHits;
    private final List<EnemyRocketExplosion> enemyRocketExplosions;
    
    // State tracking
    private boolean hasBeenHit;
    private int noOfLifes;
    private int noOfShields;
    
    public CollisionHandler(CollisionManager collisionManager, ResourceManager resourceManager,
                           CollisionEventListener eventListener, SpaceShip spaceShip,
                           SpaceShipExplosion spaceShipExplosion, double deflectorShieldRadius,
                           EntityManager entityManager) {
        this.collisionManager = collisionManager;
        this.resourceManager = resourceManager;
        this.eventListener = eventListener;
        this.spaceShip = spaceShip;
        this.spaceShipExplosion = spaceShipExplosion;
        this.deflectorShieldRadius = deflectorShieldRadius;
        
        // Get entity lists from EntityManager
        this.torpedos = entityManager.getTorpedos();
        this.bigTorpedos = entityManager.getBigTorpedos();
        this.rockets = entityManager.getRockets();
        this.enemyBosses = entityManager.getEnemyBosses();
        this.levelBosses = entityManager.getLevelBosses();
        this.bonuses = entityManager.getBonuses();
        this.enemyBossTorpedos = entityManager.getEnemyBossTorpedos();
        this.enemyBossRockets = entityManager.getEnemyBossRockets();
        this.levelBossTorpedos = entityManager.getLevelBossTorpedos();
        this.levelBossRockets = entityManager.getLevelBossRockets();
        this.levelBossBombs = entityManager.getLevelBossBombs();
        this.asteroidExplosions = entityManager.getAsteroidExplosions();
        this.explosions = entityManager.getExplosions();
        this.rocketExplosions = entityManager.getRocketExplosions();
        this.enemyBossExplosions = entityManager.getEnemyBossExplosions();
        this.levelBossExplosions = entityManager.getLevelBossExplosions();
        this.upExplosions = entityManager.getUpExplosions();
        this.hits = entityManager.getHits();
        this.enemyHits = entityManager.getEnemyHits();
        this.enemyRocketExplosions = entityManager.getEnemyRocketExplosions();
    }
    
    // State setters (called from SpaceFXView)
    public void setHasBeenHit(boolean hit) { this.hasBeenHit = hit; }
    public void setNoOfLifes(int lives) { this.noOfLifes = lives; }
    public void setNoOfShields(int shields) { this.noOfShields = shields; }
    
    public boolean getHasBeenHit() { return hasBeenHit; }
    public int getNoOfLifes() { return noOfLifes; }
    
    /**
     * Check collisions for a single asteroid with all weapons and spaceship
     */
    public void checkAsteroidCollisions(Asteroid asteroid) {
        // Check for torpedo hits
        for (Torpedo torpedo : torpedos) {
            if (collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, asteroid.cX, asteroid.cY, asteroid.radius)) {
                asteroid.hits--;
                if (asteroid.hits <= 0) {
                    asteroidExplosions.add(new AsteroidExplosion(asteroid.cX - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.cY - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.vX, asteroid.vY, asteroid.scale));
                    eventListener.onScoreIncrease(asteroid.value);
                    asteroid.respawn();
                    torpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("asteroidExplosion"));
                } else {
                    hits.add(new Hit(torpedo.x - HIT_FRAME_CENTER, torpedo.y - HIT_FRAME_HEIGHT, asteroid.vX, asteroid.vY));
                    torpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("torpedoHit"));
                }
            }
        }

        // Check for bigTorpedo hits
        for (BigTorpedo bigTorpedo : bigTorpedos) {
            if (collisionManager.isHitCircleCircle(bigTorpedo.x, bigTorpedo.y, bigTorpedo.radius, asteroid.cX, asteroid.cY, asteroid.radius)) {
                asteroid.hits--;
                if (asteroid.hits <= 0) {
                    asteroidExplosions.add(new AsteroidExplosion(asteroid.cX - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.cY - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.vX, asteroid.vY, asteroid.scale));
                    eventListener.onScoreIncrease(asteroid.value);
                    asteroid.respawn();
                    bigTorpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("asteroidExplosion"));
                } else {
                    hits.add(new Hit(bigTorpedo.x - HIT_FRAME_CENTER, bigTorpedo.y - HIT_FRAME_HEIGHT, asteroid.vX, asteroid.vY));
                    bigTorpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("torpedoHit"));
                }
            }
        }

        // Check for rocket hits
        for (Rocket rocket : rockets) {
            if (collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, asteroid.cX, asteroid.cY, asteroid.radius)) {
                rocketExplosions.add(new RocketExplosion(asteroid.cX - ROCKET_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.cY - ROCKET_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.vX, asteroid.vY, asteroid.scale));
                eventListener.onScoreIncrease(asteroid.value);
                asteroid.respawn();
                rocket.toBeRemoved = true;
                eventListener.playSound(resourceManager.getSound("rocketExplosion"));
            }
        }

        // Check for space ship hit
        if (spaceShip.isVulnerable && !hasBeenHit) {
            boolean hit;
            if (spaceShip.shield) {
                hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, deflectorShieldRadius, asteroid.cX, asteroid.cY, asteroid.radius);
            } else {
                hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, spaceShip.radius, asteroid.cX, asteroid.cY, asteroid.radius);
            }
            if (hit) {
                spaceShipExplosion.countX = 0;
                spaceShipExplosion.countY = 0;
                spaceShipExplosion.x      = spaceShip.x - SPACESHIP_EXPLOSION_FRAME_WIDTH;
                spaceShipExplosion.y      = spaceShip.y - SPACESHIP_EXPLOSION_FRAME_HEIGHT;
                if (spaceShip.shield) {
                    eventListener.playSound(resourceManager.getSound("explosion"));
                    asteroidExplosions.add(new AsteroidExplosion(asteroid.cX - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.cY - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.vX, asteroid.vY, asteroid.scale));
                } else {
                    eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                    eventListener.onSpaceShipHit();
                    hasBeenHit = true;  // Update local state after callback
                }
                asteroid.respawn();
            }
        }
    }
    
    /**
     * Check collisions for enemy bosses
     */
    public void checkEnemyBossCollisions(EnemyBoss enemyBoss) {
        // Check for torpedo hits with enemy boss
        for (Torpedo torpedo : torpedos) {
            if (collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, enemyBoss.x, enemyBoss.y, enemyBoss.radius)) {
                enemyBoss.hits -= TORPEDO_DAMAGE;
                if (enemyBoss.hits == 0) {
                    enemyBossExplosions.add(
                        new EnemyBossExplosion(enemyBoss.x - ENEMY_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, enemyBoss.y - ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, enemyBoss.vX,
                                                       enemyBoss.vY, 0.5));
                    eventListener.onScoreIncrease(enemyBoss.value);
                    eventListener.onKillIncrease();
                    eventListener.onLevelKillIncrease();
                    enemyBoss.toBeRemoved = true;
                    torpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("enemyBossExplosion"));
                } else {
                    enemyHits.add(new EnemyHit(torpedo.x - HIT_FRAME_CENTER, torpedo.y - HIT_FRAME_HEIGHT, enemyBoss.vX, enemyBoss.vY));
                    torpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("enemyHit"));
                }
            }
        }

        // Check for bigTorpedo hits with enemy boss
        for (BigTorpedo bigTorpedo : bigTorpedos) {
            if (collisionManager.isHitCircleCircle(bigTorpedo.x, bigTorpedo.y, bigTorpedo.radius, enemyBoss.x, enemyBoss.y, enemyBoss.radius)) {
                enemyBoss.hits -= BIG_TORPEDO_DAMAGE;
                if (enemyBoss.hits <= 0) {
                    enemyBossExplosions.add(
                        new EnemyBossExplosion(enemyBoss.x - ENEMY_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, enemyBoss.y - ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, enemyBoss.vX,
                                               enemyBoss.vY, 0.5));
                    eventListener.onScoreIncrease(enemyBoss.value);
                    eventListener.onKillIncrease();
                    eventListener.onLevelKillIncrease();
                    enemyBoss.toBeRemoved = true;
                    bigTorpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("enemyBossExplosion"));
                } else {
                    enemyHits.add(new EnemyHit(bigTorpedo.x - HIT_FRAME_CENTER, bigTorpedo.y - HIT_FRAME_HEIGHT, enemyBoss.vX, enemyBoss.vY));
                    bigTorpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("enemyHit"));
                }
            }
        }

        // Check for rocket hits with enemy boss
        for (Rocket rocket : rockets) {
            if (collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, enemyBoss.x, enemyBoss.y, enemyBoss.radius)) {
                enemyBossExplosions.add(
                    new EnemyBossExplosion(enemyBoss.x - ENEMY_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, enemyBoss.y - ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, enemyBoss.vX, enemyBoss.vY, 0.5));
                eventListener.onScoreIncrease(enemyBoss.value);
                eventListener.onKillIncrease();
                eventListener.onLevelKillIncrease();
                enemyBoss.toBeRemoved = true;
                rocket.toBeRemoved = true;
                eventListener.playSound(resourceManager.getSound("enemyBossExplosion"));
            }
        }


        // Check for space ship hit with enemy boss
        if (spaceShip.isVulnerable && !hasBeenHit) {
            boolean hit;
            if (spaceShip.shield) {
                hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, deflectorShieldRadius, enemyBoss.x, enemyBoss.y, enemyBoss.radius);
            } else {
                hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, spaceShip.radius, enemyBoss.x, enemyBoss.y, enemyBoss.radius);
            }
            if (hit) {
                if (spaceShip.shield) {
                    enemyBossExplosions.add(new EnemyBossExplosion(enemyBoss.x - ENEMY_BOSS_EXPLOSION_FRAME_WIDTH * 0.125, enemyBoss.y - ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT * 0.125, enemyBoss.vX, enemyBoss.vY, 0.5));
                    //playSound(resourceManager.getSound("enemyBossExplosion"));
                } else {
                    spaceShipExplosion.countX = 0;
                    spaceShipExplosion.countY = 0;
                    spaceShipExplosion.x = spaceShip.x - SPACESHIP_EXPLOSION_FRAME_WIDTH;
                    spaceShipExplosion.y = spaceShip.y - SPACESHIP_EXPLOSION_FRAME_HEIGHT;
                    eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                    eventListener.onSpaceShipHit();
                    hasBeenHit = true;  // Update local state after callback
                }
                enemyBoss.toBeRemoved = true;
            }
        }
    }
    
    /**
     * Check collisions for level bosses
     */
    public void checkLevelBossCollisions(LevelBoss levelBoss) {
        // Check for torpedo hits with level boss
        for (Torpedo torpedo : torpedos) {
            if (collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, levelBoss.x, levelBoss.y, levelBoss.radius)) {
                levelBoss.hits -= TORPEDO_DAMAGE;
                if (levelBoss.hits <= 0) {
                    levelBossExplosions.add(new LevelBossExplosion(levelBoss.x - LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, levelBoss.y - LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, levelBoss.vX, levelBoss.vY, 1.0));
                    eventListener.onScoreIncrease(levelBoss.value);
                    eventListener.onKillIncrease();
                    levelBoss.toBeRemoved = true;
                    torpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("levelBossExplosion"));
                } else {
                    enemyHits.add(new EnemyHit(torpedo.x - HIT_FRAME_CENTER, torpedo.y - HIT_FRAME_HEIGHT, levelBoss.vX, levelBoss.vY));
                    torpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("enemyHit"));
                }
            }
        }

        // Check for bigTorpedo hits with level boss
        for (BigTorpedo bigTorpedo : bigTorpedos) {
            if (collisionManager.isHitCircleCircle(bigTorpedo.x, bigTorpedo.y, bigTorpedo.radius, levelBoss.x, levelBoss.y, levelBoss.radius)) {
                levelBoss.hits -= BIG_TORPEDO_DAMAGE;
                if (levelBoss.hits <= 0) {
                    levelBossExplosions.add(new LevelBossExplosion(levelBoss.x - LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, levelBoss.y - LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, levelBoss.vX, levelBoss.vY, 1.0));
                    eventListener.onScoreIncrease(levelBoss.value);
                    eventListener.onKillIncrease();
                    levelBoss.toBeRemoved = true;
                    bigTorpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("levelBossExplosion"));
                } else {
                    enemyHits.add(new EnemyHit(bigTorpedo.x - HIT_FRAME_CENTER, bigTorpedo.y - HIT_FRAME_HEIGHT, levelBoss.vX, levelBoss.vY));
                    bigTorpedo.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("enemyHit"));
                }
            }
        }

        // Check for rocket hits with level boss
        for (Rocket rocket : rockets) {
            if (collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, levelBoss.x, levelBoss.y, levelBoss.radius)) {
                levelBoss.hits -= ROCKET_DAMAGE;
                if (levelBoss.hits <= 0) {
                    levelBossExplosions.add(new LevelBossExplosion(levelBoss.x - LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, levelBoss.y - LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, levelBoss.vX, levelBoss.vY, 1.0));
                    eventListener.onScoreIncrease(levelBoss.value);
                    eventListener.onKillIncrease();
                    levelBoss.toBeRemoved = true;
                    rocket.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("levelBossExplosion"));
                } else {
                    enemyHits.add(new EnemyHit(rocket.x - HIT_FRAME_CENTER, rocket.y - HIT_FRAME_HEIGHT, levelBoss.vX, levelBoss.vY));
                    rocket.toBeRemoved = true;
                    eventListener.playSound(resourceManager.getSound("enemyHit"));
                }
            }
        }

        // Check for space ship hit with level boss
        if (spaceShip.isVulnerable && !hasBeenHit) {
            boolean hit;
            if (spaceShip.shield) {
                hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, deflectorShieldRadius, levelBoss.x, levelBoss.y, levelBoss.radius);
            } else {
                hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, spaceShip.radius, levelBoss.x, levelBoss.y, levelBoss.radius);
            }
            if (hit) {
                if (spaceShip.shield) {
                    levelBoss.hits -= SHIELD_DAMAGE;
                    if (levelBoss.hits <= 0) {
                        levelBossExplosions.add(new LevelBossExplosion(levelBoss.x - LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, levelBoss.y - LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, levelBoss.vX, levelBoss.vY, 1.0));
                        eventListener.onScoreIncrease(levelBoss.value);
                        eventListener.onKillIncrease();
                        levelBoss.toBeRemoved = true;
                        eventListener.playSound(resourceManager.getSound("levelBossExplosion"));
                    }
                } else {
                    spaceShipExplosion.countX = 0;
                    spaceShipExplosion.countY = 0;
                    spaceShipExplosion.x = spaceShip.x - SPACESHIP_EXPLOSION_FRAME_WIDTH;
                    spaceShipExplosion.y = spaceShip.y - SPACESHIP_EXPLOSION_FRAME_HEIGHT;
                    eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                    eventListener.onSpaceShipHit();
                    hasBeenHit = true;  // Update local state after callback
                }
                levelBoss.toBeRemoved = true;
            }
        }
    }
    
    /**
     * Check collisions for bonuses with spaceship
     */
    public void checkBonusCollisions(Bonus bonus) {
        // Check for space ship contact
        boolean hit;
        if (spaceShip.shield) {
            hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, deflectorShieldRadius, bonus.cX, bonus.cY, bonus.radius);
        } else {
            hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, spaceShip.radius, bonus.cX, bonus.cY, bonus.radius);
        }
        if (hit) {
            if (bonus instanceof eu.hansolo.spacefx.bonus.LifeUp) {
                if (noOfLifes <= NO_OF_LIFES - 1) { 
                    eventListener.onLifeIncrease();
                }
                eventListener.playSound(resourceManager.getSound("lifeUp"));
            } else if (bonus instanceof eu.hansolo.spacefx.bonus.ShieldUp) {
                if (noOfShields <= NO_OF_SHIELDS - 1) { 
                    eventListener.onShieldIncrease();
                }
                eventListener.playSound(resourceManager.getSound("shieldUp"));
            } else if (bonus instanceof eu.hansolo.spacefx.bonus.BigTorpedoBonus) {
                eventListener.onBigTorpedoEnabled();
                eventListener.playSound(resourceManager.getSound("bonus"));
            } else if (bonus instanceof eu.hansolo.spacefx.bonus.StarburstBonus) {
                eventListener.onStarburstEnabled();
                eventListener.playSound(resourceManager.getSound("bonus"));
            }
            upExplosions.add(new UpExplosion(bonus.cX - UP_EXPLOSION_FRAME_CENTER, bonus.cY - UP_EXPLOSION_FRAME_CENTER, bonus.vX, bonus.vY, 1.0));
            bonus.toBeRemoved = true;
        }
    }
    
    /**
     * Check collisions for boss weapons hitting spaceship
     */
    public void checkBossWeaponCollisions() {
        // Check enemy boss torpedos
        for (EnemyBossTorpedo torpedo : enemyBossTorpedos) {
            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    torpedo.toBeRemoved = true;
                    if (spaceShip.shield) {
                        eventListener.playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                        eventListener.onSpaceShipHit();
                        hasBeenHit = true;
                        return;  // Exit immediately to prevent multiple hits in same frame
                    }
                }
            }
        }
        
        // Check enemy boss rockets
        for (EnemyBossRocket rocket : enemyBossRockets) {
            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    rocket.toBeRemoved = true;
                    if (spaceShip.shield) {
                        eventListener.playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                        eventListener.onSpaceShipHit();
                        hasBeenHit = true;
                        return;  // Exit immediately to prevent multiple hits in same frame
                    }
                }
            }
        }
        
        // Check level boss torpedos
        for (LevelBossTorpedo torpedo : levelBossTorpedos) {
            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    torpedo.toBeRemoved = true;
                    if (spaceShip.shield) {
                        eventListener.playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                        eventListener.onSpaceShipHit();
                        hasBeenHit = true;
                        return;  // Exit immediately to prevent multiple hits in same frame
                    }
                }
            }
        }
        
        // Check level boss rockets
        for (LevelBossRocket rocket : levelBossRockets) {
            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    rocket.toBeRemoved = true;
                    if (spaceShip.shield) {
                        eventListener.playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                        eventListener.onSpaceShipHit();
                        hasBeenHit = true;
                        return;  // Exit immediately to prevent multiple hits in same frame
                    }
                }
            }
        }
        
        // Check level boss bombs
        for (LevelBossBomb bomb : levelBossBombs) {
            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(bomb.x, bomb.y, bomb.radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(bomb.x, bomb.y, bomb.radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    bomb.toBeRemoved = true;
                    if (spaceShip.shield) {
                        eventListener.playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        eventListener.playSound(resourceManager.getSound("spaceShipExplosion"));
                        eventListener.onSpaceShipHit();
                        hasBeenHit = true;
                        // No return needed here - it's the last check
                    }
                }
            }
        }
    }
}

