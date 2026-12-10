# Member 2 documentation: Heroes, actions and items (Command, Decorator and Observer)

**Member:** Demir Kağan Kavdır (Member 2), Group 1, CSE351 Design Patterns
**Packages:** `action`, `hero`, `item`, `stats`, `ui` (20 classes, 57 tests)
**Patterns:** Command (battle actions), Decorator (stats) and Observer (event listeners)
**Written:** 9 December 2026, for `main` at commit `6b23b8c`

This file covers:
- what Member 2 built and when
- how a hero grows: XP, skill points, the skill tree, the Skills menu, weapons and equipment
- why Command, Decorator and Observer were chosen, and what they cost
- the sequence diagrams
- Member 2's rows of the pattern mapping table

The class diagrams are in [`design/rpg-uml-design.pdf`](../rpg-uml-design.pdf). The PNG versions are [`03-decorator.png`](../diagrams/03-decorator.png), [`04-observer.png`](../diagrams/04-observer.png), [`05-command.png`](../diagrams/05-command.png) and [`09-hero-skills.png`](../diagrams/09-hero-skills.png).

## Contents

1. [What Member 2 built](#1-what-member-2-built)
2. [Timeline](#2-timeline)
3. [How hero progression works](#3-how-hero-progression-works)
4. [Command pattern](#4-command-pattern)
5. [Decorator pattern](#5-decorator-pattern)
6. [Observer pattern](#6-observer-pattern)
7. [Pattern mapping table (Member 2's rows)](#7-pattern-mapping-table-member-2s-rows)
8. [Events Member 2's code publishes](#8-events-member-2s-code-publishes)
9. [Tests](#9-tests)
10. [Changes made with the other members](#10-changes-made-with-the-other-members)
11. [AI tool usage](#11-ai-tool-usage)

## 1. What Member 2 built

| Package | Classes | What it does |
|---|---|---|
| `action` | `AttackAction`, `UseSkillAction`, `UseItemAction` | The three commands a unit can choose on its turn. `Battle` runs each one with `execute(ctx)`. |
| `hero` | `Hero`, `ExperienceSystem`, `LevelCurve`, `SkillTree`, `SkillLoadout` | The playable hero with XP, skill points, a skill tree, a 3-slot Skills menu, a weapon and two equipment slots. `ExperienceSystem` gives XP when enemies fall. |
| `item` | `Weapon`, `Equipment`, `ScalingGrade`, `ItemCatalog` | Weapons whose damage scales with stats, rings and talismans that add stat bonuses, and the catalog that finds any item by its id. |
| `stats` | `BaseStats`, `StatDecorator`, `EquipmentDecorator`, `BuffDecorator` | The Decorator chain that works out a unit's current stats from its base stats, its equipment and its buffs. |
| `ui` | `ConsoleInput`, `ConsoleView`, `SkillTreeScreen`, `EquipmentScreen` | Everything the player sees and types: the battle menu, the combat log, the skill tree screen and the equipment screen. |

The other members' code connects to these classes in five places:

- **Member 1's battle:** `Battle` is the Invoker of the Command pattern. It asks a unit for a `BattleAction` and calls `execute(ctx)`. The actions deal damage through Member 1's `BattleContext.dealDamage`, and skills apply Member 1's effects.
- **Member 1's buffs:** `ApplyBuffEffect` calls `Unit.applyBuff`. That rebuilds the stat chain, so a `BuffDecorator` is added.
- **Member 3's enemy AI:** `AiMoves` builds the same `AttackAction` and `UseSkillAction` commands that the player builds.
- **Member 3's game flow:** `Game` subscribes `ExperienceSystem` and `ConsoleView` to the `EventBus`, and opens `SkillTreeScreen` and `EquipmentScreen` from the camp menu between levels.
- **Member 3's Prototype and Memento:** `Hero.copy()` makes a new hero from a template, and `Hero.snapshot()` and `restore()` save and load a hero's progress.

`ConsoleView` is the only class that prints the combat log. The battle, effect and hero classes only publish events.

## 2. Timeline

| Date | Work | Commit and pull request |
|---|---|---|
| 28 Nov to 3 Dec | Agreed on the shared `core` contracts with the other members: `BattleAction`, `StatSource`, `EventBus`, `GameEventListener`, `GameEvent`, `PlayerInput` and the abstract `Unit`. | `1f367f7`, `e0c0b3b` (PR #2) |
| 6 Dec | First version of all five packages: the three commands, `Hero` with XP, skill points, the skill tree and the Skills menu, the items, the stat decorators, `ConsoleInput`, `ConsoleView` and `SkillTreeScreen`. | `5fb7bb6` (PR #8, merged on 8 Dec) |
| 8 Dec | `ExperienceSystem`: gives the XP of each knocked-out enemy to the living heroes and publishes `XP_GAINED` and `LEVEL_UP`. It replaced Member 3's temporary `StandInExperienceSystem`. | `75a2f8d` (PR #11) |
| 8 Dec | Gear getters on `Hero` (`getWeapon`, `getEquipment`, `EQUIPMENT_SLOTS`) and `EquipmentScreen`, so that dropped weapons, rings and talismans can be equipped. | `4461e0f` (PR #10) |
| 8 Dec | Tests for `stats`, `action` and `hero`. Added the `Pattern: Decorator, role: …` line to the four `stats` classes, and formatted `item` and `stats`. | `5e32fcb` (PR #12) |
| 8 Dec | `Weapon.computeDamage` adds every graded stat, not only Strength. Staves can now scale with Intelligence. | `eedebc2` (PR #13) |
| 8 Dec | Member 3 connected the new classes: `Game` uses `ExperienceSystem`, the camp menu has an Equipment entry, starting weapons count as owned, and staves got an Intelligence grade. | `9d28b53` (PR #14) |
| 8 Dec | D2, P2 and P3 from `project-status.md`, done by Member 1 in Member 2's classes: `UseItemAction` publishes `ITEM_USED`, `SkillTreeScreen` publishes `SKILL_UNLOCKED`, the Skills menu can empty a slot and shows slots by number, and `SkillTreeScreen` stops cleanly when the console input is closed. 15 tests added. | `912a8d6` |
| 9 Dec | The action names start with their verb, so the log reads "Knight attacks Goblin." (done by Member 1). | `01a3d1c` |
| 9 Dec | Wrote this document. | this file |

## 3. How hero progression works

**XP and levels** (`Hero.gainXp`, `LevelCurve`)
- `ExperienceSystem` gives every living hero in the party the full XP reward of each enemy that is knocked out. Heroes who are knocked out get nothing.
- Going from level L to L + 1 costs `100 × L × L` XP: 100 for level 2, 400 for level 3, 900 for level 4. The highest level is 30.
- Leftover XP is kept. A large reward can raise several levels at once, and `gainXp` returns how many.
- Each level gives **1 skill point**.
- The stats grow with the level: `UnitType.statsAt(level)` = base + growth × (level - 1). For example, the Knight starts with Strength 22 and gains 3 per level. Max HP is Vitality × 10.

**Skill tree** (`SkillTree`, `Hero.unlockSkill`)
- Each hero class has 4 skills. A skill has an unlock cost and may require other skills first. For example, the Knight's Sunder requires Slash.
- `SkillTree.canUnlock(id, points)` checks four things: the skill exists, it is still locked, the hero has enough points, and every required skill is unlocked. `Hero.unlockSkill` then spends the points.

**Skills menu** (`SkillLoadout`, `Hero.equipSkill`)
- In battle a hero can only use the skills in its **3 slots**, not every unlocked skill.
- Only an unlocked skill can go in a slot, and a skill can be in only one slot.
- A slot can be emptied. A skill moves to another slot by emptying its old slot first.
- `SkillTreeScreen` shows the tree, unlocks skills and changes the slots. It only reads input and prints, and the rules stay in `Hero` and `SkillTree`.

**Weapons** (`Weapon`, `ScalingGrade`)
- A hero's normal attack uses its weapon: `damage = baseDamage + Σ (stat × grade multiplier)` over every stat the weapon has a grade for.
- The grades are S 1.5, A 1.2, B 0.6, C 0.3 and D 0.1.
- Swords, bows and hammers scale with Strength, the staves with Intelligence, and the Oak Mace with both (B and B). Example: the Iron Sword has base 5 and Strength A, so a Knight with Strength 22 deals about 5 + 22 × 1.2 = 31 before Defense.
- Weapon damage reads the *decorated* stats, so a ring or a Powerful buff also raises the damage.
- Without a weapon, an attack uses plain Strength.

**Equipment** (`Equipment`, `EquipmentScreen`)
- A hero has a weapon and **2 slots** for rings and talismans. Each ring or talisman adds a fixed bonus to one stat, for example the Iron Ring adds +5 Defense and the Life Talisman adds +6 Vitality.
- Levels drop weapons and equipment. The ids of the items the player owns are kept in Member 3's `GameProgress.ownedItemIds`, one entry per copy.
- In the camp between levels, Equipment → hero opens `EquipmentScreen`. The title shows the hero's current STR, DEX, INT, VIT and DEF, so the effect of a change is visible right away.
- **One copy can be worn by one hero.** An item is offered only if the player owns more copies of it than the roster wears, not counting the slot being changed. Two heroes can't wear the same Dragon Blade, but a second copy of a War Hammer can be worn.
- The gear is saved through `HeroSnapshot`, so it is still equipped after Quit and Continue.

## 4. Command pattern

### Problem

On every turn, each unit does one of three things: attack, use a skill or use an item. Both the player (through the console menu) and the enemy AI choose these actions.

Without a pattern, `Battle` would have to know how each choice is carried out. It would need one code path for console choices and another for AI choices, plus a `switch` on "attack / skill / item" holding the AP and inventory rules. Every new kind of action would change the battle loop, and `Battle` could not log an action the same way whoever chose it.

### Solution and roles

Each choice is packed into an object that knows who acts, what it does and to whom. `Battle` only calls `execute(ctx)`.

| Role | Class | Package |
|---|---|---|
| Command | `BattleAction`: `getName()`, `getUser()`, `execute(ctx)` | `core` |
| ConcreteCommand | `AttackAction`, `UseSkillAction`, `UseItemAction` | `action` |
| Invoker | `Battle` (Member 1). It asks `unit.decideAction(ctx, input)`, publishes `ACTION_USED` with the name, then calls `execute(ctx)`. | `combat` |
| Client | `ConsoleInput` for the player, `AiMoves` for the enemies (Member 3). They create the commands. | `ui`, `ai` |
| Receiver | The acting `Unit` (AP, attack power) and the `BattleContext` (damage, inventory, event bus) | `core` |

What each command does in `execute(ctx)`:

- **`AttackAction`:** gets the user's physical attack power (the weapon's damage for a hero), deals it through `ctx.dealDamage`, and gives the user **+1 AP**. Attacking is how a unit earns AP for its skills.
- **`UseSkillAction`:** spends the skill's AP cost first, then calls `skill.use(user, targets, ctx)`. If the user can't pay, nothing happens. `Skill.use` never spends AP itself, so the cost lives in one place.
- **`UseItemAction`:** takes one copy of the item from the shared inventory, applies the item, and publishes `ITEM_USED` with the number left. If the item is not in the inventory, nothing happens.

The targets are chosen when the command is created. `ConsoleInput` asks the player from the skill's `TargetType`, and the AI picks them itself. So `execute` never asks anything.

### Sequence diagram: the player chooses Attack

```mermaid
sequenceDiagram
    participant B as Battle
    participant K as Knight (Hero)
    participant CI as ConsoleInput
    participant A as AttackAction
    participant W as Weapon (Iron Sword)
    participant C as SimpleBattleContext
    participant G as Goblin (Enemy)
    participant Bus as EventBus

    B->>K: decideAction(ctx, input)
    K->>CI: chooseAction(knight, ctx)
    CI->>CI: chooseOption("What will Knight do?") - player picks Attack
    CI->>CI: pickTargets(SINGLE_ENEMY) - player picks Goblin
    CI->>A: new AttackAction(knight, goblin)
    CI-->>K: AttackAction
    K-->>B: AttackAction
    B->>Bus: publish ACTION_USED, Knight attacks Goblin.
    B->>A: execute(ctx)
    A->>K: getAttackPower(PHYSICAL)
    K->>W: computeDamage(getStats())
    W-->>K: base 5 + STR x 1.2
    K-->>A: power
    A->>C: dealDamage(knight, goblin, PHYSICAL, power)
    C->>G: takeDamage(damage after defense, affinity and statuses)
    C->>Bus: publish DAMAGE_DEALT
    A->>K: gainAp(1)
    B->>B: knockOutFallen(ctx)
```

An enemy's turn looks the same from `execute` onwards. The only difference is that `Enemy.decideAction` asks its `EnemyAI`, and the AI builds the command through `AiMoves`. `Battle` can't tell the two apart.

### Alternatives and trade-offs

- **Rejected: a `switch` in `Battle` on the chosen action.** `Battle` would hold the AP rule for skills, the inventory rule for items and the +1 AP rule for attacks, mixed into the turn loop. With commands, each rule lives in its own class, and a new kind of action is a new class that `Battle` never has to know about.
- **Rejected: the input calls the unit directly**, for example `hero.attack(goblin)`. The action would happen inside the menu code, so `Battle` could not publish `ACTION_USED` before it, could not treat player and AI choices the same way, and could not test a turn without a console.
- **Rejected: a plain `Runnable` or lambda.** A command also has to give its name for the log and its user. With an interface the AI tests can check the name, and a test can check what an AI chose without running it.
- **Cost: more classes.** Three small classes plus the interface, where a `switch` would be one method.
- **Cost: the targets are fixed when the command is made.** This works because `Battle` runs each command right after it is chosen. If commands were ever queued (for example, everyone picks first and then all act), a target could be knocked out before its turn. Today `ctx.dealDamage` already skips knocked-out targets, so nothing breaks.
- **Cost: some checks happen twice.** `ConsoleInput` marks a skill the hero can't afford with "(not enough AP)" and refuses it, and `UseSkillAction` checks the AP again with `spendAp`. The second check is kept on purpose, because the AI also creates commands and `execute` must be safe whoever made the command.
- **Not used: undo and history.** The pattern is used here for one uniform way to run actions, not for undo. A command doesn't keep the state it would need to undo itself.

## 5. Decorator pattern

### Problem

A unit's current Strength is not a single number. It depends on:
- its base stats at its level (from its `UnitType`)
- up to two rings or talismans, each adding a bonus
- active buffs such as Powerful (×1.3 Strength and Intelligence), Powerless (×0.7) or Defenceless (×0.5 Defense), each lasting a few turns

These change during play: a ring is equipped in the camp, a buff starts and ends in battle. Two simpler designs have serious problems:
- **Change the stat fields directly** (add 5 when a ring is equipped, subtract 5 when it is removed, multiply by 1.3 when Powerful starts). Removing things in the right order is easy to get wrong, especially with multipliers. After a buff ends, the exact old value might not come back.
- **One big method with `if`s** that adds up every bonus. Each new kind of bonus would change it, and it can't be tested piece by piece.

### Solution and roles

Each source of a bonus is a wrapper around another `StatSource`. A request for a stat passes from the outermost wrapper inward, and each layer adds its own part on the way back out.

| Role | Class | Package |
|---|---|---|
| Component | `StatSource`: `get(StatType)` | `core` |
| ConcreteComponent | `BaseStats`: the raw values at the unit's level | `stats` |
| Decorator | `StatDecorator`: holds the wrapped `inner` source and passes every request through | `stats` |
| ConcreteDecorator | `EquipmentDecorator`: `inner.get(stat) + equipment.getBonus(stat)` | `stats` |
| ConcreteDecorator | `BuffDecorator`: `round(inner.get(stat) × multiplier)` if the buff affects the stat, otherwise unchanged | `stats` |
| Client | `Hero.buildStats()` builds the chain: `BaseStats`, then one `EquipmentDecorator` per equipped item, then one `BuffDecorator` per active buff. `Enemy.buildStats()` (Member 3) builds the same chain without equipment. | `hero`, `enemy` |

- **The chain is rebuilt whenever something changes.** `equipItem`, `equipWeapon`, `setLevel`, `applyBuff` and `tickBuffs` (when a buff runs out) all call `Unit.refreshStats()`, which calls `buildStats()`. The old chain is thrown away, so a removed ring or an expired buff simply isn't in the new one.
- **Everyone else just calls `getStats().get(stat)`:** max HP (Vitality × 10), the damage formula (Defense), the turn order (Dexterity) and weapon damage. None of them know how many layers there are.
- `refreshStats` keeps the damage already taken, so a Life Talisman raises max HP without healing the hero, and a living hero never drops to 0 HP because of a stat change.

### Sequence diagram: the Knight equips the Ember Ring while Powerful

The Knight is level 1 (base Strength 22) and has Powerful from War Cry. In the camp, the player puts the Ember Ring (+5 Strength) in slot 1. Then the Knight attacks.

```mermaid
sequenceDiagram
    participant ES as EquipmentScreen
    participant K as Knight (Hero)
    participant BS as BaseStats
    participant ED as EquipmentDecorator (Ember Ring)
    participant BD as BuffDecorator (Powerful)
    participant W as Weapon (Iron Sword)

    ES->>K: equipItem(0, emberRing)
    K->>K: refreshStats()
    K->>K: buildStats()
    K->>BS: new BaseStats(statsAt(level 1))
    K->>ED: new EquipmentDecorator(emberRing, baseStats)
    K->>BD: new BuffDecorator(POWERFUL, equipmentDecorator)
    Note over K: getStats() now returns the BuffDecorator, the outermost layer

    Note over K,W: later, the Knight attacks
    K->>W: computeDamage(stats)
    W->>BD: get(STRENGTH)
    BD->>ED: get(STRENGTH)
    ED->>BS: get(STRENGTH)
    BS-->>ED: 22
    ED-->>BD: 22 + 5 = 27
    BD-->>W: round(27 x 1.3) = 35
    W-->>K: 5 + 35 x 1.2 = 47
```

When Powerful runs out, `tickBuffs()` rebuilds the chain without the `BuffDecorator`, and Strength is 27 again. When the ring is removed, it goes back to 22.

### Alternatives and trade-offs

- **Rejected: change the stat fields directly.** See the problem above. Rebuilding from the list of equipment and buffs always gives the right value, and it can never "forget" to take a bonus off.
- **Rejected: a subclass for each combination** (`PowerfulKnight`, `KnightWithRing`, …). The number of classes grows with every combination of items and buffs. Decorators combine at run time.
- **Rejected: the weapon as a decorator.** A weapon doesn't change a stat. It turns stats into damage, so it is a separate `Weapon.computeDamage(StatSource)` that reads the finished chain.
- **Cost: the order of the layers matters.** Buffs wrap equipment, so Powerful also multiplies the ring's bonus: (22 + 5) × 1.3 = 35. With the opposite order it would be 22 × 1.3 + 5 = 34. The order is chosen in one place, `buildStats()`, and the class Javadoc states it.
- **Cost: rounding happens in every `BuffDecorator`.** With two buffs on the same stat, the result is rounded twice, so it can be one point off a single combined multiplier.
- **Cost: the whole chain is rebuilt on every change.** That is a few small objects (at most one `BaseStats`, two equipment layers and three buff layers), and it only happens when something changes, not on every `get`. Rebuilding is much simpler than finding and removing one layer from the middle of a chain.
- **Cost: harder to debug.** One `get(STRENGTH)` call goes through several objects. The `HeroStatsTest` and decorator tests pin each layer on its own.

## 6. Observer pattern

### Problem

Many things happen in a battle, and several parts of the game need to react to them:
- the console has to print the combat log
- heroes have to get XP when an enemy falls
- the camp and the save system report drops and saves

If `Battle` called the console and the XP code directly, Member 1's combat code would depend on Member 2's `ui` and `hero` packages. It couldn't be tested without a console, and every new reaction (a sound, a statistics screen) would change `Battle`. The roadmap also forbids `core` and `combat` from depending on `hero` or `ui`.

### Solution and roles

The publishers send a `GameEvent` to an `EventBus`, and the bus hands it to every subscribed listener. A publisher doesn't know who is listening.

| Role | Class | Package |
|---|---|---|
| Subject | `EventBus`: `subscribe`, `unsubscribe`, `publish` | `core` |
| Observer | `GameEventListener`: `onEvent(GameEvent)` | `core` |
| ConcreteObserver | `ConsoleView`: prints every event's message, and at the start of each turn also the HP and AP bars | `ui` |
| ConcreteObserver | `ExperienceSystem`: on `UNIT_KNOCKED_OUT` of an enemy, gives XP to each living hero and publishes `XP_GAINED` and `LEVEL_UP` | `hero` |
| Event data | `GameEvent(type, message, source, amount)` record, and `EventType` | `core` |
| Publishers | `Battle`, `SimpleBattleContext` and the effects (Member 1), `UseItemAction`, `SkillTreeScreen` and `ExperienceSystem` (Member 2), `Game` and `RewardTable` (Member 3) | several |

How `ExperienceSystem` works:
- `Game` creates it with the bus and subscribes it once. Before each battle, `Game` calls `setParty(party)`, so the system knows which heroes fought.
- An event counts as "an enemy fell" when its type is `UNIT_KNOCKED_OUT`, its source **is not a `Hero`**, and its amount (the XP reward that `Battle` puts there) is above 0. It doesn't check `instanceof Enemy`, because Member 2's code may not depend on Member 3's `enemy` package.
- **`Hero.gainXp` doesn't publish events.** It only adds XP and returns the number of levels gained, and `ExperienceSystem` publishes `XP_GAINED` and `LEVEL_UP`. The roadmap first said `gainXp` would publish them. That was changed because `Hero` has no `EventBus`, and giving every hero (and every prototype copy) a reference to the bus would tie the domain class to the event system.

### Sequence diagram: an enemy is knocked out

`ConsoleView` is subscribed first, when `Game` creates the bus. `ExperienceSystem` is subscribed second. In this example the Knight and the Cleric (both level 1) are standing, and the Goblin gives 100 XP.

```mermaid
sequenceDiagram
    participant B as Battle
    participant Bus as EventBus
    participant CV as ConsoleView
    participant XS as ExperienceSystem
    participant K as Knight (Hero)
    participant Cl as Cleric (Hero)

    B->>Bus: publish UNIT_KNOCKED_OUT, Goblin is knocked out!, amount 100
    Bus->>CV: onEvent(event)
    CV->>CV: print "Goblin is knocked out!"
    Bus->>XS: onEvent(event)
    XS->>XS: type is UNIT_KNOCKED_OUT, source is not a Hero, amount above 0
    loop each living hero in the party
        XS->>K: gainXp(100)
        K->>K: 100 XP reaches level 2, +1 skill point
        K-->>XS: 1 level gained
        XS->>Bus: publish XP_GAINED, Knight gains 100 XP.
        Bus->>CV: onEvent(event)
        CV->>CV: print "Knight gains 100 XP."
        Bus->>XS: onEvent(event), not a knock-out so ignored
        opt levels gained above 0
            XS->>Bus: publish LEVEL_UP, Knight reaches level 2!
            Bus->>CV: onEvent(event)
            CV->>CV: print "Knight reaches level 2!"
        end
        XS->>Cl: gainXp(100), same steps
    end
```

### Alternatives and trade-offs

- **Rejected: `Battle` calls the console and the XP code directly.** The combat package would depend on `ui` and `hero`, which breaks the package rules, and `Battle` couldn't be tested without printing. With the bus, Member 1's tests subscribe a plain list and check what was published.
- **Rejected: `Hero.gainXp` publishes the events.** `Hero` would need an `EventBus` field. That field would be copied by `Hero.copy()` (Prototype) and ignored by the save. Returning the number of levels keeps `Hero` free of the event system and easy to test.
- **Rejected: `java.util.Observable`.** It is deprecated since Java 9, and it forces publishers to extend a class.
- **Rejected: one listener interface per event type** (`onDamage`, `onKnockOut`, …). It is type-safe, but every listener would have to implement about 20 methods, and every new event would change every listener.
- **Cost: every listener gets every event.** Each listener filters by `event.type()` itself. `ExperienceSystem` ignores almost everything it receives.
- **Cost: the meaning of `amount` depends on the type.** It is damage for `DAMAGE_DEALT`, the XP reward for `UNIT_KNOCKED_OUT`, the number of levels for `LEVEL_UP`, and the number left for `ITEM_USED`. This is a loose contract that only the `GameEvent` Javadoc and the tests pin down.
- **Cost: the order depends on the subscription order, and events can nest.** `ExperienceSystem` publishes `XP_GAINED` while the bus is still delivering `UNIT_KNOCKED_OUT`. This works because `EventBus.publish` loops over a copy of the listener list, and because `ConsoleView` was subscribed first, so "Goblin is knocked out!" is printed before "Knight gains 100 XP.".
- **Cost: `setParty` must be called before each battle.** If `Game` forgot it, XP would go to the previous party. `GameTest` checks that XP is gained and saved after a won level.
- **Cost: harder to follow.** Reading `Battle` doesn't show who reacts to an event. The sequence diagram above and section 8 list the publishers and the listeners.

## 7. Pattern mapping table (Member 2's rows)

| Pattern | Problem it solves | Role | Class | Package |
|---|---|---|---|---|
| Command | Player and AI choices (attack, skill, item) are run the same way by `Battle`, without a `switch` in the battle loop and without `Battle` knowing who chose the action | Command | `BattleAction` | `core` |
| | | ConcreteCommand | `AttackAction`, `UseSkillAction`, `UseItemAction` | `action` |
| | | Invoker | `Battle` (Member 1) | `combat` |
| | | Client | `ConsoleInput` (player), `AiMoves` (enemy AI, Member 3) | `ui`, `ai` |
| | | Receiver | `Unit` (the user), `BattleContext` | `core` |
| Decorator | A unit's stats are base stats plus equipment bonuses plus timed buffs. Items and buffs are added and removed at run time without changing stat fields by hand | Component | `StatSource` | `core` |
| | | ConcreteComponent | `BaseStats` | `stats` |
| | | Decorator | `StatDecorator` | `stats` |
| | | ConcreteDecorator | `EquipmentDecorator`, `BuffDecorator` | `stats` |
| | | Client (builds the chain) | `Hero.buildStats()`, `Enemy.buildStats()` (Member 3) | `hero`, `enemy` |
| Observer | Combat, items and the camp report what happened without depending on the console or the XP code, so new reactions can be added without changing the publishers | Subject | `EventBus` | `core` |
| | | Observer | `GameEventListener` | `core` |
| | | ConcreteObserver | `ConsoleView`, `ExperienceSystem` | `ui`, `hero` |
| | | Event | `GameEvent`, `EventType` | `core` |
| | | Publishers | `Battle`, `SimpleBattleContext`, effects (Member 1), `UseItemAction`, `SkillTreeScreen`, `ExperienceSystem` (Member 2), `Game`, `RewardTable` (Member 3) | several |

Member 2's classes also take part in other members' patterns:
- **Strategy (Member 1):** `Skill` and `Item` hold Member 1's effects. `UseSkillAction` and `UseItemAction` are what call them in battle.
- **Prototype (Member 3):** `Hero.copy()` makes a new hero from a template. The copy gets its own skill tree and Skills menu, so unlocking a skill on one hero doesn't change the template.
- **Memento (Member 3):** `Hero.snapshot()` creates a `HeroSnapshot` (level, XP, skill points, weapon, equipment slots, unlocked skills, Skills menu slots), and `Hero.restore()` reads it back. HP, AP, statuses and buffs are not saved, because they only matter inside a battle.

## 8. Events Member 2's code publishes

| Class | Event | Example message | Amount |
|---|---|---|---|
| `ExperienceSystem` | `XP_GAINED` | Knight gains 100 XP. | XP gained |
| `ExperienceSystem` | `LEVEL_UP` | Knight reaches level 2! | levels gained |
| `UseItemAction` | `ITEM_USED` | Inventory: Potion x2 | copies left |
| `SkillTreeScreen` | `SKILL_UNLOCKED` | Knight unlocks Sunder. | unlock cost |

Member 2's listeners:
- **`ConsoleView`** listens to every event. It prints the message, and at `TURN_STARTED` it also prints the acting unit's HP and AP bars, for example `HP [#####-----] 25/50`.
- **`ExperienceSystem`** listens only to `UNIT_KNOCKED_OUT`.

## 9. Tests

All 57 tests pass. To run Member 2's tests only (the quotes are needed in PowerShell):

```bash
mvn test "-Dtest=com/cse351/rpg/action/*Test,com/cse351/rpg/hero/*Test,com/cse351/rpg/item/*Test,com/cse351/rpg/stats/*Test,com/cse351/rpg/ui/*Test"
```

| Package | Test class | Tests | What it checks |
|---|---|---|---|
| `action` | `AttackActionTest` | 2 | Physical damage is dealt, and the user gains 1 AP |
| | `UseSkillActionTest` | 2 | AP is spent before the skill is used, and nothing happens without enough AP |
| | `UseItemActionTest` | 4 | The item is consumed and applied, nothing happens without the item, and `ITEM_USED` carries the number left |
| `hero` | `HeroSkillTest` | 8 | Unlock cost and requirements, only unlocked skills can be equipped, one slot per skill, emptying and moving slots |
| | `ExperienceSystemTest` | 5 | XP for every living hero, none for knocked-out heroes, hero knock-outs and other events are ignored, and `LEVEL_UP` is published |
| | `HeroSnapshotTest` | 5 | Save and restore give the same progress, a copy has its own skill tree, and empty slots survive saving and copying |
| | `HeroXpTest` | 4 | Level up with a skill point, leftover XP, several levels at once, and XP of 0 or less is ignored |
| | `HeroStatsTest` | 2 | A removed item and an expired buff drop out of the stats |
| | `HeroGearTest` | 1 | `getWeapon` and `getEquipment` return what is equipped |
| `item` | `WeaponTest` | 3 | Strength scaling, every graded stat adds up (5 + 10 × 1.2 + 20 × 0.6 = 29), and no grades means base damage |
| `stats` | `BuffDecoratorTest` | 3 | Powerful multiplies Strength (20 → 26), leaves Defense alone, and Defenceless halves Defense |
| | `EquipmentDecoratorTest` | 2 | One bonus is added (10 + 5 = 15), and two items stack |
| | `BaseStatsTest` | 2 | A missing stat is 0, and the caller's map is copied |
| `ui` | `EquipmentScreenTest` | 7 | Equipping a weapon and a ring, emptying a slot, the "one copy per hero" rule with and without a second copy, and the stat rising in the title |
| | `SkillTreeScreenTest` | 7 | `SKILL_UNLOCKED` is published, slots are shown by number, a slot can be emptied, a skill already in a slot isn't offered again, a skill can be moved, and closed input stops cleanly |
| **Total** | 15 test classes | **57** | |

**How the tests are written**
- They follow the `should...When...` naming rule.
- `action` uses small fakes in its test folder (`FakeUnit` and `RecordingBattleContext`), so the commands are tested without a real battle.
- `hero` builds real heroes through the `TestHeroes` helper, with a `FakeUnit` as the enemy in `ExperienceSystemTest`.
- `EquipmentScreenTest` drives the screen with a scripted `PlayerInput` that picks options by their text, so no console is needed.

**Tests worth pointing out**
- `HeroStatsTest.shouldDropBuffWhenItExpires` shows the Decorator chain being rebuilt: after `tickBuffs()` the `BuffDecorator` is gone and Strength is back to its base.
- `ExperienceSystemTest.shouldIgnoreKnockOutWhenSourceIsHero` shows why the check is "not a `Hero`" and not "is an `Enemy`".
- `EquipmentScreenTest.shouldOfferItemWhenPlayerOwnsASecondCopy` pins the "one copy per hero" rule.
- `WeaponTest.shouldAddEveryGradedStatWhenComputingDamage` pins the weapon formula from the design.

## 10. Changes made with the other members

- **Shared contracts:** `BattleAction`, `StatSource`, `EventBus`, `GameEventListener`, `GameEvent` and `PlayerInput` live in `core`. They were agreed by all three members before coding started.
- **Fix plan:** `ExperienceSystem`, `EquipmentScreen` and the weapon change were the B2, B3 and D1 items of `project-status.md`, planned in `fix-plan-experience-and-equipment.md`. Member 2 wrote the classes (PR #10 to #13), and Member 3 connected them in `Game`, `GameProgress` and `ItemContent` (PR #14).
- **Changes by Member 1 in Member 2's classes:**
  - D2: `UseItemAction` publishes `ITEM_USED`, and `SkillTreeScreen` publishes `SKILL_UNLOCKED`.
  - P2: the Skills menu shows slots by number and can empty a slot, and saves and copies keep empty slots.
  - P3: `SkillTreeScreen` checks `hasNextLine()` and stops cleanly when the input is closed.
  - The action names start with their verb, so the log reads "Knight attacks Goblin." and "Wolf uses skill Bite.".

  Member 2 reviewed these changes, and they are covered by tests in Member 2's test folders.
- **Weapon grades:** Member 3 gave the staves an Intelligence grade and the Oak Mace a mixed grade in `ItemContent`, so the Pyromancer's damage now scales with Intelligence.

## 11. AI tool usage

| Tool | What Member 2 used it for |
|---|---|
| Claude (Anthropic), through Claude Code | Explaining the Command, Decorator and Observer patterns and how they fit the shared contracts. Helping write and review the `action`, `hero`, `item`, `stats` and `ui` code and its tests. Checking the merged code against the fix plan. Drafting this document. |

Member 2 reviewed everything the AI produced for this part and can explain all of the design and code in it.
