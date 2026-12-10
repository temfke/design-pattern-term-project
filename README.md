# Turn-based RPG: CSE351 Design Patterns term project

A single-player, turn-based role-playing game that runs in the terminal. It was built by Group 1 for CSE351 Design Patterns, project option 8 ("Single-Player Strategy or RPG Game").

The player leads a party of heroes through a 16-level campaign with a boss on every fourth level. Battles use action points (AP), four damage types with weaknesses and resistances, status effects, buffs and debuffs. Between levels the heroes gain XP, unlock skills in a skill tree, change their gear, and recruit new heroes. Progress is saved automatically.

The game uses **8 design patterns**: Strategy, State, Command, Decorator, Observer, Flyweight, Prototype and Memento.

## Contents

- [Requirements](#requirements)
- [Build, test and run](#build-test-and-run)
- [How to play](#how-to-play)
- [Game rules](#game-rules)
- [Design patterns](#design-patterns)
- [Project structure and ownership](#project-structure-and-ownership)
- [Tests](#tests)
- [Documentation](#documentation)
- [Team](#team)
- [AI tool usage](#ai-tool-usage)

## Requirements

- JDK 21
- Maven 3.9 or later
- JUnit 5 (Maven downloads it on the first build)

Check your versions with `java -version` and `mvn -version`.

## Build, test and run

Clone the repository and run these commands from the project root (the folder that contains `pom.xml`).

```bash
# Compile and run all unit tests
mvn test

# Build the jar (target/rpg-term-project-1.0-SNAPSHOT.jar)
mvn package

# Start the game
java -cp target/rpg-term-project-1.0-SNAPSHOT.jar com.cse351.rpg.Main
```

The entry point is `com.cse351.rpg.Main`. In IntelliJ IDEA you can also open the project as a Maven project and run `Main`.

The game saves to `saves/save.dat`, relative to the folder you start it from. Delete that file to start over. The `saves/` folder is in `.gitignore`.

## How to play

Every menu is numbered. Type the number of an option and press Enter.

1. **Main menu:** New game, Continue (shown only when a save exists) or Quit.
2. **Choose the party:** the game starts with the Knight, the Pyromancer and the Cleric. Once the roster has more than 3 heroes, you pick 3 of them before each level.
3. **Battle:** units act in Dexterity order. On a hero's turn choose:
   - **Attack:** physical damage to one enemy, and the hero gains 1 AP.
   - **Skills:** use one of the 3 skills in the hero's Skills menu, if the hero has enough AP.
   - **Items:** use a Potion or a Phoenix Feather from the shared inventory.

   The target, skill and item lists have a Back option that returns to this menu. Enemies choose their moves with their AI. The battle ends when one side is fully knocked out.
4. **After a win:** the rewards are handed out and the game saves. The camp menu then offers:
   - **Fight level N:** go to the next level.
   - **Skill tree:** spend skill points to unlock skills and choose the 3 skills in the Skills menu.
   - **Equipment:** change a hero's weapon and the 2 ring or talisman slots.
   - **Main menu:** stop playing. The game saves after every camp action, so nothing is lost.
5. **After a loss:** retry the level from the save, or go back to the main menu.

## Game rules

| Rule | Details |
|---|---|
| Stats | Strength, Dexterity, Intelligence, Vitality and Defense. Max HP = Vitality x 10. Stats grow with level: base + growth x (level - 1). |
| Turn order | Every living unit acts once per round, highest Dexterity first. Heroes win ties. |
| AP | Every unit starts a battle with 3 AP, and the maximum is 9. A normal attack gives +1 AP, and skills cost AP. Some skills give AP back when the target is marked, burning, frozen or knocked out. |
| Damage | max(1, power - Defense x 0.5) x affinity, then the target's status effects apply. |
| Damage types | Physical, Fire, Ice and Electric. Each unit type is weak (x1.5 damage taken), normal (x1.0) or resistant (x0.5) to each type. |
| Status effects | **Shield** cuts damage taken by a percentage. **Mark** raises the damage of the next hit, then it is used up. **Burn** deals 5% of max HP as fire damage per stack at the start of each turn, up to 3 stacks. **Freeze** makes the unit skip its turns. |
| Buffs and debuffs | Each lasts a number of turns. Powerful: Strength and Intelligence x1.3. Powerless: Strength and Intelligence x0.7. Defenceless: Defense x0.5. |
| Items | A shared inventory. A Potion heals an ally for half of their max HP, and a Phoenix Feather revives a knocked-out ally with half HP. The party starts with 3 Potions and 1 Phoenix Feather. |
| XP and levels | Each knocked-out enemy gives XP to every party hero still standing. A level needs 100 x level x level XP, and the maximum level is 30. Each level up gives 1 skill point. |
| Skill tree | Each hero has 4 skills. The first 2 start unlocked. Unlocking a skill costs 1 or 2 skill points and may require other skills first. |
| Equipment | One weapon whose damage scales with the hero's stats by grade (S, A, B, C, D), plus 2 slots for rings or talismans. |
| Campaign | 16 levels, with bosses on levels 4, 8, 12 and 16. The Ranger joins after level 2 and the Paladin after level 8. Every level can also drop a weapon, a ring, a talisman or a consumable. |
| Saving | Auto-save after every cleared level and every camp action. After a defeat the player retries the level from the save. |

**Heroes:** Knight, Pyromancer, Cleric, Ranger and Paladin.

**Enemies:** Goblin, Wolf, Skeleton, Fire Imp, Frost Wraith, Storm Elemental, Orc Brute and Dark Knight.

**Bosses:** Goblin Warlord (level 4), Frost Tyrant (level 8), Storm Colossus (level 12) and Abyss Lord (level 16).

## Design patterns

| Pattern | Problem it solves | Roles and classes | Owner |
|---|---|---|---|
| **Strategy** | Skills, items, turn order and enemy behaviour must be swappable without changing the battle code. A new skill should be data, not a new class. | Strategy: `Effect`. ConcreteStrategy: `DamageEffect`, `HealEffect`, `ReviveEffect`, `ApplyBuffEffect`, `ApplyStatusEffect`, `FreezeEffect`, `GainApEffect`. Context: `Skill`, `Item`.<br>Strategy: `TurnOrderStrategy`. ConcreteStrategy: `DexterityTurnOrder`. Context: `Battle`.<br>Strategy: `EnemyAI`. ConcreteStrategy: `RandomAI`, `AggressiveAI`, `BossAI`. Context: `Enemy`. | Member 1 (enemy AI: Member 3) |
| **State** | Whether a unit can act depends on its condition (normal, frozen, knocked out). Without the pattern, `if` checks would be spread across the battle code. | State: `UnitState`. ConcreteState: `NormalState`, `FrozenState`, `KnockedOutState`. Context: `Unit`. | Member 1 |
| **Command** | The player menu and the enemy AI must produce actions that the battle runs in the same way. | Command: `BattleAction`. ConcreteCommand: `AttackAction`, `UseSkillAction`, `UseItemAction`. Invoker: `Battle`. Client: `ConsoleInput` (player), `AiMoves` (enemies). Receiver: `Unit`, `Skill`, `Item`, `Inventory`. | Member 2 |
| **Decorator** | Equipment and buffs change stats in layers that can be added and removed at runtime. | Component: `StatSource`. ConcreteComponent: `BaseStats`. Decorator: `StatDecorator`. ConcreteDecorator: `EquipmentDecorator`, `BuffDecorator`. Client: `Hero`, which builds the chain. | Member 2 |
| **Observer** | Game logic must not print. The screen and the XP system react to events without being called directly. | Subject: `EventBus`. Observer: `GameEventListener`. ConcreteObserver: `ConsoleView`, `ExperienceSystem`. Event: `GameEvent`, `EventType`. | Member 2 |
| **Flyweight** | Many units share the same base data and skills. Copying that data into every unit would waste memory. | Flyweight: `UnitType`, `Skill`. FlyweightFactory: `UnitTypeRegistry`, `SkillCatalog`. Client: `Unit`, which keeps the extrinsic state (level, HP, AP, statuses). | Member 3 |
| **Prototype** | New heroes and enemies are created from configured templates without knowing how to build them. | Prototype: `Unit` (`copy()`). ConcretePrototype: `Hero`, `Enemy`. Registry: `PrototypeRegistry`. Client: `Game`, `RewardTable`, `GameProgress`. | Member 3 |
| **Memento** | Progress must be saved and restored (auto-save, Continue, Retry) without exposing the internals of the game state. | Originator: `GameProgress`. Memento: `GameSave` (with `HeroSnapshot`). Caretaker: `SaveManager`. | Member 3 |

The reasons for each choice, the alternatives that were considered and the trade-offs are in the design document (see [Documentation](#documentation)).

## Project structure and ownership

Each member owns and builds their own packages. The shared `core` package holds the interfaces, enums, records and the few shared classes that everyone codes against, and all three members agree on changes to it.

```
src/main/java/com/cse351/rpg/
├── Main.java        creates Game and calls start()
├── core/            shared contracts (everyone)
├── combat/          Member 1: battle loop, turn order, damage
├── effect/          Member 1: the 7 skill and item effects
├── status/          Member 1: Shield, Mark, Burn
├── state/           Member 1: Normal, Frozen, Knocked out
├── action/          Member 2: battle commands
├── hero/            Member 2: Hero, XP, skill tree, Skills menu
├── item/            Member 2: weapons, equipment, item catalog
├── stats/           Member 2: stat decorators
├── ui/              Member 2: console input, view and screens
├── data/            Member 3: unit types, skills, item content
├── enemy/           Member 3: Enemy
├── ai/              Member 3: enemy AI strategies
├── prototype/       Member 3: hero and enemy templates
├── level/           Member 3: the 16 levels
├── reward/          Member 3: drops and recruits
├── save/            Member 3: save and load
└── game/            Member 3: menus and game flow
src/test/java/com/cse351/rpg/   tests, in the same packages
design/                          UML design and diagrams
```

## Tests

`mvn test` runs **216 JUnit 5 tests**, and all of them pass.

| Owner | Packages | Tests |
|---|---|---|
| Member 1 | combat, effect, status, state | 120 |
| Member 2 | action, hero, item, stats, ui | 57 |
| Member 3 | data, enemy, ai, prototype, level, reward, save, game | 39 |

## Documentation

- [`design/design-document.pdf`](design/design-document.pdf): the design document. It has the overview, the pattern mapping table, the class diagrams, the 8 patterns with their trade-offs and sequence diagrams, and the AI tool usage.
- [`design/rpg-uml-design.pdf`](design/rpg-uml-design.pdf): the class design, with the rules table, the ownership table, the full class diagram and one page per pattern.
- [`design/diagrams/`](design/diagrams/): the same diagrams as PNG images.
- [`design/RPG term project team roadmap and conventions.pdf`](design/RPG%20term%20project%20team%20roadmap%20and%20conventions.pdf): the team plan and the coding conventions.
- [`design/docs/member1-documentation.md`](design/docs/member1-documentation.md): Member 1, combat. Strategy and State, with trade-offs and sequence diagrams.
- [`design/docs/member2-documentation.md`](design/docs/member2-documentation.md): Member 2, heroes, actions and items. Command, Decorator and Observer.
- [`design/docs/member3-documentation.md`](design/docs/member3-documentation.md): Member 3, world and progress. Flyweight, Prototype, Memento and the enemy AI.
- [Video presentation](https://www.youtube.com/watch?v=jfRS6T4DGjc) (YouTube, unlisted): the problem, the patterns and why they were chosen, a live demo, and each member presenting their own part.

## Team

Group 1, CSE351 Design Patterns.

| Member | Part | Patterns |
|---|---|---|
| Mert Özelsancak (Member 1) | Combat: battle loop, turn order, damage, effects, statuses and unit states | Strategy, State |
| Demir Kağan Kavdır (Member 2) | Heroes, actions and items: commands, hero progression, equipment, stat decorators, console UI | Command, Decorator, Observer |
| Sinan Duman (Member 3) | World and progress: game content, enemies and their AI, templates, levels, rewards, saving and game flow | Flyweight, Prototype, Memento |

## AI tool usage

As the course allows, AI tools were used as support. Every member reviewed the AI output for their own part and can explain all of the submitted design and code.

| Tool | Used for |
|---|---|
| Claude (Anthropic), Claude Code | Setting up the Maven project and the shared `core` contracts, drafting the design documents and UML diagrams, reviewing the merged code, and helping write some features, fixes and tests. |
