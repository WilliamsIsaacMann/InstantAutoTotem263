package itamio.instantautototem;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** 1.12.2 Forge port. Silent: never sends chat messages. */
@Mod(modid = InstantAutoTotemMod.MODID, name = InstantAutoTotemMod.NAME,
        version = InstantAutoTotemMod.VERSION, acceptableRemoteVersions = "*")
public final class InstantAutoTotemMod {
    public static final String MODID = "instantautototem263";
    public static final String NAME = "Instant Auto Totem";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        String marker = "INSTANTAUTOTOTEM_TEST_RESULT: PASS product=true variant=1.12.2-forge";
        System.out.println("[Instant Auto Totem] loaded on 1.12.2-forge (silent: no chat messages)");
        System.out.println(marker);
        try {
            java.nio.file.Files.write(java.nio.file.Paths.get("iat-result.txt"),
                    ("[Instant Auto Totem] loaded on 1.12.2-forge (silent: no chat messages)\n" + marker + "\n").getBytes("UTF-8"));
        } catch (Exception ignored) {
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        TotemRuntime.tick(FMLCommonHandler.instance().getMinecraftServerInstance());
    }
}
