package itamio.instantautototem_test;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Silent in-game probe: gives totems, triggers a pop, verifies re-equip. */
public final class TotemProbe {
    private TotemProbe() {}
    private static final String PREFIX = "IAT_TOTEM_TEST_RESULT:";
    private static final List<String> reasons = new ArrayList<>();
    private static ServerPlayer targetPlayer;
    private static int phase, startTick, checkTick;
    private static boolean finished, equipOk, reequipOk;
    private static int beforeCount = -1, afterCount = -1;

    public static void onJoin(ServerPlayer player, int tick) {
        if (targetPlayer == null && player != null) {
            targetPlayer = player;
            start(player, tick);
        }
    }

    private static void start(ServerPlayer player, int tick) {
        targetPlayer = player;
        startTick = tick;
        player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.AIR));
        player.getInventory().setItem(0, new ItemStack(Items.TOTEM_OF_UNDYING, 3));
        beforeCount = count(player);
        checkTick = tick + 30;
        phase = 1;
        System.out.println("[IAT_PROBE] step=begin totems=" + beforeCount);
    }

    public static void onTick(MinecraftServer server, int tick) {
        if (finished || targetPlayer == null || server == null) return;
        ServerPlayer player = server.getPlayerList().getPlayers().stream().filter(p -> p == targetPlayer).findFirst().orElse(null);
        if (player == null || player.isDeadOrDying()) {
            if (phase >= 1) { reasons.add("player_dead_or_missing"); emit(); }
            else if (tick - startTick > 1200) { reasons.add("no_player"); emit(); }
            return;
        }
        if (phase == 1 && tick >= checkTick) {
            ItemStack off = player.getItemBySlot(EquipmentSlot.OFFHAND);
            equipOk = !off.isEmpty() && off.is(Items.TOTEM_OF_UNDYING);
            if (!equipOk) reasons.add("no_auto_equip");
            // Simulate the fatal hit that consumes the offhand totem.
            // Simulate consumption: clear the offhand; the mod must immediately
            // equip the next totem even at full health.
            player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.AIR));
                phase = 2;
            checkTick = tick + 10;
            System.out.println("[IAT_PROBE] step=pop equipOk=" + equipOk);
        } else if (phase == 2 && tick >= checkTick) {
            ItemStack off = player.getItemBySlot(EquipmentSlot.OFFHAND);
            reequipOk = !off.isEmpty() && off.is(Items.TOTEM_OF_UNDYING);
            if (!reequipOk) reasons.add("no_reequip_after_pop");
            afterCount = count(player);
            if (afterCount >= beforeCount) reasons.add("totem_not_consumed");
            emit();
        } else if (tick - startTick > 1800) {
            reasons.add("timeout");
            emit();
        }
    }

    private static int count(ServerPlayer player) {
        int n = 0;
        // Only main inventory slots 0-35; higher slots include armor/offhand.
        int slots = Math.min(36, player.getInventory().getContainerSize());
        for (int i = 0; i < slots; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(Items.TOTEM_OF_UNDYING)) n += s.getCount();
        }
        ItemStack off = player.getItemBySlot(EquipmentSlot.OFFHAND);
        if (!off.isEmpty() && off.is(Items.TOTEM_OF_UNDYING)) n += off.getCount();
        return n;
    }

    private static void emit() {
        String verdict = reasons.isEmpty() ? "PASS" : "FAIL";
        String line = PREFIX + " " + verdict + " equip=" + equipOk
                + " reequip=" + reequipOk + " before=" + beforeCount
                + " after=" + afterCount + " reasons=" + String.join(",", reasons);
        String file = "IAT_TOTEM_TEST_RESULT: " + verdict + " equip=" + equipOk
                + " reequip=" + reequipOk + " before=" + beforeCount
                + " after=" + afterCount + " reasons=" + String.join(",", reasons) + "\n";
        try {
            Files.writeString(Path.of("iat-totem-result.txt"), file);
            Files.writeString(Path.of("run/iat-totem-result.txt"), file);
        } catch (Exception ignored) {}
        System.out.println("[IAT_PROBE] " + line);
        finished = true;
    }
}
