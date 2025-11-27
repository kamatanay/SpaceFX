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

import eu.hansolo.spacefx.WaveType;
import eu.hansolo.spacefx.bonus.BigTorpedoBonus;
import eu.hansolo.spacefx.bonus.LifeUp;
import eu.hansolo.spacefx.bonus.ShieldUp;
import eu.hansolo.spacefx.bonus.StarburstBonus;
import eu.hansolo.spacefx.effect.Explosion;
import eu.hansolo.spacefx.effect.RocketExplosion;
import eu.hansolo.spacefx.effect.SpaceShipExplosion;
import eu.hansolo.spacefx.entity.EnemyBoss;
import eu.hansolo.spacefx.entity.LevelBoss;
import eu.hansolo.spacefx.entity.SpaceShip;
import eu.hansolo.spacefx.entity.Wave;
import eu.hansolo.spacefx.weapon.*;
import javafx.scene.image.Image;

import java.util.List;
import java.util.Random;

import static eu.hansolo.spacefx.Config.*;

/**
 * SpawnManager centralizes all entity spawning logic including weapons,
 * enemies, bosses, bonuses, and waves.
 */
public class SpawnManager {
    private static final Random RND = new Random();
    
    private final ResourceManager resourceManager;
    private final GameStateManager gameStateManager;
    private final EntityManager entityManager;
    private final SoundManager soundManager;
    private final CollisionManager collisionManager;
    private final SpaceShip spaceShip;
    private final SpaceShipExplosion spaceShipExplosion;
    private final double deflectorShieldRadius;
    private final Wave.WaveEventListener waveEventListener;
    
    // State that needs to be provided from outside
    private boolean levelBossActive;
    private long levelKills;
    private boolean starburstEnabled;
    private boolean bigTorpedosEnabled;
    
    public SpawnManager(ResourceManager resourceManager, GameStateManager gameStateManager,
                       EntityManager entityManager, SoundManager soundManager,
                       CollisionManager collisionManager, SpaceShip spaceShip,
                       SpaceShipExplosion spaceShipExplosion, double deflectorShieldRadius,
                       Wave.WaveEventListener waveEventListener) {
        this.resourceManager = resourceManager;
        this.gameStateManager = gameStateManager;
        this.entityManager = entityManager;
        this.soundManager = soundManager;
        this.collisionManager = collisionManager;
        this.spaceShip = spaceShip;
        this.spaceShipExplosion = spaceShipExplosion;
        this.deflectorShieldRadius = deflectorShieldRadius;
        this.waveEventListener = waveEventListener;
    }
    
    // State setters (called from SpaceFXView before spawning)
    public void setLevelBossActive(boolean active) { this.levelBossActive = active; }
    public void setLevelKills(long kills) { this.levelKills = kills; }
    public void setStarburstEnabled(boolean enabled) { this.starburstEnabled = enabled; }
    public void setBigTorpedosEnabled(boolean enabled) { this.bigTorpedosEnabled = enabled; }
    
    // Player weapon spawning
    public void spawnWeapon(double x, double y, Runnable fireStarburstCallback) {
        if (starburstEnabled) {
            fireStarburstCallback.run();  // Delegate starburst firing back to caller
        } else if (bigTorpedosEnabled) {
            entityManager.getBigTorpedos().add(new BigTorpedo(resourceManager.getImage("bigTorpedo"), x, y, 0, -BIG_TORPEDO_SPEED * 2.333333, 45));
        } else {
            entityManager.getTorpedos().add(new Torpedo(resourceManager.getImage("torpedo"), x, y));
        }
        soundManager.playSound(resourceManager.getSound("laser"));
    }
    
    public void spawnBigTorpedo(double x, double y) {
        entityManager.getBigTorpedos().add(new BigTorpedo(resourceManager.getImage("bigTorpedo"), x, y, 0, -BIG_TORPEDO_SPEED * 2.333333, 45));
        soundManager.playSound(resourceManager.getSound("laser"));
    }
    
    public void spawnRocket(double x, double y) {
        entityManager.getRockets().add(new Rocket(resourceManager.getImage("rocket"), x, y));
        soundManager.playSound(resourceManager.getSound("rocketLaunch"));
    }
    
    // Enemy weapon spawning
    public void spawnEnemyTorpedo(double x, double y, double vX, double vY) {
        double vFactor = ENEMY_TORPEDO_SPEED / Math.abs(vY);
        entityManager.getEnemyTorpedos().add(new EnemyTorpedo(gameStateManager.getLevel().getEnemyTorpedoImg(), x, y, vFactor * vX, vFactor * vY));
        soundManager.playSound(resourceManager.getSound("enemyLaser"));
    }
    
    public void spawnEnemyBomb(double x, double y) {
        entityManager.getEnemyBombs().add(new EnemyBomb(gameStateManager.getLevel().getEnemyBombImg(), x, y, 0, ENEMY_BOMB_SPEED));
        soundManager.playSound(resourceManager.getSound("enemyBomb"));
    }
    
