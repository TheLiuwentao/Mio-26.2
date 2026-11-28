/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.bootstrap;

import dev.dio.client.utils.world.BlockBreakTracker;
import dev.dio.client.utils.inventory.ChestSearchController;
import dev.dio.client.modules.PlacementModule;
import dev.dio.client.managers.RotationManager;
import dev.dio.client.managers.ServerStateManager;
import dev.dio.client.managers.ModuleRegistry;
import dev.dio.client.modules.client.AntiCheatModule;
import dev.dio.client.modules.client.BaritoneModule;
import dev.dio.client.modules.client.ColorsModule;
import dev.dio.client.modules.client.HUDModule;
import dev.dio.client.modules.combat.AnchorAuraModule;
import dev.dio.client.modules.combat.AntiFeetPlaceModule;
import dev.dio.client.modules.combat.AntiPhaseModule;
import dev.dio.client.modules.combat.AuraModule;
import dev.dio.client.modules.combat.AutoArmorModule;
import dev.dio.client.modules.combat.AutoClickerModule;
import dev.dio.client.modules.combat.AutoCrystalModule;
import dev.dio.client.modules.combat.AutoDropModule;
import dev.dio.client.modules.combat.AutoExpModule;
import dev.dio.client.modules.combat.AutoLogModule;
import dev.dio.client.modules.combat.AutoMaceModule;
import dev.dio.client.modules.combat.AutoMineModule;
import dev.dio.client.modules.combat.AutoTrapModule;
import dev.dio.client.modules.combat.BlockerModule;
import dev.dio.client.modules.combat.CriticalsModule;
import dev.dio.client.modules.combat.FeetPlaceModule;
import dev.dio.client.modules.combat.KeyPearlModule;
import dev.dio.client.modules.combat.MainhandModule;
import dev.dio.client.modules.combat.OffhandModule;
import dev.dio.client.modules.combat.PlainHoleFillPolicy;
import dev.dio.client.modules.combat.PusherModule;
import dev.dio.client.modules.combat.WebAuraModule;
import dev.dio.client.modules.exploit.ChorusControlModule;
import dev.dio.client.modules.exploit.FastLatencyModule;
import dev.dio.client.modules.exploit.PhaseModule;
import dev.dio.client.modules.exploit.ReachModule;
import dev.dio.client.modules.exploit.RocketExtenderModule;
import dev.dio.client.modules.exploit.TimerModule;
import dev.dio.client.modules.misc.AutoSignModule;
import dev.dio.client.modules.misc.BetterChatModule;
import dev.dio.client.modules.misc.MiddleClickModule;
import dev.dio.client.modules.movement.AutoWalkModule;
import dev.dio.client.modules.movement.ElytraFlyModule;
import dev.dio.client.modules.movement.FastClimbModule;
import dev.dio.client.modules.movement.FastFallModule;
import dev.dio.client.modules.movement.FastSwimModule;
import dev.dio.client.modules.movement.FastWebModule;
import dev.dio.client.modules.movement.FireworksModule;
import dev.dio.client.modules.movement.HighJumpModule;
import dev.dio.client.modules.movement.NoSlowModule;
import dev.dio.client.modules.movement.ObstaclePasserModule;
import dev.dio.client.modules.movement.SpeedModule;
import dev.dio.client.modules.movement.SprintModule;
import dev.dio.client.modules.movement.StepModule;
import dev.dio.client.modules.movement.VelocityModule;
import dev.dio.client.modules.movement.WarpModule;
import dev.dio.client.modules.player.AutoToolModule;
import dev.dio.client.modules.player.ChestStealerModule;
import dev.dio.client.modules.player.FastPlaceModule;
import dev.dio.client.modules.player.FreecamInput;
import dev.dio.client.modules.player.InventorySorterModule;
import dev.dio.client.modules.player.NukerModule;
import dev.dio.client.modules.player.ReplenishModule;
import dev.dio.client.modules.player.ScaffoldModule;
import dev.dio.client.modules.player.SourceFillModule;
import dev.dio.client.modules.player.SpeedMineModule;
import dev.dio.client.modules.render.ChamsModule;
import dev.dio.client.modules.render.ESPModule;
import dev.dio.client.modules.render.FreeLookModule;
import dev.dio.client.modules.render.HighlightModule;
import dev.dio.client.modules.render.HitmarkerModule;
import dev.dio.client.modules.render.LogoutSpotsModule;
import dev.dio.client.modules.render.NameTagsModule;
import dev.dio.client.modules.render.ParticlesModule;
import dev.dio.client.modules.render.ProjectileTrajectorySimulator;
import dev.dio.client.modules.render.SearchModule;
import dev.dio.client.modules.render.ShaderModule;
import dev.dio.client.modules.render.SkeletonModule;
import dev.dio.client.modules.render.TracersModule;
import dev.dio.client.settings.ColorSetting;
import dev.dio.mixin.BlockModuleBindings;
import dev.dio.mixin.BundleContentsModuleBindings;
import dev.dio.mixin.EntityModuleBindings;
import dev.dio.mixin.HoneyBlockModuleBindings;
import dev.dio.mixin.LevelModuleBindings;
import dev.dio.mixin.LiquidBlockModuleBindings;
import dev.dio.mixin.LivingEntityModuleBindings;
import dev.dio.mixin.MinecraftModuleBindings;
import dev.dio.mixin.MobModuleBindings;
import dev.dio.mixin.PlayerModuleBindings;
import dev.dio.mixin.RenderTypeColorModuleBindings;
import dev.dio.mixin.SlimeBlockModuleBindings;
import dev.dio.mixin.SweetBerryBushBlockModuleBindings;
import dev.dio.mixin.TextureTransformModuleBindings;
import dev.dio.mixin.TridentItemModuleBindings;
import dev.dio.mixin.WebBlockModuleBindings;
import java.util.Objects;

