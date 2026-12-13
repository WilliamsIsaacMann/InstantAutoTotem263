package itamio.instantautototem;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;

/** Server-side: keeps a totem in the offhand at all times; re-equips immediately after consumption. */
public final class TotemRuntime {
    private TotemRuntime() {}

    public static void tick(MinecraftServer server) {
        if (server == null) return;
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            if (player == null) continue;
            ItemStack offhand = player.getHeldItemOffhand();
            if (!offhand.isEmpty() && offhand.getItem() == Items.TOTEM_OF_UNDYING) continue;
            for (int i = 0; i < player.inventory.mainInventory.size(); i++) {
                ItemStack stack = player.inventory.mainInventory.get(i);
                if (stack.isEmpty() || stack.getItem() != Items.TOTEM_OF_UNDYING) continue;
                ItemStack taken = player.inventory.decrStackSize(i, 1);
                if (!taken.isEmpty()) {
                    player.inventory.offHandInventory.set(0, taken);
                    return;
                }
            }
        }
    }
}
