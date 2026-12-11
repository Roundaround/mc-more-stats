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

@ClientGameTest
public class StalagmiteDamageTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().create()) {
      var damageStat = Stats.CUSTOM.get(MoreStats.STALAGMITE_DAMAGE);
      var totemStat = Stats.CUSTOM.get(MoreStats.STALAGMITE_TOTEM_POP);
      var fallStat = Stats.CUSTOM.get(MoreStats.FALL_DAMAGE);
      int damageBefore = world.getStat(damageStat);
      int totemBefore = world.getStat(totemStat);
      int fallBefore = world.getStat(fallStat);

      world.setHunger(5, 0f);
      world.setHealth(0.5f);
      world.setOffHandItem(Items.TOTEM_OF_UNDYING);

      // the default icicle state is an upward tip
      BlockPos pos = world.playerBlockPos();
      world.setBlock(pos, Blocks.ICICLE);
      world.teleport(pos.getX() + 0.5, pos.getY() + 10, pos.getZ() + 0.5);
      world.waitForAbsorption();

      world.assertStatAtLeast(damageStat, damageBefore + 1);
      world.assertStat(totemStat, totemBefore + 1);
      world.assertStat(fallStat, fallBefore);
    }
  }
}
