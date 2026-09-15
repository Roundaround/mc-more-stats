package me.roundaround.morestats.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.morestats.MoreStats;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * block_transform (+ the per-tool axe/hoe/shovel stats) are awarded when a block_transformer item
 * successfully changes a block on the server (ItemMixin wrapping BlockTransformer#transformBlock).
 * Strips a log with an axe, tills dirt with a hoe and paths a grass block with a shovel.
 */
@ClientGameTest
public class BlockTransformTest implements ClientTest {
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

      // Axe: strip a log standing two blocks ahead.
      BlockPos log = p.south(2);
      world.setBlock(log, Blocks.OAK_LOG);
      world.setMainHandItem(Items.IRON_AXE);
      context.waitTicks(2);
      world.useItemOn(log);
      context.waitTicks(5);
      world.assertStat(axe, axeBefore + 1);
      world.setBlock(log, Blocks.AIR);

      // Hoe: till dirt at ground level with air above it.
      BlockPos dirt = p.south(2).below();
      world.setBlock(dirt, Blocks.DIRT);
      world.setMainHandItem(Items.IRON_HOE);
      context.waitTicks(2);
      world.useItemOn(dirt);
      context.waitTicks(5);
      world.assertStat(hoe, hoeBefore + 1);

      // Shovel: make a path on a grass block.
      BlockPos grass = p.south(3).below();
      world.setBlock(grass, Blocks.GRASS_BLOCK);
      world.setMainHandItem(Items.IRON_SHOVEL);
      context.waitTicks(2);
      world.useItemOn(grass);
      context.waitTicks(5);
      world.assertStat(shovel, shovelBefore + 1);

      world.assertStat(total, totalBefore + 3);
    }
  }
}
