package me.roundaround.morestats.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.morestats.MoreStats;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import me.roundaround.trove.gametest.GameTestAssertionException;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * The block-transform stats only count a transformer that actually changed the block. Every use
 * here still reaches {@code BlockTransformer#transformBlock} but matches no rule: an axe on stone,
 * and a hoe / shovel on otherwise-valid ground that is covered (both rules need air above).
 */
@ClientGameTest
public class BlockTransformNoOpTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().create()) {
      BlockPos p = world.playerBlockPos();
      var total = Stats.CUSTOM.get(MoreStats.BLOCK_TRANSFORM);
      var axe = Stats.CUSTOM.get(MoreStats.AXE_TRANSFORM);
      var hoe = Stats.CUSTOM.get(MoreStats.HOE_TRANSFORM);
      var shovel = Stats.CUSTOM.get(MoreStats.SHOVEL_TRANSFORM);
      int totalBefore = world.getStat(total);
      int axeBefore = world.getStat(axe);
      int hoeBefore = world.getStat(hoe);
      int shovelBefore = world.getStat(shovel);

      BlockPos stone = p.south(2);
      world.setBlock(stone, Blocks.STONE);
      useAndExpectUnchanged(context, world, Items.IRON_AXE, stone, Blocks.STONE);

      BlockPos dirt = p.east(2).below();
      world.setBlock(dirt, Blocks.DIRT);
      world.setBlock(dirt.above(), Blocks.GLASS);
      useAndExpectUnchanged(context, world, Items.IRON_HOE, dirt, Blocks.DIRT);

      BlockPos grass = p.west(2).below();
      world.setBlock(grass, Blocks.GRASS_BLOCK);
      world.setBlock(grass.above(), Blocks.GLASS);
      useAndExpectUnchanged(context, world, Items.IRON_SHOVEL, grass, Blocks.GRASS_BLOCK);

      world.assertStat(total, totalBefore);
      world.assertStat(axe, axeBefore);
      world.assertStat(hoe, hoeBefore);
      world.assertStat(shovel, shovelBefore);
    }
  }

  private static void useAndExpectUnchanged(
      ClientTestContext context, ClientWorld world, Item tool, BlockPos pos, Block expected
  ) {
    world.setMainHandItem(tool);
    context.waitTicks(2);
    world.useItemOn(pos);
    context.waitTicks(5);
    Block actual = world.getBlock(pos);
    if (actual != expected) {
      throw new GameTestAssertionException(
          "expected " + expected + " to survive " + tool + " at " + pos.toShortString() + " but was " + actual);
    }
  }
}
