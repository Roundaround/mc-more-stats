package me.roundaround.morestats.mixin;

import me.roundaround.morestats.MoreStats;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrittleIceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrittleIceBlock.class)
public abstract class BrittleIceBlockMixin {
  // stepOn only propagates once the stepped-on block has cracked all the way and broken
  @Inject(
      method = "stepOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;" +
               "Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/level/block/BrittleIceBlock;propagateMelting" +
                   "(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;" +
                   "Lnet/minecraft/util/RandomSource;)V"
      )
  )
  private void morestats$onBreak(Level level, BlockPos pos, BlockState onState, Entity entity, CallbackInfo info) {
    if (entity instanceof ServerPlayer player) {
      player.awardStat(MoreStats.BRITTLE_ICE_BREAK);
    }
  }
}