    public void spawnEnemyBossTorpedo(double x, double y, double vX, double vY) {
        double factor = ENEMY_BOSS_TORPEDO_SPEED / Math.abs(vY);
        List<EnemyBossTorpedo> list = entityManager.getEnemyBossTorpedos();
        list.add(new EnemyBossTorpedo(gameStateManager.getLevel().getEnemyBossTorpedoImg(), x, y, factor * vX, factor * vY));
        soundManager.playSound(resourceManager.getSound("enemyLaser"));
    }
    
    public void spawnEnemyBossRocket(double x, double y) {
        List<EnemyBossRocket> list = entityManager.getEnemyBossRockets();
        list.add(new EnemyBossRocket(spaceShip, gameStateManager.getLevel().getEnemyBossRocketImg(), x, y));
        soundManager.playSound(resourceManager.getSound("rocketLaunch"));
    }
    
    public void spawnLevelBossTorpedo(double x, double y, double vX, double vY, double r) {
        double factor = LEVEL_BOSS_TORPEDO_SPEED / Math.abs(vY);
        List<LevelBossTorpedo> list = entityManager.getLevelBossTorpedos();
        list.add(new LevelBossTorpedo(gameStateManager.getLevel().getLevelBossTorpedoImg(), x, y, factor * vX, factor * vY, r));
        soundManager.playSound(resourceManager.getSound("levelBossTorpedo"));
    }
    
    public void spawnLevelBossRocket(double x, double y) {
        List<LevelBossRocket> list = entityManager.getLevelBossRockets();
        list.add(new LevelBossRocket(spaceShip, gameStateManager.getLevel().getLevelBossRocketImg(), x, y));
        soundManager.playSound(resourceManager.getSound("levelBossRocket"));
    }
    
    public void spawnLevelBossBomb(double x, double y) {
        List<LevelBossBomb> list = entityManager.getLevelBossBombs();
        list.add(new LevelBossBomb(gameStateManager.getLevel().getLevelBossBombImg(), x, y, 0, LEVEL_BOSS_BOMB_SPEED));
        soundManager.playSound(resourceManager.getSound("levelBossBomb"));
    }
    
    // Boss spawning
    public void spawnEnemyBoss() {
        if (levelBossActive || !SHOW_ENEMY_BOSS) { return; }
        EnemyBoss enemyBoss = new EnemyBoss(spaceShip, gameStateManager.getLevel().getEnemyBossImg4(), RND.nextBoolean());
        
        // Set weapon spawn callback
        enemyBoss.setWeaponSpawnCallback(new EnemyBoss.WeaponSpawnCallback() {
            @Override
            public void spawnEnemyBossTorpedo(double x, double y, double vX, double vY) {
                SpawnManager.this.spawnEnemyBossTorpedo(x, y, vX, vY);
            }
            
            @Override
            public void spawnEnemyBossRocket(double x, double y) {
                SpawnManager.this.spawnEnemyBossRocket(x, y);
            }
        });
        
        // Set level for image updates
        enemyBoss.setLevel(gameStateManager.getLevel());
        
        entityManager.getEnemyBosses().add(enemyBoss);
    }
    
    public void spawnLevelBoss() {
        if (levelBossActive) { return; }
        levelBossActive = true;
        LevelBoss levelBoss = new LevelBoss(spaceShip, gameStateManager.getLevel().getLevelBossImg(), true, true);
        
        // Set weapon spawn callback
        levelBoss.setWeaponSpawnCallback(new LevelBoss.WeaponSpawnCallback() {
            @Override
            public void spawnLevelBossTorpedo(double x, double y, double vX, double vY, double r) {
                SpawnManager.this.spawnLevelBossTorpedo(x, y, vX, vY, r);
            }
            
            @Override
            public void spawnLevelBossRocket(double x, double y) {
                SpawnManager.this.spawnLevelBossRocket(x, y);
            }
            
            @Override
            public void spawnLevelBossBomb(double x, double y) {
                SpawnManager.this.spawnLevelBossBomb(x, y);
            }
        });
        
        // Set level change callback for level progression
        levelBoss.setLevelChangeCallback(() -> gameStateManager.nextLevel());
        
        // Set bomb timing callback (delegating to SpawnManager's internal tracking)
        levelBoss.setBombTimingCallback(new LevelBoss.BombTimingCallback() {
            private long lastBombDropped = System.nanoTime();
            
            @Override
            public long getLastBombDropped() {
                return lastBombDropped;
            }
            
            @Override
            public void setLastBombDropped(long time) {
                lastBombDropped = time;
            }
        });
        
        entityManager.getLevelBosses().add(levelBoss);
    }
    
    // Bonus spawning
    public void spawnShieldUp() {
        entityManager.getBonuses().add(new ShieldUp(resourceManager.getImage("shieldUp")));
    }
    
