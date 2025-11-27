# Object-Oriented Refactoring Plan for SpaceFX

## Current State Analysis

### Issues Identified
1. **Inner Classes in SpaceFXView** - 6 inner classes that violate OO principles
2. **God Class Problem** - SpaceFXView is 1910 lines with too many responsibilities
3. **Encapsulation Violations** - Public fields in Sprite and other entity classes
4. **Tight Coupling** - Direct list manipulation instead of proper delegation
5. **Missing Abstractions** - No separation between game loop, collision handling, and rendering

---

## Phase 1: Extract Inner Classes (Priority: HIGH)

### 1.1 Extract Weapon Inner Classes
**Files to Create:**
- [x] `src/main/java/eu/hansolo/spacefx/weapon/EnemyBossTorpedo.java` - EXISTS but is inner class
- [x] `src/main/java/eu/hansolo/spacefx/weapon/EnemyBossRocket.java` - EXISTS but is inner class  
- [x] `src/main/java/eu/hansolo/spacefx/weapon/LevelBossTorpedo.java` - EXISTS but is inner class
- [x] `src/main/java/eu/hansolo/spacefx/weapon/LevelBossRocket.java` - EXISTS but is inner class
- [x] `src/main/java/eu/hansolo/spacefx/weapon/LevelBossBomb.java` - EXISTS but is inner class

**Problem:** These inner classes exist in both SpaceFXView (as inner classes) AND as separate files in weapon/ package.

**Action Required:**
- ✅ Verify weapon/ package has proper implementations
- ✅ Remove inner class versions from SpaceFXView
- ✅ Update SpaceFXView to use the external weapon classes
- ✅ Ensure proper dependency injection (ResourceManager, GameStateManager, etc.)

### 1.2 Extract Wave Class
**File to Create:**
- `src/main/java/eu/hansolo/spacefx/entity/Wave.java`

**Current Location:** Lines 1500-1656 in SpaceFXView.java

**Dependencies:**
- SpaceShip
- WaveType (already exists)
- Enemy (already extracted)
- Image
- ResourceManager (for sounds)
- GameStateManager (for level/difficulty)
- CollisionManager (for hit detection)

**Responsibilities:**
- Spawn enemies in patterns
- Update enemy positions
- Handle enemy collisions
- Manage enemy firing behavior

---

## Phase 2: Improve Encapsulation (Priority: HIGH)

### 2.1 Fix Sprite Class
**File:** `src/main/java/eu/hansolo/spacefx/entity/Sprite.java`

**Changes:**
```java
// BEFORE (all public)
public double x;
public double y;
public boolean toBeRemoved;

// AFTER (private with getters/setters)
private double x;
private double y;
private boolean toBeRemoved;

public double getX() { return x; }
public void setX(double x) { this.x = x; }
public double getY() { return y; }
public void setY(double y) { this.y = y; }
public boolean isToBeRemoved() { return toBeRemoved; }
public void setToBeRemoved(boolean value) { this.toBeRemoved = value; }
```

**Impact:** Will require updates in ~30+ files that access these fields

**Strategy:** 
1. Add getters/setters while keeping fields public
2. Update all usages to use getters/setters
3. Make fields private
4. Test compilation

### 2.2 Fix Bonus Class
**File:** `src/main/java/eu/hansolo/spacefx/entity/Bonus.java`

**Changes:** Same encapsulation pattern as Sprite

### 2.3 Fix SpaceShip Class
**File:** `src/main/java/eu/hansolo/spacefx/entity/SpaceShip.java`

**Changes:** Encapsulate shield, isVulnerable fields

---

## Phase 3: Break Down God Class (Priority: MEDIUM)

### 3.1 Extract GameLoop Class
**File to Create:** `src/main/java/eu/hansolo/spacefx/manager/GameLoop.java`

**Responsibilities:**
- Manage AnimationTimer
- Call update methods on all managers
- Handle spawn intervals (enemies, bonuses, etc.)
- Coordinate game timing

**Current Code Location:** Lines 380-426 in SpaceFXView.java (timer field)

### 3.2 Enhance CollisionManager
**File:** `src/main/java/eu/hansolo/spacefx/manager/CollisionManager.java` (already exists)

**Add Methods:**
- `handleAsteroidCollisions()`
- `handleEnemyCollisions()`
- `handleWeaponCollisions()`
- `handleSpaceShipCollisions()`
- `handleBonusCollisions()`

**Current Code Location:** Lines 523-878 in SpaceFXView.java updateAndDraw()

### 3.3 Create SpawnManager
**File to Create:** `src/main/java/eu/hansolo/spacefx/manager/SpawnManager.java`

**Responsibilities:**
- Spawn all game entities
- Manage spawn intervals
- Handle spawn logic/conditions

