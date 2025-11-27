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
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.input.TouchEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

import eu.hansolo.spacefx.bonus.BigTorpedoBonus;
import eu.hansolo.spacefx.bonus.LifeUp;
import eu.hansolo.spacefx.bonus.ShieldUp;
import eu.hansolo.spacefx.bonus.StarburstBonus;
import eu.hansolo.spacefx.manager.CollisionManager;
import eu.hansolo.spacefx.manager.EntityManager;
import eu.hansolo.spacefx.manager.ResourceManager;
import eu.hansolo.spacefx.manager.SoundManager;
import eu.hansolo.spacefx.effect.AsteroidExplosion;
import eu.hansolo.spacefx.effect.EnemyBossExplosion;
import eu.hansolo.spacefx.effect.EnemyHit;
import eu.hansolo.spacefx.effect.EnemyRocketExplosion;
import eu.hansolo.spacefx.effect.Explosion;
import eu.hansolo.spacefx.effect.Hit;
import eu.hansolo.spacefx.effect.LevelBossExplosion;
import eu.hansolo.spacefx.effect.RocketExplosion;
import eu.hansolo.spacefx.effect.SpaceShipExplosion;
import eu.hansolo.spacefx.effect.UpExplosion;
import eu.hansolo.spacefx.entity.AnimatedSprite;
import eu.hansolo.spacefx.entity.Asteroid;
import eu.hansolo.spacefx.entity.Bonus;
import eu.hansolo.spacefx.entity.Enemy;
import eu.hansolo.spacefx.entity.EnemyBoss;
import eu.hansolo.spacefx.entity.LevelBoss;
import eu.hansolo.spacefx.entity.Player;
import eu.hansolo.spacefx.entity.SpaceShip;
import eu.hansolo.spacefx.entity.Sprite;
import eu.hansolo.spacefx.entity.Star;
import eu.hansolo.spacefx.weapon.BigTorpedo;
import eu.hansolo.spacefx.weapon.EnemyBomb;
import eu.hansolo.spacefx.weapon.EnemyBossRocket;
import eu.hansolo.spacefx.weapon.EnemyBossTorpedo;
import eu.hansolo.spacefx.weapon.EnemyTorpedo;
import eu.hansolo.spacefx.weapon.LevelBossBomb;
import eu.hansolo.spacefx.weapon.LevelBossRocket;
import eu.hansolo.spacefx.weapon.LevelBossTorpedo;
import eu.hansolo.spacefx.weapon.Rocket;
import eu.hansolo.spacefx.weapon.Torpedo;

//import static com.gluonhq.attach.util.Platform.isDesktop;
//import static com.gluonhq.attach.util.Platform.isIOS;
import static eu.hansolo.spacefx.Config.*;


public class SpaceFXView extends StackPane {
    private static final long                       SCREEN_TOGGLE_INTERVAL  = 10_000_000_000l;
    private static final Random                     RND                     = new Random();
    private static final boolean                    IS_BROWSER              = false;
    private              ResourceManager            resourceManager;
    private              SoundManager               soundManager;
    private              CollisionManager           collisionManager;
    private              EntityManager              entityManager;
    private              Task<Boolean>              initTask;
    private              Level1                     level1;
    private              Level2                     level2;
    private              Level3                     level3;
    private              long                       lastScreenToggle;
    private              boolean                    readyToStart;
    private              boolean                    running;
    private              boolean                    gameOverScreen;
    private              boolean                    hallOfFameScreen;
    private              Properties                 properties;
    private              Label                      playerInitialsLabel;
    private              InitialDigit               digit1;
    private              InitialDigit               digit2;
    private              HBox                       playerInitialsDigits;
    private              Button                     saveInitialsButton;
    private              List<Player>               hallOfFame;
    private              VBox                       hallOfFameBox;
    private              Level                      level;
    // Images and sounds now managed by ResourceManager
    private              Image[]                    asteroidImages;
    private              double                     deflectorShieldRadius;
    private final        Media                      gameSoundTheme;
    private final        Media                      soundTheme;
    private final        MediaPlayer                gameMediaPlayer;
    private final        MediaPlayer                mediaPlayer;
    private              boolean                    levelBossActive;
    private              Font                       scoreFont;
    private              double                     backgroundViewportY;
    private              Canvas                     canvas;
    private              GraphicsContext            ctx;
    private              Star[]                     stars;
    private              Asteroid[]                 asteroids;
    private              SpaceShip                  spaceShip;
    private              SpaceShipExplosion         spaceShipExplosion;
    private              List<Wave>                 waves;
    private              List<Wave>                 wavesToRemove;
    private              List<EnemyBoss>            enemyBosses;
    private              List<LevelBoss>            levelBosses;
    private              List<Bonus>                bonuses;
    private              List<Torpedo>              torpedos;
    private              List<BigTorpedo>           bigTorpedos;
    private              List<Rocket>               rockets;
    private              List<EnemyTorpedo>         enemyTorpedos;
    private              List<EnemyBomb>            enemyBombs;
    private              List<EnemyBossTorpedo>     enemyBossTorpedos;
    private              List<EnemyBossRocket>      enemyBossRockets;
    private              List<LevelBossTorpedo>     levelBossTorpedos;
    private              List<LevelBossRocket>      levelBossRockets;
    private              List<LevelBossBomb>        levelBossBombs;
    private              List<LevelBossExplosion>   levelBossExplosions;
    private              List<EnemyBossExplosion>   enemyBossExplosions;
    private              List<EnemyRocketExplosion> enemyRocketExplosions;
    private              List<RocketExplosion>      rocketExplosions;
    private              List<Explosion>            explosions;
    private              List<AsteroidExplosion>    asteroidExplosions;
    private              List<UpExplosion>          upExplosions;
    private              List<Hit>                  hits;
    private              List<EnemyHit>             enemyHits;
    private              long                       score;
    private              long                       levelKills;
    private              long                       kills;
    private              double                     scorePosX;
    private              double                     scorePosY;
    private              double                     mobileOffsetY;
    private              boolean                    hasBeenHit;
    private              int                        noOfLifes;
    private              int                        noOfShields;
    private              boolean                    bigTorpedosEnabled;
    private              boolean                    starburstEnabled;
    private              long                       lastShieldActivated;
    private              long                       lastEnemyBossAttack;
    private              long                       lastShieldUp;
    private              long                       lastLifeUp;
    private              long                       lastWave;
    private              long                       lastBombDropped;
    private              long                       lastTorpedoFired;
    private              long                       lastStarBlast;
    private              long                       lastBigTorpedoBonus;
    private              long                       lastStarburstBonus;
    private              long                       lastTimerCall;
    private              AnimationTimer             timer;
    private              AnimationTimer             screenTimer;
    private              Circle                     shipTouchArea;
    private              EventHandler<TouchEvent>   touchHandler;


    // ******************** Constructor ***************************************
    public SpaceFXView(Stage stage) {
        resourceManager         = ResourceManager.getInstance(getClass());
        resourceManager.preloadAll();
        
        soundManager            = SoundManager.getInstance(resourceManager.getMusic("menuTheme"), 
                                                           resourceManager.getMusic("gameTheme"));
        collisionManager        = CollisionManager.getInstance();
        entityManager           = EntityManager.getInstance();
        
        gameSoundTheme          = resourceManager.getMusic("gameTheme");
        soundTheme              = resourceManager.getMusic("menuTheme");
        gameMediaPlayer         = soundManager.getGameMusicPlayer();
        mediaPlayer             = soundManager.getMenuMusicPlayer();

        init(stage);
        initOnBackground(stage);

        stage.showingProperty().addListener((p,o,value) -> {
            if(!value) {
                screenTimer.stop();
                timer.stop();
                mediaPlayer.stop();
            }
        });

        Pane pane = new Pane(canvas, shipTouchArea, hallOfFameBox, playerInitialsLabel, playerInitialsDigits, saveInitialsButton);
        //pane.setPrefSize(WIDTH, HEIGHT);
        pane.setBackground(new Background(new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)));

        if (SHOW_BUTTONS) {
            canvas.addEventHandler(TouchEvent.TOUCH_PRESSED, touchHandler);
            shipTouchArea.setOnTouchMoved(e -> {
                spaceShip.x = e.getTouchPoint().getX();
                spaceShip.y = e.getTouchPoint().getY();
            });
        } else {
            shipTouchArea.setOnMouseDragged(e -> {
                spaceShip.x = e.getX();
                spaceShip.y = e.getY();
            });
        }

        saveInitialsButton.setOnAction(e -> storePlayer());

