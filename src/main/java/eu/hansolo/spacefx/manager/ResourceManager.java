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

import javafx.scene.image.Image;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;

import java.util.HashMap;
import java.util.Map;

import static eu.hansolo.spacefx.Config.SCALING_FACTOR;

/**
 * ResourceManager handles loading and caching of all game assets
 * including images, sounds, and music.
 */
public class ResourceManager {
    private static ResourceManager                   instance;
    private final  Map<String, Image>               images;
    private final  Map<String, AudioClip>           sounds;
    private final  Map<String, Media>               music;
    private final  Class<?>                         resourceClass;
    
    private ResourceManager(Class<?> resourceClass) {
        this.resourceClass = resourceClass;
        this.images = new HashMap<>();
        this.sounds = new HashMap<>();
        this.music = new HashMap<>();
    }
    
    public static ResourceManager getInstance(Class<?> resourceClass) {
        if (instance == null) {
            instance = new ResourceManager(resourceClass);
        }
        return instance;
    }
    
    public static ResourceManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ResourceManager not initialized. Call getInstance(Class<?>) first.");
        }
        return instance;
    }
    
    /**
     * Load all game resources in the background
     */
    public void preloadAll() {
        // Load screen images (loaded immediately, not scaled)
        loadImageDirect("startImg", "startscreen.jpg");
        loadImageDirect("gameOverImg", "gameover.jpg");
        loadImageDirect("hallOfFameImg", "halloffamescreen.jpg");
        
        // Load asteroid images
        loadImage("asteroid1", "asteroid1.png", 140);
        loadImage("asteroid2", "asteroid2.png", 140);
        loadImage("asteroid3", "asteroid3.png", 140);
        loadImage("asteroid4", "asteroid4.png", 110);
        loadImage("asteroid5", "asteroid5.png", 100);
        loadImage("asteroid6", "asteroid6.png", 120);
        loadImage("asteroid7", "asteroid7.png", 110);
        loadImage("asteroid8", "asteroid8.png", 100);
        loadImage("asteroid9", "asteroid9.png", 130);
        loadImage("asteroid10", "asteroid10.png", 120);
        loadImage("asteroid11", "asteroid11.png", 140);
        
        // Load button images
        loadImage("torpedoButton", "torpedoButton.png", 64);
        loadImage("rocketButton", "rocketButton.png", 64);
        loadImage("shieldButton", "shieldButton.png", 64);
        
        // Load spaceship images
        loadImage("spaceship", "spaceship.png", 48);
        loadImage("spaceshipUp", "spaceshipUp.png", 48);
        loadImage("spaceshipDown", "spaceshipDown.png", 48);
        loadImage("miniSpaceship", "spaceship.png", 16);
        
        // Load shield images
        loadImage("deflectorShield", "deflectorshield.png", 100);
        loadImage("miniDeflectorShield", "deflectorshield.png", 16);
        
        // Load weapon images
        loadImage("torpedo", "torpedo.png", 17, 20);
        loadImage("bigTorpedo", "bigtorpedo.png", 22, 40);
        loadImage("rocket", "rocket.png", 17, 50);
        
        // Load explosion/effect images
        loadImage("asteroidExplosion", "asteroidExplosion.png", 2048, 1792);
        loadImage("spaceShipExplosion", "spaceshipexplosion.png", 800, 600);
        loadImage("hit", "torpedoHit2.png", 400, 160);
        loadImage("upExplosion", "upExplosion.png", 400, 700);
        loadImage("rocketExplosion", "rocketExplosion.png", 960, 768);
        
        // Load bonus images
        loadImage("shieldUp", "shieldUp.png", 50);
        loadImage("lifeUp", "lifeUp.png", 50);
        loadImage("bigTorpedoBonus", "bigTorpedoBonus.png", 50);
        loadImage("starburstBonus", "starburstBonus.png", 50);
        loadImage("miniBigTorpedoBonus", "bigTorpedoBonus.png", 20);
        loadImage("miniStarburstBonus", "starburstBonus.png", 20);
        
        // Load all sounds
        loadSound("laser", "laserSound.wav");
        loadSound("rocketLaunch", "rocketLaunch.wav");
        loadSound("rocketExplosion", "rocketExplosion.wav");
        loadSound("enemyLaser", "enemyLaserSound.wav");
        loadSound("enemyBomb", "enemyBomb.wav");
        loadSound("explosion", "explosionSound.wav");
        loadSound("asteroidExplosion", "asteroidExplosion.wav");
        loadSound("torpedoHit", "hit.wav");
        loadSound("spaceShipExplosion", "spaceShipExplosionSound.wav");
        loadSound("enemyBossExplosion", "enemyBossExplosion.wav");
        loadSound("gameover", "gameover.wav");
        loadSound("shieldHit", "shieldhit.wav");
        loadSound("enemyHit", "enemyBossShieldHit.wav");
        loadSound("deflectorShield", "deflectorshieldSound.wav");
        loadSound("levelBossTorpedo", "levelBossTorpedo.wav");
        loadSound("levelBossRocket", "levelBossRocket.wav");
        loadSound("levelBossBomb", "levelBossBomb.wav");
        loadSound("levelBossExplosion", "explosionSound1.wav");
        loadSound("shieldUp", "shieldUp.wav");
        loadSound("lifeUp", "lifeUp.wav");
        loadSound("levelUp", "levelUp.wav");
        loadSound("bonus", "bonus.wav");
        
        // Load music
        loadMusic("gameTheme", "RaceToMars.mp3");
        loadMusic("menuTheme", "CityStomper.mp3");
        
        // Adjust specific volumes
        getSound("explosion").setVolume(0.5);
        getSound("torpedoHit").setVolume(0.5);
    }
    
    // Image loading methods
    private void loadImage(String name, String filename, double size) {
        loadImage(name, filename, size, size);
    }
    
    private void loadImage(String name, String filename, double width, double height) {
        try {
            Image img = new Image(resourceClass.getResourceAsStream(filename), 
                                 width * SCALING_FACTOR, height * SCALING_FACTOR, true, false);
            images.put(name, img);
        } catch (Exception e) {
            System.err.println("Failed to load image: " + filename);
            e.printStackTrace();
        }
    }
    
    private void loadImageDirect(String name, String filename) {
        try {
            Image img = new Image(resourceClass.getResourceAsStream(filename));
            images.put(name, img);
        } catch (Exception e) {
            System.err.println("Failed to load image: " + filename);
            e.printStackTrace();
        }
    }
    
    // Sound loading methods
    private void loadSound(String name, String filename) {
        try {
            AudioClip clip = new AudioClip(resourceClass.getResource(filename).toExternalForm());
            sounds.put(name, clip);
        } catch (Exception e) {
            System.err.println("Failed to load sound: " + filename);
            e.printStackTrace();
        }
    }
    
    // Music loading methods
    private void loadMusic(String name, String filename) {
        try {
            Media media = new Media(resourceClass.getResource(filename).toExternalForm());
            music.put(name, media);
        } catch (Exception e) {
            System.err.println("Failed to load music: " + filename);
            e.printStackTrace();
        }
    }
    
    // Getters
    public Image getImage(String name) {
        Image img = images.get(name);
        if (img == null) {
            System.err.println("Image not found: " + name);
        }
        return img;
    }
    
    public Image[] getAsteroidImages() {
        return new Image[] {
            getImage("asteroid1"),
            getImage("asteroid2"),
            getImage("asteroid3"),
            getImage("asteroid4"),
            getImage("asteroid5"),
            getImage("asteroid6"),
            getImage("asteroid7"),
            getImage("asteroid8"),
            getImage("asteroid9"),
            getImage("asteroid10"),
            getImage("asteroid11")
        };
    }
    
    public AudioClip getSound(String name) {
        AudioClip sound = sounds.get(name);
        if (sound == null) {
            System.err.println("Sound not found: " + name);
        }
        return sound;
    }
    
    public Media getMusic(String name) {
        Media m = music.get(name);
        if (m == null) {
            System.err.println("Music not found: " + name);
        }
        return m;
    }
    
    // Utility methods
    public void clear() {
        images.clear();
        sounds.clear();
        music.clear();
    }
}

