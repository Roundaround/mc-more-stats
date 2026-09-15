package me.roundaround.morestats.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.morestats.MoreStats;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import me.roundaround.trove.gametest.GameTestAssertionException;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.item.Items;

/**
 * cushion_sit is awarded when {@code Cushion#interact} seats the player (CushionMixin);
 * cushion_time accrues every tick the player's vehicle is a cushion (ServerPlayerMixin#tick).
 * Summons a cushion two blocks ahead, sits on it, and checks both stats.
 */
@ClientGameTest
public class CushionSitTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().create()) {
      // Summon rather than place: CushionItem only places on a top-face click at the block's
      // surface, and placement isn't what's under test.
      Cushion cushion = world.summon(EntityTypes.CUSHION, world.playerBlockPos().south(2));
      context.waitTicks(2);
      if (cushion == null) {
        throw new GameTestAssertionException("cushion did not summon");
      }

      var sitStat = Stats.CUSTOM.get(MoreStats.CUSHION_SIT);
      var timeStat = Stats.CUSTOM.get(MoreStats.CUSHION_TIME);
      int sitBefore = world.getStat(sitStat);
      int timeBefore = world.getStat(timeStat);

      world.setMainHandItem(Items.AIR);
      context.waitTicks(2);
      world.useItemOn(cushion);
      context.waitTicks(40);

      world.assertStat(sitStat, sitBefore + 1);
      world.assertStatAtLeast(timeStat, timeBefore + 20);
    }
  }
}