**Methods to Move:**
- spawnWeapon()
- spawnBigTorpedo()
- spawnRocket()
- spawnEnemyTorpedo()
- spawnEnemyBomb()
- spawnEnemyBoss()
- spawnLevelBoss()
- spawnShieldUp()
- spawnLifeUp()
- spawnBigTorpedoBonus()
- spawnStarburstBonus()
- spawnWave()
- spawnEnemyBossTorpedo()
- spawnEnemyBossRocket()
- spawnLevelBossTorpedo()
- spawnLevelBossRocket()
- spawnLevelBossBomb()

**Current Code Location:** Lines 1126-1278 in SpaceFXView.java

### 3.4 Enhance RenderManager
**File:** `src/main/java/eu/hansolo/spacefx/manager/RenderManager.java` (already exists)

**Add Methods:**
- `renderBackground()`
- `renderStars()`
- `renderAsteroids()`
- `renderEnemies()`
- `renderBosses()`
- `renderWeapons()`
- `renderEffects()`
- `renderSpaceShip()`

**Current Code Location:** Lines 500-1095 in SpaceFXView.java updateAndDraw()

---

## Phase 4: Reduce Coupling (Priority: MEDIUM)

### 4.1 Entity List Management
**Problem:** SpaceFXView directly manipulates entity lists

**Current:**
```java
// In SpaceFXView
private List<EnemyBoss> enemyBosses;
// ... direct access everywhere
enemyBosses.add(...);
enemyBosses.removeIf(...);
```

**Solution:** All list operations through EntityManager
```java
// In SpaceFXView
entityManager.addEnemyBoss(...);
entityManager.removeDeadEntities();
```

### 4.2 Remove Direct Field Access
**Problem:** Code like `spaceShip.x = e.getX()`

**Solution:** Use setters: `spaceShip.setPosition(e.getX(), e.getY())`

### 4.3 Dependency Injection
**Ensure all classes receive dependencies via constructor:**
- Wave needs: ResourceManager, CollisionManager, EntityManager
- Weapon classes need: ResourceManager, GameStateManager
- All managers are properly injected

---

## Phase 5: Additional OO Improvements (Priority: LOW)

### 5.1 Extract Interfaces
**Create:**
- `Collidable` interface for entities that can collide
- `Updatable` interface for entities that update each frame
- `Renderable` interface for entities that can be rendered
- `Spawnable` interface for entities that can be spawned

### 5.2 Strategy Pattern for Difficulty
**Current:** Switch statements for difficulty levels

**Improvement:** DifficultyStrategy interface with implementations
- EasyDifficultyStrategy
- NormalDifficultyStrategy  
- HardDifficultyStrategy

### 5.3 Observer Pattern for Game Events
**Create:**
- GameEventListener interface
- Events: PlayerHit, EnemyDestroyed, LevelComplete, BonusCollected
- Decouple sound playing, scoring, and visual effects

---

## Execution Order

### Week 1: Foundation (Phase 1 & 2)
**Day 1-2:** Extract inner weapon classes and Wave class
**Day 3-4:** Add getters/setters to Sprite hierarchy
**Day 5:** Update all code to use getters/setters, make fields private

### Week 2: Manager Extraction (Phase 3)
**Day 1-2:** Create SpawnManager and move all spawn methods
**Day 3:** Extract GameLoop class
**Day 4:** Enhance CollisionManager
**Day 5:** Enhance RenderManager

### Week 3: Polish (Phase 4 & 5)
**Day 1-2:** Fix coupling issues, complete delegation
**Day 3:** Add interfaces (optional)
**Day 4-5:** Testing and refinement

---

## Success Metrics

### Before Refactoring
- ❌ SpaceFXView: 1910 lines
- ❌ 6 inner classes in SpaceFXView
- ❌ All Sprite fields public
- ❌ Direct list manipulation
- ❌ updateAndDraw() method: 622 lines

### After Refactoring (Goals)
- ✅ SpaceFXView: < 400 lines
- ✅ 0 inner classes in SpaceFXView
- ✅ All entity fields private with getters/setters
- ✅ All operations through managers
- ✅ No method > 50 lines

---

## Testing Strategy

1. **After each phase:** Compile and run the game
2. **Regression testing:** Play through at least 2 levels
3. **Verify:** All features work (weapons, bonuses, collisions, sounds)
4. **Performance:** Ensure no degradation in frame rate

---

## Rollback Plan

- Keep `.bak` files for major changes
- Commit to git after each successful phase
- Document any breaking changes

---

## Notes

- Some weapon classes may already exist in weapon/ package - verify before creating
- EntityManager already exists - leverage it more
- ResourceManager and SoundManager are well-designed - use as reference
- Focus on one phase at a time to avoid breaking the build

---

## Current Status

- ✅ Package structure created
- ✅ Manager pattern established
- ✅ Some entities extracted
- 🔄 Inner classes still exist in SpaceFXView
- ❌ Encapsulation not enforced
- ❌ God class still present

**Next Step:** Start with Phase 1.1 - Verify and fix weapon class duplicates

