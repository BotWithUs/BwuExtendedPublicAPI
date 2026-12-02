package net.botwithus.api.game.hud.inventories;

import net.botwithus.rs3.game.hud.interfaces.Component;
import net.botwithus.rs3.game.hud.interfaces.Interfaces;
import net.botwithus.rs3.game.Item;
import net.botwithus.rs3.game.js5.types.EnumType;
import net.botwithus.rs3.game.js5.types.configs.ConfigManager;
import net.botwithus.rs3.game.minimenu.MiniMenu;
import net.botwithus.rs3.game.minimenu.actions.ComponentAction;
import net.botwithus.rs3.game.queries.builders.components.ComponentQuery;
import net.botwithus.rs3.game.vars.VarManager;
import net.botwithus.rs3.script.Execution;
import net.botwithus.rs3.util.RandomGenerator;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class LootInventory {
    private static final int LOOT_INTERFACE = 1622;
    private static final int LOOT_VARP = 5413;
    private static final int INVENTORY_ID = 773;
    private static final Pattern ALL_PATTERN = Pattern.compile("^(.*)$");
    // Footer buttons (Loot All / Loot Custom) moved from 1622 to 1678 DROPLOG in game build 952.
    private static final int DROPLOG_INTERFACE = 1678;
    private static final int LOOT_ALL_COMPONENT = 24;    // 1678:24 LOOT_ALL_BUTTON_CLICK (109969432)
    private static final int LOOT_CUSTOM_COMPONENT = 22; // 1678:22 LOOT_CUSTOM_BUTTON_CLICK (109969430)
    // 1622:5 is ITEM_LAYER (the item cells) in the build 952 layout (was 1622:11).
    static final Inventory LOOT_INVENTORY = new Inventory(INVENTORY_ID, LOOT_INTERFACE, 5, i -> i + 1);

    private LootInventory() {
    }

    /**
     * Checks if any items match the given id
     *
     * @param ids the id to check the items against
     * @return true if an item matches the id
     */
    public static boolean contains(int... ids) {
        return LOOT_INVENTORY.contains(ids);
    }

    /**
     * Checks if any items match the given name
     *
     * @param names the name to check the items against
     * @return true if an item matches the name
     */
    public static boolean contains(String... names) {
        return LOOT_INVENTORY.contains(names);
    }

    /**
     * Checks if any items match the given name
     *
     * @param name the name to check the items against
     * @return true if an item matches the name
     */
    public static boolean contains(Pattern name) {
        return LOOT_INVENTORY.contains(name);
    }

    /**
     * Checks if all of the supplied ids match at least one item each
     *
     * @param ids the ids to check the items against
     * @return true if all of the ids have a match
     */
    public static boolean containsAllOf(final int... ids) {
        return LOOT_INVENTORY.containsAllOf(ids);
    }

    /**
     * Checks if all of the supplied names match at least one item each
     *
     * @param names the names to check the items against
     * @return true if all of the names have a match
     */
    public static boolean containsAllOf(final String... names) {
        return LOOT_INVENTORY.containsAllOf(names);
    }

    /**
     * Checks if all of the supplied names match at least one item each
     *
     * @param names the names to check the items against
     * @return true if all of the names have a match
     */
    public static boolean containsAllOf(final Pattern... names) {
        return LOOT_INVENTORY.containsAllOf(names);
    }

    /**
     * Checks if any items don't match the given ids
     *
     * @param ids the ids to check the items against
     * @return true if at least one item doesn't match the ids
     */
//    public static boolean containsAnyExcept(final int... ids) {
//        return LOOT_INVENTORY.containsAnyExcept(ids);
//    }

    /**
     * Checks if any items don't match the given names
     *
     * @param names the names to check the items against
     * @return true if at least one item doesn't match the names
     */
    public static boolean containsAnyExcept(final String... names) {
        return LOOT_INVENTORY.containsAnyExcept(names);
    }

    /**
     * Checks if any items don't match the given names
     *
     * @param names the names to check the items against
     * @return true if at least one item doesn't match the names
     */
    public static boolean containsAnyExcept(final Pattern... names) {
        return LOOT_INVENTORY.containsAnyExcept(names);
    }


    /**
     * Gets the total quantity of items
     *
     * @return the total quantity of items
     */
    public static int getQuantity() {
        return LOOT_INVENTORY.getQuantity(ALL_PATTERN);
    }

    /**
     * Gets the total quantity of items matching the ids
     *
     * @param ids the ids to check the items against
     * @return the total quantity of items matching the ids
     */
    public static int getQuantity(final int... ids) {
        return LOOT_INVENTORY.getQuantity(ids);
    }

    /**
     * Gets the total quantity of items matching the names
     *
     * @param names the ids to check the items against
     * @return the total quantity of items matching the names
     */
    public static int getQuantity(final String... names) {
        return LOOT_INVENTORY.getQuantity(names);
    }

    public static boolean close(boolean hotkey) {
        if (!isOpen()) {
            return true;
        }
        // Build 952 removed the 1622 close button; with none found this returns false and the window stays open.
        final var button = ComponentQuery.newQuery(LOOT_INTERFACE).option("Close").results().first();
        return button != null && button.interact("Close") && Execution.delayUntil(RandomGenerator.nextInt(600, 1800), () -> !LootInventory.isOpen());
    }

    public static Item getItemIn(final int index) {
        return LOOT_INVENTORY.getItems().get(index);
    }

    public static List<Item> getItems() {
        return LOOT_INVENTORY.getItems();
    }

    public static List<Item> getItems(Pattern namePattern) {
        return getItems().stream().filter(item -> namePattern.matcher(item.getName()).find()).toList();
    }

    public static List<Item> getItems(String... names) {
        return getItems().stream().filter(item -> Arrays.stream(names)
                .anyMatch(name -> Objects.equals(name, item.getName()))).toList();
    }


    public static boolean isEnabled() {
        return isMultipleItemsOpenEnabled() && VarManager.getVarbitValue(27943) == 1;
    }
    public static boolean isMultipleItemsOpenEnabled() {
        return VarManager.getVarbitValue(27942) == 1;
    }
    public static boolean isAreaLootEnabled() {
        return VarManager.getVarbitValue(27943) == 1;
    }
    public static boolean isDecideByMonetaryValueEnabled() {
        return VarManager.getVarbitValue(27945) == 1;
    }
    public static int getMonetaryValue() {
        int value = VarManager.getVarbitValue(27946);
        EnumType values = ConfigManager.getEnumType(375);
        if (values != null) {
            return (int) values.getOutput(value);
        }
        return -1;
    }

    public static boolean open() {
        return isEnabled() && MiniMenu.interact(ComponentAction.COMPONENT.getType(), 7, -1, 96796680);
    }

    public static boolean isOpen() {
        return Interfaces.isOpen(LOOT_INTERFACE);
    }

    public static boolean take(String... names) {
        var items = getItems(names);
        var result = items != null && items.size() > 0 ? getItems(names).get(0) : null;
        return take(result);
    }

    public static boolean take(Pattern namePattern) {
        var items = getItems(namePattern);
        var result = items != null && items.size() > 0 ? getItems(namePattern).get(0) : null;
        return take(result);
    }

    public static boolean take(Item item) {
        if (item == null || !isOpen()) {
            return false;
        }
        int quantity = getQuantity(item.getId());
        var itemComp = ComponentQuery.newQuery(LOOT_INTERFACE).item(item.getId()).results().first();
        return itemComp != null && itemComp.interact(1) && Execution.delayUntil(RandomGenerator.nextInt(1500, 2500), () -> quantity != getQuantity(item.getId()));
//        return LOOT_INVENTORY.interact(item.getName()) && Execution.delayUntil(RandomGenerator.nextInt(1500, 2500), () -> quantity != getQuantity(item.getId()));
    }

    public static boolean lootAll() {
//        var component = ComponentQuery.newQuery(LOOT_INTERFACE).type(Component.Type.TEXT.getOpcode()).text("Loot All", String::contentEquals).results().first();
        var component = ComponentQuery.newQuery(DROPLOG_INTERFACE).componentIndex(LOOT_ALL_COMPONENT).results().first();
        return isOpen() && component != null && component.interact(1) && Execution.delay(RandomGenerator.nextInt(1500, 3000));
//        return MiniMenu.interact(ComponentAction.COMPONENT.getType(), 1, -1, 106299414) && Execution.delay(RandomGenerator.nextInt(200, 400));
    }

    public static boolean lootCustom() {
        var component = ComponentQuery.newQuery(DROPLOG_INTERFACE).componentIndex(LOOT_CUSTOM_COMPONENT).results().first();
        if (component != null && isOpen()) {
            int quantity = getQuantity();
            return component.interact(1) && Execution.delayUntil(RandomGenerator.nextInt(1500, 3000), () -> getQuantity() == quantity);
        }
        return false;
    }
}
