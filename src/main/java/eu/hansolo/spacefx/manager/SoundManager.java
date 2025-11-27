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

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import static eu.hansolo.spacefx.Config.PLAY_MUSIC;
import static eu.hansolo.spacefx.Config.PLAY_SOUND;

/**
 * SoundManager handles all audio playback including sound effects
 * and background music with appropriate flag checking.
 */
public class SoundManager {
    private static SoundManager    instance;
    private final  MediaPlayer     menuMusicPlayer;
    private final  MediaPlayer     gameMusicPlayer;
    private        boolean         soundEnabled;
    private        boolean         musicEnabled;
    
    private SoundManager(Media menuMusic, Media gameMusic) {
        this.soundEnabled = PLAY_SOUND;
        this.musicEnabled = PLAY_MUSIC;
        
        // Setup menu music player
        this.menuMusicPlayer = new MediaPlayer(menuMusic);
        this.menuMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE);  // Loop indefinitely
        this.menuMusicPlayer.setVolume(0.2);
        this.menuMusicPlayer.setOnError(() -> {
            System.err.println("Menu music error: " + menuMusicPlayer.getError());
        });
        this.menuMusicPlayer.setOnEndOfMedia(() -> {
            // Restart if it somehow ends despite infinite loop
            if (musicEnabled && menuMusicPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                menuMusicPlayer.seek(javafx.util.Duration.ZERO);
                menuMusicPlayer.play();
            }
        });
        
        // Setup game music player
        this.gameMusicPlayer = new MediaPlayer(gameMusic);
        this.gameMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE);  // Loop indefinitely
        this.gameMusicPlayer.setVolume(0.5);
        this.gameMusicPlayer.setOnError(() -> {
            System.err.println("Game music error: " + gameMusicPlayer.getError());
        });
        this.gameMusicPlayer.setOnEndOfMedia(() -> {
            // Restart if it somehow ends despite infinite loop
            if (musicEnabled && gameMusicPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                gameMusicPlayer.seek(javafx.util.Duration.ZERO);
                gameMusicPlayer.play();
            }
        });
    }
    
    public static SoundManager getInstance(Media menuMusic, Media gameMusic) {
        if (instance == null) {
            instance = new SoundManager(menuMusic, gameMusic);
        }
        return instance;
    }
    
    public static SoundManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SoundManager not initialized. Call getInstance(Media, Media) first.");
        }
        return instance;
    }
    
    // Sound effect methods
    public void playSound(AudioClip audioClip) {
        if (soundEnabled && audioClip != null) {
            audioClip.play();
        }
    }
    
    public void playSound(String soundName) {
        AudioClip clip = ResourceManager.getInstance().getSound(soundName);
        playSound(clip);
    }
    
    // Menu music methods
    public void playMenuMusic() {
        if (musicEnabled) {
            gameMusicPlayer.pause();
            menuMusicPlayer.play();
        }
    }
    
    public void pauseMenuMusic() {
        menuMusicPlayer.pause();
    }
    
    public void stopMenuMusic() {
        menuMusicPlayer.stop();
    }
    
    // Game music methods
    public void playGameMusic() {
        if (musicEnabled) {
            menuMusicPlayer.pause();
            gameMusicPlayer.play();
        }
    }
    
    public void pauseGameMusic() {
        gameMusicPlayer.pause();
    }
    
    public void stopGameMusic() {
        gameMusicPlayer.stop();
    }
    
    // General music controls
    public void stopAllMusic() {
        menuMusicPlayer.stop();
        gameMusicPlayer.stop();
    }
    
    public void pauseAllMusic() {
        menuMusicPlayer.pause();
        gameMusicPlayer.pause();
    }
    
    // Volume controls
    public void setMenuMusicVolume(double volume) {
        menuMusicPlayer.setVolume(Math.max(0.0, Math.min(1.0, volume)));
    }
    
    public void setGameMusicVolume(double volume) {
        gameMusicPlayer.setVolume(Math.max(0.0, Math.min(1.0, volume)));
    }
    
    // Enable/disable controls
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }
    
    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled) {
            stopAllMusic();
        }
    }
    
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    public boolean isMusicEnabled() {
        return musicEnabled;
    }
    
    // Getters for direct player access (if needed)
    public MediaPlayer getMenuMusicPlayer() {
        return menuMusicPlayer;
    }
    
    public MediaPlayer getGameMusicPlayer() {
        return gameMusicPlayer;
    }
    
    // Monitor and restart music if it stops unexpectedly
    public void ensureGameMusicPlaying() {
        if (musicEnabled && gameMusicPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
            gameMusicPlayer.play();
        }
    }
    
    public void ensureMenuMusicPlaying() {
        if (musicEnabled && menuMusicPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
            menuMusicPlayer.play();
        }
    }
}

