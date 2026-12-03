package com.cse351.rpg.core;

/**
 * A consumable such as a potion or a phoenix feather. It holds one effect and a target type,
 * so items reuse the same effect classes as skills.
 * Its effect is a Strategy object.
 */
public class Item {

    private final String id;
    private final String name;
    private final String description;
    private final TargetType targetType;
    private final Effect effect;

    /**
     * @param id          unique id, for example item.potion
     * @param name        name shown in the Items menu
     * @param description short text shown in the Items menu
     * @param targetType  who the item can be used on
     * @param effect      what the item does to its target
     */
    public Item(String id, String name, String description, TargetType targetType, Effect effect) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.targetType = targetType;
        this.effect = effect;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public TargetType getTargetType() {
        return targetType;
    }

    /**
     * Applies the item's effect to the target. It does not touch the inventory:
     * UseItemAction consumes the item before calling this.
     */
    public void use(Unit user, Unit target, BattleContext ctx) {
        effect.apply(user, target, ctx);
    }
}
