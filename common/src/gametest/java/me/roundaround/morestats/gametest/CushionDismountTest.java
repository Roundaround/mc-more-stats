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
 * The edges of the cushion stats: a sneaking interact is a vanilla PASS and must not count as a
 * sit, and cushion_time must stop accruing once the player gets up.
 */
@ClientGameTest
public class CushionDismountTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().create()) {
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

      context.runOnClient((mc) -> mc.options.keyShift.setDown(true));
      context.waitTicks(5);
      world.useItemOn(cushion);
      context.waitTicks(10);
      context.runOnClient((mc) -> mc.options.keyShift.setDown(false));
      context.waitTicks(5);
      expectRiding(world, false, "a sneaking interact seated the player");
      world.assertStat(sitStat, sitBefore);
      world.assertStat(timeStat, timeBefore);

      world.useItemOn(cushion);
      context.waitTicks(20);
      expectRiding(world, true, "the player did not sit on the cushion");

      world.sneak(5);
      context.waitTicks(5);
      expectRiding(world, false, "sneaking did not dismount the player");
      int timeAfterDismount = world.getStat(timeStat);
      if (timeAfterDismount <= timeBefore) {
        throw new GameTestAssertionException("cushion_time did not accrue while seated");
      }

      context.waitTicks(40);
      world.assertStat(sitStat, sitBefore + 1);
      world.assertStat(timeStat, timeAfterDismount);
    }
  }

  private static void expectRiding(ClientWorld world, boolean expected, String failure) {
    boolean riding = world.computeOnServerPlayer((player) -> player.getVehicle() instanceof Cushion);
    if (riding != expected) {
      throw new GameTestAssertionException(failure);
    }
  }
}
