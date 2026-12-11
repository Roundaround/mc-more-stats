package me.roundaround.morestats.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.morestats.MoreStats;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

@ClientGameTest
public class FreezingEffectTimeTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().create()) {
      var stat = Stats.CUSTOM.get(MoreStats.FREEZING_EFFECT_TIME);
      int before = world.getStat(stat);

      world.runCommand("weather clear");
      world.effect("minecraft:freezing", 30, 0);
      context.waitTicks(40);
      world.assertStatAtLeast(stat, before + 1);

      world.setEquipment(EquipmentSlot.FEET, Items.LEATHER_BOOTS);
      context.waitTicks(2);
      int withLeather = world.getStat(stat);
      context.waitTicks(40);
      world.assertStat(stat, withLeather);

      world.setEquipment(EquipmentSlot.FEET, Items.AIR);
      world.setOnFireTicks(200);
      context.waitTicks(2);
      int onFire = world.getStat(stat);
      context.waitTicks(20);
      world.assertStat(stat, onFire);
    }
  }
}
