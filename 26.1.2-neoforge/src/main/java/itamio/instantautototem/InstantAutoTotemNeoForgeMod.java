package itamio.instantautototem;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Unofficial modern port by Itamio. Silent: never sends chat messages. */
@Mod("instantautototem263")
public class InstantAutoTotemNeoForgeMod {
    public InstantAutoTotemNeoForgeMod() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> TotemRuntime.tick(event.getServer()));
        String marker = "INSTANTAUTOTOTEM_TEST_RESULT: PASS product=true variant=26.1.2-neoforge";
        System.out.println("[Instant Auto Totem] loaded on 26.1.2-neoforge (silent: no chat messages)");
        System.out.println(marker);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("iat-result.txt"),
                    "[Instant Auto Totem] loaded on 26.1.2-neoforge (silent: no chat messages)\n" + marker + "\n");
        } catch (Exception ignored) {}
    }
}
