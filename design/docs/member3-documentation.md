# Member 3 documentation: World and progress (Flyweight, Prototype and Memento)

**Member:** Sinan Duman (Member 3), Group 1, CSE351 Design Patterns
**Packages:** `data`, `enemy`, `ai`, `prototype`, `level`, `reward`, `save`, `game` and `Main` (17 classes and 1 nested record, 39 tests)
**Patterns:** Flyweight (unit types and skills), Prototype (new units), Memento (saving) and Strategy (enemy AI)
**Written:** 9 December 2026, for `main` at commit `6b23b8c`

This file covers:
- what I built and when
- how the game flows from the main menu to the last level
- why I used Flyweight, Prototype, Memento and Strategy, and what they cost
- the sequence diagrams
- my rows of the pattern mapping table, the events I publish, my tests and my AI tool usage

The class diagrams are in [`design/rpg-uml-design.pdf`](../rpg-uml-design.pdf). The PNG versions are [`06-flyweight.png`](../diagrams/06-flyweight.png), [`07-prototype.png`](../diagrams/07-prototype.png), [`08-memento.png`](../diagrams/08-memento.png) and [`01-strategy.png`](../diagrams/01-strategy.png).

## Contents

1. [Overview and game flow](#1-overview-and-game-flow)
2. [Flyweight pattern](#2-flyweight-pattern)
3. [Prototype pattern](#3-prototype-pattern)
4. [Memento pattern](#4-memento-pattern)
5. [Strategy pattern: enemy AI](#5-strategy-pattern-enemy-ai)
6. [Final sections](#6-final-sections)

## 1. Overview and game flow

### What I built

My part is the world of the game and the player's progress: the content, the enemies, the campaign, the rewards, saving and the main loop.

| Package | Classes | What it does |
|---|---|---|
| `data` | `UnitTypeRegistry`, `SkillCatalog`, `ItemContent` | All the content: 17 unit types, 24 skills, and the weapons, rings, talismans and consumables. `UnitTypeRegistry` has the nested record `Stats`, so a stat block fits on one line. |
| `enemy` | `Enemy` | A computer-controlled unit that asks its AI what to do. |
| `ai` | `RandomAI`, `AggressiveAI`, `BossAI`, `AiMoves` | The three enemy behaviours and the targeting rules they share. |
| `prototype` | `PrototypeRegistry` | One template per hero and enemy kind. New units are copies of them. |
| `level` | `LevelCatalog`, `LevelDefinition` | The 16 levels: enemies, enemy level, boss flag and reward pool. |
| `reward` | `RewardTable` | New heroes and item drops after a cleared level. |
| `save` | `GameProgress`, `GameSave`, `SaveManager` | The player's progress, the saved copy of it and the save file. |
| `game` | `Game` | The menus and the campaign loop. It connects the code of all three members. |
| (root) | `Main` | The entry point. It only calls `new Game().start()`. |

My code connects to the other members' code like this:

- **Member 1's combat:** `SkillCatalog` and `ItemContent` build every skill and consumable out of Member 1's effects. `Game` starts each fight with `new Battle(input, eventBus).run(party, enemies, inventory)`.
- **Member 2's heroes and UI:** `PrototypeRegistry` builds `Hero` objects, `Game` opens `SkillTreeScreen` and `EquipmentScreen` from the camp, and `ExperienceSystem` is subscribed to the same `EventBus`.
- **Enemy actions:** my AI classes return Member 2's `AttackAction` and `UseSkillAction`, so `Battle` runs an enemy's move the same way as a player's.

### Timeline

| Date | Work | Commit and pull request |
|---|---|---|
| 8 Dec | World and progress: the content classes, `Enemy`, the three AI strategies, `PrototypeRegistry`, the 16 levels, rewards, saving and the game loop, with tests. | `1565b92` (PR #7) |
| 8 Dec | Final integration: replaced my temporary XP class with Member 2's `ExperienceSystem`, added the equipment screen to the camp, adjusted the weapons to Member 2's new weapon scaling, and made the gear a hero arrives with count as owned. | `9d28b53` (PR #14) |
| 9 Dec | Wrote this document. | this file |

After PR #7, Member 1 connected `Main` to `Game` (`59037f3`). Later, Member 1 passed the `EventBus` to `SkillTreeScreen` from `Game` (`912a8d6`).

### Game Flow

**Main menu**
- The options are *New game*, *Continue* and *Quit*. *Continue* is only shown when a save file exists.
- A new game starts with the Knight, the Pyromancer and the Cleric, 3 Potions and 1 Phoenix Feather.
- If the save file cannot be loaded, the player gets a message and stays in the main menu.

**The campaign loop** (16 levels, with a boss on levels 4, 8, 12 and 16)
1. `Game` keeps an in-memory checkpoint of the progress.
2. The player picks a party of up to 3 heroes.
3. `Game` creates the level's enemies. Enemy level goes from 1 on the first two levels to 8 on the last two.
4. The battle runs.

**After a win**
1. Rewards: any new hero in the level's reward pool joins (the Ranger after level 2, the Paladin after level 8), already trained to the level of the enemies just beaten. One item from the pool that the player does not own yet drops.
2. The campaign moves to the next level, and the heroes are rebuilt with full HP and no statuses or buffs.
3. The game auto-saves.
4. The camp menu opens.

**Camp menu**
- *Fight level N:* go on to the next level.
- *Skill tree:* pick a hero, spend skill points and choose the 3 skills in the Skills menu.
- *Equipment:* pick a hero and change the weapon and the 2 ring or talisman slots.
- *Main menu:* stop playing.

The game saves again after every visit to the skill tree or the equipment screen.

**After a defeat**
The progress goes back to the checkpoint, so potions used and XP gained in the lost fight are undone. The player can retry or return to the main menu.

After level 16 the player gets a congratulations message.

## 2. Flyweight pattern

### Problem

A level can have two or three enemies of the same kind, and the campaign creates new ones on every level. All Goblins have the same base stats, growth, affinities, skills and XP reward. The same is true for a skill: Power Slash has the same cost and effects no matter who uses it.

Copying this data into every unit would waste memory. Worse, the copies could drift apart.

### Solution and roles

I split the data into two parts:

- **Intrinsic state** (shared, never changes) lives in `UnitType` and `Skill`. Their fields are `final`, and their collections are copied with `List.copyOf` and `Map.copyOf`.
- **Extrinsic state** (different for every unit) lives in `Unit`: level, HP, AP, state, statuses and buffs.

| Role | Class | Package |
|---|---|---|
| Flyweight | `UnitType`, `Skill` | `core` |
| FlyweightFactory | `UnitTypeRegistry`, `SkillCatalog` | `data` |
| Client that holds the extrinsic state | `Unit` (and its subclasses `Hero` and `Enemy`) | `core`, `hero`, `enemy` |

- Both factories create all their content once, in the constructor, and `get(id)` always returns the same object.
- An id cannot be defined twice, so a shared object is never replaced.
- A value that depends on the level is calculated from the shared data: `statsAt(level)` and `xpRewardAt(level)` take the level as a parameter instead of storing it.
- One `Skill` object serves a hero's skill tree and an enemy's skill list. Frost Bolt is the same object for the Ranger and the Frost Wraith.

### Sequence diagram: two Goblins share one UnitType

Level 1 has two Goblins. `UnitTypeRegistry` is asked for the Goblin type once, when the template is built. Both Goblins are copies of that template, so they hold the same reference.

```mermaid
sequenceDiagram
    participant Game
    participant PR as PrototypeRegistry
    participant UTR as UnitTypeRegistry
    participant SC as SkillCatalog
    participant T as Goblin template (Enemy)
    participant G1 as goblin1 (Enemy)
    participant G2 as goblin2 (Enemy)
    participant UT as goblinType (UnitType)

    Note over Game,UTR: startup, the content is created once
    Game->>PR: new PrototypeRegistry(types, skills, items)
    PR->>UTR: get("enemy.goblin")
    UTR-->>PR: goblinType
    PR->>SC: getAll(goblinType.getSkillIds())
    SC-->>PR: the shared Power Slash skill
    PR->>T: new Enemy(name, goblinType, 1, ai, skills)

    Note over Game,G2: level 1 starts
    Game->>PR: newEnemy("enemy.goblin", 1)
    PR->>T: copy()
    T-->>PR: goblin1, holding goblinType
    PR-->>Game: goblin1
    Game->>PR: newEnemy("enemy.goblin", 1)
    PR->>T: copy()
    T-->>PR: goblin2, holding goblinType
    PR-->>Game: goblin2

    Note over G1,G2: goblin1.getType() == goblin2.getType()
    Game->>G1: takeDamage(10)
    Note over G1,G2: only goblin1 loses HP
    G1->>UT: getAffinity(damageType)
    G2->>UT: getAffinity(damageType)
```

The test `shouldShareFlyweightsWhenEnemiesAreCloned` checks this with `assertSame`, for both the `UnitType` and the `Skill`.

### Alternatives and trade-offs

- **Rejected: every unit keeps its own copy of the data.** It is the simplest code, but every unit would carry its own stat maps and skill objects, and there would be no single place that says what a Goblin is.
- **Rejected: an enum of unit types.** Sharing would come for free, but all the content would sit in one very large enum, and a test could not register its own type.
- **Rejected: creating each object on first use.** With 17 unit types and 24 skills there is no startup time worth saving. Creating everything at the start also means a mistake in the content shows up immediately.
- **Cost: the shared objects must never change.** An effect inside a `Skill` may not remember anything about a particular battle, because every unit with that skill would see it.
- **Cost: the data is in two places.** To understand a unit you have to know which values belong to its kind (`UnitType`) and which to the unit itself (`Unit`).
- **The memory saving is small here.** A battle has only a few units. The bigger benefit for this game is that a balance change is made in exactly one place.

## 3. Prototype pattern

### Problem

Building a unit takes several steps. A hero needs a unit type, the item catalog, a skill tree, two starting skills in the Skills menu and a starting weapon. An enemy needs a unit type, its skills and an AI.

Units are needed in three places: when a level starts, when a hero joins as a reward and when a save is loaded. None of these should have to repeat those steps, and each only has an id such as `enemy.wolf`.

### Solution and roles

`PrototypeRegistry` builds one template for every hero, enemy and boss. A new unit is a copy of its template.

| Role | Class | Package |
|---|---|---|
| Prototype | `Unit`, with the abstract method `copy()` | `core` |
| ConcretePrototype | `Hero` (Member 2), `Enemy` | `hero`, `enemy` |
| PrototypeRegistry | `PrototypeRegistry` | `prototype` |
| Client | `Game` (new party and level enemies), `RewardTable` (new recruits), `GameProgress` (loading heroes) | `game`, `reward`, `save` |

- `newHero(id)` returns a copy of a hero template. `newEnemy(id, level)` copies an enemy template and then sets the level.
- The templates are never handed out, so a battle cannot damage them.

What a copy shares and what it gets for itself:

| Shared with the template | New for each copy |
|---|---|
| `UnitType` and `Skill` objects (flyweights) | HP, AP, state, statuses and buffs |
| The enemy's AI and skill list | A hero's skill tree and Skills menu |
| A hero's weapon and equipment objects, which never change | A hero's equipment slots, XP and skill points (values copied) |

### Sequence diagram: Game creates the enemies of a level

```mermaid
sequenceDiagram
    participant G as Game
    participant L as LevelCatalog
    participant PR as PrototypeRegistry
    participant T as template (Enemy)
    participant E as new enemy (Enemy)

    Note over G: playLevel(n)
    G->>L: get(n)
    L-->>G: LevelDefinition (enemyIds, enemyLevel)
    loop each id in enemyIds
        G->>PR: newEnemy(id, level)
        PR->>PR: template(id)
        PR->>T: copy()
        T->>E: new Enemy(this)
        Note over E: same UnitType, AI and skills, fresh HP, AP, statuses and buffs
        T-->>PR: enemy
        PR->>E: setLevel(level)
        E->>E: refreshStats()
        PR-->>G: enemy
    end
    Note over G: then Battle.run(party, enemies, inventory)
```

### Alternatives and trade-offs

- **Rejected: a factory method for each kind** (`createKnight()`, `createGoblin()` and so on). With 17 kinds that is a lot of similar code, and a caller that only has an id would need a `switch`.
- **Rejected: calling the constructors where the units are needed.** `Game`, `RewardTable` and `GameProgress` would each have to know how a hero is put together.
- **Rejected: `Object.clone()`.** It makes a shallow copy, so two units would share the same status list and buff map. A copy constructor says exactly what is shared.
- **Rejected: a deep copy through serialization.** It would also duplicate the flyweights, and `Skill` is not serializable.
- **Cost: the copy constructors must be kept up to date.** A new field in `Hero` or `Enemy` that is not copied there is silently lost.
- **Cost: deciding between shared and copied takes care.** A hero's skill tree must be copied, or unlocking a skill on one hero would unlock it on the template. `shouldKeepSkillTreeSeparateWhenOneHeroProgresses` checks this.

## 4. Memento pattern

### Problem

The game has to save the player's progress to a file, load it again, and go back to the last checkpoint after a defeat. The code that stores the save should not need to know how heroes, items or skills work inside.

### Solution and roles

| Role | Class | Package |
|---|---|---|
| Originator | `GameProgress`: `createSave()` and `restore(save, prototypes, items)` | `save` |
| Memento | `GameSave`, which holds one `HeroSnapshot` per hero | `save`, `core` |
| Caretaker | `SaveManager`: `write(save)`, `read()`, `hasSave()` | `save` |

- **What is saved:** the level number, the heroes, the ids of the owned gear and the item counts. A `HeroSnapshot` holds the hero's template id, level, XP, skill points, weapon, equipment, unlocked skills and Skills menu.
- **What is not saved:** HP, AP, statuses and buffs. They only matter inside a battle.
- `GameSave` has no setters, copies its collections and has a package-private constructor.
- Only ids and numbers are saved. To restore, `GameProgress` asks `PrototypeRegistry` for a fresh hero and lets it apply its snapshot (`Hero.snapshot()` and `Hero.restore()` are Member 2's code).
- `restore` builds all the new objects before it replaces anything, so a bad save leaves the current progress as it was.
- **A crash while saving does not destroy the old save.** `SaveManager` writes to `saves/save.dat.tmp` first and then moves it over `saves/save.dat`.
- `Game` is also a caretaker: it keeps the checkpoint for a retry in memory. This works on level 1 too, before any file exists.

### Sequence diagram: auto-save after a cleared level, then Continue

```mermaid
sequenceDiagram
    participant G as Game
    participant GP as GameProgress
    participant H as Hero
    participant GS as GameSave
    participant SM as SaveManager
    participant F as File system
    participant PR as PrototypeRegistry
    participant Bus as EventBus

    Note over G: level cleared
    G->>Bus: publish LEVEL_CLEARED
    Note over G: rewards, next level, heroes rebuilt with full HP
    G->>GP: createSave()
    loop each hero in the roster
        GP->>H: snapshot()
        H-->>GP: HeroSnapshot
    end
    GP->>GS: new GameSave(level, snapshots, itemIds, inventory)
    GP-->>G: save
    G->>SM: write(save)
    SM->>F: write the save to saves/save.dat.tmp
    SM->>F: move save.dat.tmp over saves/save.dat
    G->>Bus: publish GAME_SAVED

    Note over G: later, the player chooses Continue
    G->>SM: read()
    SM->>F: read saves/save.dat
    F-->>SM: bytes
    SM-->>G: save
    G->>GP: restore(save, prototypes, items)
    loop each HeroSnapshot
        GP->>PR: newHero(templateId)
        PR-->>GP: fresh hero
        GP->>H: restore(snapshot)
    end
    Note over G: the campaign goes on at the saved level
```

### Alternatives and trade-offs

- **Rejected: serializing `GameProgress` itself.** It would try to write the whole object graph, including skills and effects that are not serializable, and the file would depend on how the live classes are built.
- **Rejected: letting `SaveManager` read the heroes' fields and write them itself.** Every new hero field would change the file code, and the heroes would need getters and setters only for saving.
- **Rejected: a text format such as JSON.** It would be readable, but it needs a library or my own parser.
- **Rejected: a history of many saves.** The game only ever goes back to the last checkpoint.
- **Cost: Java serialization is fragile.** The file is binary, and changing the saved classes can make old saves unreadable. In that case the player gets a message instead of a crash.
- **Cost: the memento is not completely closed.** `GameSave` has public getters, and the lists inside the `HeroSnapshot` record are not copied. This is safe because `Hero.snapshot()` creates new lists every time.
- **Cost: content ids must stay the same.** A save refers to heroes, items and skills by id, so renaming an id breaks old saves.

## 5. Strategy pattern: enemy AI

This is the third use of Strategy in the project, after the skill effects and the turn order (both in Member 1's part).

### Problem

A Goblin, a Wolf and a boss should not fight the same way, but `Enemy` and `Battle` should not contain the rules for each of them.

### Solution and roles

The Strategy is `EnemyAI`, with one method, `chooseAction(self, ctx)`, which returns a `BattleAction`. The context is `Enemy`: its `decideAction` just passes the turn to its AI.

| Strategy | How it decides | Used by |
|---|---|---|
| `RandomAI` | Picks at random between a normal attack and every skill it can use, then picks a random target. | Goblin, Skeleton, Fire Imp, Frost Wraith, Storm Elemental |
| `AggressiveAI` | Goes for the living hero with the lowest HP. Uses its most expensive affordable attack skill, or a normal attack if it has none. A group skill still hits every hero. | Wolf, Orc Brute, Dark Knight |
| `BossAI` | At 50% HP or more it uses its calm strategy (`RandomAI` by default). Below 50% it is enraged: it uses the most expensive skill it can afford, aimed at the weakest hero, and attacks normally to build AP when it can afford none. | All 4 bosses |

`AiMoves` is a package-private helper with the rules all three need, so they are written once:

- `livingOpponents` and `weakestOpponent`: who can be targeted
- `usableSkills`: skills the enemy can afford and that have a valid target
- `useSkill` and `attack`: build the command, with every target for a group skill and one picked target otherwise

### Alternatives and trade-offs

- **Rejected: a `switch` on the enemy kind inside `Enemy`.** Every new behaviour would change `Enemy`.
- **Rejected: a subclass for each behaviour** (`AggressiveEnemy`, `BossEnemy`). The behaviour would be fixed by the class, each subclass would need its own `copy()`, and a boss could not reuse the random behaviour for its calm phase. With Strategy, `BossAI` simply holds another `EnemyAI`.
- **Rejected: the State pattern for the boss phases.** With only two phases and one threshold, an `if` is easier to read.
- **Benefit: strategies are shared.** They keep no data about a particular enemy, so `PrototypeRegistry` creates one of each and the copies share them.
- **Cost: the AI is simple.** `BossAI` does not save AP for its strongest skill, and no strategy looks at weaknesses or statuses.
- **Cost: the enraged boss assumes its single-target skills are attacks.** That is true for every boss today. A boss with a single-ally skill such as Heal would need an extra rule.

## 6. Final sections

### 6.1 Pattern mapping table (Member 3's rows)

| Pattern | Problem it solves | Role | Class | Package |
|---|---|---|---|---|
| Flyweight | Many units need the same stats, affinities and skills, without a copy in every unit | Flyweight | `UnitType`, `Skill` | `core` |
| | | FlyweightFactory | `UnitTypeRegistry`, `SkillCatalog` | `data` |
| | | Client (extrinsic state) | `Unit` | `core` |
| Prototype | New units are needed from just an id, without repeating how they are built | Prototype | `Unit` (`copy()`) | `core` |
| | | ConcretePrototype | `Enemy` | `enemy` |
| | | ConcretePrototype | `Hero` (Member 2) | `hero` |
| | | PrototypeRegistry | `PrototypeRegistry` | `prototype` |
| | | Client | `Game`, `RewardTable`, `GameProgress` | `game`, `reward`, `save` |
| Memento | Save, load and retry, without the storing code knowing what is inside the progress | Originator | `GameProgress` | `save` |
| | | Memento | `GameSave` | `save` |
| | | Memento (one hero) | `HeroSnapshot` | `core` |
| | | Caretaker | `SaveManager` | `save` |
| Strategy (enemy AI) | Enemies fight in different ways, without those rules being in `Enemy` or `Battle` | Strategy | `EnemyAI` | `core` |
| | | ConcreteStrategy | `RandomAI`, `AggressiveAI`, `BossAI` | `ai` |
| | | Context | `Enemy` | `enemy` |

### 6.2 Published events

My code publishes four kinds of events on the `EventBus`. None of them has a source unit.

| Class | Event | When | Example message | Amount |
|---|---|---|---|---|
| `Game` | `BATTLE_STARTED` | A level starts, before the party is chosen | Level 4 of 16 - BOSS | level number |
| `Game` | `LEVEL_CLEARED` | The party wins a level | Level 4 cleared! | level number |
| `Game` | `GAME_SAVED` | The save file was written | Game saved. | current level |
| `RewardTable` | `ITEM_DROPPED` | A reward is given: an item drops or a hero joins | You found: Potion / Ranger joins your roster! | 1 |

- `BATTLE_STARTED` is published twice per fight: by `Game` as the level heading, and then by Member 1's `Battle` with "The battle begins!".
- If the file cannot be written, `GAME_SAVED` is not published. The player gets a warning instead.
- Member 2's `ConsoleView` prints all of these messages.

### 6.3 Tests

All 39 tests pass (run on 9 December 2026). To run only my tests (the quotes are needed in PowerShell):

```bash
mvn test "-Dtest=com/cse351/rpg/data/*Test,com/cse351/rpg/enemy/*Test,com/cse351/rpg/ai/*Test,com/cse351/rpg/prototype/*Test,com/cse351/rpg/level/*Test,com/cse351/rpg/reward/*Test,com/cse351/rpg/save/*Test,com/cse351/rpg/game/*Test"
```

| Package | Test class | Tests | What they check |
|---|---|---|---|
| `data` | `UnitTypeRegistryTest` | 4 | Same object for the same id, all content present, only existing skills used, bad ids rejected |
| | `SkillCatalogTest` | 3 | Same object for the same id, skill prerequisites stay inside the hero's tree, unknown ids rejected |
| `enemy` | `EnemyTest` | 3 | Attack power uses the right stat, buffs raise it, the enemy asks its AI |
| `ai` | `EnemyAITest` | 6 | Random moves are legal, the aggressive target, both boss phases |
| `prototype` | `PrototypeRegistryTest` | 5 | Flyweights are shared, copies are independent, templates stay unchanged, wrong ids rejected |
| `level` | `LevelCatalogTest` | 3 | Bosses every fourth level, only known ids, out-of-range levels rejected |
| `reward` | `RewardTableTest` | 3 | Consumables go to the inventory, gear is not given twice, recruits arrive trained |
| `save` | `SaveManagerTest` | 5 | Write and read back, a save does not change afterwards, overwriting, missing and corrupt files |
| | `GameProgressTest` | 3 | Starting and worn gear counts as owned, equipped gear survives a save |
| `game` | `GameTest` | 4 | Auto-save and Continue, the equipment screen from the camp, the skill tree from the camp, retry after a defeat |
| **Total** | 10 test classes | **39** | |

**Tests worth pointing out**
- `PrototypeRegistryTest.shouldShareFlyweightsWhenEnemiesAreCloned` shows Flyweight and Prototype together: two different enemies, one `UnitType` and one `Skill`.
- `SaveManagerTest.shouldKeepOldValuesWhenProgressChangesAfterSaving` shows that a memento does not change when the game goes on.
- `GameTest` plays the real game flow with a scripted player in place of the console, and saves to a temporary folder.

### 6.4 AI tool usage

| Tool | What I used it for |
|---|---|
| Claude (Anthropic), through Claude Code | Drafting the code and the tests for my packages. Running balance simulations with a simulated player to tune the numbers. Drafting this document. |

I reviewed everything the AI produced for this part and can explain all of the design and code in it.