    public void spawnLifeUp() {
        entityManager.getBonuses().add(new LifeUp(resourceManager.getImage("lifeUp")));
    }
    
    public void spawnBigTorpedoBonus() {
        entityManager.getBonuses().add(new BigTorpedoBonus(resourceManager.getImage("bigTorpedoBonus")));
    }
    
    public void spawnStarburstBonus() {
        if (gameStateManager.getLevel().equals(gameStateManager.getLevel1())) { return; }
        entityManager.getBonuses().add(new StarburstBonus(resourceManager.getImage("starburstBonus")));
    }
    
    // Wave spawning
    private Wave createWave(WaveType waveType1, WaveType waveType2, int noOfEnemies, Image image, boolean canFire, boolean canBomb) {
        if (waveType2 == null) {
            return new Wave(waveType1, spaceShip, noOfEnemies, image, canFire, canBomb, waveEventListener,
                          resourceManager, gameStateManager, collisionManager, deflectorShieldRadius,
                          spaceShipExplosion, entityManager.getTorpedos(), entityManager.getBigTorpedos(), 
                          entityManager.getRockets(), entityManager.getExplosions(), entityManager.getRocketExplosions());
        } else {
            return new Wave(waveType1, waveType2, spaceShip, noOfEnemies, image, canFire, canBomb, waveEventListener,
                          resourceManager, gameStateManager, collisionManager, deflectorShieldRadius,
                          spaceShipExplosion, entityManager.getTorpedos(), entityManager.getBigTorpedos(),
                          entityManager.getRockets(), entityManager.getExplosions(), entityManager.getRocketExplosions());
        }
    }
    
    public Wave spawnWave(List<Wave> waves) {
        Image enemyImage = gameStateManager.getLevel().getEnemyImages()[RND.nextInt(gameStateManager.getLevel().getEnemyImages().length)];
        int numEnemies = gameStateManager.getLevel().getDifficulty().noOfEnemies;
        
        Wave wave = null;
        switch (gameStateManager.getLevel().getDifficulty()) {
            case EASY:
                if (levelKills < NO_OF_KILLS_STAGE_1 && !levelBossActive) {
                    wave = createWave(WAVE_TYPES_SLOW[RND.nextInt(WAVE_TYPES_SLOW.length)], null, numEnemies, enemyImage, false, false);
                } else if (levelKills >= NO_OF_KILLS_STAGE_1 && levelKills < NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        wave = createWave(WAVE_TYPES_MEDIUM[RND.nextInt(WAVE_TYPES_MEDIUM.length)], null, numEnemies, enemyImage, true, false);
                    } else {
                        wave = createWave(WaveType.TYPE_10_SLOW, WaveType.TYPE_11_SLOW, 10, enemyImage, false, false);
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    spawnLevelBoss();
                } else if (!levelBossActive) {
                    wave = createWave(WAVE_TYPES_MEDIUM[RND.nextInt(WAVE_TYPES_MEDIUM.length)], null, numEnemies, enemyImage, true, true);
                }
                break;
            case NORMAL:
                if (levelKills < NO_OF_KILLS_STAGE_1 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        wave = createWave(WAVE_TYPES_MEDIUM[RND.nextInt(WAVE_TYPES_MEDIUM.length)], null, numEnemies, enemyImage, false, false);
                    } else {
                        wave = createWave(WaveType.TYPE_10_MEDIUM, WaveType.TYPE_11_MEDIUM, numEnemies, enemyImage, false, false);
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_1 && levelKills < NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        wave = createWave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], null, numEnemies, enemyImage, true, false);
                    } else {
                        wave = createWave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, numEnemies, enemyImage, true, false);
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    spawnLevelBoss();
                } else if (!levelBossActive) {
                    if (RND.nextBoolean()) {
                        wave = createWave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], null, numEnemies, enemyImage, true, true);
                    } else {
                        wave = createWave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, numEnemies, enemyImage, true, false);
                    }
                }
                break;
            case HARD:
                if (levelKills < NO_OF_KILLS_STAGE_1 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        wave = createWave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], null, numEnemies, enemyImage, true, false);
                    } else {
                        wave = createWave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, numEnemies, enemyImage, true, false);
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_1 && levelKills < NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        wave = createWave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], null, numEnemies, enemyImage, true, true);
                    } else {
                        wave = createWave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, numEnemies, enemyImage, true, true);
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    spawnLevelBoss();
                } else if (!levelBossActive) {
                    if (RND.nextBoolean()) {
                        wave = createWave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], null, numEnemies, enemyImage, true, true);
                    } else {
                        wave = createWave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, numEnemies, enemyImage, true, true);
                    }
                }
                break;
        }
        
        if (wave != null) {
            waves.add(wave);
        }
        return wave;
    }
    
    public boolean isLevelBossActive() {
        return levelBossActive;
    }
}

