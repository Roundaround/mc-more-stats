package me.roundaround.morestats.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.roundaround.morestats.MoreStats;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Item.class)
public abstract class ItemMixin {
  // 26.3 routes every strip / till / path / scrape through the item's block_transformer component,
  // so this one call covers modded and data-pack transformers too.
  @WrapOperation(
      method = "useOn", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/core/component/BlockTransformer;transformBlock" +
               "(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"
  )
  )
  private InteractionResult morestats$awardBlockTransform(
      BlockTransformer transformer, UseOnContext context, Operation<InteractionResult> original
  ) {
    InteractionResult result = original.call(transformer, context);
    Player player = context.getPlayer();
    if (!(result instanceof InteractionResult.Success) || player == null || context.getLevel().isClientSide()) {
      return result;
    }
    player.awardStat(MoreStats.BLOCK_TRANSFORM);
    Holder<BlockTransformer> holder = context.getItemInHand().get(DataComponents.BLOCK_TRANSFORMER);
    ResourceKey<BlockTransformer> key = holder == null ? null : holder.unwrapKey().orElse(null);
    if (BlockTransformers.AXE.equals(key)) {
      player.awardStat(MoreStats.AXE_TRANSFORM);
    } else if (BlockTransformers.HOE.equals(key)) {
      player.awardStat(MoreStats.HOE_TRANSFORM);
    } else if (BlockTransformers.SHOVEL.equals(key)) {
      player.awardStat(MoreStats.SHOVEL_TRANSFORM);
    }
    return result;
  }
}
