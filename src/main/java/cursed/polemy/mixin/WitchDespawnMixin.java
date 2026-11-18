package cursed.polemy.mixin;

import cursed.polemy.core.events.WitchNeutralityHandler;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Witch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class WitchDespawnMixin {

    @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
    private void polemy$protectWitchesFromPeaceful(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;

        if (mob instanceof Witch witch) {
            if (!WitchNeutralityHandler.isRaidSpawnedWitch(witch)) {
                if (mob.level().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
                    witch.setTarget(null);
                    ci.cancel();
                }
            }
        }
    }
}