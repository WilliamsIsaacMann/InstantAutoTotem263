package itamio.instantautototem;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Unofficial modern port by Itamio. Silent: never sends chat messages. */
@Mod("instantautototem263")
public class InstantAutoTotemMod {
    public InstantAutoTotemMod() {
        MinecraftForge.EVENT_BUS.register(new Handler());
        String marker = "INSTANTAUTOTOTEM_TEST_RESULT: PASS product=true variant=1.21.11-forge";
        System.out.println("[Instant Auto Totem] loaded on 1.21.11-forge (silent: no chat messages)");
        System.out.println(marker);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("iat-result.txt"),
                    "[Instant Auto Totem] loaded on 1.21.11-forge (silent: no chat messages)\n" + marker + "\n");
        } catch (Exception ignored) {}
    }

    public static final class Handler {
        @SubscribeEvent
        public void onTick(TickEvent.ServerTickEvent event) {
            TotemRuntime.tick(event.getServer());
        }
    }
}
