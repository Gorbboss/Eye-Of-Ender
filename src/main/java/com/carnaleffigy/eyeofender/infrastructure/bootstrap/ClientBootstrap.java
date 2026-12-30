package com.carnaleffigy.eyeofender.infrastructure.bootstrap;

import com.carnaleffigy.eyeofender.compat.oculus.ShaderPacks;
import com.carnaleffigy.eyeofender.compat.oculus.sway.FoliageSway;
import com.carnaleffigy.eyeofender.content.chat.ChatItems;
import com.carnaleffigy.eyeofender.content.chat.ChatMotion;
import com.carnaleffigy.eyeofender.content.chat.ScreenHooks;
import com.carnaleffigy.eyeofender.content.durability.DurabilityHud;
import com.carnaleffigy.eyeofender.content.helditem.HeldItemHud;
import com.carnaleffigy.eyeofender.content.label.ContainerPreview;
import com.carnaleffigy.eyeofender.content.label.EyeHud;
import com.carnaleffigy.eyeofender.content.layout.LayoutKey;
import com.carnaleffigy.eyeofender.content.logo.ModLogoAnimator;
import com.carnaleffigy.eyeofender.content.mobs.MobBars;
import com.carnaleffigy.eyeofender.content.mobs.MobHud;
import com.carnaleffigy.eyeofender.content.outline.ModelOutline;
import com.carnaleffigy.eyeofender.content.outline.OutlineRenderer;
import com.carnaleffigy.eyeofender.content.requirements.HudRequirements;
import com.carnaleffigy.eyeofender.content.settings.EoeOptionsScreen;
import com.carnaleffigy.eyeofender.content.widgets.WidgetRenderer;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.Projection;
import com.carnaleffigy.eyeofender.infrastructure.config.ConfigMigration;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;

public final class ClientBootstrap {
   private ClientBootstrap() {
   }

   public static void init(IEventBus modBus, net.neoforged.fml.ModContainer container) {
      IEventBus forge = NeoForge.EVENT_BUS;
      Motion.speedFrom(() -> {
         return (Double)EoeConfig.ANIMATION_SPEED.get();
      });
      if (ModList.get().isLoaded("iris")) {
         OutlineRenderer.swayWith(new FoliageSway());
      }

      container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new EoeOptionsScreen(parent));
      modBus.addListener(ClientBootstrap::registerWidgetOverlays);
      modBus.addListener(LayoutKey::register);
      forge.addListener(ClientBootstrap::tickWidgets);
      forge.addListener(HeldItemHud::onOverlayPre);
      forge.addListener(EventPriority.HIGH, ScreenHooks::renderPre);
      forge.addListener(ScreenHooks::renderPost);
      forge.addListener(ScreenHooks::mousePressed);
      forge.addListener(ScreenHooks::mouseReleased);
      forge.addListener(ScreenHooks::mouseDragged);
      forge.addListener(ScreenHooks::keyPressed);
      forge.addListener(ScreenHooks::charTyped);
      forge.addListener(ChatItems::onChat);
      forge.addListener(MobBars::onAttack);
      modBus.addListener(ConfigMigration::onLoading);
      modBus.addListener(ClientBootstrap::registerOverlays);
      modBus.addListener(ClientBootstrap::registerReloadListeners);
      forge.addListener(OutlineRenderer::onHighlight);
      forge.addListener(ClientBootstrap::onRenderLevel);
      forge.addListener(ClientBootstrap::onClientTick);
      forge.addListener(ModLogoAnimator::onRender);
   }

   private static void registerWidgetOverlays(RegisterGuiLayersEvent event) {
      event.registerAbove(VanillaGuiLayers.SELECTED_ITEM_NAME, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("eye_of_ender", "held_item"), (g,d) -> HeldItemHud.render(Minecraft.getInstance().gui, g, d.getGameTimeDeltaPartialTick(false), g.guiWidth(), g.guiHeight()));
      event.registerAbove(VanillaGuiLayers.HOTBAR, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("eye_of_ender", "durability"), (g,d) -> DurabilityHud.render(Minecraft.getInstance().gui, g, d.getGameTimeDeltaPartialTick(false), g.guiWidth(), g.guiHeight()));
      event.registerBelow(VanillaGuiLayers.CHAT, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("eye_of_ender", "chat_motion_begin"), (g,d) -> ChatMotion.panelBegin(Minecraft.getInstance().gui, g, d.getGameTimeDeltaPartialTick(false), g.guiWidth(), g.guiHeight()));
      event.registerAbove(VanillaGuiLayers.CHAT, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("eye_of_ender", "chat_motion_end"), (g,d) -> ChatMotion.panelEnd(Minecraft.getInstance().gui, g, d.getGameTimeDeltaPartialTick(false), g.guiWidth(), g.guiHeight()));
      event.registerAboveAll(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("eye_of_ender", "mobs"), (graphics, delta) -> {
         MobHud.render(graphics, delta.getGameTimeDeltaPartialTick(false), graphics.guiWidth(), graphics.guiHeight());
      });
      event.registerAboveAll(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("eye_of_ender", "widgets"), (graphics, delta) -> {
         WidgetRenderer.render(graphics, delta.getGameTimeDeltaPartialTick(false), graphics.guiWidth(), graphics.guiHeight());
      });
   }

   private static void registerOverlays(RegisterGuiLayersEvent event) {
      event.registerAbove(VanillaGuiLayers.CROSSHAIR, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("eye_of_ender", "eye"), (graphics, delta) -> {
         EyeHud.render(graphics, delta.getGameTimeDeltaPartialTick(false), graphics.guiWidth(), graphics.guiHeight());
      });
   }

   private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)(manager) -> {
         ModelOutline.clear();
      });
   }

   private static void tickWidgets(ClientTickEvent.Post event) {
      {
         WidgetRenderer.tick();
         Minecraft minecraft = Minecraft.getInstance();
         ContainerPreview.tick(minecraft);
         MobHud.tick(minecraft);
         HeldItemHud.tick(minecraft);
         LayoutKey.tick(minecraft);
      }
   }

   private static void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS && !ShaderPacks.renderingShadows()) {
         Projection.capture(event.getProjectionMatrix(), event.getPoseStack().last().pose(), event.getCamera().getPosition());
         OutlineRenderer.onRenderLevel(event);
         MobBars.onRenderLevel(event);
      }

   }

   private static void onClientTick(ClientTickEvent.Post event) {
      {
         HudRequirements.tick(Minecraft.getInstance());
         EyeHud.tick();
      }

   }
}
