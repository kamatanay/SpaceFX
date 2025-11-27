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

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import static eu.hansolo.spacefx.Config.*;

/**
 * RenderManager handles HUD rendering including score, lives, shields,
 * and power-up indicators.
 */
public class RenderManager {
    private static RenderManager      instance;
    private final  ResourceManager    resourceManager;
    private final  GameStateManager   gameStateManager;
    private final  Font               scoreFont;
    private final  double             scorePosX;
    private final  double             scorePosY;
    private final  double             mobileOffsetY;
    
    private RenderManager(ResourceManager resourceManager, GameStateManager gameStateManager, 
                         Font scoreFont, double scorePosX, double scorePosY, double mobileOffsetY) {
        this.resourceManager   = resourceManager;
        this.gameStateManager  = gameStateManager;
        this.scoreFont         = scoreFont;
        this.scorePosX         = scorePosX;
        this.scorePosY         = scorePosY;
        this.mobileOffsetY     = mobileOffsetY;
    }
    
    public static RenderManager getInstance(ResourceManager resourceManager, GameStateManager gameStateManager,
                                           Font scoreFont, double scorePosX, double scorePosY, double mobileOffsetY) {
        if (instance == null) {
            instance = new RenderManager(resourceManager, gameStateManager, scoreFont, scorePosX, scorePosY, mobileOffsetY);
        }
        return instance;
    }
    
    public static RenderManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("RenderManager not initialized. Call getInstance(...) first.");
        }
        return instance;
    }
    
    /**
     * Render the HUD (score, lives, shields, power-up indicators)
     */
    public void renderHUD(GraphicsContext ctx, boolean bigTorpedosEnabled, boolean starburstEnabled) {
        // Draw score
        ctx.setFill(SPACEFX_COLOR);
        ctx.setFont(scoreFont);
        ctx.fillText(Long.toString(gameStateManager.getScore()), scorePosX, scorePosY + mobileOffsetY);
        
        // Draw lives
        for (int i = 0; i < gameStateManager.getNoOfLifes(); i++) {
            ctx.drawImage(resourceManager.getImage("miniSpaceship"), 
                         i * resourceManager.getImage("miniSpaceship").getWidth() + 10, 
                         20 + mobileOffsetY);
        }
        
        // Draw shields
        for (int i = 0; i < gameStateManager.getNoOfShields(); i++) {
            ctx.drawImage(resourceManager.getImage("miniDeflectorShield"), 
                         WIDTH - i * (resourceManager.getImage("miniDeflectorShield").getWidth() + 5), 
                         20 + mobileOffsetY);
        }
        
        // Draw power-up indicators
        if (starburstEnabled) {
            ctx.drawImage(resourceManager.getImage("miniStarburstBonus"), 10, 40 + mobileOffsetY);
        } else if (bigTorpedosEnabled) {
            ctx.drawImage(resourceManager.getImage("miniBigTorpedoBonus"), 10, 40 + mobileOffsetY);
        }
    }
    
    /**
     * Render the shield indicator bar
     */
    public void renderShieldIndicator(GraphicsContext ctx, long lastShieldActivated) {
        long delta = System.nanoTime() - lastShieldActivated;
        if (delta <= DEFLECTOR_SHIELD_TIME) {
            ctx.setStroke(SPACEFX_COLOR_TRANSLUCENT);
            ctx.setFill(SPACEFX_COLOR_TRANSLUCENT);
            ctx.strokeRect(SHIELD_INDICATOR_X, SHIELD_INDICATOR_Y + mobileOffsetY, 
                          SHIELD_INDICATOR_WIDTH, SHIELD_INDICATOR_HEIGHT);
            ctx.fillRect(SHIELD_INDICATOR_X, SHIELD_INDICATOR_Y + mobileOffsetY, 
                        SHIELD_INDICATOR_WIDTH - SHIELD_INDICATOR_WIDTH * delta / DEFLECTOR_SHIELD_TIME,
                        SHIELD_INDICATOR_HEIGHT);
        }
    }
    
    /**
     * Render start/game over/hall of fame screens
     */
    public void renderScreen(GraphicsContext ctx, String screenType) {
        ctx.clearRect(0, 0, WIDTH, HEIGHT);
        ctx.drawImage(resourceManager.getImage(screenType), 0, 0, WIDTH, HEIGHT);
    }
    
    /**
     * Render buttons for mobile controls
     */
    public void renderButtons(GraphicsContext ctx) {
        if (!SHOW_BUTTONS) { return; }
        
        ctx.drawImage(resourceManager.getImage("torpedoButton"), 
                     TORPEDO_BUTTON_X, TORPEDO_BUTTON_Y);
        ctx.drawImage(resourceManager.getImage("rocketButton"), 
                     ROCKET_BUTTON_X, ROCKET_BUTTON_Y);
        ctx.drawImage(resourceManager.getImage("shieldButton"), 
                     SHIELD_BUTTON_X, SHIELD_BUTTON_Y);
    }
}

