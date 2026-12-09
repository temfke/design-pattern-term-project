# Project status after the merge (8 December 2026)

This report first compared `main` at commit `8fd6f8b` (after pull requests #7, #8 and #9) with the plan in:

- `design/RPG term project team roadmap and conventions.pdf` (the roadmap)
- `design/rpg-uml-design.pdf` (the UML design, 78 classes)
- `design/diagrams/*.png` (the overview, full class diagram and one diagram per pattern)

It covers what each member built and how, how the result differs from the design, and what is left before the feature freeze (8 Dec) and submission (10 Dec). The next section brings it up to `main` at `155dcd8` (pull requests #10 to #14) plus Member 1's D2, P2 and P3 fixes.

## Updates since the first version (8 Dec)

| Item | Status | Details |
|---|---|---|
| B1: `Main` is empty | Done by Member 1, pushed straight to `main` | `Main.main()` now calls `new Game().start()`, and running `Main` starts the game. |
| P1: "uses Use skill" in the combat log | Done by Member 1, pushed straight to `main` | `UseSkillAction` and `UseItemAction` no longer start their names with "Use". The log now reads "Wolf uses skill Bite." and "Cleric uses Potion.". The same change updates the expected names in `EnemyAITest` (Member 3) at lines 72, 96 and 117, so all tests pass. |
| Combined battle test | Done by Member 1 | `BattleTest.shouldHandleFrozenBurningAndKnockedOutUnitsWhenInTheSameRound` covers the roadmap's 7 Dec test (see section 5). |
| P4: "(1 points)" in the camp menu | Done by Member 3 (PR #14) | Found while playing levels 1 to 5. The camp now asks "Which hero?" and lists "Knight (level 2, 1 point)". |
| B2: `ExperienceSystem` | Done by Member 2 (PR #11) and Member 3 (PR #14) | `hero.ExperienceSystem` gives each living hero the XP of every knocked-out enemy and publishes `XP_GAINED` and `LEVEL_UP`. `Game` uses it, and `StandInExperienceSystem` is deleted. |
| B3: equipping dropped gear | Done by Member 2 (PR #10) and Member 3 (PR #14) | `ui.EquipmentScreen` equips owned weapons, rings and talismans, one hero per owned copy. The camp menu has an Equipment option, and starting weapons count as owned. |
| B4: Member 2's tests | Done by Member 2 (PRs #10 to #13) | 42 tests for `action`, `hero`, `item`, `stats` and `ui`. |
| D1: weapon scaling | Done by Member 2 (PR #13) and Member 3 (PR #14) | `Weapon.computeDamage` adds every graded stat. The staves scale with Intelligence, and the Oak Mace with Strength and Intelligence. |
| D4: `Pattern:` lines and formatting | Done by Member 2 (PR #12) | The 4 `stats` classes have their `Pattern: Decorator, role: …` lines. |
| D2, P2, P3 | Done by Member 1, pushed straight to `main` | Changes Member 2's `SkillTreeScreen`, `UseItemAction`, `Hero` and `SkillLoadout`, the shared `HeroSnapshot` Javadoc, and the bus wiring in Member 3's `Game` and `GameTest`. Adds 15 tests. Details in section 3. **Right after this push, Member 2 and Member 3 must pull `main`:** the `SkillTreeScreen` constructor now takes an `EventBus`, so an old branch that still calls `new SkillTreeScreen(scanner)` won't compile. |
| D3: turn order display | Dropped | The team agreed not to do it. |

## Summary

- **The build is green.** `mvn test` passes all 216 tests with no failures (Member 1: 120, Member 2: 57, Member 3: 39).
- **The game plays end to end, and `Main` starts it (B1).** Before PR #14, a scripted run that only ever attacks cleared levels 1 to 11. After PR #14 the same kind of run cleared levels 1 to 8 before its input ran out, with XP, level ups, recruits and the new camp menu working. Defeat, retry from the checkpoint, auto-save and Continue all worked.
- **All 78 designed classes exist**, plus 3 helper classes: `ItemContent` and `AiMoves` (Member 3) and `EquipmentScreen` (Member 2). `ExperienceSystem` is in place, and the stand-in is deleted.
- **Member 2's packages have 57 tests**: 42 written by Member 2 and 15 added with Member 1's D2, P2 and P3 fixes.
- **Weapon, ring and talisman drops can be equipped** from the Equipment option in the camp menu.
- **Documentation:** the README, each member's pattern write-up, the final design document and the video are still to do.

| Area | Owner | Classes planned | Classes delivered | Tests | Status |
|---|---|---|---|---|---|
| `core` | Everyone | 25 | 25 | 0 (tested through the fakes in other packages) | Done |
| `combat`, `effect`, `status`, `state` | Member 1 (Mert Özelsancak) | 20 | 20 | 120 | Done. Only the documentation is left |
| `action`, `hero`, `item`, `stats`, `ui` | Member 2 (Demir Kağan Kavdır) | 19 | 19 + 1 extra (`EquipmentScreen`) | 57 | Done. Only the documentation is left |
| `data`, `enemy`, `ai`, `prototype`, `level`, `reward`, `save`, `game` | Member 3 (Sinan Duman) | 14 | 14 + 2 extra (`ItemContent`, `AiMoves`) | 39 | Done. Only the documentation is left |

---

## 1. History of the work done with Claude in this folder

| Date | Session | What was done |
|---|---|---|
| 28 Nov | Setup | Created the Maven skeleton, the folder structure and the first version of `core`, then pushed them (PRs #1 and #2). |
| 29–30 Nov | Draft 2 combat | First Member 1 drafts on `m1/combat`: `Battle`, a timeline turn order, `DexterityTurnOrder`, `DamageCalculator` and `BasicAttack`-style actions. All of these were replaced when the design moved to draft 3. |
| 3 Dec | Core rewrite | Rewrote `core` for draft 3 (AP, skill tree, items, XP, damage types and affinities). Checked the PDFs and diagrams against `core`, renamed `docs/` to `design/` and aligned the package folders with the roadmap (commits `e0c0b3b` and `d37eb0d`). |
| 4 Dec | Member 1 | Added the `combat` package (PR #3), the `state` package (PR #4) and the `status` package (PR #5). Changed Mark so it does not stack and is used up by the next hit, then fixed comments (PR #6). |
| 5 Dec | Member 1 | Added the `effect` package (7 effects and `ApCondition`) and 56 tests (PR #9). |
| 8 Dec | This review | Compared the merged code with the design and wrote this report. |
| 8 Dec | Member 1 | Fixed B1 and P1 and wrote the combined battle test (commit `59037f3`). |
| 8 Dec | Review of PRs #10 to #14 | Checked Member 2's and Member 3's fixes on `main` at `155dcd8` and updated this report. |
| 8 Dec | Member 1 | Fixed D2, P2 and P3 in Member 2's `SkillTreeScreen`, `UseItemAction`, `Hero` and `SkillLoadout`, wired the screen's event bus in Member 3's `Game`, and added 15 tests. |

Two decisions from those sessions affect the other members, and both were followed:

- **Mark is used up by the next hit.** A skill that refunds AP against a marked target must therefore check the mark before it deals damage. Member 3's `skill.piercing_arrow` and `skill.combust` put `GainApEffect` before `DamageEffect`, and `skill.mark_shot` applies the Mark after its hit.
- **Heroes are recognised by the `hero.` id prefix.** `DexterityTurnOrder` gives heroes the tie-break by checking `HERO_ID_PREFIX = "hero."`. All of Member 3's hero ids start with it.

---

## 2. How each member built their part

### Member 1: Combat (Strategy, State)

This part was built in the sessions listed above. It is summarised here so the comparison is complete.

- **Strategy:**
  - `DexterityTurnOrder` sorts by Dexterity, then heroes first, then by name.
  - The 7 `Effect` classes run in order inside a `Skill` or an `Item`. `DamageEffect` goes through `ctx.dealDamage`, so defense, affinity, Shield and Mark always apply.
  - `ApCondition` is an enum with `isMet(target)`.
- **State:**
  - `NormalState` lets the unit act.
  - `FrozenState` skips turns and thaws back to Normal when its turns run out.
  - `KnockedOutState` cannot act, and only `ReviveEffect` brings the unit back.
- **Statuses:**
  - `ShieldStatus` and `MarkStatus` change incoming damage.
  - `BurnStatus` deals 5% of max HP per stack at turn start, up to 3 stacks, for 3 turns. It ignores Defense but respects affinity, Shield and Mark.
  - `StatusFactory` creates all three.
- **`Battle`** follows the roadmap loop:
  - It sets `NormalState` and resets AP at the start.
  - It runs `onTurnStart` of the statuses and skips units that can't act.
  - It ticks buffs and publishes `BUFF_EXPIRED`.
  - It knocks out units at 0 HP and publishes `UNIT_KNOCKED_OUT` with the enemy's XP reward as the amount.
  - It checks for a win or a loss after every action.

**Differences from the diagram:**

- `MarkStatus` has no `turnsLeft`. It holds a `popped` flag instead, never stacks and lasts until a hit uses it.
- `Battle` has a second constructor that defaults to `DexterityTurnOrder`.
- `FreezeEffect` publishes `STATUS_APPLIED`, because there is no dedicated freeze event.

### Member 2: Heroes, actions and items (Decorator, Observer, Command)

All of it was delivered in one commit (`5fb7bb6`, 6 Dec, PR #8). It touches only Member 2's own packages.

**Command (`action`)**

- `AttackAction` gets the user's `getAttackPower(PHYSICAL)`, deals the damage through `ctx.dealDamage`, then calls `gainAp(AP_GAIN)` with `AP_GAIN = 1`.
- `UseSkillAction` calls `spendAp(apCost)` first and runs `skill.use(...)` only if that succeeds. It copies the target list.
- `UseItemAction` calls `inventory.consume(id)` first and runs `item.use(...)` only if that succeeds.
- `Battle` is the invoker. `ConsoleInput` (the player) and Member 3's AI classes (through `AiMoves`) build the same three commands. This matches the Command diagram exactly.

**Decorator (`stats`)**

- `BaseStats` copies the stat map. `StatDecorator` is abstract, holds `protected inner` and passes every call through.
- `EquipmentDecorator` adds the item's flat bonus. `BuffDecorator` multiplies the stats its `BuffType` affects and rounds the result.
- `Hero.buildStats()` builds base stats from `UnitType.statsAt(level)`, then one `EquipmentDecorator` per filled slot, then one `BuffDecorator` per entry of `getBuffs()`. This is the chain the design describes.
- `equipWeapon` and `equipItem` call `refreshStats()`.

**Observer (`ui`, `hero`)**

- `ConsoleView` is the only printer of game events. It shows a banner for battle start, win and loss, the acting unit's HP and AP bars at `TURN_STARTED`, and every other message as a log line.
- `ExperienceSystem` was missing at first (B2). PR #11 added it:
  - It listens for `UNIT_KNOCKED_OUT`.
  - A knocked-out unit that is not a `Hero` and has an XP reward counts as a defeated enemy, so the class does not depend on Member 3's `Enemy`.
  - It gives the XP to every living hero in the party set by `setParty`, then publishes `XP_GAINED` and, if a hero levelled up, `LEVEL_UP`.

**Hero (`hero`)**

- `gainXp` loops through level ups and keeps the leftover XP. Each level up calls `setLevel(level + 1)` and adds `POINTS_PER_LEVEL = 1` skill point.
- `LevelCurve.xpToNext(level)` returns `100 × level²`, and `MAX_LEVEL` is 30.
- `gainXp` returns the number of levels gained. It does not publish `XP_GAINED` or `LEVEL_UP` itself, because `Hero` has no `EventBus`.
- `unlockSkill` asks `SkillTree.canUnlock` (the skill exists, is locked and affordable, and its required skills are unlocked), then subtracts the unlock cost.
- `equipSkill` accepts unlocked skills only, and a skill can be in only one slot. `SkillLoadout.SLOT_COUNT` is 3. Member 1's P2 fix added `unequipSkill(slot)` and `getSkillInSlot(slot)`.
- `snapshot()` and `restore()` save the template id, level, XP, points, weapon id, equipment ids per slot, unlocked skills and loadout. `restore` looks the gear up in `ItemCatalog`. Since the P2 fix, the loadout is also saved per slot (null for an empty slot), and saves written before that still load.
- `copy()` uses the `Unit(Unit)` constructor and gives the copy its own `SkillTree` and loadout around the shared `Skill` objects.
- PR #10 made `EQUIPMENT_SLOTS` public and added `getWeapon()` and `getEquipment(slot)` for the equipment screen.

**Items (`item`)**

- `ScalingGrade` has the multipliers S 1.5, A 1.2, B 0.6, C 0.3 and D 0.1.
- `Weapon.computeDamage` first returned `baseDamage + STRENGTH × grade` and read the Strength grade only (D1). Since PR #13 it returns `baseDamage` plus `stat × grade` for every graded stat, as the design says.
- `Equipment` is one class for rings and talismans, with a bonus map.
- `ItemCatalog` only looks items up. Its constructor takes the three maps, and Member 3's `data.ItemContent` fills it.

**Console (`ui`)**

- `ConsoleInput` shows the battle menu (1 Attack, 2 Skills, 3 Items), each sub-menu with a Back option, and asks again on bad input. It picks targets by `TargetType` and lists only knocked-out allies for `KNOCKED_OUT_ALLY`. Items with a group target type are used on one chosen unit. The party is chosen one hero at a time.
- `SkillTreeScreen` lets the player view the tree, unlock a skill and place an unlocked skill in a slot. After Member 1's fixes it also shows every slot by its number, can empty a slot, publishes `SKILL_UNLOCKED` and stops cleanly if the input is closed (D2, P2, P3).
- `EquipmentScreen` (PR #10) changes a hero's weapon and the two ring and talisman slots. It offers only owned items, and one owned copy can be worn by one hero at a time. It reads choices through `PlayerInput.chooseOption`, so tests drive it with a scripted input.

Member 2 delivered the fixes in four pull requests, one per task: #10 (equipment screen), #11 (`ExperienceSystem`), #12 (tests and `Pattern:` lines) and #13 (weapon scaling).

### Member 3: World and progress (Flyweight, Prototype, Memento, enemy AI)

All of it was delivered in one commit (`1565b92`, 8 Dec at 02:37, PR #7), written with Claude Sonnet according to the commit's co-author line. Member 3 also wrote a documentation draft with their pattern mapping rows, the alternatives they considered, PlantUML sequence diagrams, a video script and an AI note.

**Flyweight (`data`)**

- `UnitTypeRegistry` and `SkillCatalog` create all content once at startup and always return the same object for an id. Registering an id twice throws an error.
- The content:
  - 5 heroes: 3 starters (knight, pyromancer, cleric) and 2 drops (ranger after level 2, paladin after level 8).
  - 8 enemy types and 4 bosses.
  - 24 skills.
  - 8 weapons, 6 rings and talismans, a potion and a phoenix feather, all in `ItemContent`.
- Tests use `assertSame` to check that two goblins share one `UnitType`.

**Prototype (`prototype`)**

- `PrototypeRegistry` registers one template per hero and enemy at level 1.
- A hero template starts with the first 2 skills of its type unlocked and equipped, plus its starting weapon.
- `newHero(id)` returns `copy()`. `newEnemy(id, level)` returns `copy()` followed by `setLevel(level)`.
- Templates are never handed out. `Enemy.copy()` shares the AI and `Skill` objects.

**Enemy and AI (`enemy`, `ai`)**

- `Enemy.decideAction` asks its `EnemyAI`. Its attack power uses Strength for physical damage and Intelligence for elemental damage, and its stats are base stats plus buffs.
- `RandomAI` picks a random move and a random target.
- `AggressiveAI` targets the living hero with the lowest HP using its most expensive affordable attack skill.
- `BossAI` uses a calm strategy (`RandomAI` by default) at 50% HP or more. Below that it uses the most expensive affordable skill on the weakest hero.
- The shared targeting rules are in the package-private `AiMoves`.

**Levels and rewards (`level`, `reward`)**

- `LevelCatalog` has 16 levels with bosses on 4, 8, 12 and 16. The enemy level is `(n + 1) / 2`, so it goes from 1 to 8.
- `RewardTable.grant` recruits every hero in the reward pool and trains them up to the enemy level. It then drops one random item from the pool that the player doesn't own yet. Consumables go to the inventory, and gear goes to `ownedItemIds`. Every reward publishes `ITEM_DROPPED`.

**Memento (`save`)**

- `GameProgress` is the originator. It saves the level, the hero snapshots, the owned gear and the inventory counts.
- `GameSave` is the memento: Serializable, with a package-private constructor and read-only getters.
- `SaveManager` is the caretaker. It writes to a temporary file, then moves it over `saves/save.dat`.
- `Game` also keeps an in-memory checkpoint before each battle and restores it after a defeat.
- After a win, the heroes are rebuilt through a save and restore round trip, which is how they get full HP back and lose their statuses.

**Game flow (`game`)**

- The main menu offers New game, Continue (only when a save exists) and Quit.
- For each level the game asks for the party, runs the `Battle` and, on a win, publishes `LEVEL_CLEARED`, grants the rewards, advances the level and auto-saves.
- At the camp the player can fight the next level, open the skill tree or the equipment screen, or go back to the main menu. Both screens first ask "Which hero?". The game auto-saves again after either screen. (Before PR #14 the camp had one "Skill tree: <hero>" option per hero and no equipment screen.)
- After a defeat the player retries from the checkpoint or goes back to the main menu.

Member 3 kept to the ownership rule. When Member 2's `ItemCatalog` turned out to be empty and `ExperienceSystem` was missing, they added `ItemContent` and `StandInExperienceSystem` in their own packages instead of editing Member 2's.

PR #14 (`m3/final-integration`, commit `9d28b53`) did the three planned Member 3 follow-ups in one pull request:

- `Game` uses Member 2's `ExperienceSystem`, and `StandInExperienceSystem` is deleted.
- The new camp menu has the Equipment option. `GameProgress.addHero` records the gear a hero arrives with as owned.
- `ItemContent` gives each weapon a grade map: the staves get Intelligence A, and the Oak Mace gets Strength B and Intelligence B. Base damage changed to match: Ember Staff 7 to 2, Rune Staff 18 to 13, Oak Mace 4 to 5.
- New tests in `GameProgressTest` and `GameTest`.

---

## 3. Differences from the design and issues found

### Blockers before the freeze

| # | Issue | Where | Owner | Fix |
|---|---|---|---|---|
| B1 | `Main.main()` was empty, so running the game did nothing. | `Main.java` | Shared file, small PR | **Fixed on 8 Dec by Member 1:** `Main.main()` now calls `new Game().start();`. Its Javadoc now reads "It only creates Game and calls start()". |
| B2 | **Must.** `hero.ExperienceSystem` does not exist. XP works only through Member 3's `game.StandInExperienceSystem`, which publishes `XP_GAINED` and `LEVEL_UP`. Observer is one of Member 2's patterns in the video. | `hero/` | Member 2, then Member 3 | **Fixed.** Member 2 wrote `hero.ExperienceSystem` (PR #11). Member 3 subscribed it in `Game` and deleted the stand-in (PR #14). |
| B3 | **Must.** Weapon, ring and talisman drops can't be equipped. They are stored in `GameProgress.ownedItemIds`, but nothing calls `Hero.equipWeapon` or `equipItem` apart from the starting weapons. The equipment rule and those rewards never take effect in play. | `ui/`, `game/Game.java` | Member 2 (screen) and Member 3 (camp menu entry) | **Fixed.** Member 2 wrote `ui.EquipmentScreen` and the `Hero` gear getters (PR #10). Member 3 added Equipment to the camp menu and records starting gear as owned (PR #14). The rule agreed: one owned copy can be worn by one hero at a time. |
| B4 | Member 2's packages have no tests. The `action`, `hero`, `item`, `stats` and `ui` test folders hold only `.gitkeep`. | `src/test/.../action, hero, item, stats` | Member 2 | **Fixed.** Member 2 added 42 tests in PRs #10 to #13, covering the decorators, the three commands, skill points, loadout rules, XP, level up, snapshots, weapon damage and the equipment screen. |

### Should fix: the code differs from the design

| # | Issue | Owner |
|---|---|---|
| D1 | **Should.** Intelligence does nothing for heroes. `Weapon.computeDamage` reads only the Strength grade, while the design says "baseDamage + sum over stats of stat × grade". `Hero.getAttackPower(type)` also ignores the damage type, so the Pyromancer's fire skills scale with Strength, and POWERFUL's Intelligence boost has no effect on heroes. Every weapon in `ItemContent` has only a Strength grade. **Fixed:** `Weapon.computeDamage` adds every graded stat (PR #13), and the staves and the Oak Mace have Intelligence grades (PR #14). `getAttackPower` still ignores the damage type, so all of a hero's attacks and skills use the weapon's grades. For example, the Pyromancer's attacks and skills now scale with Intelligence through the Ember Staff. | Member 2 (`Weapon`), Member 3 (weapon grades) |
| D2 | **Optional.** `SKILL_UNLOCKED` and `ITEM_USED` are never published. The roadmap says `unlockSkill` publishes `SKILL_UNLOCKED`, but `Hero` has no `EventBus`. `SkillTreeScreen` or `UseItemAction` could publish these events instead. **Fixed by Member 1:** `UseItemAction` publishes `ITEM_USED` after the item's effect, with the number left as the amount, so the log reads "Cleric uses Potion.", then the heal line, then "Inventory: Potion x2". `SkillTreeScreen` publishes `SKILL_UNLOCKED` ("Knight unlocks Sunder.", with the unlock cost as the amount) in place of its old "Unlocked Sunder." print, so `ConsoleView` shows it. The screen's constructor is now `SkillTreeScreen(Scanner, EventBus)`, and `Game` passes it the bus that `ConsoleView` listens to. | Member 2 |
| D3 | **Optional.** `ConsoleView` does not show the turn order, although the roadmap lists "turn order, HP and AP bars, combat log". **Dropped:** the team agreed not to do it. | Member 2 |
| D4 | **Should** (about 5 minutes). The four `stats` classes describe the Decorator pattern in prose but lack the required `Pattern: Decorator, role: ...` line. Several `item` and `stats` files were not run through the formatter (misaligned Javadoc, `StatSource{`). **Fixed** in PR #12. | Member 2 |

### Small bugs and polish

| # | Issue | Owner |
|---|---|---|
| P1 | The combat log read "Wolf uses Use skill Bite.", because `Battle` writes "X uses " and the action names started with "Use". **Fixed on 8 Dec by Member 1:** `UseSkillAction.getName()` now returns "skill <name>" and `UseItemAction.getName()` returns "<item name>", so the log reads "Wolf uses skill Bite." and "Cleric uses Potion.". The same change updates `EnemyAITest` (Member 3) at lines 72, 96 and 117 to the new names, so all tests pass. **Changed again on 9 Dec by Member 1:** each action name now carries its own verb ("attacks Goblin", "uses skill Bite", "uses Potion"), and `Battle` writes "X " plus the name. The log reads "Knight attacks Goblin.", "Wolf uses skill Bite." and "Cleric uses Potion.". The same check fixed other log lines: buff and status expiry use lowercase names ("Knight is no longer powerful.", "Knight's shield wore off."), a frozen unit "is frozen and skips the turn", statuses read "is shielded", "is marked" and "is burning", "1 turn" and "1 stack" are singular, and a heal on a full-HP unit says "is already at full HP". `EnemyAITest` expects the new names. | Member 1 |
| P2 | **Optional.** `SkillTreeScreen.loadoutMenu` lists `hero.getSkills()`, which skips empty slots. If slot 1 is empty, the skill in slot 2 shows as slot 1. There is also no way to empty a slot. Because a skill can be in only one slot, it can't be moved to another slot either. **Fixed by Member 1:** the Skills menu lists the slots by number, with "(empty)" for an empty slot. A filled slot offers "Empty this slot". Skills that are already in a slot are not offered, so a skill is moved by emptying its old slot first. `Hero` gained `getSkillInSlot` and `unequipSkill`, and `SkillLoadout` gained `get`. Before this fix a slot could never be empty, and the save stored only the filled slots. `snapshot()`, `restore()` and `copy()` now keep each skill in its slot, with null for an empty slot as the equipment already does, so an emptied slot stays empty after a level and after Continue. Saves written before the fix still load. | Member 2 |
| P3 | **Optional.** `SkillTreeScreen` calls `scanner.nextLine()` without `hasNextLine()`, so closed input throws `NoSuchElementException`. `ConsoleInput` handles this case. **Fixed by Member 1:** every read goes through one `readNumber()` method, which checks `hasNextLine()` and throws the same `IllegalStateException("The console input was closed")` as `ConsoleInput`. | Member 2 |
| P4 | The camp menu says "Skill tree: Knight (1 points)". It should say "1 point" for one and "points" otherwise. The text is built in `Game.betweenLevels()`. **Fixed** by Member 3 in PR #14: the "Which hero?" list says "1 point" or "2 points". | Member 3 |

### Workflow compared with the roadmap

- **Ownership was respected.** No one edited `core` or another member's package after the core merge.
- **The deliveries were large.** Members 2 and 3 each delivered a single commit (1,571 and 2,559 lines) instead of one pull request per roadmap line merged daily. The pull requests were merged with merge commits, not "Squash and merge".
- **The merge order left `main` red for a while.** PR #7 (Member 3) was merged before #8 and #9, although its commit message says it needs both to compile. `main` did not build until #9 went in. It is green now.
- **Member 1's fixes touch shared and other members' files.** `Main.java` is a shared file, and the P1 fix changes Member 2's `action` package and Member 3's `EnemyAITest`. Member 1 pushes these fixes straight to `main` instead of through a pull request, which differs from the roadmap's merge rules 1 and 6. Tell Member 2 and Member 3 about the change so they pull `main` before their next branch.
- **The same goes for D2, P2 and P3.** They change Member 2's `SkillTreeScreen`, `UseItemAction`, `Hero` and `SkillLoadout`, the shared `HeroSnapshot` Javadoc, and Member 3's `Game` and `GameTest`. The `SkillTreeScreen` constructor now takes an `EventBus`, so any code that still calls `new SkillTreeScreen(scanner)` won't compile.
- **The fix round followed the roadmap better.** Member 2 sent one small pull request per task (#10 to #13). Member 3 combined the three planned follow-ups into one (#14), which is fine because they all change `Game`.
- **AI usage needs recording.** Member 3's commit is co-authored by Claude Sonnet, and Member 1's work was done with Claude, as listed in section 1. Member 2's commit has no AI note. Each member should state their AI use for the group's AI usage note.

---

## 4. What is left, by date

### Feature freeze: 8 Dec

- [x] B1: `Main` calls `new Game().start()`. Done by Member 1.
- [x] P1: the action names no longer start with "Use", and the 3 `EnemyAITest` assertions are updated. Done by Member 1.
- [x] B2: `ExperienceSystem` is in place. Done by Member 2 (PR #11) and Member 3 (PR #14).
- [x] B3: Owned weapons and equipment can be equipped between levels. Done by Member 2 (PR #10) and Member 3 (PR #14).
- [x] B4: Member 2's tests. Done by Member 2 (PRs #10 to #13).
- [x] D4: the `Pattern: Decorator, role: …` lines in the 4 `stats` classes, and the formatter. Done by Member 2 (PR #12).
- [x] D1: Weapons scale with every graded stat, and the staves with Intelligence. Done by Member 2 (PR #13) and Member 3 (PR #14).
- [x] P4: "1 point" in the camp. Done by Member 3 (PR #14).
- [x] D2, P2 and P3. Done by Member 1.
- [ ] Right after Member 1 pushes D2, P2 and P3: tell Demir and Sinan to pull `main`. The `SkillTreeScreen` constructor now takes an `EventBus`, so an old branch that still calls `new SkillTreeScreen(scanner)` won't compile.
- D3 is dropped by team agreement.
- `fix-plan-experience-and-equipment.md` records how these were planned and split.
- [x] Member 1: the roadmap's 7 Dec battle test with a frozen, a burning and a knocked-out unit in the same round. Done: `BattleTest.shouldHandleFrozenBurningAndKnockedOutUnitsWhenInTheSameRound`.
- [ ] The milestone playthrough: all 16 levels, including unlocking a skill, changing the Skills menu, equipping a dropped ring, losing and retrying from the save. In my scripted attack-only run before PR #14, levels 1 to 11 were cleared with 87 defeats and retries along the way. Skills and items were not used, so this says little about balance.
- [ ] After the freeze, only bug fixes go into `main`.

### Documentation: 7 to 9 Dec

- [ ] **Member 1:** explanation, trade-offs and sequence diagrams for Strategy (effects, turn order) and State (with the statuses), plus Member 1's rows of the pattern mapping table. Finish `README.md`, which is still two lines long: how to build, run and test the game, the package map and the team.
- [ ] **Member 2:** the same for Decorator, Observer and Command, plus the overview and the AI usage note.
- [ ] **Member 3:** the same for Flyweight, Prototype and Memento (and the enemy AI), plus Member 3's rows of the pattern mapping table. They also assemble the final design document.
- [ ] Create the class diagram from the final code.

### Video: 8 to 9 Dec

- [ ] A script, then the recording: overview (1 min), each member's patterns and demo (about 2.5 min each), live playthrough and wrap-up (1.5 min). Under 10 minutes in total, uploaded as unlisted.

### Submission: 10 Dec, in the morning

- [ ] The GitHub link (check that it opens while logged out), the design document and the YouTube link.

---

## 5. How this report was checked

- `mvn test` on `main` at `8fd6f8b`: 153 tests, 0 failures, 0 errors.

  | Member | Tests |
  |---|---|
  | Member 1 | 119 (combat 29, state 9, status 25, effect 56) |
  | Member 3 | 34 |
  | Member 2 | 0 |

- A scripted run through `Game` (`Main` was still empty at the time) that chose option 1 at every prompt:
  - It played New game and cleared levels 1 to 11.
  - The ranger joined, items dropped, heroes levelled up, and defeats led to retries from the checkpoint.
  - The input ran out on level 12.
  - A second run chose Continue and resumed from the auto-save at level 12.
- After Member 1's B1 and P1 changes, I checked them again:
  - Running `com.cse351.rpg.Main` with the same script starts the game at the main menu.
  - The log reads "Goblin uses skill Power Slash.".
  - A playthrough of levels 1 to 5 with `Main` showed no problems apart from P4 ("1 points" in the camp menu).
  - `mvn test` first showed 3 failures, all in `EnemyAITest`, because those tests expected the old "Use skill …" names. After their expected names were updated, all 153 tests pass.
- The combined battle test (`BattleTest.shouldHandleFrozenBurningAndKnockedOutUnitsWhenInTheSameRound`) plays one round with the real `FreezeEffect`, `ApplyStatusEffect` (Burn) and Battle's knock-out handling:
  - The Knight freezes the Ogre, burns the Imp and knocks out the Goblin.
  - The frozen Ogre skips its turn.
  - The burning Imp loses 5% of its max HP at the start of its turn, then still acts.
  - The knocked-out Goblin gets no turn.
  - In round 2 the Knight finishes the rest and the battle is won.
  - With it, the suite has 154 tests (Member 1: 120), all passing.
- On `main` at `155dcd8` (after PRs #10 to #14), `mvn test` ran 201 tests with 0 failures. A scripted attack-only run with `Main` cleared levels 1 to 8 before its input ran out. Heroes gained XP and levels, the Ranger and the Paladin joined, and the camp menu showed Fight, Skill tree, Equipment and Main menu.
- After Member 1's D2, P2 and P3 fixes, `mvn test` runs 216 tests with 0 failures (15 new: 7 in `SkillTreeScreenTest`, 2 in `UseItemActionTest`, 3 in `HeroSkillTest`, 3 in `HeroSnapshotTest`). A script then played the real console game with `ConsoleInput` and `ConsoleView`:
  - The Cleric used a Potion, and the log showed "Cleric uses Potion.", the heal line, then "Inventory: Potion x2".
  - In the camp, the Knight's slot 1 was emptied, Sunder was unlocked ("Knight unlocks Sunder." printed once, by `ConsoleView`), and Power Slash was put in slot 3. The Skills menu then read `1) (empty)`, `2) Guard`, `3) Power Slash`.
  - It went back to the main menu, chose Continue (loading the save file) and cleared level 3. The Knight's Skills menu still read `1) (empty)`, `2) Guard`, `3) Power Slash`.
  - Closing the input inside the skill tree screen stopped the game with `IllegalStateException: The console input was closed`, the same as `ConsoleInput`, instead of a `NoSuchElementException`.
- Not checked by hand: the equipment screen in a real interactive session. It is covered by `EquipmentScreenTest` and `GameTest`.
