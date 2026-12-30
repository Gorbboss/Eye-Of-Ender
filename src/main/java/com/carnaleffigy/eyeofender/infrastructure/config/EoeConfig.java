package com.carnaleffigy.eyeofender.infrastructure.config;

import com.carnaleffigy.eyeofender.content.requirements.HudRequirements;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class EoeConfig {
   public static final ModConfigSpec SPEC;
   public static final ModConfigSpec.BooleanValue OUTLINE_ENABLED;
   public static final ModConfigSpec.DoubleValue OUTLINE_THICKNESS;
   public static final ModConfigSpec.BooleanValue OUTLINE_REAL_SHAPE;
   public static final ModConfigSpec.BooleanValue OUTLINE_FOLLOW_FOLIAGE;
   public static final ModConfigSpec.BooleanValue HUD_ENABLED;
   public static final ModConfigSpec.BooleanValue LABEL_BLOCKS;
   public static final ModConfigSpec.BooleanValue LABEL_ITEMS;
   public static final ModConfigSpec.BooleanValue LABEL_ENTITIES;
   public static final ModConfigSpec.DoubleValue HUD_SCALE;
   public static final ModConfigSpec.BooleanValue SHOW_MOD_NAME;
   public static final ModConfigSpec.BooleanValue SHOW_ACTIONS;
   public static final ModConfigSpec.BooleanValue SHOW_CONNECTOR;
   public static final ModConfigSpec.DoubleValue BACKGROUND_OPACITY;
   public static final ModConfigSpec.ConfigValue<String> MOD_NAME_COLOR;
   public static final ModConfigSpec.DoubleValue ANIMATION_SPEED;
   public static final ModConfigSpec.DoubleValue HUD_DELAY;

   public static int modNameRgb() {
      try {
         String s = ((String)MOD_NAME_COLOR.get()).trim();
         if (s.startsWith("#")) {
            s = s.substring(1);
         }

         return Integer.parseInt(s, 16) & 16777215;
      } catch (Exception var1) {
         return 11053224;
      }
   }

   private EoeConfig() {
   }

   public static void load() {
   }

   static {
      ModConfigSpec.Builder b = new ModConfigSpec.Builder();
      b.comment("The block outline: white. Cube-like blocks outline only the face you look at; everything else (flowers, fences, torches, modded decorations) gets its real outline, traced from the model and texture.").push("outline");
      OUTLINE_ENABLED = b.comment("Replace the vanilla outline with the Eye of Ender outline.").define("enabled", true);
      OUTLINE_THICKNESS = b.comment("Line thickness in pixels at 1920px window width (vanilla is 2.5). Scales with window size.").defineInRange("thickness", 3.5, 1.0, 12.0);
      OUTLINE_REAL_SHAPE = b.comment(new String[]{"Non-cube blocks (flowers, fences, torches...): trace the real outer outline from the model and texture.", "Set to false to outline the block's shape instead, like vanilla does."}).define("realShape", true);
      OUTLINE_FOLLOW_FOLIAGE = b.comment("With Oculus and a supported shader pack (BSL, Bliss, Complementary, Insanity, Nostalgia, Photon), sway the outline with the leaves and plants the pack moves.").define("followFoliage", true);
      b.pop();
      b.comment("The label shown beside whatever you are looking at.").push("hud");
      HUD_ENABLED = b.define("enabled", true);
      LABEL_BLOCKS = b.comment("Label for blocks.").define("blocks", true);
      LABEL_ITEMS = b.comment("Label for items lying on the ground.").define("items", true);
      LABEL_ENTITIES = b.comment("Label for item frames, armor stands and containers on wheels or boats.").define("entities", true);
      HUD_SCALE = b.comment("Size of the label.").defineInRange("scale", 1.0, 0.5, 2.0);
      SHOW_MOD_NAME = b.comment("Show the small italic mod name under the object name.").define("showModName", true);
      SHOW_ACTIONS = b.comment("Show the animated pixel-art actions (click to open, hold to mine...).").define("showActions", true);
      SHOW_CONNECTOR = b.comment("Draw the thin line linking the label to the object.").define("showConnector", true);
      BACKGROUND_OPACITY = b.comment("Opacity of the faint dark backdrop behind the label (0 = none).").defineInRange("backgroundOpacity", 0.3, 0.0, 1.0);
      MOD_NAME_COLOR = b.comment("Hex color of the mod name line. Use \"#5555FF\" for the classic Mod Name Tooltip blue.").define("modNameColor", "#A8A8A8");
      ANIMATION_SPEED = b.comment("Multiplier for fade / slide / follow animations.").defineInRange("animationSpeed", 1.0, 0.25, 4.0);
      HUD_DELAY = b.comment(new String[]{"Seconds you keep looking at a block, item or mob before its label fades in (0 = at once).", "Glancing across things no longer flashes a label for each one; the old label fades out before the next fades in."}).defineInRange("focusDelay", 0.35, 0.0, 2.0);
      b.pop();
      WidgetConfig.define(b);
      HudRequirements.define(b);
      SPEC = b.build();
   }
}
