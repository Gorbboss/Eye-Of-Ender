package com.carnaleffigy.eyeofender;

import com.carnaleffigy.eyeofender.infrastructure.bootstrap.ClientBootstrap;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(value="eye_of_ender", dist=Dist.CLIENT)
public final class EyeOfEnder {
   public static final String MOD_ID = "eye_of_ender";

   public EyeOfEnder(net.neoforged.bus.api.IEventBus bus, net.neoforged.fml.ModContainer container) {
      container.registerConfig(Type.CLIENT, EoeConfig.SPEC);
      ClientBootstrap.init(bus, container);
   }
}
