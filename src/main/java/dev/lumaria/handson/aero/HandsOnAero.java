package dev.lumaria.handson.aero;

import dev.lumaria.handson.Ships;
import net.neoforged.fml.common.Mod;

/**
 * Teaches Hands On about ships. Hands On knows only the plain world; this hands it the one thing it lacks, a
 * way to find, follow and hold things on Sable ships (as Create Aeronautics builds), and replaces Create
 * Simulated's own handle-holding with Hands On's.
 */
@Mod(HandsOnAero.MODID)
public class HandsOnAero {
    public static final String MODID = "handson_aero";

    public HandsOnAero() {
        Ships.use(new SableFrames());
        SableFrames.register();
        com.mojang.logging.LogUtils.getLogger().info("Hands On: Aeronautics: ships plugged in");
    }
}
