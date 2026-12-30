package io.github.gorbboss.eye;

import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Quaternionf;

@Mod(value = "eye_of_ender", dist = Dist.CLIENT)
public final class EyeOfEnder {
    private Minecraft mc;
    private final Properties options = new Properties();
    private final List<ItemStack> preview = new ArrayList<>();
    private net.minecraft.client.multiplayer.ClientLevel lastLevel;
    private BlockPos lastPos;
    private long nextRead;
    private CompletableFuture<List<ItemStack>> pending;
    private float yaw, pitch, leanX, leanY;
    private long lastFrame;
    private int extra;

    public EyeOfEnder() {
        var path = FMLPaths.CONFIGDIR.get().resolve("eye_of_ender.properties");
        options.setProperty("top", "14");
        options.setProperty("scale", "1");
        for (String k : List.of("enabled","tilt","fluids","contents","actions","modName","health"))
            options.setProperty(k, "true");
        try {
            if (Files.exists(path)) {
                try (var in = Files.newInputStream(path)) { options.load(in); }
            } else {
                try (var out = Files.newOutputStream(path)) {
                    options.store(out, "Eye of Ender | scale 0.5 to 2.0 | restart after changes");
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            LogUtils.getLogger().warn("Cannot read or create Eye of Ender options", e);
        }
        NeoForge.EVENT_BUS.addListener(this::render);
    }

    private boolean on(String key) { return Boolean.parseBoolean(options.getProperty(key)); }
    private float number(String key, float fallback, float min, float max) {
        try {
            float n = Float.parseFloat(options.getProperty(key));
            if (Float.isFinite(n)) return Mth.clamp(n, min, max);
        } catch (NumberFormatException ignored) {}
        return fallback;
    }

    // Read only loaded vanilla inventories on the integrated server thread.
    // Never roll a loot table or request private inventory data over the network.
    private void contents(BlockPos pos) {
        if (lastLevel != mc.level || !Objects.equals(lastPos, pos)) {
            lastLevel = pos == null ? null : mc.level;
            lastPos = pos;
            pending = null;
            preview.clear();
            extra = 0;
            nextRead = 0;
        }
        var server = mc.getSingleplayerServer();
        if (pos == null || server == null || !on("contents")) return;
        if (pending != null && pending.isDone()) {
            var items = pending.getNow(List.of());
            preview.clear();
            preview.addAll(items.subList(0, Math.min(8, items.size())));
            extra = items.size() - preview.size();
            pending = null;
        }
        long now = System.nanoTime();
        if (pending != null || now < nextRead) return;
        nextRead = now + 250_000_000L;
        var dim = mc.level.dimension();
        var id = mc.player.getUUID();
        pending = server.<List<ItemStack>>submit(() -> {
            var level = server.getLevel(dim);
            var player = server.getPlayerList().getPlayer(id);
            if (level == null || player == null || player.level() != level || !level.hasChunkAt(pos)
                    || !player.canInteractWithBlock(pos, 0)) return List.of();
            var be = level.getBlockEntity(pos);
            if (!(be instanceof Container inv) || !inv.stillValid(player)
                    || !BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()).getNamespace().equals("minecraft"))
                return List.of();
            if (be instanceof RandomizableContainerBlockEntity loot && loot.getLootTable() != null)
                return List.of();
            if (be.saveWithoutMetadata(level.registryAccess()).contains("Lock")) return List.of();
            List<ItemStack> items = new ArrayList<>();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack stack = inv.getItem(i);
                if (!stack.isEmpty()) items.add(stack.copy());
            }
            return items;
        }).exceptionally(error -> {
            LogUtils.getLogger().debug("Inventory preview unavailable", error);
            return List.of();
        });
    }

    private static String action(Block block) {
        if (block instanceof DoorBlock || block instanceof TrapDoorBlock || block instanceof FenceGateBlock)
            return "Toggle";
        if (block instanceof LeverBlock) return "Switch";
        if (block instanceof ButtonBlock) return "Press";
        if (block instanceof BedBlock) return "Sleep";
        if (block instanceof CraftingTableBlock) return "Craft";
        if (block instanceof AbstractChestBlock || block instanceof BarrelBlock || block instanceof ShulkerBoxBlock
                || block instanceof AbstractFurnaceBlock || block instanceof HopperBlock
                || block instanceof DispenserBlock || block instanceof BrewingStandBlock) return "Open";
        return "";
    }

