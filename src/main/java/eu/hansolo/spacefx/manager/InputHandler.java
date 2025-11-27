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

import eu.hansolo.spacefx.Helper;
import eu.hansolo.spacefx.SpaceFXView;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.TouchEvent;

import static eu.hansolo.spacefx.Config.*;

/**
 * InputHandler centralizes all input handling including keyboard and touch events.
 * Manages weapon armed states and delegates actions to SpaceFXView.
 */
public class InputHandler {
    private final SpaceFXView view;
    private boolean           torpedoArmed;
    private boolean           rocketArmed;
    private boolean           shieldArmed;
    
    public InputHandler(SpaceFXView view) {
        this.view = view;
        this.torpedoArmed = true;
        this.rocketArmed = true;
        this.shieldArmed = true;
    }
    
    /**
     * Setup keyboard event handlers for the scene
     */
    public void setupKeyboardHandlers(Scene scene) {
        scene.setOnKeyPressed(createKeyPressedHandler());
        scene.setOnKeyReleased(createKeyReleasedHandler());
    }
    
    private EventHandler<KeyEvent> createKeyPressedHandler() {
        return e -> {
            if (view.isRunning()) {
                handleGameplayKeys(e);
            } else if (view.isHallOfFameScreen()) {
                handleHallOfFameKeys(e);
            } else if (e.getCode() == KeyCode.P && view.isReadyToStart()) {
                view.startGame();
            }
        };
    }
    
    private EventHandler<KeyEvent> createKeyReleasedHandler() {
        return e -> {
            if (view.isRunning()) {
                switch (e.getCode()) {
                    case UP:
                    case DOWN:
                        view.stopSpaceShipVy();
                        break;
                    case RIGHT:
                    case LEFT:
                        view.stopSpaceShipVx();
                        break;
                    case S:
                        shieldArmed = true;
                        break;
                    case R:
                        rocketArmed = true;
                        break;
                    case SPACE:
                        torpedoArmed = true;
                        break;
                }
            }
        };
    }
    
    private void handleGameplayKeys(KeyEvent e) {
        switch (e.getCode()) {
            case UP:
                view.decreaseSpaceShipVy();
                break;
            case RIGHT:
                view.increaseSpaceShipVx();
                break;
            case DOWN:
                view.increaseSpaceShipVy();
                break;
            case LEFT:
                view.decreaseSpaceShipVx();
                break;
            case S:
                if (shieldArmed) {
                    view.activateSpaceShipShield();
                    shieldArmed = false;
                }
                break;
            case R:
                if (rocketArmed) {
                    view.fireSpaceShipRocket();
                    rocketArmed = false;
                }
                break;
            case SPACE:
                if (torpedoArmed) {
                    view.fireSpaceShipWeapon();
                    torpedoArmed = false;
                }
                break;
        }
    }
    
    private void handleHallOfFameKeys(KeyEvent e) {
        switch (e.getCode()) {
            case UP:
                if (view.getDigit1().isSelected()) { view.getDigit1().up(); }
                if (view.getDigit2().isSelected()) { view.getDigit2().up(); }
                break;
            case RIGHT:
                if (view.getDigit1().isSelected()) {
                    view.getDigit2().setSelected(true);
                }
                break;
            case DOWN:
                if (view.getDigit1().isSelected()) { view.getDigit1().down(); }
                if (view.getDigit2().isSelected()) { view.getDigit2().down(); }
                break;
            case LEFT:
                if (view.getDigit2().isSelected()) {
                    view.getDigit1().setSelected(true);
                }
                break;
            case SPACE:
                view.storePlayer();
                break;
        }
    }
    
    /**
     * Create touch event handler for mobile button controls
     */
    public EventHandler<TouchEvent> createTouchHandler() {
        return e -> {
            if (TouchEvent.TOUCH_PRESSED.equals(e.getEventType()) && SHOW_BUTTONS) {
                double x = e.getTouchPoint().getX();
                double y = e.getTouchPoint().getY();
                
                if (Helper.isInsideCircle(TORPEDO_BUTTON_CX, TORPEDO_BUTTON_CY, TORPEDO_BUTTON_R, x, y)) {
                    view.fireSpaceShipWeapon();
                } else if (Helper.isInsideCircle(ROCKET_BUTTON_CX, ROCKET_BUTTON_CY, ROCKET_BUTTON_R, x, y)) {
                    view.fireSpaceShipRocket();
                } else if (Helper.isInsideCircle(SHIELD_BUTTON_CX, SHIELD_BUTTON_CY, SHIELD_BUTTON_R, x, y)) {
                    view.activateSpaceShipShield();
                }
            }
        };
    }
    
    // Getters for weapon armed states
    public boolean isTorpedoArmed() { return torpedoArmed; }
    public boolean isRocketArmed() { return rocketArmed; }
    public boolean isShieldArmed() { return shieldArmed; }
    
    // Setters for weapon armed states
    public void setTorpedoArmed(boolean armed) { this.torpedoArmed = armed; }
    public void setRocketArmed(boolean armed) { this.rocketArmed = armed; }
    public void setShieldArmed(boolean armed) { this.shieldArmed = armed; }
}

