# Member 1 documentation: Combat (Strategy and State)

**Member:** Mert Özelsancak (Member 1), Group 1, CSE351 Design Patterns
**Packages:** `combat`, `effect`, `status`, `state` (20 classes, 120 tests)
**Patterns:** Strategy (skill and item effects, turn order) and State (unit states)
**Written:** 9 December 2026, for `main` at commit `01a3d1c`

This file covers:
- what Member 1 built and when
- how the battle works
- why Strategy and State were chosen, and what they cost
- the sequence diagrams
- Member 1's rows of the pattern mapping table

The class diagrams are in [`design/rpg-uml-design.pdf`](../rpg-uml-design.pdf). The PNG versions are [`01-strategy.png`](../diagrams/01-strategy.png) and [`02-state.png`](../diagrams/02-state.png).

## Contents

1. [What Member 1 built](#1-what-member-1-built)
2. [Timeline](#2-timeline)
3. [How a battle runs](#3-how-a-battle-runs)
4. [Strategy pattern](#4-strategy-pattern)
5. [State pattern](#5-state-pattern)
6. [Statuses: Shield, Mark and Burn](#6-statuses-shield-mark-and-burn)
7. [Pattern mapping table (Member 1's rows)](#7-pattern-mapping-table-member-1s-rows)
8. [Events the combat code publishes](#8-events-the-combat-code-publishes)
9. [Combat log clean-up](#9-combat-log-clean-up)
10. [Tests](#10-tests)
11. [Work outside the combat packages](#11-work-outside-the-combat-packages)
12. [AI tool usage](#12-ai-tool-usage)

## 1. What Member 1 built

| Package | Classes | What it does |
|---|---|---|
| `combat` | `Battle`, `BattleResult`, `SimpleBattleContext`, `DamageCalculator`, `DexterityTurnOrder` | Runs a battle round by round. Holds the two sides, the shared inventory and the event bus. Works out damage and decides the turn order. |
| `effect` | `DamageEffect`, `HealEffect`, `ReviveEffect`, `ApplyStatusEffect`, `FreezeEffect`, `ApplyBuffEffect`, `GainApEffect`, `ApCondition` | The 7 effects that every skill and item is made of, plus the conditions for refunding AP. |
| `status` | `StatusFactory`, `ShieldStatus`, `MarkStatus`, `BurnStatus` | Timed statuses that change the damage a unit takes, or hurt it at the start of its turn. |
| `state` | `NormalState`, `FrozenState`, `KnockedOutState` | Decide whether a unit can act this turn. |

The other members' code connects to these classes in four places:

- **Member 2's actions:** `AttackAction` and `UseSkillAction` call `ctx.dealDamage` and `Skill.use`, and `Battle` executes the actions. `Battle` is the Invoker of the Command pattern.
- **Member 3's content:** `SkillCatalog` builds every skill, and `ItemContent` every consumable item, out of Member 1's effects.
- **Member 2's listeners:** `ConsoleView` prints the events the combat code publishes. `ExperienceSystem` gives XP from the `UNIT_KNOCKED_OUT` events.
- **Member 3's game flow:** `Game` starts each fight with `new Battle(input, eventBus).run(party, enemies, inventory)`.

No class in Member 1's packages prints anything. Everything goes through the `EventBus`.

## 2. Timeline

| Date | Work | Commit and pull request |
|---|---|---|
| 27 and 28 Nov | Created the repository, the Maven project, the folder structure and the shared `core` contracts. All three members agreed on the contracts. | `380cb20`, `1f367f7` (PR #1, #2) |
| 29 and 30 Nov | First combat drafts for design draft 2: a timeline turn order and basic attack actions. They were replaced when the design moved to draft 3. | not merged |
| 3 Dec | Updated the shared contracts for draft 3 and matched the package folders to the new layout. | `e0c0b3b`, `d37eb0d` |
| 4 Dec | `combat` package: `Battle`, `SimpleBattleContext`, `DamageCalculator`, `DexterityTurnOrder` and `BattleResult`, with tests. | `d26b40d` (PR #3) |
| 4 Dec | `state` package: `NormalState`, `FrozenState` and `KnockedOutState`, with tests. | `4064253` (PR #4) |
| 4 Dec | `status` package: `ShieldStatus`, `MarkStatus`, `BurnStatus` and `StatusFactory`, with tests. | `04f3ecf` (PR #5) |
| 4 Dec | Changed Mark: it no longer stacks, and the next hit uses it up. Added `MarkedTargetTest`. | `450edaf` (PR #5) |
| 5 Dec | Made the `DamageCalculator` comments clearer. | `d17eb5d` (PR #6) |
| 5 Dec | `effect` package: the 7 effects and `ApCondition`, with 56 tests. | `598028e` (PR #9) |
| 8 Dec | Merged pull requests #7 (Member 3), #8 (Member 2) and #9 into `main`, then reviewed the merged code against the roadmap and the UML design. | merges `376c00a`, `ec1a18d`, `8fd6f8b` |
| 8 Dec | Made `Main` start the game, and removed the extra "Use" from the action names in the combat log. Added the battle test with a frozen, a burning and a knocked-out unit in the same round. Wrote `project-status.md` and `fix-plan-experience-and-equipment.md`. | `59037f3` |
| 9 Dec | Put the verb in each action name and cleaned up the combat log messages (section 9). Finished `README.md`, and updated the UML design PDF and the PNG diagrams to match the code. | `01a3d1c` |
| 9 Dec | Played 10 levels with a test script to check the combat log, and wrote this document. | this file |

## 3. How a battle runs

`Battle.run(party, enemies, inventory)` fights until one side is knocked out, then returns `BattleResult.WON` or `LOST`.

**At the start**
- Every unit is put in `NormalState`, or in `KnockedOutState` if it starts at 0 HP.
- Every unit's AP is reset to `START_AP` (3). AP never goes above `MAX_AP` (9).
- `Unit.state` is null until this point, because `core` cannot depend on `NormalState`.

**Each round**

The living units are sorted by the `TurnOrderStrategy`, and each one takes a turn:

1. Publish `TURN_STARTED`: "It is Knight's turn." or "Goblin is frozen and skips the turn.".
2. Run `onTurnStart` on each of the unit's statuses. Burn deals its damage here, and Shield counts down.
3. Knock out every unit that is now at 0 HP.
4. If the state allows it, ask the unit for a `BattleAction`:
   - A hero asks the `PlayerInput`.
   - An enemy asks its `EnemyAI`.

   Then publish `ACTION_USED` ("Knight attacks Goblin."), execute the action, and knock out the fallen.
5. Stop at once if one side is fully knocked out.
6. End the turn:
   - Count the buffs down. Publish `BUFF_EXPIRED` for each buff that ran out.
   - Call `state.onTurnEnd`. This is where a freeze counts down.
   - Remove expired statuses and publish `STATUS_EXPIRED`.
   - Knock out the fallen again.

**Knock-out**
- The unit goes to `KnockedOutState` and loses its statuses.
- `Battle` publishes `UNIT_KNOCKED_OUT`. For an enemy, the event's amount is its XP reward, which `ExperienceSystem` uses.

**The end**
- The party wins only if a hero is still standing: `BATTLE_WON` ("Victory!").
- Otherwise the result is `BATTLE_LOST` ("The party has fallen.").

**Damage formula** (`DamageCalculator`)

```
afterDefense = max(1, power - target DEF x 0.5)
damage       = round(afterDefense x target affinity multiplier for the damage type)
damage       = each active status's modifyIncomingDamage(damage), in order (Mark raises it, Shield lowers it)
result       = max(0, damage); a power of 0 or less does no damage
```

`SimpleBattleContext.dealDamage` is the only place that runs the formula. It skips knocked-out targets, takes the HP off and publishes `DAMAGE_DEALT`. Attacks and every damage effect go through it, so the rules are the same everywhere.

**Turn order** (`DexterityTurnOrder`): highest Dexterity first. On a tie, heroes go before enemies, then units are sorted by name.

## 4. Strategy pattern

### Problem

The game has 24 skills and several items. Each one does a mix of the same few things:
- deal damage
- heal
- revive
- freeze
- add a status
- add a buff
- refund AP

Two simpler designs have serious problems:
- **One class per skill:** dozens of nearly identical classes.
- **A big `switch` in `Battle`:** every new skill would change the battle code.

The turn order should also be replaceable without touching the battle loop.

### Solution and roles

**Effects.** The Strategy is `Effect`, with one method, `apply(user, target, ctx)`. There are 7 concrete strategies. The contexts are `Skill`, which holds a list of effects, and `Item`, which holds one effect:

- **A skill is a list of effects.** `Skill.use` applies every effect, in order, to each target.
- **An item has one effect.** `Item.use` applies it.
- **A new skill is data, not a new class.** Member 3's `SkillCatalog` builds every skill from Member 1's effects:
  - Frost Bolt (Ranger): `hit(ICE, LIGHT_HIT)` + `new FreezeEffect(FREEZE_TURNS)`
  - Piercing Arrow (Ranger): `new GainApEffect(SMALL_REFUND, TARGET_MARKED)` + `hit(PHYSICAL, SOLID_HIT)`
  - Potion: `new HealEffect(POTION_HEAL)`
  - Phoenix Feather: `new ReviveEffect(FEATHER_REVIVE)`

**Turn order.** The Strategy is `TurnOrderStrategy`, with one method, `order(units)`. The concrete strategy is `DexterityTurnOrder` and the context is `Battle`. `Battle` has a second constructor that takes any `TurnOrderStrategy`, so a test or a new rule can swap the order without changing the loop.

| Effect | What it does | Rules |
|---|---|---|
| `DamageEffect(type, multiplier)` | Hits for the user's attack power of that type x the multiplier | Goes through `ctx.dealDamage`. A knocked-out target takes no damage. |
| `HealEffect(percent)` | Heals a share of the target's max HP | Publishes `HEALED` with the HP actually restored. A knocked-out target cannot be healed. |
| `ReviveEffect(percent)` | Brings a knocked-out ally back with a share of max HP | Only works on a knocked-out unit. `revive()` gives at least 1 HP, then the effect sets `NormalState`. |
| `ApplyStatusEffect(kind, value, turns)` | Adds Shield, Mark or Burn | Creates the status through `StatusFactory`. `Unit.addStatus` stacks it onto an active status of the same kind. |
| `FreezeEffect(turns)` | Puts the target in `FrozenState` | At least 1 turn. Freezing a frozen unit starts the count again. |
| `ApplyBuffEffect(buff, turns)` | Gives Powerful, Powerless or Defenceless | `Unit.applyBuff` keeps the longer duration and rebuilds the stats (Member 2's decorators). |
| `GainApEffect(amount, condition)` | Refunds AP to the user | Only when the `ApCondition` holds: `ALWAYS`, `TARGET_MARKED`, `TARGET_BURNING`, `TARGET_FROZEN` or `TARGET_KNOCKED_OUT`. Capped at `MAX_AP`. |

### Sequence diagram: the Ranger uses Frost Bolt on a Goblin

```mermaid
sequenceDiagram
    participant B as Battle
    participant R as Ranger (Hero)
    participant PI as PlayerInput
    participant A as UseSkillAction
    participant S as Skill (Frost Bolt)
    participant DE as DamageEffect
    participant FE as FreezeEffect
    participant C as SimpleBattleContext
    participant DC as DamageCalculator
    participant G as Goblin (Enemy)
    participant Bus as EventBus

    B->>R: decideAction(ctx, input)
    R->>PI: chooseAction(ranger, ctx)
    PI-->>R: UseSkillAction
    R-->>B: UseSkillAction
    B->>Bus: publish ACTION_USED, Ranger uses skill Frost Bolt.
    B->>A: execute(ctx)
    A->>R: spendAp(apCost)
    A->>S: use(ranger, targets, ctx)
    loop each target, then each effect in list order
        S->>DE: apply(ranger, goblin, ctx)
        DE->>C: dealDamage(ranger, goblin, ICE, power)
        C->>DC: calculate(ranger, goblin, ICE, power)
        DC-->>C: damage after defense, affinity and statuses
        C->>G: takeDamage(damage)
        C->>Bus: publish DAMAGE_DEALT
        S->>FE: apply(ranger, goblin, ctx)
        FE->>G: setState(new FrozenState(turns))
        FE->>Bus: publish STATUS_APPLIED, Goblin is frozen for 1 turn.
    end
    B->>B: knockOutFallen(ctx)
```

An enemy's turn looks the same, except that `Enemy.decideAction` asks its `EnemyAI` (Member 3) in place of the `PlayerInput`. `Battle` doesn't know where the command came from.

### Alternatives and trade-offs

- **Rejected: a class for every skill.** It would mean dozens of classes that differ only in numbers, and any change to how healing works would have to be made in each of them. With effects, a skill is one line of data, and healing lives in one class.
- **Rejected: a `switch` on the skill type in `Battle`.** Every new skill would change the battle loop and could break the existing skills. With effects, the loop never changes when content is added.
- **Cost: the order of effects matters.**
  - A hit uses up a Mark, so `GainApEffect(TARGET_MARKED)` must come before the `DamageEffect` in the list. Otherwise the mark is already gone when the condition is checked.
  - The order is written in the `GainApEffect` Javadoc. It is also pinned by the tests `shouldGiveApWhenPlacedBeforeDamageOnMarkedTarget` and `shouldMissMarkWhenPlacedAfterDamageBecauseHitPopsIt`.
- **Cost: effects need a context.** Each effect gets a `BattleContext` (an interface in `core`, not `Battle` itself) to deal damage and publish events. This keeps the effects testable with a small fake context, but it is one more object to pass around.
- **Cost: effects must stay stateless.** `Skill` is a Flyweight, so one Frost Bolt object is shared by every unit that has it. The effects therefore hold only their settings (type, multiplier, turns) and never per-unit data. This is why `FreezeEffect` creates a new `FrozenState` each time instead of keeping one.
- **Cost: an interface with one implementation.** `TurnOrderStrategy` has only `DexterityTurnOrder` today. The interface still lets the tests fix the order, and draft 2's timeline order could come back without changing `Battle`.

## 5. State pattern

### Problem

Whether a unit can act depends on its condition: normal, frozen or knocked out. A frozen unit also has to count its turns and thaw by itself.

Without a pattern, `Unit` would carry flags such as `isFrozen`, `frozenTurns` and `isKnockedOut`. `Battle`, every effect and the AI would then each check those flags with their own `if` statements, and adding a new condition would mean finding all of them.

### Solution and roles

| Role | Class | Package |
|---|---|---|
| State | `UnitState`: `getName()`, `canAct()`, `isKnockedOut()`, `onTurnEnd(owner)` | `core` |
| ConcreteState | `NormalState`, `FrozenState`, `KnockedOutState` | `state` |
| Context | `Unit` holds one state at a time (`getState`, `setState`). `Unit.isKnockedOut()` asks the state, and also treats 0 HP as knocked out as a safety net. | `core` |

- `Battle` only asks `state.canAct()`. It never checks which state the unit is in.
- `FrozenState` keeps its own `turnsLeft`. In `onTurnEnd` it counts down and puts the unit back in `NormalState` when no turns are left.
- `KnockedOutState.onTurnEnd` does nothing on purpose. Passing turns never wake a knocked-out unit. Only a revive does.

### State transitions

```mermaid
stateDiagram-v2
    [*] --> Normal: battle starts with HP above 0
    [*] --> KnockedOut: battle starts at 0 HP
    Normal --> Frozen: FreezeEffect
    Frozen --> Frozen: FreezeEffect again, the count restarts
    Frozen --> Normal: onTurnEnd, no turns left
    Normal --> KnockedOut: HP reaches 0, Battle.knockOutFallen
    Frozen --> KnockedOut: HP reaches 0, Battle.knockOutFallen
    KnockedOut --> Normal: ReviveEffect
```

A knocked-out unit cannot be frozen: `FreezeEffect` skips it.

### Sequence diagram: a frozen Goblin's turn

Frost Bolt (section 4) left the Goblin in `FrozenState` with 1 turn left.

```mermaid
sequenceDiagram
    participant B as Battle
    participant T as DexterityTurnOrder
    participant G as Goblin (Unit)
    participant F as FrozenState
    participant St as BurnStatus
    participant Bus as EventBus

    B->>T: order(living units)
    T-->>B: units by Dexterity
    B->>G: getState()
    G-->>B: FrozenState
    B->>F: canAct()
    F-->>B: false
    B->>Bus: publish TURN_STARTED, Goblin is frozen and skips the turn.
    B->>St: onTurnStart(goblin, ctx)
    St->>G: takeDamage(burn damage)
    St->>Bus: publish DAMAGE_DEALT
    B->>B: knockOutFallen(ctx)
    Note over B: canAct is false, so no decideAction and no ACTION_USED
    B->>G: tickBuffs()
    B->>F: onTurnEnd(goblin)
    F->>F: turnsLeft goes from 1 to 0
    F->>G: setState(new NormalState())
    B->>B: removeExpiredStatuses(goblin)
    Note over G: next round the Goblin acts again
```

A frozen unit still takes its Burn damage, and its statuses and buffs still count down. Only its action is skipped.

### Alternatives and trade-offs

- **Rejected: boolean flags on `Unit`.** Every check would be repeated wherever a unit acts. With the pattern, each rule lives in one class: "a frozen unit can't act and thaws after N turns" is all in `FrozenState`.
- **Freeze is a state, not a status.** This makes "frozen and knocked out at the same time" impossible, since a unit has one state. The price:
  - Freeze is not in `getStatuses()`, so `FreezeEffect` publishes its own `STATUS_APPLIED` event for the log.
  - `ApCondition.TARGET_FROZEN` checks `instanceof FrozenState`.
- **Cost: the transitions happen in more than one place.**
  - `FrozenState` thaws itself.
  - `Battle` knocks units out.
  - `FreezeEffect` and `ReviveEffect` set states from outside.

  Each of these is the class that knows why the change happens, but to see every transition you need the diagram above.
- **Cost: the state is null before the first battle.** `core` may not depend on the `state` package, so `Battle` sets the first state. `Unit.isKnockedOut()` also checks HP, so it is still correct before then.

## 6. Statuses: Shield, Mark and Burn

The roadmap groups the statuses with State, but they are not states. A unit can be shielded, marked and burning all at once, while it can have only one state. So each status is its own `StatusEffect` object in the unit's list, with these hooks:

- `modifyIncomingDamage`: change the damage of a hit
- `onTurnStart`: act at the start of the owner's turn
- `stackWith`: merge a new copy of the same kind into this one
- `isExpired`: tell `Battle` when to remove it

`DamageCalculator` and `Battle` call these hooks without knowing which status they hold.

`StatusFactory.create(kind, value, turns)` builds the right class from a `StatusKind`. `ApplyStatusEffect` and the skill data therefore only name a kind and two numbers. This is a small factory class, not one of the project's 8 patterns.

| Status | Effect | Duration | Applying it again |
|---|---|---|---|
| `ShieldStatus(reduction, turns)` | damage x (1 - reduction), with the reduction kept between 0 and 1 | Counts down at the start of the owner's turn | Keeps the stronger reduction and the longer duration |
| `MarkStatus(extra)` | The next hit is multiplied by (1 + extra) and uses up the mark | Lasts until a hit uses it up | Ignored while the mark is active. A used-up mark that is still in the list takes the new bonus. |
| `BurnStatus(stacks, turns)` | 5% of max HP per stack as fire damage at the start of the owner's turn | Counts down after each tick | Adds stacks (at most 3) and resets the turns |

More detail on Mark and Burn:

- **How Burn damage is calculated:**
  - Defense does not lower Burn damage.
  - The fire affinity and Shield do apply.
  - A Burn tick is not an attack, so it neither uses nor triggers a Mark.
- **How Mark is used up:** expired statuses are only removed at the end of the owner's turn. So `MarkStatus` keeps a `popped` flag that makes it count as gone the moment a hit uses it. Without the flag, a second hit in the same turn would get the bonus again.
- **The 4 Dec Mark change:** Mark first lasted a number of turns and raised every hit in that time, and applying it again kept the bigger bonus. On 4 Dec it was changed so it no longer stacks and is used up by the next hit, so one Mark boosts exactly one hit.

## 7. Pattern mapping table (Member 1's rows)

| Pattern | Problem it solves | Role | Class | Package |
|---|---|---|---|---|
| Strategy (effects) | 24 skills and the items are built from the same 7 actions, without one class per skill and without a `switch` in `Battle` | Strategy | `Effect` | `core` |
| | | ConcreteStrategy | `DamageEffect`, `HealEffect`, `ReviveEffect`, `ApplyStatusEffect`, `FreezeEffect`, `ApplyBuffEffect`, `GainApEffect` | `effect` |
| | | Context | `Skill` (a list of effects), `Item` (one effect) | `core` |
| | | Client | `SkillCatalog`, `ItemContent` (Member 3) build skills and items from effects | `data` |
| Strategy (turn order) | The turn order can be replaced without changing the battle loop | Strategy | `TurnOrderStrategy` | `core` |
| | | ConcreteStrategy | `DexterityTurnOrder` | `combat` |
| | | Context | `Battle` | `combat` |
| State | Whether a unit can act depends on its condition (normal, frozen, knocked out), without flags and `if` checks spread across `Battle`, the effects and the AI | State | `UnitState` | `core` |
| | | ConcreteState | `NormalState`, `FrozenState`, `KnockedOutState` | `state` |
| | | Context | `Unit` | `core` |
| | | Transitions made by | `Battle` (knock-out), `FrozenState` (thaw), `FreezeEffect`, `ReviveEffect` | `combat`, `state`, `effect` |

Member 1's classes also take part in other members' patterns:
- **Command:** `Battle` is the Invoker.
- **Observer:** `Battle`, `SimpleBattleContext`, the effects and `BurnStatus` publish to the `EventBus` (section 8).

## 8. Events the combat code publishes

| Class | Event | Example message |
|---|---|---|
| `Battle` | `BATTLE_STARTED` | The battle begins! |
| `Battle` | `TURN_STARTED` | It is Knight's turn. / Knight is frozen and skips the turn. |
| `Battle` | `ACTION_USED` | Knight attacks Goblin. / Wolf uses skill Bite. / Cleric uses Potion. |
| `Battle` | `BUFF_EXPIRED` | Knight is no longer powerful. |
| `Battle` | `STATUS_EXPIRED` | Knight's shield wore off. |
| `Battle` | `UNIT_KNOCKED_OUT` | Goblin is knocked out! (the amount is its XP reward) |
| `Battle` | `BATTLE_WON`, `BATTLE_LOST` | Victory! / The party has fallen. |
| `SimpleBattleContext` | `DAMAGE_DEALT` | Goblin takes 12 physical damage from Knight. |
| `BurnStatus` | `DAMAGE_DEALT` | Goblin takes 3 fire damage from Burn (1 stack). |
| `HealEffect` | `HEALED` | Knight recovers 20 HP. / Knight is already at full HP. |
| `ReviveEffect` | `UNIT_REVIVED` | Knight is revived with 30 HP! |
| `ApplyStatusEffect` | `STATUS_APPLIED` | Knight is shielded. / Goblin is marked. / Goblin is burning. |
| `FreezeEffect` | `STATUS_APPLIED` | Goblin is frozen for 1 turn. |
| `ApplyBuffEffect` | `BUFF_APPLIED` | Knight is powerful for 3 turns. |
| `GainApEffect` | `AP_CHANGED` | Ranger gains 2 AP. |

## 9. Combat log clean-up

The action names come from Member 2's `action` classes, and `Battle` puts each unit's name in front of its action name. On 8 and 9 Dec, Member 1 read the log of real games line by line and fixed every message that read badly:

| Before | After |
|---|---|
| Wolf uses Use skill Bite. | Wolf uses skill Bite. |
| Knight uses Attack Goblin. | Knight attacks Goblin. |
| Knight is no longer POWERFUL. | Knight is no longer powerful. |
| Knight's SHIELD wore off. | Knight's shield wore off. |
| Ogre is Frozen and skips the turn. | Ogre is frozen and skips the turn. |
| Knight is affected by shield. | Knight is shielded. (also "is marked" and "is burning") |
| frozen for 1 turn(s) | frozen for 1 turn |
| fire damage from Burn (1 stacks) | fire damage from Burn (1 stack) |
| Knight recovers 0 HP. | Knight is already at full HP. |

Five `EnemyAITest` assertions (Member 3) only compared these names, so they were updated to the new text. No test failed for any other reason. A test script then played 10 levels of the real game, about 6,400 log lines. Every combat message had one of the shapes in section 8, and nothing was written to the error output.

## 10. Tests

All 120 tests pass. To run Member 1's tests only (the quotes are needed in PowerShell):

```bash
mvn test "-Dtest=com/cse351/rpg/combat/*Test,com/cse351/rpg/effect/*Test,com/cse351/rpg/status/*Test,com/cse351/rpg/state/*Test"
```

| Package | Test class | Tests |
|---|---|---|
| `combat` | `BattleTest` | 10 |
| | `DamageCalculatorTest` | 8 |
| | `SimpleBattleContextTest` | 7 |
| | `DexterityTurnOrderTest` | 4 |
| | `MarkedTargetTest` | 1 |
| `effect` | `GainApEffectTest` | 11 |
| | `ApConditionTest` | 9 |
| | `ApplyBuffEffectTest` | 7 |
| | `ApplyStatusEffectTest` | 7 |
| | `DamageEffectTest` | 6 |
| | `HealEffectTest` | 6 |
| | `FreezeEffectTest` | 5 |
| | `ReviveEffectTest` | 5 |
| `status` | `BurnStatusTest` | 10 |
| | `MarkStatusTest` | 6 |
| | `ShieldStatusTest` | 5 |
| | `StatusFactoryTest` | 4 |
| `state` | `FrozenStateTest` | 4 |
| | `KnockedOutStateTest` | 3 |
| | `NormalStateTest` | 2 |
| **Total** | 20 test classes | **120** |

**How the tests are written**
- They follow the `should...When...` naming rule.
- They use small fakes in the test folders instead of other members' classes: `FakeUnit`, `FakeBattleContext` and `RecordingBattleContext`. That is why the combat packages could be tested before Member 2 and Member 3 had merged.

**Tests worth pointing out**
- `BattleTest.shouldHandleFrozenBurningAndKnockedOutUnitsWhenInTheSameRound` is the roadmap's 7 Dec test. A frozen unit, a burning unit and a knocked-out unit all go through the same round.
- `MarkedTargetTest.shouldBoostOnlyNextHitWhenTargetIsMarked` shows that a mark boosts one hit only.
- `GainApEffectTest.shouldGiveApWhenPlacedBeforeDamageOnMarkedTarget` and `shouldMissMarkWhenPlacedAfterDamageBecauseHitPopsIt` pin the effect order rule from section 4.
- `BattleTest.shouldKnockOutUnitWhenStatusDamageAtTurnStartIsLethal` shows that a Burn tick can knock a unit out before it acts.

## 11. Work outside the combat packages

- **Shared setup:**
  - Created the Maven project, the folder layout and the first shared `core` contracts.
  - Updated the contracts for design draft 3.
  - Every change to `core` was agreed by all three members.
- **`Main`:** it was empty, so running the game did nothing. It now calls `new Game().start()`.
- **Review:**
  - Reviewed Member 2's and Member 3's merged code against the roadmap and the UML design.
  - Wrote `project-status.md`, which tracks progress and the open items.
  - Wrote `fix-plan-experience-and-equipment.md`, the plan for the missing XP system and equipment screen. Member 2 then built them in pull requests #10 to #13.
- **Action names:** changed the names in Member 2's `action` classes and the matching `EnemyAITest` assertions (section 9).
- **README and diagrams:**
  - Finished `README.md`: build, test and run, how to play, the game rules, the patterns, the package map, the tests, the team and AI usage.
  - Updated the UML design PDF and the PNG diagrams to match the final code.

## 12. AI tool usage

| Tool | What Member 1 used it for |
|---|---|
| Claude (Anthropic), through Claude Code | Planning the package split and the shared contracts. Explaining the patterns. Helping write and review the combat, effect, status and state code and its tests. Checking the merged code of the whole group. Running scripted playthroughs to check the combat log. Drafting the project documents and this file. |

Member 1 reviewed everything the AI produced for this part and can explain all of the design and code in it.
