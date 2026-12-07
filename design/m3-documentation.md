# Member 3: World and Progress

Patterns: **Flyweight**, **Prototype**, **Memento**, plus the enemy AI **Strategy**.
Packages: `data`, `enemy`, `ai`, `prototype`, `level`, `reward`, `save`, `game`.

## 1. Pattern mapping table (Member 3 rows)

| Pattern | Role | Class or method | Problem it solves in the game |
|---|---|---|---|
| Flyweight | Flyweight | `core.UnitType`, `core.Skill` | Many units of one kind need the same stats, affinities and skills |
| Flyweight | FlyweightFactory | `data.UnitTypeRegistry`, `data.SkillCatalog` | One shared object per content id |
| Flyweight | Client (holds extrinsic state) | `core.Unit`, `enemy.Enemy` | Level, HP, AP, state, statuses and buffs differ per unit |
| Prototype | Prototype | `core.Unit.copy()` | A new unit without repeating its assembly |
| Prototype | ConcretePrototype | `enemy.Enemy.copy()`, `hero.Hero.copy()` (Member 2) | Each subclass knows how to copy itself |
| Prototype | PrototypeRegistry | `prototype.PrototypeRegistry` | Look templates up by id for levels, rewards and saves |
| Memento | Memento | `save.GameSave` (holds `core.HeroSnapshot`) | A frozen picture of progress |
| Memento | Originator | `save.GameProgress`, `hero.Hero` for its own part | Only the owner of the data reads and writes it |
| Memento | Caretaker | `save.SaveManager`, `game.Game` (retry checkpoint) | Stores the memento without looking inside |
| Strategy | Strategy | `core.EnemyAI` | Enemies need different behaviour |
| Strategy | ConcreteStrategy | `ai.RandomAI`, `ai.AggressiveAI`, `ai.BossAI` | Random, focus the weakest hero, two-phase boss |
| Strategy | Context | `enemy.Enemy` | The enemy delegates its turn to its strategy |

## 2. Flyweight

### Problem
A level can hold several goblins, and the campaign creates new ones every time. Their base stats,
growth, affinities and skills are identical. Only what happens to them in battle differs.

### Solution
The state is split in two:

- **Intrinsic (shared, immutable):** `UnitType` and `Skill`. All their fields are `final` and their
  collections are copied with `List.copyOf` and `Map.copyOf`.
- **Extrinsic (per unit):** level, HP, AP, state, statuses and buffs, kept in `Unit`.

`UnitTypeRegistry` and `SkillCatalog` create all content once at startup and always return the same
object for an id. Both reject a second registration of an id, so a shared object is never replaced.
The same `Skill` object serves a hero's skill tree and an enemy's skill list.

### Alternatives considered
- **Copy the data into every unit.** Simplest, but a balance change in one place would not reach
  units that already exist, and every unit would carry its own maps and effect lists.
- **An enum of unit types.** Sharing comes for free, but all content would sit in one large enum,
  and tests could not register their own types.
- **Lazy factory** (create on first request). Saves startup work we do not have: there are 17 unit
  types and about 25 skills. Eager creation also makes a bad content id fail immediately.

### Pros and costs
- Pros: one source of truth per kind; cheap units and copies; identity can be tested with
  `assertSame`.
- Costs: shared objects must stay immutable, so an effect may never keep per-battle data in a
  field. Readers have to know whether a value belongs to the kind or to the unit. At our size the
  memory saving is small; the main benefit is consistency.

```plantuml
@startuml flyweight-sequence
participant Game
participant "PrototypeRegistry" as Protos
participant "UnitTypeRegistry" as Types
participant "SkillCatalog" as Skills
participant "goblin1 : Enemy" as G1
participant "goblin2 : Enemy" as G2

== Startup: content is created once ==
Game -> Protos : new PrototypeRegistry(types, skills, items)
Protos -> Types : get("enemy.goblin")
Types --> Protos : goblinType
Protos -> Skills : getAll(goblinType.getSkillIds())
Skills --> Protos : [slash]

== Level start: two goblins ==
Game -> Protos : newEnemy("enemy.goblin", 1)
Protos --> Game : goblin1
Game -> Protos : newEnemy("enemy.goblin", 1)
Protos --> Game : goblin2
note over G1, G2
  Both reference the same goblinType and slash objects.
  Each has its own HP, AP, state, statuses and buffs.
end note
Game -> G1 : getType().statsAt(getLevel())
Game -> G2 : takeDamage(10)
note right of G2 : goblin1 is not affected
@enduml
```

## 3. Prototype

