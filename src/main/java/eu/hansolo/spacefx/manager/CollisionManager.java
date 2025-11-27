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

import eu.hansolo.spacefx.entity.Sprite;

/**
 * CollisionManager handles all collision detection logic for the game.
 * Uses circle-circle collision detection for all game entities.
 */
public class CollisionManager {
    private static CollisionManager instance;
    
    private CollisionManager() {
    }
    
    public static CollisionManager getInstance() {
        if (instance == null) {
            instance = new CollisionManager();
        }
        return instance;
    }
    
    /**
     * Check if two circles collide
     * @param c1X center X of circle 1
     * @param c1Y center Y of circle 1
     * @param c1R radius of circle 1
     * @param c2X center X of circle 2
     * @param c2Y center Y of circle 2
     * @param c2R radius of circle 2
     * @return true if circles overlap
     */
    public boolean isHitCircleCircle(final double c1X, final double c1Y, final double c1R, 
                                     final double c2X, final double c2Y, final double c2R) {
        double distX    = c1X - c2X;
        double distY    = c1Y - c2Y;
        double distance = Math.sqrt((distX * distX) + (distY * distY));
        return distance < c1R + c2R;
    }
    
    /**
     * Check if two sprites collide using their position and radius
     * @param sprite1 first sprite
     * @param sprite2 second sprite
     * @return true if sprites overlap
     */
    public boolean checkCollision(Sprite sprite1, Sprite sprite2) {
        return isHitCircleCircle(sprite1.x, sprite1.y, sprite1.radius,
                                sprite2.x, sprite2.y, sprite2.radius);
    }
    
    /**
     * Check if a circle hits a sprite
     * @param circleX center X of circle
     * @param circleY center Y of circle
     * @param circleR radius of circle
     * @param sprite target sprite
     * @return true if circle hits sprite
     */
    public boolean checkHit(double circleX, double circleY, double circleR, Sprite sprite) {
        return isHitCircleCircle(circleX, circleY, circleR,
                                sprite.x, sprite.y, sprite.radius);
    }
}

