package com.carnaleffigy.eyeofender.compat.oculus.sway.photon;

import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.compat.oculus.sway.Glsl;
import com.carnaleffigy.eyeofender.compat.oculus.sway.SwayFrame;

final class Weather {
   private static final float GOLDEN_RATIO = (float)(0.5 + 0.5 * Math.sqrt(5.0));
   private final boolean random;
   private final float bias;
   private final float speed;

   Weather(PackOptions options) {
      this.random = options.flag("RANDOM_WEATHER_VARIATION", true);
      this.bias = options.number("WEATHER_WIND_BIAS", 0.0F);
      this.speed = 0.5F * GOLDEN_RATIO / 600.0F * options.number("WEATHER_WIND_VARIATION_SPEED", 1.0F);
   }

   float wind(SwayFrame frame) {
      float wind = 0.5F;
      if (this.random) {
         float age = ((float)(frame.worldDay() % 128L) * 24000.0F + (float)frame.worldTime()) / 20.0F;
         wind = noise(age * this.speed + 83.236F);
      }

      return Glsl.clamp(wind + 0.33F * frame.wetness() + this.bias, 0.0F, 1.0F);
   }

   private static float noise(float x) {
      float whole = (float)Math.floor((double)x);
      float part = Glsl.smooth(x - whole);
      return Glsl.mix(hash(whole), hash(whole + 1.0F), part);
   }

   private static float hash(float p) {
      float h = Glsl.fract(p * 0.1031F);
      h *= h + 33.33F;
      h *= h + h;
      return Glsl.fract(h);
   }
}
