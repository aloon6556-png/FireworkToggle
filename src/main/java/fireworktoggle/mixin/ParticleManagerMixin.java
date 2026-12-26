package fireworktoggle.mixin;

import fireworktoggle.FireworkToggle;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.entity.particle.FireworksParticles;
import net.minecraft.client.entity.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Drops firework sparks and flashes. The Starter particle is let through, as it plays the bang. */
@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void fireworktoggle$add(Particle particle, CallbackInfo ci) {
        if (!FireworkToggle.showParticles()
                && (particle instanceof FireworksParticles.Spark || particle instanceof FireworksParticles.Overlay)) {
            ci.cancel();
        }
    }
}
