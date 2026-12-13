package itamio.instantautototem_test;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/** Test-only server-side probe. Never shipped in the product jar. */
@Mod(modid = TotemProbeMod.MODID, name = TotemProbeMod.NAME, version = TotemProbeMod.VERSION,
        serverSideOnly = true, acceptableRemoteVersions = "*")
public final class TotemProbeMod {
    public static final String MODID = "instantautototem_test";
    public static final String NAME = "Instant Auto Totem probe (test only)";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new TotemProbe());
    }
}
