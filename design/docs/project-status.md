# Project status after the merge (8 December 2026)

This report compares `main` at commit `8fd6f8b` (after pull requests #7, #8 and #9) with the plan in:

- `design/RPG term project team roadmap and conventions.pdf` (the roadmap)
- `design/rpg-uml-design.pdf` and `design/class-diagram.puml` (the UML design, 78 classes)
- `design/diagrams/*.png` (the overview, full class diagram and one diagram per pattern)

It covers what each member built and how, how the result differs from the design, and what is left before the feature freeze (8 Dec) and submission (10 Dec).

## Updates since the first version (8 Dec)

| Item | Status | Details |
|---|---|---|
| B1: `Main` is empty | Done by Member 1, pushed straight to `main` | `Main.main()` now calls `new Game().start()`, and running `Main` starts the game. |
| P1: "uses Use skill" in the combat log | Done by Member 1, pushed straight to `main` | `UseSkillAction` and `UseItemAction` no longer start their names with "Use". The log now reads "Wolf uses skill Bite." and "Cleric uses Potion.". The same change updates the expected names in `EnemyAITest` (Member 3) at lines 72, 96 and 117, so all tests pass. |
| Combined battle test | Done by Member 1 | `BattleTest.shouldHandleFrozenBurningAndKnockedOutUnitsWhenInTheSameRound` covers the roadmap's 7 Dec test (see section 5). |
| P4: "(1 points)" in the camp menu | New, open | Found while playing levels 1 to 5 (see P4 below). |

## Summary

- **The build is green.** `mvn test` passes all 154 tests with no failures, including Member 1's B1 and P1 changes and the new combined battle test.
- **The game plays end to end, and `Main` now starts it (B1).** A scripted run that only ever attacks cleared levels 1 to 11. Defeat, retry from the checkpoint, auto-save and Continue all worked.
- **77 of the 78 designed classes exist**, plus 3 helper classes that Member 3 added. The missing class is Member 2's `hero.ExperienceSystem`. Member 3 wrote a stand-in for it in the `game` package.
- **Member 2's packages have no tests.** The roadmap asks for tests of the decorators, the commands, the skill point maths, the loadout rules, XP and level up.
- **Weapon, ring and talisman drops can't be used.** Rewards add them to the player's owned items, but no screen lets the player equip them.
- **Documentation:** only Member 3's part exists (`design/m3-documentation.md`). The README, Member 1's and Member 2's write-ups, the video and the diagram update are still to do.

| Area | Owner | Classes planned | Classes delivered | Tests | Status |
|---|---|---|---|---|---|
| `core` | Everyone | 25 | 25 | 0 (tested through the fakes in other packages) | Done |
| `combat`, `effect`, `status`, `state` | Member 1 (Mert Özelsancak) | 20 | 20 | 120 | Done. Only the documentation is left |
| `action`, `hero`, `item`, `stats`, `ui` | Member 2 (Demir Kağan Kavdır) | 19 | 18 | 0 | Mostly done. `ExperienceSystem`, the tests and the equipment screen are missing |
| `data`, `enemy`, `ai`, `prototype`, `level`, `reward`, `save`, `game` | Member 3 (Sinan Duman) | 14 | 14 + 3 extra | 34 | Done |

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
- `ExperienceSystem` was not written (see section 3).

**Hero (`hero`)**

- `gainXp` loops through level ups and keeps the leftover XP. Each level up calls `setLevel(level + 1)` and adds `POINTS_PER_LEVEL = 1` skill point.
- `LevelCurve.xpToNext(level)` returns `100 × level²`, and `MAX_LEVEL` is 30.
- `gainXp` returns the number of levels gained. It does not publish `XP_GAINED` or `LEVEL_UP` itself, because `Hero` has no `EventBus`.
- `unlockSkill` asks `SkillTree.canUnlock` (the skill exists, is locked and affordable, and its required skills are unlocked), then subtracts the unlock cost.
- `equipSkill` accepts unlocked skills only, and a skill can be in only one slot. `SkillLoadout.SLOT_COUNT` is 3.
- `snapshot()` and `restore()` save the template id, level, XP, points, weapon id, equipment ids per slot, unlocked skills and loadout. `restore` looks the gear up in `ItemCatalog`.
- `copy()` uses the `Unit(Unit)` constructor and gives the copy its own `SkillTree` and loadout around the shared `Skill` objects.

**Items (`item`)**

- `ScalingGrade` has the multipliers S 1.5, A 1.2, B 0.6, C 0.3 and D 0.1.
- `Weapon.computeDamage` returns `baseDamage + STRENGTH × grade`. It reads the Strength grade only.
- `Equipment` is one class for rings and talismans, with a bonus map.
- `ItemCatalog` only looks items up. Its constructor takes the three maps, and Member 3's `data.ItemContent` fills it.

**Console (`ui`)**

- `ConsoleInput` shows the battle menu (1 Attack, 2 Skills, 3 Items), each sub-menu with a Back option, and asks again on bad input. It picks targets by `TargetType` and lists only knocked-out allies for `KNOCKED_OUT_ALLY`. Items with a group target type are used on one chosen unit. The party is chosen one hero at a time.
- `SkillTreeScreen` lets the player view the tree, unlock a skill and place an unlocked skill in a slot.

### Member 3: World and progress (Flyweight, Prototype, Memento, enemy AI)

All of it was delivered in one commit (`1565b92`, 8 Dec at 02:37, PR #7), written with Claude Sonnet according to the commit's co-author line. Member 3 also wrote `design/m3-documentation.md`. It has their pattern mapping rows, the alternatives they considered, PlantUML sequence diagrams, a video script and an AI note.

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
- At the camp the player can fight the next level, open a hero's skill tree or go back to the main menu. The game auto-saves again after the skill tree.
- After a defeat the player retries from the checkpoint or goes back to the main menu.

Member 3 kept to the ownership rule. When Member 2's `ItemCatalog` turned out to be empty and `ExperienceSystem` was missing, they added `ItemContent` and `StandInExperienceSystem` in their own packages instead of editing Member 2's.

---

## 3. Differences from the design and issues found

### Blockers before the freeze

| # | Issue | Where | Owner | Fix |
|---|---|---|---|---|
| B1 | `Main.main()` was empty, so running the game did nothing. | `Main.java` | Shared file, small PR | **Fixed on 8 Dec by Member 1:** `Main.main()` now calls `new Game().start();`. Its Javadoc now reads "It only creates Game and calls start()". |
| B2 | **Must.** `hero.ExperienceSystem` does not exist. XP works only through Member 3's `game.StandInExperienceSystem`, which publishes `XP_GAINED` and `LEVEL_UP`. Observer is one of Member 2's patterns in the video. | `hero/` | Member 2, then Member 3 | Member 2 writes `ExperienceSystem` (the stand-in is a working model). Member 3 then deletes the stand-in and subscribes the real class in `Game`. |
| B3 | **Must.** Weapon, ring and talisman drops can't be equipped. They are stored in `GameProgress.ownedItemIds`, but nothing calls `Hero.equipWeapon` or `equipItem` apart from the starting weapons. The equipment rule and those rewards never take effect in play. | `ui/`, `game/Game.java` | Member 2 (screen) and Member 3 (camp menu entry) | Add an equipment screen for owned gear and a "Equipment: <hero>" option in the camp menu. Also decide whether one owned item can be equipped by several heroes. |
| B4 | Member 2's packages have no tests. The `action`, `hero`, `item`, `stats` and `ui` test folders hold only `.gitkeep`. | `src/test/.../action, hero, item, stats` | Member 2 | **Should.** The game works without them, but the roadmap asks for them. Add the tests from the roadmap: bonuses stack, rebuilding the chain drops a removed item or an expired buff, the three commands with a `FakeUnit`, skill point maths, loadout rules, XP and level up. Test list: fix plan, "Member 2's other fixes". |

### Should fix: the code differs from the design

| # | Issue | Owner |
|---|---|---|
| D1 | **Should.** Intelligence does nothing for heroes. `Weapon.computeDamage` reads only the Strength grade, while the design says "baseDamage + sum over stats of stat × grade". `Hero.getAttackPower(type)` also ignores the damage type, so the Pyromancer's fire skills scale with Strength, and POWERFUL's Intelligence boost has no effect on heroes. Every weapon in `ItemContent` has only a Strength grade. Steps: fix plan, "Member 2's other fixes". | Member 2 (`Weapon`), Member 3 (weapon grades) |
| D2 | **Optional.** `SKILL_UNLOCKED` and `ITEM_USED` are never published. The roadmap says `unlockSkill` publishes `SKILL_UNLOCKED`, but `Hero` has no `EventBus`. `SkillTreeScreen` or `UseItemAction` could publish these events instead. | Member 2 |
| D3 | **Optional.** `ConsoleView` does not show the turn order, although the roadmap lists "turn order, HP and AP bars, combat log". | Member 2 |
| D4 | **Should** (about 5 minutes). The four `stats` classes describe the Decorator pattern in prose but lack the required `Pattern: Decorator, role: ...` line. Several `item` and `stats` files were not run through the formatter (misaligned Javadoc, `StatSource{`). | Member 2 |

### Small bugs and polish

| # | Issue | Owner |
|---|---|---|
| P1 | The combat log read "Wolf uses Use skill Bite.", because `Battle` writes "X uses " and the action names started with "Use". **Fixed on 8 Dec by Member 1:** `UseSkillAction.getName()` now returns "skill <name>" and `UseItemAction.getName()` returns "<item name>", so the log reads "Wolf uses skill Bite." and "Cleric uses Potion.". The same change updates `EnemyAITest` (Member 3) at lines 72, 96 and 117 to the new names, so all tests pass. Attacks still read "Knight uses Attack Goblin.", which could become "Attack on Goblin" (optional). | Member 1 |
| P2 | **Optional.** `SkillTreeScreen.loadoutMenu` lists `hero.getSkills()`, which skips empty slots. If slot 1 is empty, the skill in slot 2 shows as slot 1. There is also no way to empty a slot. Because a skill can be in only one slot, it can't be moved to another slot either. | Member 2 |
| P3 | **Optional.** `SkillTreeScreen` calls `scanner.nextLine()` without `hasNextLine()`, so closed input throws `NoSuchElementException`. `ConsoleInput` handles this case. | Member 2 |
| P4 | The camp menu says "Skill tree: Knight (1 points)". It should say "1 point" for one and "points" otherwise. The text is built in `Game.betweenLevels()`. | Member 3 |

### The diagram is out of date

The roadmap says "When the code changes, update the .puml first". `class-diagram.puml` and the PNGs still show the 3 Dec design. These changes need to go in:

- **Member 3** (already listed in `m3-documentation.md` §6):
  - The new classes `ItemContent`, `AiMoves` and `StandInExperienceSystem`.
  - `RewardTable` also holds `PrototypeRegistry`.
  - `GameProgress` has extra accessors.
  - `BossAI` holds a calm `EnemyAI`.
- **Member 1:**
  - `MarkStatus` has `popped` instead of `turnsLeft`.
  - `Battle(input, eventBus)` is a second constructor.
  - `DexterityTurnOrder` has `HERO_ID_PREFIX`.
- **Member 2:**
  - Whatever is decided for `ExperienceSystem`.
  - The `ItemCatalog` constructor takes the item maps.
  - `Hero.gainXp` returns the number of levels gained.
  - The `Weapon` formula, if D1 is not fixed in code.

### Workflow compared with the roadmap

- **Ownership was respected.** No one edited `core` or another member's package after the core merge.
- **The deliveries were large.** Members 2 and 3 each delivered a single commit (1,571 and 2,559 lines) instead of one pull request per roadmap line merged daily. The pull requests were merged with merge commits, not "Squash and merge".
- **The merge order left `main` red for a while.** PR #7 (Member 3) was merged before #8 and #9, although its commit message says it needs both to compile. `main` did not build until #9 went in. It is green now.
- **Member 1's fixes touch shared and other members' files.** `Main.java` is a shared file, and the P1 fix changes Member 2's `action` package and Member 3's `EnemyAITest`. Member 1 pushes these fixes straight to `main` instead of through a pull request, which differs from the roadmap's merge rules 1 and 6. Tell Member 2 and Member 3 about the change so they pull `main` before their next branch.
- **AI usage needs recording.** Member 3's commit is co-authored by Claude Sonnet, and Member 1's work was done with Claude, as listed in section 1. Member 2's commit has no AI note. Each member should state their AI use for the group's AI usage note.

---

## 4. What is left, by date

### Feature freeze: 8 Dec

- [x] B1: `Main` calls `new Game().start()`. Done by Member 1.
- [x] P1: the action names no longer start with "Use", and the 3 `EnemyAITest` assertions are updated. Done by Member 1.
- [ ] B2: `ExperienceSystem` is in place, or the team agrees to keep the stand-in and documents it as the Observer example.
- [ ] B3: Owned weapons and equipment can be equipped between levels.
- [ ] B4: Member 2's tests. Should.
- [ ] D4: the `Pattern: Decorator, role: …` lines in the 4 `stats` classes, and the formatter. Should.
- [ ] D1: Weapons and skills scale with the right stat, or the team records that only Strength counts and changes the design text. Should.
- Optional, skip if time is short: D2, D3, P2 and P3.
- Member 2's steps for all of these are in `fix-plan-experience-and-equipment.md`, which starts with his full list ranked by necessity.
- [x] Member 1: the roadmap's 7 Dec battle test with a frozen, a burning and a knocked-out unit in the same round. Done: `BattleTest.shouldHandleFrozenBurningAndKnockedOutUnitsWhenInTheSameRound`.
- [ ] The milestone playthrough: all 16 levels, including unlocking a skill, changing the Skills menu, losing and retrying from the save. In my scripted attack-only run, levels 1 to 11 were cleared with 87 defeats and retries along the way. Skills and items were not used, so this says little about balance.
- [ ] After the freeze, only bug fixes go into `main`.

### Documentation: 7 to 9 Dec

- [ ] **Member 1:** explanation, trade-offs and sequence diagrams for Strategy (effects, turn order) and State (with the statuses), plus Member 1's rows of the pattern mapping table. Finish `README.md`, which is still two lines long: how to build, run and test the game, the package map and the team.
- [ ] **Member 2:** the same for Decorator, Observer and Command, plus the overview and the AI usage note.
- [x] **Member 3:** their part is in `design/m3-documentation.md`. They also assemble the final design document.
- [ ] Update `design/class-diagram.puml` and regenerate `design/diagrams/*.png` (see "The diagram is out of date" above).

### Video: 8 to 9 Dec

- [ ] A script, then the recording: overview (1 min), each member's patterns and demo (about 2.5 min each), live playthrough and wrap-up (1.5 min). Under 10 minutes in total, uploaded as unlisted. Member 3's script is in `m3-documentation.md` §7.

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
- Not checked by hand: the Skills menu, the Items menu and the skill tree screen in a real interactive session.
