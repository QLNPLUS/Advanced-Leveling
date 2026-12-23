package daripher.autoleveling.init;

import daripher.autoleveling.AutoLevelingMod;
import daripher.autoleveling.item.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AutoLevelingItems {
  public static final DeferredRegister.Items REGISTRY =
      DeferredRegister.createItems(AutoLevelingMod.MOD_ID);

  public static final DeferredItem<Item> BLACKLIST_TOOL =
      REGISTRY.registerItem(
          "blacklist_tool", BlacklistToolItem::new, new Item.Properties().stacksTo(1));
  public static final DeferredItem<Item> WHITELIST_TOOL =
      REGISTRY.registerItem(
          "whitelist_tool", WhitelistToolItem::new, new Item.Properties().stacksTo(1));
}
