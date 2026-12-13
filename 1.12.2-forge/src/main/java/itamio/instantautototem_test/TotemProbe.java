package itamio.instantautototem_test;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;

/** Silent in-game probe: gives totems, simulates a pop, verifies re-equip. */
public final class TotemProbe {
    private static final String PREFIX = "IAT_TOTEM_TEST_RESULT:";
    private static final List<String> reasons = new ArrayList<>();
    private static EntityPlayerMP targetPlayer;
    private static int phase, startTick, checkTick, serverTick;
    private static boolean finished, equipOk, reequipOk;
    private static int beforeCount = -1, afterCount = -1;

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (targetPlayer == null && event.player instanceof EntityPlayerMP) {
            targetPlayer = (EntityPlayerMP) event.player;
            startTick = serverTick;
            targetPlayer.inventory.offHandInventory.set(0, new ItemStack(net.minecraft.init.Items.AIR));
            targetPlayer.inventory.setInventorySlotContents(0, new ItemStack(Items.TOTEM_OF_UNDYING, 3));
            beforeCount = count(targetPlayer);
            checkTick = serverTick + 30;
            phase = 1;
            System.out.println("[IAT_PROBE] step=begin totems=" + beforeCount);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        serverTick++;
        onTick(FMLCommonHandler.instance().getMinecraftServerInstance(), serverTick);
    }

    private static void onTick(MinecraftServer server, int tick) {
        if (finished || targetPlayer == null || server == null) return;
        EntityPlayerMP player = null;
        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            if (p.getUniqueID().equals(targetPlayer.getUniqueID())) {
                player = p;
                break;
            }
        }
        if (player == null || player.isDead) {
            reasons.add("player_dead_or_missing");
            emit();
            return;
        }
        if (phase == 1 && tick >= checkTick) {
            ItemStack off = player.getHeldItemOffhand();
            equipOk = !off.isEmpty() && off.getItem() == Items.TOTEM_OF_UNDYING;
            if (!equipOk) reasons.add("no_auto_equip");
            player.inventory.offHandInventory.set(0, new ItemStack(net.minecraft.init.Items.AIR));
            phase = 2;
            checkTick = tick + 10;
            System.out.println("[IAT_PROBE] step=pop equipOk=" + equipOk);
        } else if (phase == 2 && tick >= checkTick) {
            ItemStack off = player.getHeldItemOffhand();
            reequipOk = !off.isEmpty() && off.getItem() == Items.TOTEM_OF_UNDYING;
            if (!reequipOk) reasons.add("no_reequip_after_pop");
            afterCount = count(player);
            if (afterCount >= beforeCount) reasons.add("totem_not_consumed");
            emit();
        } else if (tick - startTick > 1800) {
            reasons.add("timeout");
            emit();
        }
    }

    private static int count(EntityPlayerMP player) {
        int n = 0;
        for (int i = 0; i < player.inventory.mainInventory.size(); i++) {
            ItemStack s = player.inventory.mainInventory.get(i);
            if (!s.isEmpty() && s.getItem() == Items.TOTEM_OF_UNDYING) n += s.getCount();
        }
        ItemStack off = player.getHeldItemOffhand();
        if (!off.isEmpty() && off.getItem() == Items.TOTEM_OF_UNDYING) n += off.getCount();
        return n;
    }

    private static void emit() {
        boolean ok = reasons.isEmpty() && equipOk && reequipOk;
        String line = PREFIX + " " + (ok ? "PASS" : "FAIL")
                + " equip=" + equipOk + " reequip=" + reequipOk
                + " before=" + beforeCount + " after=" + afterCount
                + " reasons=" + String.join(",", reasons);
        String text = line + "\n";
        try {
            java.nio.file.Files.write(java.nio.file.Paths.get("iat-totem-result.txt"), text.getBytes("UTF-8"));
            java.nio.file.Files.write(java.nio.file.Paths.get("run/iat-totem-result.txt"), text.getBytes("UTF-8"));
        } catch (Exception ignored) {
        }
        System.out.println("[IAT_PROBE] " + line);
        finished = true;
    }
}
