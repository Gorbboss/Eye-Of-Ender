package com.carnaleffigy.eyeofender.compat.oculus.sway;

import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.compat.oculus.sway.bliss.BlissSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.bsl.BslSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.complementary.ComplementarySway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.insanity.InsanitySway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.nostalgia.NostalgiaSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.photon.PhotonSway;
import com.mojang.blaze3d.platform.GlUtil;
import java.nio.file.Path;
import java.util.Locale;
import javax.annotation.Nullable;

final class SupportedPacks {
   private SupportedPacks() {
   }

   @Nullable
   static PackSway of(String name, PackOptions options, Path file) {
      String pack = name.toLowerCase(Locale.ROOT);
      if (pack.contains("complementary")) {
         return new ComplementarySway(options);
      } else if (pack.contains("insanity")) {
         return new InsanitySway(options, HashNoise.forVendor(GlUtil.getVendor()));
      } else if (pack.contains("bsl")) {
         return new BslSway(options, HashNoise.forVendor(GlUtil.getVendor()));
      } else if (pack.contains("bliss")) {
         return new BlissSway(options);
      } else if (pack.contains("nostalgia")) {
         return new NostalgiaSway(options, NoiseImage.load(file, "image/noise2D.png"));
      } else {
         return pack.contains("photon") ? new PhotonSway(options, NoiseImage.load(file, "image/noise.png")) : null;
      }
   }
}
