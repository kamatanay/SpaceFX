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

import eu.hansolo.spacefx.entity.Bonus;
import eu.hansolo.spacefx.effect.*;
import eu.hansolo.spacefx.entity.*;
import eu.hansolo.spacefx.weapon.*;

import java.util.ArrayList;
import java.util.List;

/**
 * EntityManager centralizes all game entity storage and lifecycle management.
 * Manages lists of all entity types including weapons, enemies, effects, and bonuses.
 */
public class EntityManager {
    private static EntityManager instance;
    
    // Entity lists
    private List<Torpedo>              torpedos;
    private List<BigTorpedo>           bigTorpedos;
    private List<Rocket>               rockets;
    private List<EnemyTorpedo>         enemyTorpedos;
    private List<EnemyBomb>            enemyBombs;
    private List<EnemyBossTorpedo>     enemyBossTorpedos;
    private List<EnemyBossRocket>      enemyBossRockets;
    private List<LevelBossTorpedo>     levelBossTorpedos;
    private List<LevelBossRocket>      levelBossRockets;
    private List<LevelBossBomb>        levelBossBombs;
    
    private List<EnemyBoss>            enemyBosses;
    private List<LevelBoss>            levelBosses;
    
    private List<Bonus>                bonuses;
    
    private List<Explosion>            explosions;
    private List<AsteroidExplosion>    asteroidExplosions;
    private List<EnemyRocketExplosion> enemyRocketExplosions;
    private List<EnemyBossExplosion>   enemyBossExplosions;
    private List<LevelBossExplosion>   levelBossExplosions;
    private List<RocketExplosion>      rocketExplosions;
    private List<UpExplosion>          upExplosions;
    private List<Hit>                  hits;
    private List<EnemyHit>             enemyHits;
    
    private EntityManager() {
        initializeLists();
    }
    
    public static EntityManager getInstance() {
        if (instance == null) {
            instance = new EntityManager();
        }
        return instance;
    }
    
    private void initializeLists() {
        torpedos               = new ArrayList<>();
        bigTorpedos            = new ArrayList<>();
        rockets                = new ArrayList<>();
        enemyTorpedos          = new ArrayList<>();
        enemyBombs             = new ArrayList<>();
        enemyBossTorpedos      = new ArrayList<>();
        enemyBossRockets       = new ArrayList<>();
        levelBossTorpedos      = new ArrayList<>();
        levelBossRockets       = new ArrayList<>();
        levelBossBombs         = new ArrayList<>();
        
        enemyBosses            = new ArrayList<>();
        levelBosses            = new ArrayList<>();
        
        bonuses                = new ArrayList<>();
        
        explosions             = new ArrayList<>();
        asteroidExplosions     = new ArrayList<>();
        enemyRocketExplosions  = new ArrayList<>();
        enemyBossExplosions    = new ArrayList<>();
        levelBossExplosions    = new ArrayList<>();
        rocketExplosions       = new ArrayList<>();
        upExplosions           = new ArrayList<>();
        hits                   = new ArrayList<>();
        enemyHits              = new ArrayList<>();
    }
    
    // Getters for entity lists
    public List<Torpedo> getTorpedos() { return torpedos; }
    public List<BigTorpedo> getBigTorpedos() { return bigTorpedos; }
    public List<Rocket> getRockets() { return rockets; }
    public List<EnemyTorpedo> getEnemyTorpedos() { return enemyTorpedos; }
    public List<EnemyBomb> getEnemyBombs() { return enemyBombs; }
    public List<EnemyBossTorpedo> getEnemyBossTorpedos() { return enemyBossTorpedos; }
    public List<EnemyBossRocket> getEnemyBossRockets() { return enemyBossRockets; }
    public List<LevelBossTorpedo> getLevelBossTorpedos() { return levelBossTorpedos; }
    public List<LevelBossRocket> getLevelBossRockets() { return levelBossRockets; }
    public List<LevelBossBomb> getLevelBossBombs() { return levelBossBombs; }
    