### Problem
Building a hero takes a unit type, an item catalog, a skill tree, starting skills, a loadout and a
weapon. Levels, recruiting and loading all need new units, and none of them should repeat that.

### Solution
`PrototypeRegistry` builds one template per hero and enemy kind. A new unit is
`template.copy()`; a new enemy is then given its level with `setLevel(level)`. `Unit(Unit other)`
gives the copy fresh HP, AP, state, statuses and buffs while sharing the `UnitType`. `Hero.copy()`
also creates its own skill tree and loadout around the same `Skill` objects. Templates are never
handed out, so nothing can damage them.

### Alternatives considered
- **A factory method per unit kind** (`createKnight()`, `createGoblin()`). Clear, but every new
  kind needs new code, and callers that only have an id (levels, saves) need a `switch`.
- **Abstract Factory** for families of units. We have no families that must be swapped together.
- **`Object.clone()`.** It makes a shallow copy by default, which would share the status list and
  buff map between units. A copy constructor states exactly what is shared.
- **Serialization deep copy.** It would duplicate the flyweights, and `Skill` is not serializable.

### Pros and costs
- Pros: adding a unit kind is one line of registration plus its content; one place decides how a
  unit is assembled; copies are independent where it matters.
- Costs: a new field in `Hero` or `Enemy` must be added to the copy constructor, or copies silently
  lose it. Deciding what is deep or shallow takes care (weapons and AI strategies are shared on
  purpose, because they hold no per-unit data).

```plantuml
@startuml prototype-sequence
participant Game
participant "PrototypeRegistry" as Protos
participant "template : Enemy" as Template
participant "enemy : Enemy" as Clone

Game -> Protos : newEnemy("enemy.orc_brute", 6)
Protos -> Protos : template("enemy.orc_brute")
Protos -> Template : copy()
create Clone
Template -> Clone : new Enemy(this)
note right of Clone
  Unit(other): same name and UnitType,
  full HP, START_AP, no state, statuses or buffs.
  Enemy: same AI and Skill objects.
end note
Template --> Protos : enemy
Protos -> Clone : setLevel(6)
Clone -> Clone : refreshStats()
Protos --> Game : enemy
@enduml
```

## 4. Memento

### Problem
The game auto-saves after every cleared level, and after a defeat the player retries from that
point, with the items spent and XP gained in the lost battle undone.

### Solution
- `GameProgress` (originator) puts the level number, one `HeroSnapshot` per hero, the owned gear
  and the inventory counts into a `GameSave`, and restores itself from one. Each `Hero` writes and
  reads its own snapshot.
- `GameSave` (memento) copies its collections, has no setters, and has a package-private
  constructor, so only the `save` package can create one.
- `SaveManager` (caretaker) writes it to `saves/save.dat` with Java serialization. It writes a
  temporary file first, so a crash mid-write keeps the old save.
- `Game` is a second caretaker: it keeps an in-memory checkpoint before each battle and restores it
  on defeat. This is the same state as the last auto-save, and it also exists on level 1, before
  any file has been written.

Only ids and numbers are saved. Heroes are rebuilt from their templates, then restored. The same
round trip is used after a victory, which is how heroes get full HP back and lose their statuses
and buffs.

### Alternatives considered
- **Serialize `GameProgress` itself.** It would write the whole object graph, including skills and
  effects that are not serializable, and tie the file to the internal class layout.
- **JSON or a text format.** Readable and easier to migrate, but needs a library or a hand-written
  parser.
- **Undo history of many mementos.** The rules only ever return to the last cleared level.

### Pros and costs
- Pros: the save format is separate from the live objects; the caretaker knows nothing about the
  content; retry and load share one code path.
- Costs: Java serialization produces a binary file that is fragile when classes change, and it
  should only read files the game wrote. `GameSave` has public getters, so it is not strictly
  opaque. `HeroSnapshot` is a record whose lists are not defensively copied, so we rely on
  `Hero.snapshot()` creating new lists each time. Content ids must stay stable.

```plantuml
@startuml memento-sequence
participant Game
participant "GameProgress\n(originator)" as Progress
participant "Hero" as Hero
participant "GameSave\n(memento)" as Save
participant "SaveManager\n(caretaker)" as Manager
participant "PrototypeRegistry" as Protos

== Auto-save after a victory ==
Game -> Progress : createSave()
loop every hero
  Progress -> Hero : snapshot()
  Hero --> Progress : HeroSnapshot
end
create Save
Progress -> Save : new GameSave(level, snapshots, ownedIds, counts)
Progress --> Game : save
Game -> Manager : write(save)
Manager -> Manager : serialize to temp file, then replace save.dat

== Continue from the main menu ==
Game -> Manager : read()
Manager --> Game : save
Game -> Progress : restore(save, protos, items)
loop every HeroSnapshot
  Progress -> Protos : newHero(templateId)
  Protos --> Progress : hero
  Progress -> Hero : restore(snapshot)
end
@enduml
```

