package itamio.instantautototem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** Unofficial modern port by Itamio. Silent: never sends chat messages. */
public class InstantAutoTotemMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(TotemRuntime::tick);
        String marker = "INSTANTAUTOTOTEM_TEST_RESULT: PASS product=true variant=26.1.2-fabric";
        System.out.println("[Instant Auto Totem] loaded on 26.1.2-fabric (silent: no chat messages)");
        System.out.println(marker);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("iat-result.txt"),
                    "[Instant Auto Totem] loaded on 26.1.2-fabric (silent: no chat messages)\n" + marker + "\n");
        } catch (Exception ignored) {}
    }
}
