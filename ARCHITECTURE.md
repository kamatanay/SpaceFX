# SpaceFX Architecture

## Overview

SpaceFX has been refactored from a monolithic 3340-line class with 32 inner classes into a clean object-oriented architecture with proper separation of concerns.

## Package Structure

```
eu.hansolo.spacefx/
├── SpaceFX.java                    # Main application entry point (67 lines)
├── SpaceFXView.java                # Game coordinator (1909 lines, down from 3340)
├── Config.java                     # Game configuration constants
├── Helper.java                     # Utility functions
│
├── entity/                         # Game entities (9 classes)
│   ├── Sprite.java                 # Base class for all entities
│   ├── AnimatedSprite.java         # Animated entities
│   ├── Bonus.java                  # Base bonus/power-up class
│   ├── Star.java                   # Background stars
│   ├── Player.java                 # Hall of Fame player record
│   ├── SpaceShip.java             # Player's spaceship
│   ├── Enemy.java                  # Regular enemies
│   ├── EnemyBoss.java             # Boss enemy
│   └── LevelBoss.java             # Level boss enemy
│
├── weapon/                         # Weapon projectiles (10 classes)
│   ├── Torpedo.java               # Player torpedo
│   ├── BigTorpedo.java            # Player big torpedo
│   ├── Rocket.java                # Player rocket
│   ├── EnemyTorpedo.java          # Enemy torpedo
│   ├── EnemyBomb.java             # Enemy bomb
│   ├── EnemyBossTorpedo.java      # Boss torpedo
│   ├── EnemyBossRocket.java       # Boss rocket
│   ├── LevelBossTorpedo.java      # Level boss torpedo
│   ├── LevelBossRocket.java       # Level boss rocket
│   └── LevelBossBomb.java         # Level boss bomb
│
├── effect/                         # Visual effects (11 classes)
│   ├── Explosion.java             # Standard explosion
│   ├── EnemyRocketExplosion.java  # Enemy rocket explosion
│   ├── AsteroidExplosion.java     # Asteroid explosion
│   ├── EnemyBossExplosion.java    # Boss explosion
│   ├── LevelBossExplosion.java    # Level boss explosion
│   ├── UpExplosion.java           # Power-up explosion
│   ├── SpaceShipExplosion.java    # Player death explosion
│   ├── RocketExplosion.java       # Rocket explosion
│   ├── Hit.java                   # Hit effect
│   └── EnemyHit.java              # Enemy hit effect
│
├── bonus/                          # Power-ups (4 classes)
│   ├── ShieldUp.java              # Shield power-up
│   ├── LifeUp.java                # Life power-up
│   ├── BigTorpedoBonus.java       # Big torpedo power-up
│   └── StarburstBonus.java        # Starburst power-up
│
└── manager/                        # Game managers (7 classes)
    ├── ResourceManager.java        # Image & sound loading
    ├── SoundManager.java           # Audio playback
    ├── CollisionManager.java       # Collision detection
    ├── EntityManager.java          # Entity lifecycle
    ├── GameStateManager.java       # Game state & level progression
    ├── InputHandler.java           # Keyboard & touch input
    └── RenderManager.java          # HUD rendering
```

## Architecture Highlights

### Before Refactoring
- **1 file**: `SpaceFXView.java` (3340 lines)
- **32 inner classes**: All entities, weapons, effects mixed together
- **Direct dependencies**: Tight coupling between components
- **Difficult to maintain**: Hard to find and modify specific features

### After Refactoring
- **42 files**: Organized into 5 logical packages
- **SpaceFXView reduced by 43%**: 3340 → 1909 lines
- **SpaceFX reduced by 60%**: 166 → 66 lines
- **Clear separation**: Each class has a single responsibility
- **Easy to extend**: Add new enemies, weapons, or effects without touching existing code

## Manager Pattern

All game subsystems are managed by singleton manager classes:

### 1. ResourceManager
**Responsibility**: Centralized resource loading and access

- Loads all images (sprites, backgrounds, UI elements)
- Loads all sounds (explosions, weapons, music)
- Provides getter methods for resources
- Ensures resources are loaded once and reused

**Key Methods**:
- `preloadAll()` - Load all game resources
- `getImage(String name)` - Get a specific image
- `getSound(String name)` - Get a specific sound
- `getMusic(String name)` - Get background music

### 2. SoundManager
**Responsibility**: Audio playback control

- Plays sound effects
- Manages background music
- Controls volume
- Respects PLAY_SOUND and PLAY_MUSIC flags

**Key Methods**:
- `playSound(AudioClip clip)` - Play a sound effect
- `playGameMusic()` - Start game background music
- `playMenuMusic()` - Start menu background music
- `stopMusic()` - Stop background music

### 3. CollisionManager
**Responsibility**: Circle-circle collision detection

- Implements efficient collision algorithms
- Reusable collision logic
- No dependencies on specific entity types

**Key Methods**:
- `isHitCircleCircle(Sprite a, Sprite b)` - Check collision between two sprites

### 4. EntityManager
**Responsibility**: Entity lifecycle management

- Maintains lists of all game entities
- Provides add/remove operations
- Centralizes entity storage
- Simplifies iteration and cleanup

**Key Methods**:
- `getTorpedoes()`, `getEnemies()`, etc. - Get entity lists
- `clearAll()` - Clear all entities (for game restart)

### 5. GameStateManager
**Responsibility**: Game state and level progression

- Tracks score, lives, shields
- Manages level progression (Level 1 → 2 → 3)
- Controls game flow flags (running, gameOver, hallOfFame)
- Handles Hall of Fame data

