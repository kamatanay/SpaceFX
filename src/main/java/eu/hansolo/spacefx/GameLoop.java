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

package eu.hansolo.spacefx;

import javafx.animation.AnimationTimer;

import java.util.function.LongConsumer;

import static eu.hansolo.spacefx.Config.FPS_60;

/**
 * GameLoop manages the main game animation timer and frame timing.
 * Separates timer management from game logic.
 */
public class GameLoop {
    
    private final AnimationTimer timer;
    private final LongConsumer updateCallback;
    private long lastTimerCall;
    private final long frameTime;
    
    /**
     * Creates a new GameLoop with the specified frame rate and update callback.
     * 
     * @param frameTime The desired frame time in nanoseconds (e.g., FPS_60)
     * @param updateCallback The callback to invoke on each frame, receives current time in nanoseconds
     */
    public GameLoop(long frameTime, LongConsumer updateCallback) {
        this.frameTime = frameTime;
        this.updateCallback = updateCallback;
        this.lastTimerCall = 0;
        
        this.timer = new AnimationTimer() {
            @Override 
            public void handle(final long now) {
                if (now > lastTimerCall) {
                    lastTimerCall = now + GameLoop.this.frameTime;
                    updateCallback.accept(now);
                }
            }
        };
    }
    
    /**
     * Starts the game loop.
     */
    public void start() {
        timer.start();
    }
    
    /**
     * Stops the game loop.
     */
    public void stop() {
        timer.stop();
    }
    
    /**
     * Returns the underlying AnimationTimer.
     * Useful for advanced control or property listeners.
     */
    public AnimationTimer getTimer() {
        return timer;
    }
}