    public List<EnemyBoss> getEnemyBosses() { return enemyBosses; }
    public List<LevelBoss> getLevelBosses() { return levelBosses; }
    
    public List<Bonus> getBonuses() { return bonuses; }
    
    public List<Explosion> getExplosions() { return explosions; }
    public List<AsteroidExplosion> getAsteroidExplosions() { return asteroidExplosions; }
    public List<EnemyRocketExplosion> getEnemyRocketExplosions() { return enemyRocketExplosions; }
    public List<EnemyBossExplosion> getEnemyBossExplosions() { return enemyBossExplosions; }
    public List<LevelBossExplosion> getLevelBossExplosions() { return levelBossExplosions; }
    public List<RocketExplosion> getRocketExplosions() { return rocketExplosions; }
    public List<UpExplosion> getUpExplosions() { return upExplosions; }
    public List<Hit> getHits() { return hits; }
    public List<EnemyHit> getEnemyHits() { return enemyHits; }
    
    // Update all entities and remove those marked for removal
    public void updateAndRemove() {
        removeMarkedEntities(torpedos);
        removeMarkedEntities(bigTorpedos);
        removeMarkedEntities(rockets);
        removeMarkedEntities(enemyTorpedos);
        removeMarkedEntities(enemyBombs);
        removeMarkedEntities(enemyBossTorpedos);
        removeMarkedEntities(enemyBossRockets);
        removeMarkedEntities(levelBossTorpedos);
        removeMarkedEntities(levelBossRockets);
        removeMarkedEntities(levelBossBombs);
        
        removeMarkedEntities(enemyBosses);
        removeMarkedEntities(levelBosses);
        
        removeMarkedEntities(bonuses);
        
        removeMarkedEntities(explosions);
        removeMarkedEntities(asteroidExplosions);
        removeMarkedEntities(enemyRocketExplosions);
        removeMarkedEntities(enemyBossExplosions);
        removeMarkedEntities(levelBossExplosions);
        removeMarkedEntities(rocketExplosions);
        removeMarkedEntities(upExplosions);
        removeMarkedEntities(hits);
        removeMarkedEntities(enemyHits);
    }
    
    private <T extends Sprite> void removeMarkedEntities(List<T> entities) {
        entities.removeIf(entity -> entity.toBeRemoved);
    }
    
    // Clear specific entity types (for game reset)
    public void clearAll() {
        torpedos.clear();
        bigTorpedos.clear();
        rockets.clear();
        enemyTorpedos.clear();
        enemyBombs.clear();
        enemyBossTorpedos.clear();
        enemyBossRockets.clear();
        levelBossTorpedos.clear();
        levelBossRockets.clear();
        levelBossBombs.clear();
        
        enemyBosses.clear();
        levelBosses.clear();
        
        bonuses.clear();
        
        explosions.clear();
        asteroidExplosions.clear();
        enemyRocketExplosions.clear();
        enemyBossExplosions.clear();
        levelBossExplosions.clear();
        rocketExplosions.clear();
        upExplosions.clear();
        hits.clear();
        enemyHits.clear();
    }
    
    // Clear only weapons and effects (for level transitions)
    public void clearWeaponsAndEffects() {
        torpedos.clear();
        bigTorpedos.clear();
        rockets.clear();
        enemyTorpedos.clear();
        enemyBombs.clear();
        enemyBossTorpedos.clear();
        enemyBossRockets.clear();
        levelBossTorpedos.clear();
        levelBossRockets.clear();
        levelBossBombs.clear();
        
        explosions.clear();
        asteroidExplosions.clear();
        enemyRocketExplosions.clear();
        enemyBossExplosions.clear();
        levelBossExplosions.clear();
        rocketExplosions.clear();
        upExplosions.clear();
        hits.clear();
        enemyHits.clear();
    }
}