**Key Methods**:
- `getScore()`, `addScore(int)` - Score management
- `getNoOfLifes()`, `decrementLifes()` - Life management
- `getLevel()`, `nextLevel()` - Level progression
- `reset()` - Reset game state

### 6. InputHandler
**Responsibility**: Input handling

- Processes keyboard events
- Handles touch/button input
- Manages weapon armed states
- Decouples input from game logic

**Key Methods**:
- `handleKeyPress(KeyCode)` - Process key press
- `handleKeyRelease(KeyCode)` - Process key release
- `handleTouch(double x, double y)` - Process touch input
- `isTorpedoArmed()`, `isRocketArmed()`, `isShieldArmed()` - Check weapon states

### 7. RenderManager
**Responsibility**: HUD rendering

- Renders score, lives, shields
- Renders power-up indicators
- Renders shield indicator bar
- Renders mobile control buttons

**Key Methods**:
- `renderHUD(GraphicsContext, boolean, boolean)` - Render HUD elements
- `renderShieldIndicator(GraphicsContext, long)` - Render shield timer
- `renderButtons(GraphicsContext)` - Render mobile buttons

## Entity Hierarchy

```
Sprite (abstract base)
├── AnimatedSprite (abstract)
│   ├── Enemy
│   ├── EnemyBoss
│   ├── LevelBoss
│   ├── Explosion (and all explosion types)
│   └── Hit (and EnemyHit)
├── SpaceShip
├── Asteroid
├── Torpedo (and all weapon types)
└── Bonus (abstract)
    ├── ShieldUp
    ├── LifeUp
    ├── BigTorpedoBonus
    └── StarburstBonus
```

### Sprite Base Class
All game entities inherit from `Sprite`:
- Position (`x`, `y`)
- Velocity (`vX`, `vY`)
- Radius (for collision detection)
- Image reference
- `init()` - Initialize position/velocity
- `update()` - Update logic

### AnimatedSprite
Entities with animation frames extend `AnimatedSprite`:
- Frame counting (`countX`, `countY`)
- Max frames (`maxFrameX`, `maxFrameY`)
- Animation scale
- Frame update logic

## Main Game Loop

`SpaceFXView` now acts as a **coordinator** rather than doing everything itself:

```
AnimationTimer.handle() {
    ├── InputHandler → Process input
    ├── EntityManager → Update all entities
    │   ├── SpaceShip.update()
    │   ├── Enemy.update() for each enemy
    │   ├── Weapon.update() for each weapon
    │   └── Effect.update() for each effect
    ├── CollisionManager → Check collisions
    │   ├── Torpedoes vs Enemies
    │   ├── SpaceShip vs Enemy weapons
    │   ├── SpaceShip vs Bonuses
    │   └── etc.
    ├── GameStateManager → Update game state
    │   ├── Check level progression
    │   ├── Check game over
    │   └── Spawn waves/bosses
    └── Render
        ├── RenderManager.renderHUD()
        ├── Draw background
        ├── Draw stars
        ├── Draw entities
        └── Draw effects
}
```

## Decoupling Strategy

### Callbacks for Boss Enemies
Boss enemies need to spawn weapons and trigger game over. Instead of direct references to `SpaceFXView`, they use callback interfaces:

```java
// In EnemyBoss/LevelBoss constructor:
public EnemyBoss(SpaceShip spaceShip, Image image, boolean rotateOnSpawn,
                 Runnable onSpawnTorpedo, Runnable onSpawnRocket,
                 Runnable onGameOver) {
    // ...
    this.onSpawnTorpedo = onSpawnTorpedo;
    this.onGameOver = onGameOver;
}
```

This allows bosses to trigger actions without knowing about `SpaceFXView`.

### Resource Indirection
Instead of each entity loading its own images, they receive images as constructor parameters. `ResourceManager` handles all loading.

### State Centralization
Game state (score, lives, level) is managed by `GameStateManager` rather than scattered across classes.

## Benefits of This Architecture

### 1. **Maintainability**
- Each file is focused on one responsibility
- Easy to find where specific features are implemented
- Changes to one system don't affect others

### 2. **Testability**
- Managers can be tested independently
- Entity behavior can be tested without full game context
- Collision logic can be unit tested

### 3. **Extensibility**
- Add new enemy types by extending `Enemy` or `AnimatedSprite`
- Add new weapons by extending `Sprite`
- Add new power-ups by extending `Bonus`
- No need to modify existing classes

### 4. **Readability**
- Clear package structure shows what the game contains
- Manager pattern makes subsystems obvious
- SpaceFXView is now a readable coordinator

### 5. **Performance**
- No change in performance - same game loop
- Resource loading unchanged
- Collision detection unchanged
- Just better organized!

## Future Improvements

Potential next steps for further refinement:

1. **Extract Wave class**: Currently still an inner class in `SpaceFXView`
2. **State Machine**: Replace boolean flags with a proper state machine
3. **Entity Factory**: Create a factory pattern for spawning entities
4. **Config File**: Move hardcoded constants to external config files
5. **Unit Tests**: Add comprehensive unit tests for managers and entities
6. **Level Data**: Move level definitions to data files (JSON/XML)
7. **Dependency Injection**: Replace singletons with DI framework

---

## Summary

The refactoring successfully transformed SpaceFX from a monolithic architecture into a clean, maintainable OOP design. The game retains all original functionality while being significantly easier to understand, modify, and extend. The manager pattern provides clear subsystem boundaries, and the entity hierarchy enables flexible addition of new game elements.

**Result**: Same great game, much better code! 🚀