    private void render(RenderGuiEvent.Post event) {
        mc = Minecraft.getInstance();
        var p = mc.player;
        if (!on("enabled") || p == null || mc.level == null || mc.screen != null
                || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen() || mc.hitResult == null) {
            contents(null);
            return;
        }
        HitResult hit = mc.hitResult;
        if (on("fluids") && !(hit instanceof EntityHitResult)) {
            var fluidHit = p.pick(p.blockInteractionRange(), 1, true);
            if (fluidHit instanceof BlockHitResult trace && trace.getType() == HitResult.Type.BLOCK
                    && mc.level.getBlockState(trace.getBlockPos()).getBlock() instanceof LiquidBlock
                    && (hit.getType() == HitResult.Type.MISS || trace.distanceTo(p) <= hit.distanceTo(p))) hit = trace;
        }
        String name, mod, hint = "";
        ItemStack icon = ItemStack.EMPTY;
        float health = -1;
        BlockPos container = null;
        if (hit instanceof EntityHitResult target) {
            var entity = target.getEntity();
            name = entity.getName().getString();
            mod = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace();
            if (entity instanceof LivingEntity mob && on("health")) {
                health = Mth.clamp(mob.getHealth() / Math.max(1, mob.getMaxHealth()), 0, 1);
                name += "  " + Mth.ceil(mob.getHealth()) + "/" + Mth.ceil(mob.getMaxHealth());
            }
            if (entity instanceof AbstractVillager) hint = "Trade";
            if (entity instanceof net.minecraft.world.entity.item.ItemEntity item) {
                icon = item.getItem();
                name = icon.getHoverName().getString() + " ×" + icon.getCount();
            }
        } else if (hit instanceof BlockHitResult target && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = target.getBlockPos();
            var state = mc.level.getBlockState(pos);
            var b = state.getBlock();
            name = b.getName().getString();
            mod = BuiltInRegistries.BLOCK.getKey(b).getNamespace();
            icon = b.asItem().getDefaultInstance();
            hint = action(b);
            if (b instanceof LiquidBlock) {
                var fluid = state.getFluidState();
                name = fluid.getFluidType().getDescription().getString();
                icon = fluid.getType().getBucket().getDefaultInstance();
                hint = fluid.isSource() && p.getMainHandItem().is(Items.BUCKET) ? "Collect" : "";
            } else if (mc.level.getBlockEntity(pos) instanceof Container) {
                container = pos.immutable();
            }
            if (state.hasProperty(BlockStateProperties.OPEN) && hint.equals("Toggle")) {
                hint = b == Blocks.IRON_DOOR || b == Blocks.IRON_TRAPDOOR ? "" :
                    state.getValue(BlockStateProperties.OPEN) ? "Close" : "Open";
            }
        } else {
            contents(null);
            return;
        }
        contents(container);
        String detail = on("modName") ? (mod.equals("minecraft") ? "Minecraft" : mod) : "";
        if (on("actions") && !hint.isEmpty())
            detail += (detail.isEmpty() ? "" : "   •   ") + mc.options.keyUse.getTranslatedKeyMessage().getString() + "  " + hint;
        draw(event.getGuiGraphics(), name, detail, icon, health);
    }

    private void draw(GuiGraphics g, String name, String detail, ItemStack icon, float health) {
        var font = mc.font;
        float scale = number("scale", 1, .5f, 2);
        int cap = Math.max(48, Math.min(230, (int)(g.guiWidth()/scale)-50));
        name = font.plainSubstrByWidth(name, cap);
        detail = font.plainSubstrByWidth(detail, cap);
        int pad = icon.isEmpty() ? 8 : 28;
        int slots = Math.min(preview.size(), Math.max(1, (cap - 22)/18));
        int remaining = extra + preview.size() - slots;
        int width = Math.max(96, Math.max(pad + 9 + Math.max(font.width(name), font.width(detail)),
                slots*18 + 14 + (remaining > 0 ? 24 : 0)));
        int height = 30 + (slots > 0 ? 23 : 0);
        int x = -width/2;
        var pose = g.pose();
        pose.pushPose();
        try {
            pose.translate(g.guiWidth()/2f, Math.min(number("top",14,0,500),
                    Math.max(0,g.guiHeight()-height*scale)) + height*scale/2, 0);
            pose.scale(scale,scale,1);
            if (on("tilt")) {
                long now = System.nanoTime();
                float dt = Math.max(.001f, (now-lastFrame)*1e-9f);
                float y = mc.player.getYRot(), r = mc.player.getXRot();
                if (dt > .2f) leanX = leanY = 0;
                else {
                    float a = 1-(float)Math.exp(-12*dt);
                    leanY += a*(Mth.clamp(Mth.wrapDegrees(y-yaw)/dt*.0005f,-.23f,.23f)-leanY);
                    leanX += a*(Mth.clamp((r-pitch)/dt*.0008f,-.25f,.25f)-leanX);
                }
                yaw=y; pitch=r; lastFrame=now;
                pose.mulPose(new Quaternionf().rotationXYZ(leanX,leanY,0));
            }
            pose.translate(x,-height/2f,0);
            g.fill(0,0,width,height,0xd8121320);
            g.fill(0,0,2,height,0xff5ce4c2);
            if (!icon.isEmpty()) g.renderItem(icon,6,7);
            g.drawString(font,name,pad,detail.isEmpty()?11:5,0xfff6f5ff);
            if (!detail.isEmpty()) g.drawString(font,detail,pad,16,0xff9edbce);
            if (health >= 0) g.fill(2,28,2+(int)((width-2)*health),30,0xfff46b80);
            for (int i=0; i<slots; i++) {
                int left = 7+i*18;
                g.fill(left-1,30,left+16,49,0x70ffffff);
                g.renderItem(preview.get(i),left,31);
                g.renderItemDecorations(font,preview.get(i),left,31);
            }
            if (remaining>0) g.drawString(font,"+"+remaining,8+slots*18,36,0xffffffff);
        } finally { pose.popPose(); }
    }
}
