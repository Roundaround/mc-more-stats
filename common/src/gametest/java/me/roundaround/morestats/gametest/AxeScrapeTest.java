package me.roundaround.morestats.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.morestats.MoreStats;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import me.roundaround.trove.gametest.GameTestAssertionException;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * axe_transform is "Blocks Stripped or Scraped": the axe transformer also carries the copper
 * wax-off and de-oxidise rules, so both must count exactly like a strip. Takes one waxed exposed
 * copper block down to plain copper in two uses.
 */
@ClientGameTest
public class AxeScrapeTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().create()) {
      var total = Stats.CUSTOM.get(MoreStats.BLOCK_TRANSFORM);
      var axe = Stats.CUSTOM.get(MoreStats.AXE_TRANSFORM);
      int totalBefore = world.getStat(total);
      int axeBefore = world.getStat(axe);

      BlockPos copper = world.playerBlockPos().south(2);
      world.setBlock(copper, Blocks.COPPER_BLOCK.waxed().exposed());
      world.setMainHandItem(Items.IRON_AXE);
      context.waitTicks(2);

      world.useItemOn(copper);
      context.waitTicks(5);
      expectBlock(world, copper, Blocks.COPPER_BLOCK.weathering().exposed());
      world.assertStat(axe, axeBefore + 1);

      world.useItemOn(copper);
      context.waitTicks(5);
      expectBlock(world, copper, Blocks.COPPER_BLOCK.weathering().unaffected());
      world.assertStat(axe, axeBefore + 2);

      world.assertStat(total, totalBefore + 2);
    }
  }

  private static void expectBlock(ClientWorld world, BlockPos pos, Block expected) {
    Block actual = world.getBlock(pos);
    if (actual != expected) {
      throw new GameTestAssertionException("expected " + expected + " at " + pos.toShortString() + " but was " + actual);
    }
  }
}
