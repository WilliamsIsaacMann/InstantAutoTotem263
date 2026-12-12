package itamio.instantautototem_test;

import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;

@Mod("instantautototem_test")
public final class TotemProbeForgeMod {
    private static int ticks;
    public TotemProbeForgeMod() {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> TotemProbe.onTick(event.getServer(), ++ticks));
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event ->
                TotemProbe.onJoin((net.minecraft.server.level.ServerPlayer) event.getEntity(), ticks));
    }
}
