package me.roundaround.morestats.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.morestats.MoreStats;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.block.Blocks;

@ClientGameTest
public class BrittleIceTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().create()) {
      var stat = Stats.CUSTOM.get(MoreStats.BRITTLE_ICE_BREAK);
      int before = world.getStat(stat);

      BlockPos below = world.playerBlockPos().below();
      world.setBlock(below, Blocks.BRITTLE_ICE);

      // four cracking steps, 24 ticks apart
      context.waitTicks(160);

      if (world.getBlock(below) == Blocks.BRITTLE_ICE) {
        throw new AssertionError("brittle ice under the player never broke");
      }
      world.assertStat(stat, before + 1);
    }
  }
}
