# Fix plan: ExperienceSystem, equipping dropped gear and Member 2's other fixes

This plan covers two of the blockers in `project-status.md`:

- **B2:** `hero.ExperienceSystem` is missing. XP currently works only through Member 3's temporary `game.StandInExperienceSystem`.
- **B3:** weapon, ring and talisman drops are collected but can't be equipped, because no screen lets the player do it.

It also lists every other fix left for Member 2 (Demir), ranked by how necessary it is. Those are in the section "Member 2's other fixes" near the end.

## Status (8 Dec, evening): every item in this plan is closed

| Item | Result | Where |
|---|---|---|
| B2 | Done | Demir's PR #11 adds `hero.ExperienceSystem`. Sinan's PR #14 uses it in `Game` and deletes the stand-in. |
| B3 | Done | Demir's PR #10 adds the `Hero` gear getters and `ui.EquipmentScreen`. Sinan's PR #14 records starting gear as owned and adds Equipment to the camp menu. |
| B4 | Done | Demir's PRs #10 to #13 add 42 tests. |
| D4 | Done | Demir's PR #12. |
| D1 | Done | Demir's PR #13 adds every graded stat. Sinan's PR #14 gives the staves Intelligence A and the Oak Mace Strength B and Intelligence B. |
| P4 | Done | Sinan's PR #14: "1 point" and "2 points". |
| D2, P2, P3 | Done by Member 1 | See "Optional" at the end of "Member 2's other fixes". |
| D3 | Dropped | The team agreed not to do it. |

