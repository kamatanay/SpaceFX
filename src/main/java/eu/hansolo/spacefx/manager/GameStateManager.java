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

import eu.hansolo.spacefx.Level;
import eu.hansolo.spacefx.Level1;
import eu.hansolo.spacefx.Level2;
import eu.hansolo.spacefx.Level3;

import static eu.hansolo.spacefx.Config.*;

/**
 * GameStateManager centralizes all game state including score, lives, shields,
 * level progression, and game flow states.
 */
public class GameStateManager {
    private static GameStateManager instance;
    
    // Game flow states
    private boolean readyToStart;
    private boolean running;
    private boolean gameOverScreen;
    private boolean hallOfFameScreen;
    private boolean levelBossActive;
    
    // Player stats
    private long    score;
    private long    kills;
    private long    levelKills;
    private int     noOfLifes;
    private int     noOfShields;
    
    // Power-up states
    private boolean bigTorpedosEnabled;
    private boolean starburstEnabled;
    
    // Level management
    private Level   level;
    private Level1  level1;
    private Level2  level2;
    private Level3  level3;
    
    private GameStateManager() {
        initializeLevels();
        reset();
    }
    
    public static GameStateManager getInstance() {
        if (instance == null) {
            instance = new GameStateManager();
        }
        return instance;
    }
    
    private void initializeLevels() {
        level1 = new Level1();
        level2 = new Level2();
        level3 = new Level3();
        level  = level1;
    }
    
    /**
     * Reset game state to initial values
     */
    public void reset() {
        readyToStart       = false;
        running            = false;
        gameOverScreen     = false;
        hallOfFameScreen   = false;
        levelBossActive    = false;
        
        score              = 0;
        kills              = 0;
        levelKills         = 0;
        noOfLifes          = NO_OF_LIFES;
        noOfShields        = NO_OF_SHIELDS;
        
        bigTorpedosEnabled = false;
        starburstEnabled   = false;
        
        level              = level1;
    }
    
    // Game flow getters/setters
    public boolean isReadyToStart() { return readyToStart; }
    public void setReadyToStart(boolean readyToStart) { this.readyToStart = readyToStart; }
    
    public boolean isRunning() { return running; }
    public void setRunning(boolean running) { this.running = running; }
    
    public boolean isGameOverScreen() { return gameOverScreen; }
    public void setGameOverScreen(boolean gameOverScreen) { this.gameOverScreen = gameOverScreen; }
    
    public boolean isHallOfFameScreen() { return hallOfFameScreen; }
    public void setHallOfFameScreen(boolean hallOfFameScreen) { this.hallOfFameScreen = hallOfFameScreen; }
    
    public boolean isLevelBossActive() { return levelBossActive; }
    public void setLevelBossActive(boolean levelBossActive) { this.levelBossActive = levelBossActive; }
    
    // Score getters/setters
    public long getScore() { return score; }
    public void setScore(long score) { this.score = score; }
    public void addScore(long points) { this.score += points; }
    
    public long getKills() { return kills; }
    public void incrementKills() { this.kills++; }
    
    public long getLevelKills() { return levelKills; }
    public void incrementLevelKills() { this.levelKills++; }
    public void resetLevelKills() { this.levelKills = 0; }
    
    // Lives and shields
    public int getNoOfLifes() { return noOfLifes; }
    public void setNoOfLifes(int noOfLifes) { this.noOfLifes = noOfLifes; }
    public void decrementLifes() { this.noOfLifes--; }
    public void incrementLifes() { this.noOfLifes++; }
    
    public int getNoOfShields() { return noOfShields; }
    public void setNoOfShields(int noOfShields) { this.noOfShields = noOfShields; }
    public void decrementShields() { this.noOfShields--; }
    public void incrementShields() { this.noOfShields++; }
    
    // Power-ups
    public boolean isBigTorpedosEnabled() { return bigTorpedosEnabled; }
    public void setBigTorpedosEnabled(boolean bigTorpedosEnabled) { this.bigTorpedosEnabled = bigTorpedosEnabled; }
    
    public boolean isStarburstEnabled() { return starburstEnabled; }
    public void setStarburstEnabled(boolean starburstEnabled) { this.starburstEnabled = starburstEnabled; }
    
    // Level management
    public Level getLevel() { return level; }
    public void setLevel(Level level) { this.level = level; }
    
    public Level1 getLevel1() { return level1; }
    public Level2 getLevel2() { return level2; }
    public Level3 getLevel3() { return level3; }
    
    /**
     * Advance to next level
     */
    public void nextLevel() {
        if (level3.equals(level)) {
            level = level1;
        } else if (level2.equals(level)) {
            level = level3;
        } else if (level1.equals(level)) {
            level = level2;
        }
    }
}