public final class ModuleDependencies {
   private ModuleDependencies() {}

   public static void bind(ModuleRegistry registry) {
      Objects.requireNonNull(registry, "Module manager is not initialized");
      bindMinecraftHooks(registry);
      ServerStateManager.bindModules(registry);
      BlockBreakTracker.bindModules(registry);
      RotationManager.bindReferencedModules(registry);
      SprintModule.bindReferencedModules(registry);
      ColorSetting.bindModuleRegistry(registry);
      CriticalsModule.bindModules(registry);
      HighlightModule.bindModuleDependencies(registry);
      AuraModule.bindModuleRegistry(registry);
      ScaffoldModule.bindReferencedModules(registry);
      NoSlowModule.bindReferencedModules(registry);
      VelocityModule.bindModules(registry);
      OffhandModule.bindModuleConnections(registry);
      SpeedModule.bindReferencedModules(registry);
      StepModule.bindReferencedModules(registry);
      ESPModule.bindModules(registry);
      MiddleClickModule.bindReferencedModules(registry);
      TimerModule.bindReferencedModules(registry);
      AutoLogModule.bindModules(registry);
      FastPlaceModule.bindModules(registry);
      ElytraFlyModule.bindModuleReferences(registry);
      AutoWalkModule.bindReferencedModules(registry);
      AnchorAuraModule.bindReferencedModules(registry);
      PlacementModule.bindModules(registry);
      FeetPlaceModule.bindReferencedModules(registry);
      FastFallModule.bindReferencedModules(registry);
      ReplenishModule.bindModules(registry);
      PlainHoleFillPolicy.connectSpeedMineModule(registry);
      AutoTrapModule.bindReferencedModules(registry);
      AutoCrystalModule.bindReferencedModules(registry);
      SpeedMineModule.bindModules(registry);
      AutoExpModule.bindReferencedModules(registry);
      BetterChatModule.bindReferencedModules(registry);
      HUDModule.bindReferencedModules(registry);
      ChamsModule.bindReferencedModules(registry);
      NameTagsModule.bindReferencedModules(registry);
      KeyPearlModule.bindReferencedModules(registry);
      ChestSearchController.bindReferencedModules(registry);
      ShaderModule.bindModules(registry);
      HitmarkerModule.bindCrosshair(registry);
      SearchModule.bindModules(registry);
      AutoArmorModule.bindModuleRegistry(registry);
      NukerModule.bindReferencedModules(registry);
      LogoutSpotsModule.bindFontsModule(registry);
      ChorusControlModule.bindModules(registry);
      FastSwimModule.bindReferencedModules(registry);
      SkeletonModule.bindModuleDependencies(registry);
      BlockerModule.bindReferencedModules(registry);
      WarpModule.bindReferencedModules(registry);
      AutoToolModule.bindModules(registry);
      ParticlesModule.bindColorsModule(registry);
      FreecamInput.bindModules(registry);
      TracersModule.bindReferencedModules(registry);
      FreeLookModule.bindReferencedModules(registry);
      ProjectileTrajectorySimulator.bindModules(registry);
      ReachModule.bindModuleDependencies(registry);
      WebAuraModule.bindModules(registry);
      ChestStealerModule.bindReferencedModules(registry);
      FastLatencyModule.bindReferencedModules(registry);
      AntiCheatModule.bindReferencedModules(registry);
      FastWebModule.bindModules(registry);
      RocketExtenderModule.bindReferencedModules(registry);
      ColorsModule.bindSearchModule(registry);
      AutoDropModule.bindModules(registry);
      PhaseModule.bindReferencedModules(registry);
      AutoMineModule.bindReferencedModules(registry);
      AutoSignModule.bindModules(registry);
      PusherModule.bindModules(registry);
      dev.dio.client.modules.combat.PistonCrystalModule.bindModules(registry);
      AutoClickerModule.bindModules(registry);
      FireworksModule.bindModules(registry);
      HighJumpModule.bindReferencedModules(registry);
      MainhandModule.bindModuleConnections(registry);
      AntiPhaseModule.bindMultiTaskModule(registry);
      FastClimbModule.bindModules(registry);
      SourceFillModule.bindModuleReferences(registry);
      InventorySorterModule.bindModules(registry);
      AutoMaceModule.bindReferencedModules(registry);
      AntiFeetPlaceModule.bindModules(registry);
      BaritoneModule.bindModuleDependencies(registry);
      ObstaclePasserModule.bindModules(registry);
   }

   private static void bindMinecraftHooks(ModuleRegistry registry) {
      BlockModuleBindings.bind(registry);
      LiquidBlockModuleBindings.bind(registry);
      WebBlockModuleBindings.bind(registry);
      SlimeBlockModuleBindings.bind(registry);
      SweetBerryBushBlockModuleBindings.bind(registry);
      HoneyBlockModuleBindings.bind(registry);
      MinecraftModuleBindings.bind(registry);
      BundleContentsModuleBindings.bind(registry);
      LevelModuleBindings.bind(registry);
      EntityModuleBindings.bind(registry);
      LivingEntityModuleBindings.bind(registry);
      TridentItemModuleBindings.bind(registry);
      TextureTransformModuleBindings.bind(registry);
      RenderTypeColorModuleBindings.bind(registry);
      MobModuleBindings.bind(registry);
      PlayerModuleBindings.bind(registry);
   }
}

