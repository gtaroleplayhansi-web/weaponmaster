package io.github.greatericontop.weaponmaster.listeners;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.Plugin;

/**
 * Global craft-permission guard for all WeaponMaster shaped recipes.
 *
 * Permission format (no underscores):
 *   weaponmaster.craft.<recipeKeyWithoutUnderscores>
 *
 * Example:
 *   recipe key: weaponmaster:valkyrie_axe
 *   permission: weaponmaster.craft.valkyrieaxe
 */
public class WeaponMasterCraftListener implements Listener {

    @SuppressWarnings("unused")
    private final Plugin plugin; // kept for consistent constructor pattern across the project

    public WeaponMasterCraftListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (!(event.getView().getPlayer() instanceof Player player)) return;

        NamespacedKey key = getWeaponMasterRecipeKey(event.getRecipe());
        if (key == null) return;

        if (!hasCraftPermission(player, key)) {
            CraftingInventory inv = event.getInventory();
            inv.setResult(null); // hide output in UI
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        NamespacedKey key = getWeaponMasterRecipeKey(event.getRecipe());
        if (key == null) return;

        if (!hasCraftPermission(player, key)) {
            event.setCancelled(true); // final protection (shift-click etc.)
            player.sendMessage("§cYou don't have permission to craft this item.");
        }
    }

    private NamespacedKey getWeaponMasterRecipeKey(Recipe recipe) {
        if (!(recipe instanceof ShapedRecipe shaped)) return null;

        NamespacedKey key = shaped.getKey();
        if (key == null) return null;

        if (!"weaponmaster".equalsIgnoreCase(key.getNamespace())) return null;

        return key;
    }

    private boolean hasCraftPermission(Player player, NamespacedKey recipeKey) {
        String permKey = normalizeKey(recipeKey.getKey());
        String permission = "weaponmaster.craft." + permKey;
        return player.hasPermission(permission);
    }

    /**
     * Converts recipe keys like "valkyrie_axe" -> "valkyrieaxe"
     * Keeps it lowercase and removes '_' and '-'.
     */
    private String normalizeKey(String key) {
        if (key == null) return "";
        return key.toLowerCase()
                .replace("_", "")
                .replace("-", "");
    }
}