## 5. Strategy: enemy AI

### Problem
Goblins, wolves and bosses should fight differently, without `Enemy` knowing how.

### Solution
`Enemy.decideAction()` passes the turn to its `EnemyAI`, which returns a `BattleAction`. `Battle`
runs it exactly like a player's command.

| Strategy | Behaviour | Used by |
|---|---|---|
| `RandomAI` | Random legal move and target | goblin, skeleton, fire imp, frost wraith, storm elemental |
| `AggressiveAI` | Lowest-HP hero, most expensive attack skill it can afford | wolf, orc brute, dark knight |
| `BossAI` | Calm strategy at 50% HP or more; below that, most expensive affordable skill | all bosses |

`BossAI` receives its calm behaviour as another `EnemyAI`, so a phase is composed from existing
strategies. Targeting rules shared by the three live in the package-private helper `AiMoves`.

### Alternatives considered
- **A `switch` on enemy type inside `Enemy`.** Every new behaviour would edit `Enemy`.
- **A subclass per behaviour.** Behaviour would be fixed by class, and `copy()` would be repeated.
- **State pattern for boss phases.** Worth it with several phases and transitions; with one
  threshold an `if` is easier to read.

### Pros and costs
- Pros: new behaviour is a new class; strategies are testable alone; they hold no per-enemy data,
  so enemies share them.
- Costs: more small classes; a strategy only sees what `BattleContext` offers. `BossAI` does not
  save AP for its biggest skill: it spends on the best one it can afford now.

## 6. Differences from `class-diagram.puml`

The diagram should be updated for these before submission:

- New classes: `data.ItemContent` (fills Member 2's empty `ItemCatalog`), `ai.AiMoves` (shared
  targeting) and `game.StandInExperienceSystem` (until `hero.ExperienceSystem` exists).
- `RewardTable` also holds the `PrototypeRegistry`, which it needs to recruit heroes.
- `GameProgress` has a few extra accessors (`getCurrentLevel`, `addHero`, `hasHero`,
  `addOwnedItem`, `ownsItem`, `getOwnedItemIds`).
- `BossAI` holds a calm `EnemyAI`.

## 7. Video script (Member 3, about 2.5 minutes)

**[0:00] Intro** *(show the package list)*
"My part is the world and the player's progress: all the content, the enemies and their AI, the
sixteen levels, rewards, saving and the main game loop. I will show how content is shared, how
units are copied, and how saving works."

**[0:20] Flyweight** *(show `UnitTypeRegistry` and `SkillCatalog`)*
"Two goblins have the same stats, weaknesses and skills. Instead of storing that twice, we split
the data. What a goblin *is* lives in one immutable UnitType object, and each skill is one immutable
Skill object. What *happens* to a goblin, its HP, AP and statuses, lives in the unit. The registry
and the catalog create everything once and always return the same object. Our test checks this with
assertSame."

**[0:55] Prototype** *(show `PrototypeRegistry.newEnemy`)*
"Building a hero takes many steps, so we do it once per kind and keep that as a template. A new unit
is a copy of the template. For an enemy we copy and then set the level. The copy has its own HP, AP,
statuses and skill tree, but it shares the UnitType and Skill objects. Levels, rewards and loading
all create units this way, using only an id."

**[1:25] Enemy AI** *(play a boss fight until it enrages)*
"Each enemy asks a strategy what to do. Goblins act randomly, wolves hunt the weakest hero, and a
boss changes behaviour below half health: watch it switch to its strongest skill."

**[1:45] Memento** *(clear a level, quit, choose Continue)*
"After every cleared level, GameProgress creates a GameSave: the level, a snapshot of each hero,
and the items. SaveManager writes it to a file without looking inside. When I quit and choose
Continue, the heroes are rebuilt from their templates and restored from their snapshots. If the
party is defeated, we restore the checkpoint, so the potions used in the lost fight come back."

**[2:20] Close**
"So Flyweight shares what never changes, Prototype creates what does, and Memento remembers it."

## 8. AI usage note (for the group's AI statement)

Claude (Claude Code): drafted the implementation and tests of the Member 3 packages, tuned balance
values with a simulated player, and drafted this document. Update this note to match how the team
reviewed and changed the work.
