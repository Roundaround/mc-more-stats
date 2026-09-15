package me.roundaround.morestats.mixin;

import me.roundaround.morestats.MoreStats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Cushion.class)
public abstract class CushionMixin {
  // SUCCESS_SERVER is only returned on the server after startRiding succeeded.
  @Inject(method = "interact", at = @At("RETURN"))
  private void morestats$awardCushionSit(
      Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> info
  ) {
    if (info.getReturnValue() == InteractionResult.SUCCESS_SERVER) {
      player.awardStat(MoreStats.CUSHION_SIT);
    }
  }
}