Sinan did PRs 2, 4 and 7 as a single pull request (#14, `m3/final-integration`) rather than three. The sections below are kept as the record of the plan.

**Right after Member 1 pushes D2, P2 and P3, Demir and Sinan must pull `main`.** The `SkillTreeScreen` constructor now takes an `EventBus`, so an old branch that still calls `new SkillTreeScreen(scanner)` won't compile.

### Demir's full list at a glance

| Necessity | Item | What | Where in this file |
|---|---|---|---|
| **Must** | B2 | Write `hero.ExperienceSystem` and its tests | Fix 1 |
| **Must** | B3 | Add gear getters to `Hero`, write `ui.EquipmentScreen` and its tests | Fix 2 |
| **Should** | B4 | Tests for `stats`, `action`, `hero` and `item`. His part has none now | Member 2's other fixes |
| **Should** | D4 | Add the `Pattern: Decorator, role: …` line to the 4 `stats` classes and run the formatter | Member 2's other fixes |
| **Should** | D1 | Make weapon damage use every graded stat, not only Strength | Member 2's other fixes |
| Optional | D2, D3, P2, P3 | Small events, the turn order display and two `SkillTreeScreen` details | Member 2's other fixes |
| **Should** | Docs | Write-up for Decorator, Observer and Command, the overview, the AI usage note | `project-status.md`, section 4 |

"Must" means the game or the demo is incomplete without it. "Should" means the roadmap asks for it and a grader would notice. "Optional" means skip it if time is short.

### How Fix 1 and Fix 2 are split

Each fix takes two pull requests: Member 2 first, then Member 3. Member 3's pull requests use the new Member 2 classes, so they can't be merged first. Member 1 has no code to write here and reviews if a reviewer is missing.

| Order | Branch | Owner | What it does | Needs |
|---|---|---|---|---|
| 1 | `m2/experience-system` | Member 2 (Demir) | Adds `hero.ExperienceSystem` and its tests | – |
| 2 | `m3/use-experience-system` | Member 3 (Sinan) | `Game` uses the new class, and the stand-in is deleted | PR 1 merged |
| 3 | `m2/equipment-screen` | Member 2 (Demir) | Adds gear getters to `Hero`, plus `ui.EquipmentScreen` and its tests | – |
| 4 | `m3/equipment-camp` | Member 3 (Sinan) | Records the starting weapons as owned and adds Equipment to the camp menu | PR 3 merged |

PRs 1 and 3 don't depend on each other, so Demir can open both at once. PRs 2 and 4 both change `Game.java`, but Sinan owns that file, so merging one after the other causes no conflict.

The usual rules apply:

- Pull `main` into the branch and run `mvn test` before opening the pull request.
- The title uses the commit format, for example `[M2] Add ExperienceSystem that gives XP from knocked-out enemies`.
- The member whose code uses the change reviews it: Sinan reviews Demir's pull requests, and Demir reviews Sinan's.
- Check the change in the real game. `Main` now starts the game (B1 is fixed), so run `mvn -q compile`, then `java -cp target/classes com.cse351.rpg.Main` from the project folder.

**Before starting:** Member 1 pushed B1 and P1 straight to `main`. That change touches `Main.java`, the names in `UseSkillAction` and `UseItemAction`, the expected names in `EnemyAITest` and one new test in `BattleTest`. None of those files are in this plan, but pull `main` before creating your branch so you start from the latest code.

The feature freeze is today, 8 December. The team should agree that these four pull requests count as blocker fixes and may still go in after the freeze.

---

## Fix 1: ExperienceSystem (Observer)

### How it works now

- `Battle` (Member 1) publishes `UNIT_KNOCKED_OUT` whenever a unit falls. For an enemy, the event's `amount()` is its XP reward (`UnitType.xpRewardAt(level)`). For a hero it is 0.
- `game/StandInExperienceSystem.java` (Member 3) listens for that event and calls `Hero.gainXp(xp)` for every living hero in the party. It then publishes `XP_GAINED`, and `LEVEL_UP` when the hero gained a level.
- `Game` creates the stand-in, subscribes it to the `EventBus` and calls `setParty(...)` before each battle.
- The class diagram (`design/diagrams/04-observer.png`) and the roadmap put this class in Member 2's `hero` package as `ExperienceSystem`. Member 2 presents it as the Observer example in the video.

### Member 2 (Demir): PR `m2/experience-system`

1. **Create `src/main/java/com/cse351/rpg/hero/ExperienceSystem.java`.** The stand-in is a working model. Copy its logic, with these changes:
   - **The class is public and lives in `hero`.** It implements `GameEventListener`, and its fields match the diagram: `party : List<Hero>` and `eventBus : EventBus`.
   - **The constructor and `setParty` are public**, because `Game` is in another package: `public ExperienceSystem(EventBus eventBus)` and `public void setParty(List<Hero> party)`.
   - **It doesn't use Member 3's `Enemy` class.** The stand-in checks `instanceof Enemy`, but members may only depend on `core` and their own classes. Treat a knocked-out unit as an enemy when it is **not a `Hero`** and the event's amount is greater than 0.
   - **The Javadoc ends with `Pattern: Observer, role: ConcreteObserver.`**
2. **Keep `Hero.gainXp(int)` as it is.** It returns the number of levels gained, and `ExperienceSystem` publishes the events. `Hero` has no `EventBus`, so this is the cleanest split. Say so in the Observer write-up, because the roadmap text says `gainXp` publishes the events.

   A sketch of the class:

   ```java
   /**
    * Gives the XP of every defeated enemy to each living hero of the party.
    * Pattern: Observer, role: ConcreteObserver.
    */
   public class ExperienceSystem implements GameEventListener {
       private final EventBus eventBus;
       private List<Hero> party = List.of();

       public ExperienceSystem(EventBus eventBus) { this.eventBus = eventBus; }

       /** Sets the heroes who earn XP in the next battle. */
       public void setParty(List<Hero> party) { this.party = List.copyOf(party); }

       @Override
       public void onEvent(GameEvent event) {
           boolean enemyFell = event.type() == EventType.UNIT_KNOCKED_OUT
                   && !(event.source() instanceof Hero) && event.amount() > 0;
           if (!enemyFell) {
               return;
           }
           for (Hero hero : party) {
               if (!hero.isKnockedOut()) {
                   reward(hero, event.amount());
               }
           }
       }

       // reward(): call hero.gainXp(xp), publish XP_GAINED, and publish LEVEL_UP
       // when the returned number of levels is above 0.
   }
   ```

3. **Add `src/test/java/com/cse351/rpg/hero/ExperienceSystemTest.java`.**
   - Build a real `Hero` with `new Hero("Knight", new UnitType("hero.knight", ...), 1, new ItemCatalog(Map.of(), Map.of(), Map.of()), new SkillTree(Map.of(), Set.of()))`.
   - Add a small `FakeUnit` in the `hero` test folder to stand in for the enemy.
   - Subscribe a list (`events::add`) to the `EventBus` to record what is published.
   - Tests:
     - `shouldGiveXpToEveryLivingHeroWhenEnemyIsKnockedOut`
     - `shouldNotGiveXpToKnockedOutHeroWhenEnemyIsKnockedOut`
     - `shouldIgnoreKnockOutWhenSourceIsHero`
     - `shouldIgnoreEventWhenTypeIsNotKnockOut`
     - `shouldPublishLevelUpAndAddSkillPointWhenXpReachesNextLevel`. `LevelCurve.xpToNext(1)` is 100, so 100 XP takes a hero from level 1 to level 2 with 1 skill point.

### Member 3 (Sinan): PR `m3/use-experience-system`, after PR 1 is merged

1. In `game/Game.java`, change the type of the `experience` field to `com.cse351.rpg.hero.ExperienceSystem` and create it with `new ExperienceSystem(eventBus)`. Leave `eventBus.subscribe(experience)` and `experience.setParty(...)` in `playLevel` as they are.
2. Delete `game/StandInExperienceSystem.java`.
3. `GameTest.shouldAutoSaveAndContinueWhenLevelIsWon` already checks that `XP_GAINED` is published and that a hero's XP is saved. It must still pass, and it needs no change.

### Fix 1 is done when

- `game/StandInExperienceSystem.java` no longer exists, and `grep -r StandIn src` finds nothing.
- `mvn test` passes.
- Run the game with `Main` and win a battle. The console shows "<hero> gains N XP." for every standing hero and, when it applies, "<hero> reaches level N!".

---

## Fix 2: Equipping dropped gear (weapons, rings, talismans)

### How it works now

| Step | Where | What happens |
|---|---|---|
| The items exist | `data/ItemContent.java:47-54` (8 weapons), `:60-65` (6 rings and talismans) | Created once and put in the `ItemCatalog` |
| A level can drop them | `level/LevelCatalog.java` reward pools | For example, level 3 can drop `equip.iron_ring` or `equip.swift_ring` |
| A drop is stored | `reward/RewardTable.java:67` puts it in `save/GameProgress.java:24` | `ownedItemIds` is saved and loaded, but no screen uses it |
| A hero equips gear | `hero/Hero.java:187` `equipWeapon`, `hero/Hero.java:198` `equipItem` | The only caller is `PrototypeRegistry.java:112`, for each hero's starting weapon |

Three things are missing:

- `Hero` has no getters for its weapon and equipment, so no screen can show what a hero is wearing.
- There is no equipment screen.
- The camp menu has no Equipment entry.

The starting weapons are also not in `ownedItemIds`. If the Knight swapped the Iron Sword for the Steel Sword, the Iron Sword would be lost.

### The rule to agree on first

**An item the player owns can be worn by one hero at a time.** `ownedItemIds` is a list of copies: an id that appears twice means the player owns two. An item is free for a hero if the player owns more copies of it than are worn in the roster, not counting the slot being changed. This means:

- Two heroes can't wear the same Dragon Blade.
- Duplicates still work. `weapon.war_hammer` can drop on level 4 and also be the Paladin's starting weapon.

If the team runs out of time, the fallback is to let any hero equip any owned item, and drop the "free" check. Decide before coding, because it changes `EquipmentScreen`.

### Member 2 (Demir): PR `m2/equipment-screen`

1. **Add gear getters in `hero/Hero.java`.**
   - Make the slot count public: `public static final int EQUIPMENT_SLOTS = 2;`.
   - Add `public Weapon getWeapon()`, which may return null.
   - Add `public Equipment getEquipment(int slot)`, which returns null for an empty or invalid slot.
2. **Create `src/main/java/com/cse351/rpg/ui/EquipmentScreen.java`.**
   - **Constructor:** `EquipmentScreen(PlayerInput input, ItemCatalog items)`.
     - It takes `PlayerInput` instead of a `Scanner`, so it reuses `ConsoleInput.chooseOption`. That method already numbers the options and asks again on bad input.
     - A test can drive the screen with a scripted `PlayerInput`.
     - `Game` can create the screen without a new constructor parameter (see PR 4).
   - **Entry point:** `public void open(Hero hero, List<Hero> roster, List<String> ownedItemIds)`.
     - It takes the roster and the owned ids as plain lists, so `ui` does not depend on Member 3's `GameProgress`.
     - It loops until the player picks Done.
     - The menu title shows the hero's name and current stats (STR, DEX, INT, VIT, DEF from `hero.getStats()`), so the effect of a change is visible.
     - The options are `Weapon: <name>`, `Slot 1: <name or (empty)>`, `Slot 2: <name or (empty)>` and `Done`.
   - **Weapon:** list the free owned weapons except the current one (`items.weapon(id) != null`), plus `Back`. Picking one calls `hero.equipWeapon(weapon)`. Don't offer to remove the weapon.
   - **Slot n:** list the free owned rings and talismans (`items.equipment(id) != null`), plus `Empty this slot` and `Back`. Picking one calls `hero.equipItem(slot, equipment)`. `Empty this slot` calls `hero.equipItem(slot, null)`.
   - **Free check:**

     ```
     free(id) = count of id in ownedItemIds
                > number of places id is worn in the roster (weapon or either slot of any hero),
                  not counting the weapon or slot being changed
     ```

   - **Javadoc:** no pattern line is needed. This is a support screen, like `SkillTreeScreen`.
3. **Add `src/test/java/com/cse351/rpg/ui/EquipmentScreenTest.java`.** Use a scripted `PlayerInput` that picks options by their text, like the `ScriptedPlayer` in `GameTest`.
   - `shouldEquipOwnedWeaponWhenPicked`
   - `shouldPutRingInChosenSlotWhenPicked`
   - `shouldEmptySlotWhenEmptyIsPicked`
   - `shouldNotOfferItemWhenAnotherHeroWearsIt`
   - `shouldOfferItemWhenPlayerOwnsASecondCopy`
   - `shouldRaiseStatWhenEquipmentIsEquipped`. For example, the Iron Ring adds 5 Defense.

### Member 3 (Sinan): PR `m3/equipment-camp`, after PR 3 is merged

1. **Record each hero's gear as owned, in `save/GameProgress.java`.** In `addHero(hero)`, add the hero's weapon id (and any equipped item ids) to `ownedItemIds` as new copies. `addHero` is called by `Game.newGame()` for the 3 starters and by `RewardTable.recruit()` for the Ranger and the Paladin, so every starting weapon becomes swappable. `restore()` needs no change, because those ids are now part of every save.
2. **Create the screen in `game/Game.java`.**
   - Add a field `private final EquipmentScreen equipmentScreen;`.
   - In the package-private constructor, create it with `new EquipmentScreen(input, items)`. The constructor's parameters stay the same, so `GameTest.play(...)` needs no change.
3. **Change the camp menu in `Game.betweenLevels()`.** It has one "Skill tree: <hero>" line per hero now. With 5 heroes, adding an equipment line per hero would make 12 options. Use these 4 instead:
   1. `Fight level n`
   2. `Skill tree`, which asks "Which hero?" and lists each hero's name, level and skill points, then calls `skillScreen.open(hero)`. Write "1 point" and "2 points", which also fixes P4 ("1 points") in `project-status.md`.
   3. `Equipment`, which asks "Which hero?", then calls `equipmentScreen.open(hero, progress.getRoster(), progress.getOwnedItemIds())`
   4. `Main menu`

   Call `autoSave()` after either screen closes, as the skill tree does now. Both existing `GameTest` scripts pick "Main menu" by its text, so they still work.
4. **Add tests.**
   - In `src/test/java/com/cse351/rpg/save/`: `shouldOwnStartingWeaponWhenHeroIsAdded`, and `shouldKeepEquippedRingWhenSaveIsRestored` (equip a ring, `createSave()`, `restore(...)`, and check that the ring is still in its slot).
   - In `GameTest`: `shouldOpenEquipmentFromCampWhenLevelIsWon`, with the choices "New game", "Equipment", "Knight", "Done", "Main menu" and "Quit".
5. **Remove the old save.** After merging, delete your local `saves/save.dat`. Saves made before this change don't list the starting weapons as owned.

### Fix 2 is done when

- `mvn test` passes.
- **Manual check:**
  1. Run the game with `Main` and clear levels 1 to 3 until a ring drops.
  2. In the camp, open Equipment for a hero and put the ring in slot 1. The stat in the title goes up.
  3. Give the Knight the Steel Sword, then give the Iron Sword back.
  4. A ring worn by one hero doesn't appear in another hero's list.
  5. Quit, then Continue. The gear is still equipped.

---

## Member 2's other fixes

These come from `project-status.md` (B4, D1–D4, P2 and P3). They don't depend on Member 3, so Demir can do them in any order, alongside PRs 1 and 3.

| Order | Branch | Owner | Necessity | What it does |
|---|---|---|---|---|
| 5 | `m2/tests-and-javadoc` | Member 2 (Demir) | Should | B4 tests and the D4 Javadoc and formatting |
| 6 | `m2/weapon-scaling` | Member 2 (Demir) | Should | D1: `Weapon.computeDamage` adds up every graded stat |
| 7 | `m3/weapon-grades` | Member 3 (Sinan) | Should, after PR 6 | D1: staves get an Intelligence grade in `ItemContent` |

### B4: tests for Member 2's packages (Should, about 1–2 hours)

The roadmap asks Member 2 for tests of the decorators, the commands, the skill point maths, the loadout rules, XP and level up. Right now the `stats`, `action`, `hero` and `item` test folders hold only `.gitkeep`.

**Helpers.** Fakes live only in `src/test`. Copy the idea of Member 1's `src/test/java/com/cse351/rpg/effect/FakeUnit.java` and `RecordingBattleContext.java` into the `action` test folder. The recording context only needs to record the `dealDamage` calls and hold an `Inventory` and an `EventBus`.

For `Hero` tests, build a real hero:

```java
UnitType type = new UnitType("hero.knight", "Knight",
        Map.of(StatType.STRENGTH, 20, StatType.DEFENSE, 10, StatType.VITALITY, 10),
        Map.of(StatType.STRENGTH, 2), Map.of(), List.of(), 0);
Hero hero = new Hero("Knight", type, 1,
        new ItemCatalog(Map.of(), Map.of(), Map.of()), new SkillTree(skills, Set.of()));
```

A `Skill` is `new Skill(id, name, description, apCost, targetType, List.of(effect), unlockCost, requires)`. An `Item` is `new Item(id, name, description, targetType, effect)`. `Effect` has one method, so a test can pass a lambda that records the call.

**Tests.** The ones marked "minimum" cover exactly what the roadmap asks for. Add the rest if there is time.

| Test class (in `src/test/java/com/cse351/rpg/…`) | Test methods | |
|---|---|---|
| `stats/EquipmentDecoratorTest` | `shouldAddBonusWhenEquipmentIsWrapped` (Defense 10 + Iron Ring 5 = 15), `shouldStackBonusesWhenTwoItemsAreWrapped` | minimum |
| `stats/BuffDecoratorTest` | `shouldMultiplyStrengthWhenPowerful` (20 → 26), `shouldNotChangeDefenseWhenPowerful`, `shouldHalveDefenseWhenDefenceless` (10 → 5) | minimum |
| `stats/BaseStatsTest` | `shouldReturnZeroWhenStatIsMissing`, `shouldNotChangeWhenCallerMapChanges` | |
| `hero/HeroStatsTest` | `shouldDropBonusWhenItemIsUnequipped` (`equipItem(0, ring)`, then `equipItem(0, null)`), `shouldDropBuffWhenItExpires` (`applyBuff(POWERFUL, 1)`, then `tickBuffs()`: Strength is back to its base) | minimum |
| `action/AttackActionTest` | `shouldDealPhysicalDamageWhenExecuted`, `shouldGainOneApWhenExecuted` (AP 3 → 4) | minimum |
| `action/UseSkillActionTest` | `shouldSpendApBeforeUsingSkillWhenAffordable` (cost 2: AP 3 → 1, effect called), `shouldDoNothingWhenApIsTooLow` | minimum |
| `action/UseItemActionTest` | `shouldConsumeItemWhenUsed` (potion count 1 → 0, effect called), `shouldDoNothingWhenItemIsNotInInventory` | minimum |
| `hero/HeroSkillTest` | `shouldSpendPointsWhenSkillIsUnlocked`, `shouldNotUnlockWhenPointsAreTooFew`, `shouldNotUnlockWhenRequiredSkillIsLocked`, `shouldNotEquipWhenSkillIsLocked`, `shouldNotEquipWhenSkillIsInAnotherSlot` | minimum |
| `hero/HeroXpTest` | `shouldLevelUpAndAddPointWhenXpReachesNext` (100 XP at level 1 → level 2, 1 point), `shouldKeepLeftoverXpWhenLevellingUp` (150 XP → level 2 with 50 XP) | minimum |
| `hero/HeroSnapshotTest` | `shouldRestoreSameProgressWhenSnapshotIsRestored`, `shouldKeepOwnSkillTreeWhenCopied` | |
| `item/WeaponTest` | `shouldAddScaledStrengthWhenComputingDamage`, plus the D1 test below | |

### D4: `Pattern:` lines and formatting (Should, about 5 minutes)

The roadmap says every pattern class must say its pattern and role in its Javadoc, "so a grader can spot the pattern role from the class name alone". Decorator is one of the 8 graded patterns, and its 4 classes are the ones missing the line. Add one line at the end of each class Javadoc:

| File | Line to add |
|---|---|
| `stats/BaseStats.java` | `Pattern: Decorator, role: ConcreteComponent.` |
| `stats/StatDecorator.java` | `Pattern: Decorator, role: Decorator.` |
| `stats/EquipmentDecorator.java` | `Pattern: Decorator, role: ConcreteDecorator.` |
| `stats/BuffDecorator.java` | `Pattern: Decorator, role: ConcreteDecorator.` |

Then run IntelliJ's formatter (Ctrl+Alt+L) on every file in `item/` and `stats/`. Several have misaligned Javadoc and missing spaces, such as `implements StatSource{`. While in there, make the fields of `Equipment`, `ItemCatalog`, `ScalingGrade`, `BaseStats` and `EquipmentDecorator` `final`, as `Weapon`'s already are.

### D1: weapon damage uses every graded stat (Should)

The design says "Weapon damage = baseDamage + sum over stats of stat × ScalingGrade multiplier". `Weapon.computeDamage` reads only the Strength grade, so Intelligence does nothing for heroes, and the Pyromancer's fire skills scale with Strength. The team can fix the code (recommended, small) or change the sentence in the design document. Don't leave the code and the document disagreeing.

**Demir, PR 6 (`m2/weapon-scaling`):**

1. Change `item/Weapon.java` so it adds every graded stat:

   ```java
   public int computeDamage(StatSource stats) {
       double scaling = 0;
       for (Map.Entry<StatType, ScalingGrade> grade : grades.entrySet()) {
           scaling += stats.get(grade.getKey()) * grade.getValue().getMultiplier();
       }
       return (int) Math.round(baseDamage + scaling);
   }
   ```

2. Update the class Javadoc, which still says only Strength counts.
3. `Hero.getAttackPower(type)` can stay as it is. Once a staff has an Intelligence grade, the weapon itself makes Intelligence count for every attack and skill.
4. Add `item/WeaponTest.shouldAddEveryGradedStatWhenComputingDamage`. For example, base 5 + Strength 10 × A (1.2) + Intelligence 20 × B (0.6) = 29.

**Sinan, PR 7 (`m3/weapon-grades`), after PR 6:**

1. Let `ItemContent.addWeapon` take a grade map instead of a single Strength grade.
2. Give the staves (`weapon.ember_staff`, `weapon.rune_staff`) an Intelligence grade in place of the Strength grade, so damage stays about the same. The Pyromancer has Intelligence 22 and Strength 18. Consider a mixed Strength and Intelligence grade for the Cleric's `weapon.oak_mace`.
3. Run the 5-level playthrough again to check that the Pyromancer is neither much stronger nor much weaker.

### Optional: skip these if time is short

| Item | What | How, if there is time | Result |
|---|---|---|---|
| D2 | `SKILL_UNLOCKED` and `ITEM_USED` are never published. Nothing listens to them, so a player sees no difference. | Let `SkillTreeScreen` print or publish after a successful `unlockSkill`, and let `UseItemAction` publish `ITEM_USED` through `ctx.getEventBus()` after the item is used. | **Done by Member 1.** `UseItemAction` publishes `ITEM_USED` ("Inventory: Potion x2", with the count left as the amount). `SkillTreeScreen(Scanner, EventBus)` publishes `SKILL_UNLOCKED` ("Knight unlocks Sunder.") in place of its old print, and `Game` passes the bus that `ConsoleView` listens to. |
| D3 | `ConsoleView` doesn't show the turn order. | On `BATTLE_STARTED`, or at the first `TURN_STARTED` of a round, print the names in turn order. This needs the order from `Battle`, so agree on it with Member 1 first. | **Dropped** by team agreement. |
| P2 | `SkillTreeScreen` can't empty a slot or move a skill to another slot. The display bug needs an empty middle slot, which the current game never creates. | Add "Empty a slot" to the loadout menu, and build the slot list from slot numbers instead of `getEquipped()`. | **Done by Member 1.** The slots are listed by number, a filled slot offers "Empty this slot", and skills already in a slot are not offered (empty the old slot to move one). `Hero.getSkillInSlot`, `Hero.unequipSkill` and `SkillLoadout.get` are new. The save and `copy()` keep empty slots now, and old saves still load. |
| P3 | `SkillTreeScreen` reads `scanner.nextLine()` without `hasNextLine()`. It only crashes if the console input is closed. | Check `scanner.hasNextLine()` first, as `ConsoleInput.chooseOption` does, or reuse `PlayerInput.chooseOption` like `EquipmentScreen`. | **Done by Member 1.** One `readNumber()` method checks `hasNextLine()` and throws the same `IllegalStateException` as `ConsoleInput`. |

---

## What the video and the documentation gain

- **Member 2's Observer part:** `ExperienceSystem` and `ConsoleView` are now both real observers of the same `EventBus`, as the Observer diagram shows.
- **Member 2's Decorator part:** the demo can equip a ring in the camp and show the stat change. `EquipmentDecorator` is then visible in play, not only in tests.
- **Member 3's Memento part:** equipped gear survives Quit and Continue, because `HeroSnapshot` already stores the weapon and equipment ids.
