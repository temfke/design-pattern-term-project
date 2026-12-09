package com.cse351.rpg.action;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Item;
import com.cse351.rpg.core.Unit;

/**
 * Command that uses a consumable item (potion, phoenix feather) on a target.
 *
 * It takes the item from the shared inventory first and only then lets the
 * item apply its effect, because Item.use() never consumes the item itself.
 * Pattern: Command, role: ConcreteCommand.
 */
public class UseItemAction implements BattleAction {
    // The unit using the item
    private final Unit user;
    // The consumable being used
    private final Item item;
    // The unit the item is used on
    private final Unit target;

    /**
     * Creates an item action.
     *
     * @param user   the unit using the item
     * @param item   the consumable to use
     * @param target the unit the item is used on
     */
    public UseItemAction(Unit user, Item item, Unit target) {
        this.user = user;
        this.item = item;
        this.target = target;
    }

    /** Returns the unit that performs this action. */
    @Override
    public Unit getUser() {
        return user;
    }

    /** Returns the action's name, shown in the combat log. */
    @Override
    public String getName() {
        return "uses " + item.getName();
    }

    /**
     * Consumes one of the item from the inventory, applies it, then publishes
     * ITEM_USED with the number of that item left as the amount.
     * Does nothing if the inventory does not have the item.
     *
     * @param ctx the battle context
     */
    @Override
    public void execute(BattleContext ctx) {
        if (!ctx.getInventory().consume(item.getId())) {
            return;
        }
        item.use(user, target, ctx);
        int left = ctx.getInventory().count(item.getId());
        ctx.getEventBus().publish(new GameEvent(EventType.ITEM_USED,
                "Inventory: " + item.getName() + " x" + left, user, left));
    }
}
