package cursed.polemy.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(Raid.class)
public class RaidMixin {

    @Inject(method = "joinRaid", at = @At("HEAD"), cancellable = true)
    private void excludeExistingWitches(int wave, Raider raider, @Nullable BlockPos pos, boolean isRecruited, CallbackInfo ci) {

        if (isRecruited && raider instanceof Witch) {
            ci.cancel();
        }
    }
}
