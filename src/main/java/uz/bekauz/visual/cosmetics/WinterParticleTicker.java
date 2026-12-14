package uz.bekauz.visual.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;
import uz.bekauz.visual.config.ConfigManager;

/**
 * Client-side qor zarrachalari va harakat iz (trail) effektlari tick handler.
 * Faqat client dunyosida zarrachalar chiqaradi (serverga hech narsa yuborilmaydi).
 */
public final class WinterParticleTicker {
    private static int tickCounter = 0;

    private WinterParticleTicker() {}

    public static void onClientTick(MinecraftClient client) {
        if (!ConfigManager.get().cosmeticsEnabled || client.player == null || client.world == null) {
            return;
        }
        tickCounter++;

        // Qor uchqunlari kosmetikasi yoqilgan bo'lsa
        if (CosmeticRegistry.isEquipped("particles_snowflakes") && tickCounter % 3 == 0) {
            double px = client.player.getX() + (client.world.random.nextDouble() - 0.5) * 2.4;
            double py = client.player.getY() + 1.4 + client.world.random.nextDouble() * 1.2;
            double pz = client.player.getZ() + (client.world.random.nextDouble() - 0.5) * 2.4;
            client.world.addParticle(ParticleTypes.SNOWFLAKE, px, py, pz, 0.0, -0.03, 0.0);
        }

        // Harakatlanayotganda aurora iz effekti
        if (CosmeticRegistry.isEquipped("trail_aurora_ribbon") && client.player.getVelocity().horizontalLengthSquared() > 0.002) {
            double px = client.player.getX() + (client.world.random.nextDouble() - 0.5) * 0.4;
            double py = client.player.getY() + 0.15;
            double pz = client.player.getZ() + (client.world.random.nextDouble() - 0.5) * 0.4;
            client.world.addParticle(ParticleTypes.GLOW, px, py, pz, 0.0, 0.01, 0.0);
        }
    }
}