        setBackground(new Background(new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)));
        getChildren().add(pane);

        // Start playing background music
        soundManager.playMenuMusic();

        // Start timer to toggle between start screen and hall of fame
        screenTimer.start();
    }


    // ******************** Methods *******************************************
    public void init(Stage stage) {
        scoreFont        = Fonts.spaceBoy(SCORE_FONT_SIZE);
        running          = false;
        gameOverScreen   = false;
        levelBossActive  = false;
        lastScreenToggle = System.nanoTime();
        hallOfFameScreen = false;

        playerInitialsLabel = new Label("Type in your initials");
        playerInitialsLabel.setAlignment(Pos.CENTER);
        playerInitialsLabel.setPrefWidth(WIDTH);
        Helper.enableNode(playerInitialsLabel, false);

        digit1 = new InitialDigit();
        digit2 = new InitialDigit();
        ToggleGroup toggleGroup = new ToggleGroup();
        digit1.setToggleGroup(toggleGroup);
        digit2.setToggleGroup(toggleGroup);
        digit1.setSelected(true);
        playerInitialsDigits = new HBox(0, digit1, digit2);
        Helper.enableNode(playerInitialsDigits, false);

        saveInitialsButton = new Button("Save Initials");
        saveInitialsButton.setPrefWidth(WIDTH * 0.6);
        Helper.enableNode(saveInitialsButton, false);

        // PreFill hall of fame
        properties = PropertyManager.INSTANCE.getProperties();

        Player p1 = new Player(properties.getProperty("hallOfFame1"));
        Player p2 = new Player(properties.getProperty("hallOfFame2"));
        Player p3 = new Player(properties.getProperty("hallOfFame3"));

        hallOfFame = new ArrayList<>(3);
        hallOfFame.add(p1);
        hallOfFame.add(p2);
        hallOfFame.add(p3);

        HBox p1Entry  = createHallOfFameEntry(p1);
        HBox p2Entry  = createHallOfFameEntry(p2);
        HBox p3Entry  = createHallOfFameEntry(p3);
        hallOfFameBox = new VBox(20, p1Entry, p2Entry, p3Entry);
        hallOfFameBox.setPrefWidth(WIDTH * 0.6);
        hallOfFameBox.setAlignment(Pos.CENTER);
        hallOfFameBox.setTranslateY(-HEIGHT * 0.1);
        hallOfFameBox.setMouseTransparent(true);
        hallOfFameBox.relocate((WIDTH - hallOfFameBox.getPrefWidth()) * 0.5, (HEIGHT - hallOfFameBox.getPrefHeight()) * 0.5);
        Helper.enableNode(hallOfFameBox, false);

        // Mediaplayer for background music
        mediaPlayer.setCycleCount(-1);
        mediaPlayer.setVolume(0.2);

        // Mediaplayer for game background music
        gameMediaPlayer.setCycleCount(-1);
        gameMediaPlayer.setVolume(0.5);

        // Sounds are now loaded by ResourceManager.preloadAll()

        // Variable initialization
        backgroundViewportY           = SWITCH_POINT;
        canvas                        = new Canvas(WIDTH, HEIGHT);
        ctx                           = canvas.getGraphicsContext2D();
        stars                         = new Star[NO_OF_STARS];
        asteroids                     = new Asteroid[NO_OF_ASTEROIDS];
        spaceShipExplosion            = new SpaceShipExplosion(0, 0, 0, 0);
        spaceShipExplosion.setRespawnCallback(() -> {
            hasBeenHit = false;
            spaceShip.x = WIDTH * 0.5;
            spaceShip.y = HEIGHT - 2 * spaceShip.height;
            shipTouchArea.setCenterX(spaceShip.x);
            shipTouchArea.setCenterY(spaceShip.y);
        });
        // Entity lists now managed by EntityManager
        waves                         = new ArrayList<>();
        wavesToRemove                 = new ArrayList<>();
        enemyBosses                   = entityManager.getEnemyBosses();
        levelBosses                   = entityManager.getLevelBosses();
        bonuses                       = entityManager.getBonuses();
        rockets                       = entityManager.getRockets();
        torpedos                      = entityManager.getTorpedos();
        bigTorpedos                   = entityManager.getBigTorpedos();
        enemyRocketExplosions         = entityManager.getEnemyRocketExplosions();
        explosions                    = entityManager.getExplosions();
        asteroidExplosions            = entityManager.getAsteroidExplosions();
        upExplosions                  = entityManager.getUpExplosions();
        enemyTorpedos                 = entityManager.getEnemyTorpedos();
        enemyBombs                    = entityManager.getEnemyBombs();
        enemyBossTorpedos             = new ArrayList<>();  // TODO: Extract inner class first
        enemyBossRockets              = new ArrayList<>();  // TODO: Extract inner class first
        levelBossTorpedos             = new ArrayList<>();  // TODO: Extract inner class first
        levelBossRockets              = new ArrayList<>();  // TODO: Extract inner class first
        levelBossBombs                = new ArrayList<>();  // TODO: Extract inner class first
        levelBossExplosions           = entityManager.getLevelBossExplosions();
        enemyBossExplosions           = entityManager.getEnemyBossExplosions();
        rocketExplosions              = entityManager.getRocketExplosions();
        hits                          = entityManager.getHits();
        enemyHits                     = entityManager.getEnemyHits();
        score                         = 0;
        levelKills                    = 0;
        kills                         = 0;
        hasBeenHit                    = false;
        noOfLifes                     = NO_OF_LIFES;
        noOfShields                   = NO_OF_SHIELDS;
        bigTorpedosEnabled            = false;
        starburstEnabled              = false;
        lastShieldActivated           = 0;
        lastEnemyBossAttack           = System.nanoTime();
        lastShieldUp                  = System.nanoTime();
        lastLifeUp                    = System.nanoTime();
        lastWave                      = System.nanoTime();
        lastTorpedoFired              = System.nanoTime();
        lastStarBlast                 = System.nanoTime();
        lastBigTorpedoBonus           = System.nanoTime();
        lastStarburstBonus            = System.nanoTime();
        long deltaTime                = FPS_60;
        //long deltaTime                = IS_BROWSER ? FPS_30 : FPS_60;
        timer = new AnimationTimer() {
            @Override public void handle(final long now) {
                if (now > lastTimerCall) {
                    lastTimerCall = now + deltaTime;
                    updateAndDraw();
                }
                if (now > lastEnemyBossAttack + ENEMY_BOSS_ATTACK_INTERVAL) {
                    spawnEnemyBoss(spaceShip);
                    lastEnemyBossAttack = now;
                }
                if (now > lastShieldUp + SHIELD_UP_SPAWN_INTERVAL && noOfShields < NO_OF_SHIELDS) {
                    spawnShieldUp();
                    lastShieldUp = now;
                }
                if (now > lastLifeUp + LIFE_UP_SPAWN_INTERVAL && noOfLifes < NO_OF_LIFES) {
                    spawnLifeUp();
                    lastLifeUp = now;
                }
                if (now > lastWave + WAVE_SPAWN_INTERVAL && SHOW_ENEMIES) {
                    spawnWave();
                    lastWave = now;
                }
                if (now > lastBigTorpedoBonus + BIG_TORPEDO_BONUS_INTERVAL) {
                    spawnBigTorpedoBonus();
                    lastBigTorpedoBonus = now;
                }
                if (now > lastStarburstBonus + STARBURST_BONUS_INTERVAL) {
                    spawnStarburstBonus();
                    lastStarburstBonus = now;
                }
            }
        };
        screenTimer = new AnimationTimer() {
            @Override public void handle(final long now) {
                if (!running && now > lastScreenToggle + SCREEN_TOGGLE_INTERVAL) {
                    if (hallOfFameScreen) {
                        ctx.drawImage(resourceManager.getImage("hallOfFameImg"), 0, 0, WIDTH, HEIGHT);
                        Helper.enableNode(hallOfFameBox, true);
                    } else {
                        ctx.drawImage(resourceManager.getImage("startImg"), 0, 0, WIDTH, HEIGHT);
                        Helper.enableNode(hallOfFameBox, false);
                    }
                    hallOfFameScreen = !hallOfFameScreen;
                    lastScreenToggle = now;
                }
            }
        };

        shipTouchArea = new Circle();

        touchHandler = e -> {
            EventType<TouchEvent>  type  = e.getEventType();
            if (TouchEvent.TOUCH_PRESSED.equals(type)) {
                if (SHOW_BUTTONS) {
                    double x = e.getTouchPoint().getX();
                    double y = e.getTouchPoint().getY();
                    if (Helper.isInsideCircle(TORPEDO_BUTTON_CX, TORPEDO_BUTTON_CY, TORPEDO_BUTTON_R, x, y)) {
                        spawnWeapon(spaceShip.x, spaceShip.y);
                    } else if (Helper.isInsideCircle(ROCKET_BUTTON_CX, ROCKET_BUTTON_CY, ROCKET_BUTTON_R, x, y)) {
                        if (rockets.size() < MAX_NO_OF_ROCKETS) {
                            spawnRocket(spaceShip.x, spaceShip.y);
                        }
                    } else if (Helper.isInsideCircle(SHIELD_BUTTON_CX, SHIELD_BUTTON_CY, SHIELD_BUTTON_R, x, y)) {
                        if (noOfShields > 0 && !spaceShip.shield) {
                            lastShieldActivated = System.nanoTime();
                            spaceShip.shield = true;
                            playSound(resourceManager.getSound("deflectorShield"));
                        }
                    }
                }
            }
        };

        initStars();

        scorePosX = WIDTH * 0.5;
        scorePosY = 40 * SCALING_FACTOR;

        //mobileOffsetY = isIOS() ? 30 : 0;
        mobileOffsetY = 0;

        // Preparing GraphicsContext
        ctx.setFont(scoreFont);
        ctx.setTextAlign(TextAlignment.CENTER);
        ctx.setTextBaseline(VPos.CENTER);
        ctx.drawImage(resourceManager.getImage("startImg"), 0, 0, WIDTH, HEIGHT);
    }

    private void initOnBackground(Stage stage) {
        initTask = new Task<>() {
            @Override protected Boolean call() {
                // Init levels
                level1 = new Level1();
                level2 = new Level2();
                level3 = new Level3();
                level  = level1;
                
                // Images are now loaded by ResourceManager
                asteroidImages = resourceManager.getAsteroidImages();
                deflectorShieldRadius = resourceManager.getImage("deflectorShield").getRequestedWidth() * 0.5;
                spaceShip = new SpaceShip(resourceManager.getImage("spaceship"), 
                                         resourceManager.getImage("spaceshipUp"), 
                                         resourceManager.getImage("spaceshipDown"));
                spaceShip.setShipTouchArea(shipTouchArea);

                initAsteroids();

                return true;
            }
        };
        initTask.setOnSucceeded(e -> {
            shipTouchArea.setCenterX(spaceShip.x);
            shipTouchArea.setCenterY(spaceShip.y);
            shipTouchArea.setRadius(deflectorShieldRadius);
            shipTouchArea.setStroke(Color.TRANSPARENT);
            shipTouchArea.setFill(Color.TRANSPARENT);
            readyToStart = true;
        });
        initTask.setOnFailed(e -> readyToStart = false);
        new Thread(initTask, "initThread").start();
    }

    private void initStars() {
        for (int i = 0; i < NO_OF_STARS; i++) {
            Star star = new Star();
            star.y = RND.nextDouble() * HEIGHT;
            stars[i] = star;
        }
    }

    private void initAsteroids() {
        for (int i = 0 ; i < NO_OF_ASTEROIDS ; i++) {
            asteroids[i] = new Asteroid(asteroidImages[RND.nextInt(asteroidImages.length)]);
            asteroids[i].setAsteroidImages(asteroidImages);
        }
    }


    // Update and draw
    private void updateAndDraw() {
        ctx.clearRect(0, 0, WIDTH, HEIGHT);

        // Draw background
        if (SHOW_BACKGROUND) {
            backgroundViewportY -= 0.5;
            if (backgroundViewportY <= 0) {
                backgroundViewportY = SWITCH_POINT; //backgroundImg.getHeight() - HEIGHT;
            }
            ctx.drawImage(level.getBackgroundImg(), 0, backgroundViewportY, WIDTH, HEIGHT, 0, 0, WIDTH, HEIGHT);
        }

        // Draw Stars
        if (SHOW_STARS) {
            ctx.setFill(Color.rgb(255, 255, 255, 0.9));
            for (int i = 0; i < NO_OF_STARS; i++) {
                Star star = stars[i];
                star.update();
                ctx.fillOval(star.x, star.y, star.size, star.size);
            }
        }

        // Draw Asteroids
        for (int i = 0 ; i < NO_OF_ASTEROIDS ; i++) {
            Asteroid asteroid = asteroids[i];
            asteroid.update();
            ctx.save();
            ctx.translate(asteroid.cX, asteroid.cY);
            ctx.rotate(asteroid.rot);
            ctx.scale(asteroid.scale, asteroid.scale);
            ctx.translate(-asteroid.imgCenterX, -asteroid.imgCenterY);
            ctx.drawImage(asteroid.image, 0, 0);
            ctx.restore();

            // Check for torpedo hits
            for (Torpedo torpedo : torpedos) {
                if (collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, asteroid.cX, asteroid.cY, asteroid.radius)) {
                    asteroid.hits--;
                    if (asteroid.hits <= 0) {
                        asteroidExplosions.add(new AsteroidExplosion(asteroid.cX - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.cY - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.vX, asteroid.vY, asteroid.scale));
                        score += asteroid.value;
                        asteroid.respawn();
                        torpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("asteroidExplosion"));
                    } else {
                        hits.add(new Hit(torpedo.x - HIT_FRAME_CENTER, torpedo.y - HIT_FRAME_HEIGHT, asteroid.vX, asteroid.vY));
                        torpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("torpedoHit"));
                    }
                }
            }

            // Check for bigTorpedo hits
            for (BigTorpedo bigTorpedo : bigTorpedos) {
                if (collisionManager.isHitCircleCircle(bigTorpedo.x, bigTorpedo.y, bigTorpedo.radius, asteroid.cX, asteroid.cY, asteroid.radius)) {
                    asteroid.hits--;
                    if (asteroid.hits <= 0) {
                        asteroidExplosions.add(new AsteroidExplosion(asteroid.cX - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.cY - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.vX, asteroid.vY, asteroid.scale));
                        score += asteroid.value;
                        asteroid.respawn();
                        bigTorpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("asteroidExplosion"));
                    } else {
                        hits.add(new Hit(bigTorpedo.x - HIT_FRAME_CENTER, bigTorpedo.y - HIT_FRAME_HEIGHT, asteroid.vX, asteroid.vY));
                        bigTorpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("torpedoHit"));
                    }
                }
            }

            // Check for rocket hits
            for (Rocket rocket : rockets) {
                if (collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, asteroid.cX, asteroid.cY, asteroid.radius)) {
                    rocketExplosions.add(new RocketExplosion(asteroid.cX - ROCKET_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.cY - ROCKET_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.vX, asteroid.vY, asteroid.scale));
                    score += asteroid.value;
                    asteroid.respawn();
                    rocket.toBeRemoved = true;
                    playSound(resourceManager.getSound("rocketExplosion"));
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
                        playSound(resourceManager.getSound("explosion"));
                        asteroidExplosions.add(new AsteroidExplosion(asteroid.cX - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.cY - ASTEROID_EXPLOSION_FRAME_CENTER * asteroid.scale, asteroid.vX, asteroid.vY, asteroid.scale));
                    } else {
                        playSound(resourceManager.getSound("spaceShipExplosion"));
                        hasBeenHit = true;
                        noOfLifes--;
                        if (0 == noOfLifes) {
                            gameOver();
                        }
                    }
                    asteroid.respawn();
                }
            }
        }

        // Draw Wave
        for (Wave wave : waves) {
            if (wave.isRunning) {
                wave.update(ctx);
            } else {
                wavesToRemove.add(wave);
            }
        }
        waves.removeAll(wavesToRemove);

        // Draw EnemyBoss
        for (EnemyBoss enemyBoss : enemyBosses) {
            enemyBoss.update();
            ctx.save();
            ctx.translate(enemyBoss.x - enemyBoss.radius, enemyBoss.y - enemyBoss.radius);
            ctx.save();
            ctx.translate(enemyBoss.radius, enemyBoss.radius);
            ctx.rotate(enemyBoss.r);
            ctx.translate(-enemyBoss.radius, -enemyBoss.radius);
            ctx.drawImage(enemyBoss.image, 0, 0);
            ctx.restore();
            ctx.restore();

            // Check for torpedo hits with enemy boss
            for (Torpedo torpedo : torpedos) {
                if (collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, enemyBoss.x, enemyBoss.y, enemyBoss.radius)) {
                    enemyBoss.hits -= TORPEDO_DAMAGE;
                    if (enemyBoss.hits == 0) {
                        enemyBossExplosions.add(
                            new EnemyBossExplosion(enemyBoss.x - ENEMY_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, enemyBoss.y - ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, enemyBoss.vX,
                                                           enemyBoss.vY, 0.5));
                        score += enemyBoss.value;
                        kills++;
                        levelKills++;
                        enemyBoss.toBeRemoved = true;
                        torpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("enemyBossExplosion"));
                    } else {
                        enemyHits.add(new EnemyHit(torpedo.x - HIT_FRAME_CENTER, torpedo.y - HIT_FRAME_HEIGHT, enemyBoss.vX, enemyBoss.vY));
                        torpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("enemyHit"));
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
                        score += enemyBoss.value;
                        kills++;
                        levelKills++;
                        enemyBoss.toBeRemoved = true;
                        bigTorpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("enemyBossExplosion"));
                    } else {
                        enemyHits.add(new EnemyHit(bigTorpedo.x - HIT_FRAME_CENTER, bigTorpedo.y - HIT_FRAME_HEIGHT, enemyBoss.vX, enemyBoss.vY));
                        bigTorpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("enemyHit"));
                    }
                }
            }

            // Check for rocket hits with enemy boss
            for (Rocket rocket : rockets) {
                if (collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, enemyBoss.x, enemyBoss.y, enemyBoss.radius)) {
                    enemyBossExplosions.add(
                        new EnemyBossExplosion(enemyBoss.x - ENEMY_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, enemyBoss.y - ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, enemyBoss.vX, enemyBoss.vY, 0.5));
                    score += enemyBoss.value;
                    kills++;
                    levelKills++;
                    enemyBoss.toBeRemoved = true;
                    rocket.toBeRemoved = true;
                    playSound(resourceManager.getSound("enemyBossExplosion"));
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
                        playSound(resourceManager.getSound("spaceShipExplosion"));
                        hasBeenHit = true;
                        noOfLifes--;
                        if (0 == noOfLifes) {
                            gameOver();
                        }
                    }
                    enemyBoss.toBeRemoved = true;
                }
            }
        }

        // Draw LevelBoss
        for (LevelBoss levelBoss : levelBosses) {
            levelBoss.update();
            ctx.save();
            ctx.translate(levelBoss.x - levelBoss.radius, levelBoss.y - levelBoss.radius);
            ctx.save();
            ctx.translate(levelBoss.radius, levelBoss.radius);
            ctx.rotate(levelBoss.r);
            ctx.translate(-levelBoss.radius, -levelBoss.radius);
            ctx.drawImage(levelBoss.image, 0, 0);
            ctx.restore();
            ctx.restore();

            // Check for torpedo hits with enemy boss
            for (Torpedo torpedo : torpedos) {
                if (collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, levelBoss.x, levelBoss.y, levelBoss.radius)) {
                    levelBoss.hits -= TORPEDO_DAMAGE;
                    if (levelBoss.hits <= 0) {
                        levelBossExplosions.add(new LevelBossExplosion(levelBoss.x - LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, levelBoss.y - LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, levelBoss.vX, levelBoss.vY, 1.0));
                        score += levelBoss.value;
                        kills++;
                        levelBoss.toBeRemoved = true;
                        levelBossActive = false;
                        levelKills = 0;
                        nextLevel();
                        torpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("levelBossExplosion"));
                    } else {
                        enemyHits.add(new EnemyHit(torpedo.x - HIT_FRAME_CENTER, torpedo.y - HIT_FRAME_HEIGHT, levelBoss.vX, levelBoss.vY));
                        torpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("enemyHit"));
                    }
                }
            }

            // Check for bigTorpedo hits with enemy boss
            for (BigTorpedo bigTorpedo : bigTorpedos) {
                if (collisionManager.isHitCircleCircle(bigTorpedo.x, bigTorpedo.y, bigTorpedo.radius, levelBoss.x, levelBoss.y, levelBoss.radius)) {
                    levelBoss.hits -= BIG_TORPEDO_DAMAGE;
                    if (levelBoss.hits <= 0) {
                        levelBossExplosions.add(new LevelBossExplosion(levelBoss.x - LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, levelBoss.y - LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, levelBoss.vX, levelBoss.vY, 1.0));
                        score += levelBoss.value;
                        kills++;
                        levelBoss.toBeRemoved = true;
                        levelBossActive = false;
                        levelKills = 0;
                        nextLevel();
                        bigTorpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("levelBossExplosion"));
                    } else {
                        enemyHits.add(new EnemyHit(bigTorpedo.x - HIT_FRAME_CENTER, bigTorpedo.y - HIT_FRAME_HEIGHT, levelBoss.vX, levelBoss.vY));
                        bigTorpedo.toBeRemoved = true;
                        playSound(resourceManager.getSound("enemyHit"));
                    }
                }
            }

            // Check for rocket hits with level boss
            for (Rocket rocket : rockets) {
                if (collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, levelBoss.x, levelBoss.y, levelBoss.radius)) {
                    levelBoss.hits -= ROCKET_DAMAGE;
                    if (levelBoss.hits <= 0) {
                        levelBossExplosions.add(new LevelBossExplosion(levelBoss.x - LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, levelBoss.y - LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, levelBoss.vX, levelBoss.vY, 1.0));
                        score += levelBoss.value;
                        kills++;
                        levelKills++;
                        levelBoss.toBeRemoved = true;
                        levelBossActive = false;
                        levelKills = 0;
                        nextLevel();
                        rocket.toBeRemoved = true;
                        playSound(resourceManager.getSound("levelBossExplosion"));
                    } else {
                        enemyHits.add(new EnemyHit(rocket.x - HIT_FRAME_CENTER, rocket.y - HIT_FRAME_HEIGHT, levelBoss.vX, levelBoss.vY));
                        rocket.toBeRemoved = true;
                        playSound(resourceManager.getSound("enemyHit"));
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
                        lastShieldActivated = 0;
                        levelBoss.hits -= SHIELD_DAMAGE;
                        if (levelBoss.hits <= 0) {
                            levelBossExplosions.add(new LevelBossExplosion(levelBoss.x - LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * 0.25, levelBoss.y - LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * 0.25, levelBoss.vX, levelBoss.vY, 1.0));
                            score += levelBoss.value;
                            kills++;
                            levelKills++;
                            levelBoss.toBeRemoved = true;
                            levelBossActive = false;
                            levelKills = 0;
                            nextLevel();
                            playSound(resourceManager.getSound("levelBossExplosion"));
                        }
                    } else {
                        spaceShipExplosion.countX = 0;
                        spaceShipExplosion.countY = 0;
                        spaceShipExplosion.x = spaceShip.x - SPACESHIP_EXPLOSION_FRAME_WIDTH;
                        spaceShipExplosion.y = spaceShip.y - SPACESHIP_EXPLOSION_FRAME_HEIGHT;
                        playSound(resourceManager.getSound("spaceShipExplosion"));
                        hasBeenHit = true;
                        noOfLifes--;
                        if (0 == noOfLifes) {
                            gameOver();
                        }
                    }
                    levelBoss.toBeRemoved = true;
                    levelBossActive = false;
                    levelKills = 0;
                    nextLevel();
                }
            }
        }

        // Draw Bonuses
        for (Bonus bonus : bonuses) {
            bonus.update();
            ctx.save();
            ctx.translate(bonus.cX, bonus.cY);
            ctx.rotate(bonus.rot);
            ctx.translate(-bonus.imgCenterX, -bonus.imgCenterY);
            ctx.drawImage(bonus.image, 0, 0);
            ctx.restore();

            // Check for space ship contact
            boolean hit;
            if (spaceShip.shield) {
                hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, deflectorShieldRadius, bonus.cX, bonus.cY, bonus.radius);
            } else {
                hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, spaceShip.radius, bonus.cX, bonus.cY, bonus.radius);
            }
            if (hit) {
                if (bonus instanceof LifeUp) {
                    if (noOfLifes <= NO_OF_LIFES - 1) { noOfLifes++; }
                    playSound(resourceManager.getSound("lifeUp"));
                } else if (bonus instanceof ShieldUp) {
                    if (noOfShields <= NO_OF_SHIELDS - 1) { noOfShields++; }
                    playSound(resourceManager.getSound("shieldUp"));
                } else if (bonus instanceof BigTorpedoBonus) {
                    bigTorpedosEnabled = true;
                    playSound(resourceManager.getSound("bonus"));
                } else if (bonus instanceof StarburstBonus) {
                    starburstEnabled = true;
                    playSound(resourceManager.getSound("bonus"));
                }
                upExplosions.add(new UpExplosion(bonus.cX - UP_EXPLOSION_FRAME_CENTER, bonus.cY - UP_EXPLOSION_FRAME_CENTER, bonus.vX, bonus.vY, 1.0));
                bonus.toBeRemoved = true;
            }
        }

        // Draw Torpedos
        for (Torpedo torpedo : torpedos) {
            torpedo.update();
            ctx.drawImage(torpedo.image, torpedo.x - torpedo.radius, torpedo.y - torpedo.radius);
        }

        // Draw BigTorpedos
        for (BigTorpedo bigTorpedo : bigTorpedos) {
            bigTorpedo.update();
            ctx.save();
            ctx.translate(bigTorpedo.x - bigTorpedo.width / 2, bigTorpedo.y - bigTorpedo.height / 2);
            ctx.save();
            ctx.translate(bigTorpedo.width / 2, bigTorpedo.height / 2);
            ctx.rotate(bigTorpedo.r - 45);
            ctx.translate(-bigTorpedo.width / 2, -bigTorpedo.height / 2);
            ctx.drawImage(bigTorpedo.image, 0, 0);
            ctx.restore();
            ctx.restore();
        }

        // Draw Rockets
        for (Rocket rocket : rockets) {
            rocket.update();
            ctx.drawImage(rocket.image, rocket.x - rocket.halfWidth, rocket.y - rocket.halfHeight);
        }

        // Draw EnemyTorpedos
        for (EnemyTorpedo enemyTorpedo : enemyTorpedos) {
            enemyTorpedo.update();
            ctx.drawImage(enemyTorpedo.image, enemyTorpedo.x, enemyTorpedo.y);
        }

        // Draw EnemyBombs
        for (EnemyBomb enemyBomb : enemyBombs) {
            enemyBomb.update();
            ctx.drawImage(enemyBomb.image, enemyBomb.x, enemyBomb.y);
        }

        // Draw EnemyBossTorpedos
        for (EnemyBossTorpedo enemyBossTorpedo : enemyBossTorpedos) {
            enemyBossTorpedo.update();
            ctx.drawImage(enemyBossTorpedo.image, enemyBossTorpedo.x, enemyBossTorpedo.y);
        }

        // Draw EnemyBossRockets
        for (EnemyBossRocket enemyBossRocket : enemyBossRockets) {
            enemyBossRocket.update();
            ctx.save();
            ctx.translate(enemyBossRocket.x - enemyBossRocket.width / 2, enemyBossRocket.y - enemyBossRocket.height / 2);
            ctx.save();
            ctx.translate(enemyBossRocket.width / 2, enemyBossRocket.height / 2);
            ctx.rotate(enemyBossRocket.r);
            ctx.translate(-enemyBossRocket.width / 2, -enemyBossRocket.height / 2);
            ctx.drawImage(enemyBossRocket.image, 0, 0);
            ctx.restore();
            ctx.restore();
        }

        // Draw LevelBossTorpedos
        for (LevelBossTorpedo levelBossTorpedo : levelBossTorpedos) {
            levelBossTorpedo.update();
            ctx.save();
            ctx.translate(levelBossTorpedo.x - levelBossTorpedo.width / 2, levelBossTorpedo.y - levelBossTorpedo.height / 2);
            ctx.save();
            ctx.translate(levelBossTorpedo.width / 2, levelBossTorpedo.height / 2);
            ctx.rotate(levelBossTorpedo.r);
            ctx.translate(-levelBossTorpedo.width / 2, -levelBossTorpedo.height / 2);
            ctx.drawImage(levelBossTorpedo.image, 0, 0);
            ctx.restore();
            ctx.restore();
        }

        // Draw LevelBossRockets
        for (LevelBossRocket levelBossRocket : levelBossRockets) {
            levelBossRocket.update();
            ctx.save();
            ctx.translate(levelBossRocket.x - levelBossRocket.width / 2, levelBossRocket.y - levelBossRocket.height / 2);
            ctx.save();
            ctx.translate(levelBossRocket.width / 2, levelBossRocket.height / 2);
            ctx.rotate(levelBossRocket.r);
            ctx.translate(-levelBossRocket.width / 2, -levelBossRocket.height / 2);
            ctx.drawImage(levelBossRocket.image, 0, 0);
            ctx.restore();
            ctx.restore();
        }

        // Draw LevelBossBombs
        for (LevelBossBomb levelBossBomb : levelBossBombs) {
            levelBossBomb.update();
            ctx.drawImage(levelBossBomb.image, levelBossBomb.x, levelBossBomb.y);
        }

        // Draw Explosions
        for (Explosion explosion : explosions) {
            explosion.update();
            ctx.drawImage(level.getExplosionImg(), explosion.countX * EXPLOSION_FRAME_WIDTH, explosion.countY * EXPLOSION_FRAME_HEIGHT, EXPLOSION_FRAME_WIDTH, EXPLOSION_FRAME_HEIGHT,
                          explosion.x, explosion.y, EXPLOSION_FRAME_WIDTH * explosion.scale, EXPLOSION_FRAME_HEIGHT * explosion.scale);
        }

        // Draw AsteroidExplosions
        for (AsteroidExplosion asteroidExplosion : asteroidExplosions) {
            asteroidExplosion.update();
            ctx.drawImage(resourceManager.getImage("asteroidExplosion"), asteroidExplosion.countX * ASTEROID_EXPLOSION_FRAME_WIDTH, asteroidExplosion.countY * ASTEROID_EXPLOSION_FRAME_HEIGHT,
                          ASTEROID_EXPLOSION_FRAME_WIDTH, ASTEROID_EXPLOSION_FRAME_HEIGHT, asteroidExplosion.x, asteroidExplosion.y,
                          ASTEROID_EXPLOSION_FRAME_WIDTH * asteroidExplosion.scale, ASTEROID_EXPLOSION_FRAME_HEIGHT * asteroidExplosion.scale);
        }

        // Draw RocketExplosions
        for (RocketExplosion rocketExplosion : rocketExplosions) {
            rocketExplosion.update();
            ctx.drawImage(resourceManager.getImage("rocketExplosion"), rocketExplosion.countX * ROCKET_EXPLOSION_FRAME_WIDTH, rocketExplosion.countY * ROCKET_EXPLOSION_FRAME_HEIGHT, ROCKET_EXPLOSION_FRAME_WIDTH, ROCKET_EXPLOSION_FRAME_HEIGHT, rocketExplosion.x, rocketExplosion.y, ROCKET_EXPLOSION_FRAME_WIDTH * rocketExplosion.scale,
                          ROCKET_EXPLOSION_FRAME_HEIGHT * rocketExplosion.scale);
        }

        // Draw EnemyRocketExplosions
        for (EnemyRocketExplosion enemyRocketExplosion : enemyRocketExplosions) {
            enemyRocketExplosion.update();
            ctx.drawImage(level.getEnemyRocketExplosionImg(), enemyRocketExplosion.countX * ENEMY_ROCKET_EXPLOSION_FRAME_WIDTH, enemyRocketExplosion.countY * ENEMY_ROCKET_EXPLOSION_FRAME_HEIGHT, ENEMY_ROCKET_EXPLOSION_FRAME_WIDTH, ENEMY_ROCKET_EXPLOSION_FRAME_HEIGHT, enemyRocketExplosion.x, enemyRocketExplosion.y, ENEMY_ROCKET_EXPLOSION_FRAME_WIDTH * enemyRocketExplosion.scale,
                          ENEMY_ROCKET_EXPLOSION_FRAME_HEIGHT * enemyRocketExplosion.scale);
        }

        // Draw EnemyBossExplosions
        for (EnemyBossExplosion enemyBossExplosion : enemyBossExplosions) {
            enemyBossExplosion.update();
            ctx.drawImage(level.getEnemyBossExplosionImg(), enemyBossExplosion.countX * ENEMY_BOSS_EXPLOSION_FRAME_WIDTH, enemyBossExplosion.countY * ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT,
                          ENEMY_BOSS_EXPLOSION_FRAME_WIDTH, ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT, enemyBossExplosion.x, enemyBossExplosion.y,
                          ENEMY_BOSS_EXPLOSION_FRAME_WIDTH * enemyBossExplosion.scale, ENEMY_BOSS_EXPLOSION_FRAME_HEIGHT * enemyBossExplosion.scale);
        }

        // Draw LevelBossExplosions
        for (LevelBossExplosion levelBossExplosion : levelBossExplosions) {
            levelBossExplosion.update();
            ctx.drawImage(level.getLevelBossExplosionImg(), levelBossExplosion.countX * LEVEL_BOSS_EXPLOSION_FRAME_WIDTH, levelBossExplosion.countY * LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT,
                          LEVEL_BOSS_EXPLOSION_FRAME_WIDTH, LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT, levelBossExplosion.x, levelBossExplosion.y,
                          LEVEL_BOSS_EXPLOSION_FRAME_WIDTH * levelBossExplosion.scale, LEVEL_BOSS_EXPLOSION_FRAME_HEIGHT * levelBossExplosion.scale);
        }

        // Draw UpExplosions
        for (UpExplosion upExplosion : upExplosions) {
            upExplosion.update();
            ctx.drawImage(resourceManager.getImage("upExplosion"), upExplosion.countX * UP_EXPLOSION_FRAME_WIDTH, upExplosion.countY * UP_EXPLOSION_FRAME_HEIGHT, UP_EXPLOSION_FRAME_WIDTH, UP_EXPLOSION_FRAME_HEIGHT, upExplosion.x, upExplosion.y,
                          UP_EXPLOSION_FRAME_WIDTH * upExplosion.scale, UP_EXPLOSION_FRAME_HEIGHT * upExplosion.scale);
        }

        // Draw Hits
        for (Hit hit : hits) {
            hit.update();
            ctx.drawImage(resourceManager.getImage("hit"), hit.countX * HIT_FRAME_WIDTH, hit.countY * HIT_FRAME_HEIGHT, HIT_FRAME_WIDTH, HIT_FRAME_HEIGHT, hit.x, hit.y, HIT_FRAME_WIDTH, HIT_FRAME_HEIGHT);
        }

        // Draw EnemyBoss Hits
        for (EnemyHit hit : enemyHits) {
            hit.update();
            ctx.drawImage(level.getEnemyBossHitImg(), hit.countX * ENEMY_HIT_FRAME_WIDTH, hit.countY * ENEMY_HIT_FRAME_HEIGHT, ENEMY_HIT_FRAME_WIDTH, ENEMY_HIT_FRAME_HEIGHT, hit.x, hit.y, ENEMY_HIT_FRAME_WIDTH, ENEMY_HIT_FRAME_HEIGHT);
        }

        // Draw Spaceship, score, lifes and shields
        if (noOfLifes > 0) {
            // Draw Spaceship or it's explosion
            if (hasBeenHit) {
                spaceShipExplosion.update();
                ctx.drawImage(resourceManager.getImage("spaceShipExplosion"), spaceShipExplosion.countX * SPACESHIP_EXPLOSION_FRAME_WIDTH, spaceShipExplosion.countY * SPACESHIP_EXPLOSION_FRAME_HEIGHT,
                              SPACESHIP_EXPLOSION_FRAME_WIDTH, SPACESHIP_EXPLOSION_FRAME_HEIGHT, spaceShip.x - SPACESHIP_EXPLOSION_FRAME_CENTER, spaceShip.y - SPACESHIP_EXPLOSION_FRAME_CENTER,
                              SPACESHIP_EXPLOSION_FRAME_WIDTH, SPACESHIP_EXPLOSION_FRAME_HEIGHT);
                spaceShip.respawn();
            } else {
                // Draw space ship
                spaceShip.update();

                ctx.save();
                ctx.setGlobalAlpha(spaceShip.isVulnerable ? 1.0 : 0.5);
                if (spaceShip.vY < 0) {
                    ctx.drawImage(resourceManager.getImage("spaceshipUp"),spaceShip.x - spaceShip.radius, spaceShip.y - spaceShip.radius);
                } else if (spaceShip.vY > 0) {
                    ctx.drawImage(resourceManager.getImage("spaceshipDown"),spaceShip.x - spaceShip.radius, spaceShip.y - spaceShip.radius);
                } else {
                    ctx.drawImage(resourceManager.getImage("spaceship"),spaceShip.x - spaceShip.radius, spaceShip.y - spaceShip.radius);
                }

                ctx.restore();

                if (spaceShip.shield) {
                    long delta = System.nanoTime() - lastShieldActivated;
                    if (delta > DEFLECTOR_SHIELD_TIME) {
                        spaceShip.shield = false;
                        noOfShields--;
                    } else {
                        ctx.setStroke(SPACEFX_COLOR_TRANSLUCENT);
                        ctx.setFill(SPACEFX_COLOR_TRANSLUCENT);
                        ctx.strokeRect(SHIELD_INDICATOR_X, SHIELD_INDICATOR_Y + mobileOffsetY, SHIELD_INDICATOR_WIDTH, SHIELD_INDICATOR_HEIGHT);
                        ctx.fillRect(SHIELD_INDICATOR_X, SHIELD_INDICATOR_Y + mobileOffsetY, SHIELD_INDICATOR_WIDTH - SHIELD_INDICATOR_WIDTH * delta / DEFLECTOR_SHIELD_TIME,
                                     SHIELD_INDICATOR_HEIGHT);
                        ctx.setGlobalAlpha(RND.nextDouble() * 0.5 + 0.1);
                        ctx.drawImage(resourceManager.getImage("deflectorShield"), spaceShip.x - deflectorShieldRadius, spaceShip.y - deflectorShieldRadius);
                        ctx.setGlobalAlpha(1);
                    }
                }

                if (bigTorpedosEnabled) {
                    long delta = System.nanoTime() - lastBigTorpedoBonus;
                    if (delta > BIG_TORPEDO_TIME) {
                        bigTorpedosEnabled = false;
                    }
                }

                if (starburstEnabled) {
                    long delta = System.nanoTime() - lastStarburstBonus;
                    if (delta > STARBURST_TIME) {
                        starburstEnabled = false;
                    }
                }
            }

            // Draw score
            ctx.setFill(SPACEFX_COLOR);
            ctx.setFont(scoreFont);
            ctx.fillText(Long.toString(score), scorePosX, scorePosY + mobileOffsetY);

            // Draw lifes
            for (int i = 0 ; i < noOfLifes ; i++) {
                ctx.drawImage(resourceManager.getImage("miniSpaceship"), i * resourceManager.getImage("miniSpaceship").getWidth() + 10, 20 + mobileOffsetY);
            }

            // Draw shields
            for (int i = 0 ; i < noOfShields ; i++) {
                ctx.drawImage(resourceManager.getImage("miniDeflectorShield"), WIDTH - i * (resourceManager.getImage("miniDeflectorShield").getWidth() + 5), 20 + mobileOffsetY);
            }

            // Draw bigTorpedo and starburst icon
            if (starburstEnabled) {
                ctx.drawImage(resourceManager.getImage("miniStarburstBonus"), 10, 40 + mobileOffsetY);
            } else if (bigTorpedosEnabled) {
                ctx.drawImage(resourceManager.getImage("miniBigTorpedoBonus"), 10, 40 + mobileOffsetY);
            }
        }

        // Draw Buttons
        if (SHOW_BUTTONS) {
            ctx.drawImage(resourceManager.getImage("torpedoButton"), TORPEDO_BUTTON_X, TORPEDO_BUTTON_Y);
            ctx.drawImage(resourceManager.getImage("rocketButton"), ROCKET_BUTTON_X, ROCKET_BUTTON_Y);
            ctx.drawImage(resourceManager.getImage("shieldButton"), SHIELD_BUTTON_X, SHIELD_BUTTON_Y);
        }

        // Remove sprites
        enemyBosses.removeIf(sprite -> sprite.toBeRemoved);
        levelBosses.removeIf(sprite -> sprite.toBeRemoved);
        bonuses.removeIf(sprite -> sprite.toBeRemoved);
        torpedos.removeIf(sprite -> sprite.toBeRemoved);
        bigTorpedos.removeIf(sprite -> sprite.toBeRemoved);
        rockets.removeIf(sprite -> sprite.toBeRemoved);
        enemyTorpedos.removeIf(sprite -> sprite.toBeRemoved);
        enemyBombs.removeIf(sprite -> sprite.toBeRemoved);
        enemyBossTorpedos.removeIf(sprite -> sprite.toBeRemoved);
        enemyBossRockets.removeIf(sprite -> sprite.toBeRemoved);
        levelBossTorpedos.removeIf(sprite -> sprite.toBeRemoved);
        levelBossRockets.removeIf(sprite -> sprite.toBeRemoved);
        levelBossBombs.removeIf(sprite -> sprite.toBeRemoved);
        levelBossExplosions.removeIf(sprite -> sprite.toBeRemoved);
        enemyBossExplosions.removeIf(sprite -> sprite.toBeRemoved);
        enemyRocketExplosions.removeIf(sprite -> sprite.toBeRemoved);
        rocketExplosions.removeIf(sprite -> sprite.toBeRemoved);
        explosions.removeIf(sprite -> sprite.toBeRemoved);
        asteroidExplosions.removeIf(sprite -> sprite.toBeRemoved);
        upExplosions.removeIf(sprite -> sprite.toBeRemoved);
        hits.removeIf(sprite -> sprite.toBeRemoved);
        enemyHits.removeIf(sprite -> sprite.toBeRemoved);

        // Remove waves
        wavesToRemove.clear();
    }


    // Spawn different objects
    private void spawnWeapon(final double x, final double y) {
        if (starburstEnabled) {
            fireStarburst();
        } else if (bigTorpedosEnabled) {
            bigTorpedos.add(new BigTorpedo(resourceManager.getImage("bigTorpedo"), x, y, 0, -BIG_TORPEDO_SPEED * 2.333333, 45));
        } else {
            torpedos.add(new Torpedo(resourceManager.getImage("torpedo"), x, y));
        }
        playSound(resourceManager.getSound("laser"));
    }

    private void spawnBigTorpedo(final double x, final double y) {
        bigTorpedos.add(new BigTorpedo(resourceManager.getImage("bigTorpedo"), x, y, 0, -BIG_TORPEDO_SPEED * 2.333333, 45));
        playSound(resourceManager.getSound("laser"));
    }

    private void spawnRocket(final double x, final double y) {
        rockets.add(new Rocket(resourceManager.getImage("rocket"), x, y));
        playSound(resourceManager.getSound("rocketLaunch"));
    }

    private void spawnEnemyTorpedo(final double x, final double y, final double vX, final double vY) {
        double vFactor = ENEMY_TORPEDO_SPEED / Math.abs(vY); // make sure the speed is always the defined one
        enemyTorpedos.add(new EnemyTorpedo(level.getEnemyTorpedoImg(), x, y, vFactor * vX, vFactor * vY));
        playSound(resourceManager.getSound("enemyLaser"));
    }

    private void spawnEnemyBomb(final double x, final double y) {
        enemyBombs.add(new EnemyBomb(level.getEnemyBombImg(), x, y, 0, ENEMY_BOMB_SPEED));
        playSound(resourceManager.getSound("enemyBomb"));
    }

    private void spawnEnemyBoss(final SpaceShip spaceShip) {
        if (levelBossActive || !SHOW_ENEMY_BOSS) { return; }
        enemyBosses.add(new EnemyBoss(spaceShip, level.getEnemyBossImg4(), RND.nextBoolean()));
    }

    private void spawnLevelBoss(final SpaceShip spaceShip) {
        if (levelBossActive) { return; }
        levelBossActive = true;
        levelBosses.add(new LevelBoss(spaceShip, level.getLevelBossImg(), true, true));
    }

    private void spawnShieldUp() {
        bonuses.add(new ShieldUp(resourceManager.getImage("shieldUp")));
    }

    private void spawnLifeUp() {
        bonuses.add(new LifeUp(resourceManager.getImage("lifeUp")));
    }

    private void spawnBigTorpedoBonus() {
        bonuses.add(new BigTorpedoBonus(resourceManager.getImage("bigTorpedoBonus")));
    }

    private void spawnStarburstBonus() {
        if (level.equals(level1)) { return; }
        bonuses.add(new StarburstBonus(resourceManager.getImage("starburstBonus")));
    }

    private void spawnWave() {
        switch (level.getDifficulty()) {
            case EASY:
                if (levelKills < NO_OF_KILLS_STAGE_1 && !levelBossActive) {
                    waves.add(new Wave(WAVE_TYPES_SLOW[RND.nextInt(WAVE_TYPES_SLOW.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], false, false));
                } else if (levelKills >= NO_OF_KILLS_STAGE_1 && levelKills < NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        waves.add(new Wave(WAVE_TYPES_MEDIUM[RND.nextInt(WAVE_TYPES_MEDIUM.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, false));
                    } else {
                        waves.add(new Wave(WaveType.TYPE_10_SLOW, WaveType.TYPE_11_SLOW, spaceShip, 10, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], false, false));
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    spawnLevelBoss(spaceShip);
                } else if (!levelBossActive) {
                    waves.add(new Wave(WAVE_TYPES_MEDIUM[RND.nextInt(WAVE_TYPES_MEDIUM.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, true));
                }
                break;
            case NORMAL:
                if (levelKills < NO_OF_KILLS_STAGE_1 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        waves.add(new Wave(WAVE_TYPES_MEDIUM[RND.nextInt(WAVE_TYPES_MEDIUM.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], false, false));
                    } else {
                        waves.add(new Wave(WaveType.TYPE_10_MEDIUM, WaveType.TYPE_11_MEDIUM, spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], false, false));
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_1 && levelKills < NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        waves.add(new Wave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, false));
                    } else {
                        waves.add(new Wave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, false));
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    spawnLevelBoss(spaceShip);
                } else if (!levelBossActive) {
                    if (RND.nextBoolean()) {
                        waves.add(new Wave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, true));
                    } else {
                        waves.add(new Wave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, false));
                    }
                }
                break;
            case HARD:
                if (levelKills < NO_OF_KILLS_STAGE_1 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        waves.add(new Wave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, false));
                    } else {
                        waves.add(new Wave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, false));
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_1 && levelKills < NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    if (RND.nextBoolean()) {
                        waves.add(new Wave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, true));
                    } else {
                        waves.add(new Wave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, true));
                    }
                } else if (levelKills >= NO_OF_KILLS_STAGE_2 && !levelBossActive) {
                    spawnLevelBoss(spaceShip);
                } else if (!levelBossActive) {
                    if (RND.nextBoolean()) {
                        waves.add(new Wave(WAVE_TYPES_FAST[RND.nextInt(WAVE_TYPES_FAST.length)], spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, true));
                    } else {
                        waves.add(new Wave(WaveType.TYPE_10_FAST, WaveType.TYPE_11_FAST, spaceShip, level.getDifficulty().noOfEnemies, level.getEnemyImages()[RND.nextInt(level.getEnemyImages().length)], true, true));
                    }
                }
                break;
        }
    }

    private void spawnEnemyBossTorpedo(final double x, final double y, final double vX, final double vY) {
        double factor = ENEMY_BOSS_TORPEDO_SPEED / Math.abs(vY); // make sure the speed is always the defined one
        enemyBossTorpedos.add(new EnemyBossTorpedo(level.getEnemyBossTorpedoImg(), x, y, factor * vX, factor * vY));
        playSound(resourceManager.getSound("enemyLaser"));
    }

    private void spawnEnemyBossRocket(final double x, final double y) {
        enemyBossRockets.add(new EnemyBossRocket(spaceShip, level.getEnemyBossRocketImg(), x, y));
        playSound(resourceManager.getSound("rocketLaunch"));
    }

    private void spawnLevelBossTorpedo(final double x, final double y, final double vX, final double vY, final double r) {
        double factor = LEVEL_BOSS_TORPEDO_SPEED / Math.abs(vY); // make sure the speed is always the defined one
        levelBossTorpedos.add(new LevelBossTorpedo(level.getLevelBossTorpedoImg(), x, y, factor * vX, factor * vY, r));
        playSound(resourceManager.getSound("levelBossTorpedo"));
    }

    private void spawnLevelBossRocket(final double x, final double y) {
        levelBossRockets.add(new LevelBossRocket(spaceShip, level.getLevelBossRocketImg(), x, y));
        playSound(resourceManager.getSound("levelBossRocket"));
    }

    private void spawnLevelBossBomb(final double x, final double y) {
        levelBossBombs.add(new LevelBossBomb(level.getLevelBossBombImg(), x, y, 0, LEVEL_BOSS_BOMB_SPEED));
        playSound(resourceManager.getSound("levelBossBomb"));
    }


    // Hit test - now handled by CollisionManager


    // Game Over
    private void gameOver() {
        timer.stop();
        running = false;
        gameOverScreen = true;
        if (PLAY_MUSIC) {
            gameMediaPlayer.pause();
        }

        boolean isInHallOfFame = score > hallOfFame.get(2).getScore();

        PauseTransition pauseBeforeGameOverScreen = new PauseTransition(Duration.millis(1000));
        pauseBeforeGameOverScreen.setOnFinished(e -> {
            ctx.clearRect(0, 0, WIDTH, HEIGHT);
            ctx.drawImage(resourceManager.getImage("gameOverImg"), 0, 0, WIDTH, HEIGHT);
            ctx.setFill(SPACEFX_COLOR);
            ctx.setFont(Fonts.spaceBoy(SCORE_FONT_SIZE));
            ctx.fillText(Long.toString(score), scorePosX, HEIGHT * 0.25);
            playSound(resourceManager.getSound("gameover"));
        });
        pauseBeforeGameOverScreen.play();

        if (isInHallOfFame) {
            PauseTransition pauseInGameOverScreen = new PauseTransition(Duration.millis(5000));
            pauseInGameOverScreen.setOnFinished(e -> {
                // Add player to hall of fame
                ctx.clearRect(0, 0, WIDTH, HEIGHT);
                ctx.drawImage(resourceManager.getImage("hallOfFameImg"), 0, 0, WIDTH, HEIGHT);

                hallOfFameScreen = true;
                Helper.enableNode(hallOfFameBox, true);
                Helper.enableNode(playerInitialsLabel, true);
                Helper.enableNode(playerInitialsDigits, true);
                Helper.enableNode(saveInitialsButton, true);
                playerInitialsLabel.relocate((WIDTH - playerInitialsLabel.getPrefWidth()) * 0.5, HEIGHT * 0.7);
                playerInitialsDigits.relocate((WIDTH - digit1.getPrefWidth() - digit2.getPrefWidth()) * 0.5, HEIGHT * 0.8);
                saveInitialsButton.relocate((WIDTH - saveInitialsButton.getPrefWidth()) * 0.5, HEIGHT - saveInitialsButton.getPrefHeight() - HEIGHT * 0.075);
                Platform.runLater(() -> playerInitialsDigits.requestFocus());
            });
            pauseInGameOverScreen.play();
        } else {
            // Back to StartScreen
            PauseTransition pauseInGameOverScreen = new PauseTransition(Duration.millis(5000));
            pauseInGameOverScreen.setOnFinished(a -> reInitGame());
            pauseInGameOverScreen.play();
        }
    }


    // Reinitialize game
    private void reInitGame() {
        ctx.clearRect(0, 0, WIDTH, HEIGHT);
        ctx.drawImage(resourceManager.getImage("startImg"), 0, 0, WIDTH, HEIGHT);

        Helper.enableNode(hallOfFameBox, false);
        gameOverScreen = false;
        explosions.clear();
        torpedos.clear();
        bigTorpedos.clear();
        enemyTorpedos.clear();
        enemyBombs.clear();
        enemyBossTorpedos.clear();
        enemyBossRockets.clear();
        enemyBosses.clear();
        levelBosses.clear();
        levelBossTorpedos.clear();
        levelBossRockets.clear();
        levelBossBombs.clear();
        bonuses.clear();
        waves.clear();
        initAsteroids();
        spaceShip.init();
        hasBeenHit  = false;
        noOfLifes   = NO_OF_LIFES;
        noOfShields = NO_OF_SHIELDS;
        level       = level1;
        score       = 0;
        kills       = 0;
        levelKills  = 0;
        soundManager.playMenuMusic();

        screenTimer.start();
    }


    // Create Hall of Fame entry
    private HBox createHallOfFameEntry(final Player player) {
        Label playerName  = new Label(player.getName());
        playerName.setTextFill(SPACEFX_COLOR);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label playerScore = new Label(Long.toString(player.getScore()));
        playerScore.setTextFill(SPACEFX_COLOR);
        playerScore.setAlignment(Pos.CENTER_RIGHT);

        HBox entry = new HBox(20, playerName, spacer, playerScore);
        entry.setPrefWidth(WIDTH);
        return entry;
    }


    // Play audio clips - delegated to SoundManager
    private void playSound(final AudioClip audioClip) {
        soundManager.playSound(audioClip);
    }


    // Iterate through levels
    private void nextLevel() {
        playSound(resourceManager.getSound("levelUp"));
        if (level3.equals(level)) {
            level = level1;
            return;
        } else if (level2.equals(level)) {
            level = level3;
            return;
        } else if (level1.equals(level)) {
            level = level2;
            return;
        }
    }


    // ******************** Public Methods ************************************
    public void startGame() {
        if (gameOverScreen) { return; }
        ctx.clearRect(0, 0, WIDTH, HEIGHT);
        if (SHOW_BACKGROUND) {
            ctx.drawImage(level.getBackgroundImg(), 0, 0);
        }
        soundManager.playGameMusic();
        Helper.enableNode(hallOfFameBox, false);
        screenTimer.stop();
        running = true;
        timer.start();
    }

    public boolean isReadyToStart() { return readyToStart; }

    public boolean isRunning() { return running; }

    public boolean isHallOfFameScreen() { return hallOfFameScreen; }

    public void increaseSpaceShipVx() { spaceShip.vX = 5; }
    public void decreaseSpaceShipVx() { spaceShip.vX = -5; }
    public void stopSpaceShipVx() { spaceShip.vX = 0; }

    public void increaseSpaceShipVy() { spaceShip.vY = 5; }
    public void decreaseSpaceShipVy() { spaceShip.vY = -5; }
    public void stopSpaceShipVy() { spaceShip.vY = 0; }

    public void activateSpaceShipShield() {
        if (noOfShields > 0 && !spaceShip.shield) {
            lastShieldActivated = System.nanoTime();
            spaceShip.shield = true;
            playSound(resourceManager.getSound("deflectorShield"));
        }
    }

    public void fireSpaceShipRocket() {
        // Max 5 rockets at the same time
        if (rockets.size() < MAX_NO_OF_ROCKETS) {
            spawnRocket(spaceShip.x, spaceShip.y);
        }
    }

    public void fireSpaceShipWeapon() {
        if (System.nanoTime() - lastTorpedoFired < MIN_TORPEDO_INTERVAL) { return; }
        spawnWeapon(spaceShip.x, spaceShip.y);
        lastTorpedoFired = System.nanoTime();
    }

    public void fireStarburst() {
        if (!starburstEnabled || (System.nanoTime() - lastStarBlast < MIN_STARBURST_INTERVAL)) { return; }
        double offset    = Math.toRadians(-135);
        double angleStep = Math.toRadians(22.5);
        double angle     = 0;
        double x         = spaceShip.x;
        double y         = spaceShip.y;
        double vX;
        double vY;
        for (int i = 0 ; i < 5 ; i++) {
            vX = BIG_TORPEDO_SPEED * Math.cos(offset + angle);
            vY = BIG_TORPEDO_SPEED * Math.sin(offset + angle);
            bigTorpedos.add(new BigTorpedo(resourceManager.getImage("bigTorpedo"), x, y, vX * BIG_TORPEDO_SPEED, vY * BIG_TORPEDO_SPEED, Math.toDegrees(angle)));
            angle += angleStep;
        }
        lastStarBlast = System.nanoTime();
        playSound(resourceManager.getSound("laser"));
    }

    public InitialDigit getDigit1() { return digit1; }
    public InitialDigit getDigit2() { return digit2; }

    public void storePlayer() {
        hallOfFame.add(new Player((digit1.getCharacter() + digit2.getCharacter()), score));
        Collections.sort(hallOfFame);
        hallOfFame = hallOfFame.stream().limit(3).collect(Collectors.toList());

        // Store hall of fame in properties
        properties.setProperty("hallOfFame1", hallOfFame.get(0).toPropertyString());
        properties.setProperty("hallOfFame2", hallOfFame.get(1).toPropertyString());
        properties.setProperty("hallOfFame3", hallOfFame.get(2).toPropertyString());
        PropertyManager.INSTANCE.storeProperties();

        HBox p1Entry = createHallOfFameEntry(new Player(properties.getProperty("hallOfFame1")));
        HBox p2Entry = createHallOfFameEntry(new Player(properties.getProperty("hallOfFame2")));
        HBox p3Entry = createHallOfFameEntry(new Player(properties.getProperty("hallOfFame3")));
        hallOfFameBox.getChildren().setAll(p1Entry, p2Entry, p3Entry);
        hallOfFameBox.relocate((WIDTH - hallOfFameBox.getPrefWidth()) * 0.5, (HEIGHT - hallOfFameBox.getPrefHeight()) * 0.5);

        Helper.enableNode(playerInitialsLabel, false);
        Helper.enableNode(playerInitialsDigits, false);
        Helper.enableNode(saveInitialsButton, false);

        PauseTransition waitForHallOfFame = new PauseTransition(Duration.millis(3000));
        waitForHallOfFame.setOnFinished(a -> reInitGame());
        waitForHallOfFame.play();
    }


    // ******************** Space Object Classes ******************************
    // Sprite class moved to eu.hansolo.spacefx.entity.Sprite

    // AnimatedSprite class moved to eu.hansolo.spacefx.entity.AnimatedSprite

    // Bonus class moved to eu.hansolo.spacefx.entity.Bonus

    // Star class moved to eu.hansolo.spacefx.entity.Star

    // Player class moved to eu.hansolo.spacefx.entity.Player

    private class Wave {
        private static final long         ENEMY_SPAWN_INTERVAL = 250_000_000l;
        private final        WaveType     waveType1;
        private final        WaveType     waveType2;
        private final        SpaceShip    spaceShip;
        private final        int          noOfEnemies;
        private final        int          noOfSmartEnemies;
        private final        Image        image;
        private final        boolean      canFire;
        private final        boolean      canBomb;
        private final        List<Enemy>  enemies;
        private final        List<Enemy>  smartEnemies;
        private              int          enemiesSpawned;
        private              long         lastEnemySpawned;
        private              boolean      alternateWaveType;
        private              boolean      toggle;
        private              boolean      isRunning;


        public Wave(final WaveType waveType, final SpaceShip spaceShip, final int noOfEnemies, final Image image, final boolean canFire, final boolean canBomb) {
            this(waveType, null, spaceShip, noOfEnemies, image, canFire, canBomb);
        }
        public Wave(final WaveType waveType1, final WaveType waveType2, final SpaceShip spaceShip, final int noOfEnemies, final Image image, final boolean canFire, final boolean canBomb) {
            if (null == waveType1) { throw new IllegalArgumentException("You need at least define waveType1."); }
            this.waveType1         = waveType1;
            this.waveType2         = waveType2;
            this.spaceShip         = spaceShip;
            this.noOfEnemies       = noOfEnemies;
            this.noOfSmartEnemies  = level.getDifficulty().noOfSmartEnemies;
            this.image             = image;
            this.canFire           = canFire;
            this.canBomb           = canBomb;
            this.enemies           = new ArrayList<>(noOfEnemies);
            this.smartEnemies      = new ArrayList<>();
            this.enemiesSpawned    = 0;
            this.alternateWaveType = null == waveType2 ? false : true;
            this.toggle            = true;
            this.isRunning         = true;
        }


        public void update(final GraphicsContext ctx) {
            if (isRunning) {
                if (enemiesSpawned < noOfEnemies && System.nanoTime() - lastEnemySpawned > ENEMY_SPAWN_INTERVAL) {
                    Enemy enemy = spawnEnemy();
                    if (smartEnemies.size() < level.getDifficulty().noOfSmartEnemies && RND.nextBoolean()) {
                        smartEnemies.add(enemy);
                    }
                    lastEnemySpawned = System.nanoTime();
                }

                enemies.forEach(enemy -> {
                    if (level.getIndex() > 1 &&
                        !enemy.smart &&
                        enemy.frameCounter > waveType1.totalFrames * 0.35 &&
                        smartEnemies.contains(enemy)) {
                        enemy.smart = RND.nextBoolean();
                    }

                    enemy.update();

                    ctx.save();
                    ctx.translate(enemy.x - enemy.radius, enemy.y - enemy.radius);
                    ctx.save();
                    ctx.translate(enemy.radius, enemy.radius);
                    ctx.rotate(enemy.r);
                    ctx.translate(-enemy.radius, -enemy.radius);
                    ctx.drawImage(enemy.image, 0, 0);
                    ctx.restore();
                    ctx.restore();

                    // Check for torpedo hits
                    for (Torpedo torpedo : torpedos) {
                        if (collisionManager.isHitCircleCircle(torpedo.x, torpedo.y, torpedo.radius, enemy.x, enemy.y, enemy.radius)) {
                            explosions.add(new Explosion(enemy.x - EXPLOSION_FRAME_WIDTH * 0.25, enemy.y - EXPLOSION_FRAME_HEIGHT * 0.25, enemy.vX, enemy.vY, 0.35));
                            score += enemy.value;
                            kills++;
                            levelKills++;
                            enemy.toBeRemoved = true;
                            torpedo.toBeRemoved = true;
                            playSound(resourceManager.getSound("spaceShipExplosion"));
                        }
                    }

                    // Check for bigTorpedo hits
                    for (BigTorpedo bigTorpedo : bigTorpedos) {
                        if (collisionManager.isHitCircleCircle(bigTorpedo.x, bigTorpedo.y, bigTorpedo.radius, enemy.x, enemy.y, enemy.radius)) {
                            explosions.add(new Explosion(enemy.x - EXPLOSION_FRAME_WIDTH * 0.25, enemy.y - EXPLOSION_FRAME_HEIGHT * 0.25, enemy.vX, enemy.vY, 0.35));
                            score += enemy.value;
                            kills++;
                            levelKills++;
                            enemy.toBeRemoved = true;
                            bigTorpedo.toBeRemoved = true;
                            playSound(resourceManager.getSound("spaceShipExplosion"));
                        }
                    }

                    // Check for rocket hits
                    for (Rocket rocket : rockets) {
                        if (collisionManager.isHitCircleCircle(rocket.x, rocket.y, rocket.radius, enemy.x, enemy.y, enemy.radius)) {
                            rocketExplosions.add(new RocketExplosion(enemy.x - ROCKET_EXPLOSION_FRAME_WIDTH * 0.25, enemy.y - ROCKET_EXPLOSION_FRAME_HEIGHT * 0.25, enemy.vX, enemy.vY, 0.5));
                            score += enemy.value;
                            kills++;
                            levelKills++;
                            enemy.toBeRemoved = true;
                            rocket.toBeRemoved = true;
                            playSound(resourceManager.getSound("rocketExplosion"));
                        }
                    }

                    // Check for space ship hit
                    if (spaceShip.isVulnerable && !hasBeenHit) {
                        boolean hit;
                        if (spaceShip.shield) {
                            hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, deflectorShieldRadius, enemy.x, enemy.y, enemy.radius);
                        } else {
                            hit = collisionManager.isHitCircleCircle(spaceShip.x, spaceShip.y, spaceShip.radius, enemy.x, enemy.y, enemy.radius);
                        }
                        if (hit) {
                            if (spaceShip.shield) {
                                explosions.add(new Explosion(enemy.x - EXPLOSION_FRAME_WIDTH * 0.125, enemy.y - EXPLOSION_FRAME_HEIGHT * 0.125, enemy.vX, enemy.vY, 0.35));
                                playSound(resourceManager.getSound("spaceShipExplosion"));
                            } else {
                                spaceShipExplosion.countX = 0;
                                spaceShipExplosion.countY = 0;
                                spaceShipExplosion.x      = spaceShip.x - SPACESHIP_EXPLOSION_FRAME_WIDTH;
                                spaceShipExplosion.y      = spaceShip.y - SPACESHIP_EXPLOSION_FRAME_HEIGHT;
                                playSound(resourceManager.getSound("spaceShipExplosion"));
                                hasBeenHit = true;
                                noOfLifes--;
                                if (0 == noOfLifes) {
                                    gameOver();
                                }
                            }
                            enemy.toBeRemoved = true;
                        }
                    }
                });

                enemies.removeIf(enemy -> enemy.toBeRemoved);
                if (enemies.isEmpty() && enemiesSpawned == noOfEnemies) { isRunning = false; }
            }
        }

        private Enemy spawnEnemy() {
            Enemy enemy;
            if (alternateWaveType) {
                enemy = new Enemy(toggle ? waveType1 : waveType2, spaceShip, image, canFire, canBomb);
            } else {
                enemy = new Enemy(waveType1, spaceShip, image, canFire, canBomb);
            }
            toggle = !toggle;
            enemies.add(enemy);
            enemiesSpawned++;
            return enemy;
        }
    }


    // ******************** Sprites *******************************************
    // SpaceShip class moved to eu.hansolo.spacefx.entity.SpaceShip

    // Asteroid class moved to eu.hansolo.spacefx.entity.Asteroid

    // Torpedo, BigTorpedo, and Rocket classes moved to eu.hansolo.spacefx.weapon package

    // Enemy class moved to eu.hansolo.spacefx.entity.Enemy
    // Enemy weapon classes moved to eu.hansolo.spacefx.weapon package

    // EnemyBoss class moved to eu.hansolo.spacefx.entity.EnemyBoss

    private class EnemyBossTorpedo extends Sprite {

        public EnemyBossTorpedo(final Image image, final double x, final double y, final double vX, final double vY) {
            super(image, x - image.getWidth() / 2.0, y, vX, vY);
        }


        @Override public void update() {
            x += vX;
            y += vY;

            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    toBeRemoved = true;
                    if (spaceShip.shield) {
                        playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        hasBeenHit = true;
                        playSound(resourceManager.getSound("spaceShipExplosion"));
                        noOfLifes--;
                        if (0 == noOfLifes) {
                            gameOver();
                        }
                    }
                }
            } else if (x < 0 || x > WIDTH || y < 0 || y > HEIGHT) {
                toBeRemoved = true;
            }
        }
    }

    private class EnemyBossRocket extends Sprite {
        private final long      rocketLifespan = 2_500_000_000l;
        private final SpaceShip spaceShip;
        private       long      born;
        private       double    dX;
        private       double    dY;
        private       double    dist;
        private       double    factor;


        public EnemyBossRocket(final SpaceShip spaceShip, final Image image, final double x, final double y) {
            super(image, x - image.getWidth() / 2.0, y, 0, 1);
            this.spaceShip = spaceShip;
            this.born      = System.nanoTime();
        }


        @Override public void update() {
            dX     = spaceShip.x - x;
            dY     = spaceShip.y - y;
            dist   = Math.sqrt(dX * dX + dY * dY);
            factor = ENEMY_BOSS_ROCKET_SPEED / dist;
            if (spaceShip.y > y) {
                vX = dX * factor;
                vY = dY * factor;
            }

            x += vX;
            y += vY;

            r = Math.toDegrees(Math.atan2(vY, vX)) - 90;

            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    toBeRemoved = true;
                    if (spaceShip.shield) {
                        playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        hasBeenHit = true;
                        playSound(resourceManager.getSound("spaceShipExplosion"));
                        noOfLifes--;
                        if (0 == noOfLifes) {
                            gameOver();
                        }
                    }
                }
            } else if (x < 0 || x > WIDTH || y < 0 || y > HEIGHT) {
                toBeRemoved = true;
            }
            if (System.nanoTime() - born > rocketLifespan) {
                enemyRocketExplosions.add(new EnemyRocketExplosion(x - ENEMY_ROCKET_EXPLOSION_FRAME_WIDTH * 0.25, y - ENEMY_ROCKET_EXPLOSION_FRAME_HEIGHT * 0.25, vX, vY, 0.5));
                toBeRemoved = true;
            }
        }
    }

    // LevelBoss class moved to eu.hansolo.spacefx.entity.LevelBoss

    private class LevelBossTorpedo extends Sprite {

        public LevelBossTorpedo(final Image image, final double x, final double y, final double vX, final double vY, final double r) {
            super(image, x - image.getWidth() / 2.0, y, r, vX, vY);
        }


        @Override public void update() {
            x += vX;
            y += vY;

            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    toBeRemoved = true;
                    if (spaceShip.shield) {
                        playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        hasBeenHit = true;
                        playSound(resourceManager.getSound("spaceShipExplosion"));
                        noOfLifes--;
                        if (0 == noOfLifes) {
                            gameOver();
                        }
                    }
                }
            } else if (x < 0 || x > WIDTH || y < 0 || y > HEIGHT) {
                toBeRemoved = true;
            }
        }
    }

    private class LevelBossRocket extends Sprite {
        private final long      rocketLifespan = 3_000_000_000l;
        private final SpaceShip spaceShip;
        private       long      born;
        private       double    dX;
        private       double    dY;
        private       double    dist;
        private       double    factor;


        public LevelBossRocket(final SpaceShip spaceShip, final Image image, final double x, final double y) {
            super(image, x - image.getWidth() / 2.0, y, 0, 1);
            this.spaceShip = spaceShip;
            this.born      = System.nanoTime();
        }


        @Override public void update() {
            dX     = spaceShip.x - x;
            dY     = spaceShip.y - y;
            dist   = Math.sqrt(dX * dX + dY * dY);
            factor = ENEMY_BOSS_ROCKET_SPEED / dist;
            if (spaceShip.y > y) {
                vX = dX * factor;
                vY = dY * factor;
            }

            x += vX;
            y += vY;

            r = Math.toDegrees(Math.atan2(vY, vX)) - 90;

            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    toBeRemoved = true;
                    if (spaceShip.shield) {
                        playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        hasBeenHit = true;
                        playSound(resourceManager.getSound("spaceShipExplosion"));
                        noOfLifes--;
                        if (0 == noOfLifes) {
                            gameOver();
                        }
                    }
                }
            } else if (x < 0 || x > WIDTH || y < 0 || y > HEIGHT) {
                toBeRemoved = true;
            }
            if (System.nanoTime() - born > rocketLifespan) {
                enemyRocketExplosions.add(new EnemyRocketExplosion(x - ENEMY_ROCKET_EXPLOSION_FRAME_WIDTH * 0.25, y - ENEMY_ROCKET_EXPLOSION_FRAME_HEIGHT * 0.25, vX, vY, 0.5));
                toBeRemoved = true;
            }
        }
    }

    private class LevelBossBomb extends Sprite {

        public LevelBossBomb(final Image image, final double x, final double y, final double vX, final double vY) {
            super(image, x - image.getWidth() / 2.0, y, vX, vY);
        }


        @Override public void update() {
            x += vX;
            y += vY;

            if (spaceShip.isVulnerable && !hasBeenHit) {
                boolean hit;
                if (spaceShip.shield) {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, deflectorShieldRadius);
                } else {
                    hit = collisionManager.isHitCircleCircle(x, y, radius, spaceShip.x, spaceShip.y, spaceShip.radius);
                }
                if (hit) {
                    toBeRemoved = true;
                    if (spaceShip.shield) {
                        playSound(resourceManager.getSound("shieldHit"));
                    } else {
                        hasBeenHit = true;
                        playSound(resourceManager.getSound("spaceShipExplosion"));
                        noOfLifes--;
                        if (0 == noOfLifes) {
                            gameOver();
                        }
                    }
                }
            } else if (x < 0 || x > WIDTH || y < 0 || y > HEIGHT) {
                toBeRemoved = true;
            }
        }
    }
    
    // Bonus classes moved to eu.hansolo.spacefx.bonus package
}
