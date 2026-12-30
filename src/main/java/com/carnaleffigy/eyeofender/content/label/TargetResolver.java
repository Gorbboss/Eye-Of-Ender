package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.content.outline.RealOutline;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BeaconBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FletchingTableBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;
import net.minecraft.core.registries.BuiltInRegistries;

public final class TargetResolver {
   private static final Action HANDLED;
   private static final Tool PICKAXE;
   private static final Tool AXE;
   private static final Tool SHOVEL;
   private static final Tool HOE;
   private static final Tool SHEARS;
   private static final Tool HAND;
   private static final Class<?>[] USE_SIGNATURE;
   private static final Map<Class<?>, Boolean> USE_CACHE;

   public static TargetInfo resolve(Minecraft mc) {
      HitResult hit = mc.hitResult;
      if (hit != null && mc.level != null && mc.player != null && (Boolean)EoeConfig.LABEL_BLOCKS.get()) {
         try {
            if (hit.getType() == Type.BLOCK && hit instanceof BlockHitResult) {
               BlockHitResult bhr = (BlockHitResult)hit;
               return block(mc, mc.level, bhr);
            }
         } catch (Throwable var3) {
         }

         return null;
      } else {
         return null;
      }
   }

   private static TargetInfo block(Minecraft mc, ClientLevel level, BlockHitResult hit) {
      BlockPos pos = hit.getBlockPos().immutable();
      BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return null;
      } else {
         Block block = state.getBlock();
         BlockEntity be = level.getBlockEntity(pos);
         Component name = null;
         if (be instanceof Nameable) {
            Nameable nameable = (Nameable)be;
            if (nameable.hasCustomName()) {
               name = nameable.getCustomName();
            }
         }

         if (name == null) {
            ItemStack pick = ItemStack.EMPTY;

            try {
               pick = state.getCloneItemStack(hit, level, pos, mc.player);
            } catch (Throwable var27) {
            }

            name = pick.isEmpty() ? block.getName() : pick.getHoverName();
         }

         ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
         String mod = ModNames.of(id == null ? "minecraft" : id.getNamespace());
         Portals.Portal portal = Portals.find(level, pos, state);
         if (portal != null) {
            AABB bounds = portal.bounds();
            return new TargetInfo(List.of("portal", block, bounds), (Component)name, mod, List.of(Action.info(Verb.PORTAL, "enter")), (pt) -> {
               return bounds;
            });
         } else {
            Ctx c = new Ctx(mc, level, pos, state, block, be, hit, mc.player);
            List<Action> warnings = new ArrayList(1);
            List<Action> uses = new ArrayList(3);
            List<Action> info = new ArrayList(1);
            List<Action> hints = new ArrayList(1);
            heldItemActions(c, uses);
            Action main = (Action)safe(() -> {
               return mainUse(c, warnings, info);
            });
            if (main != null && main != HANDLED) {
               uses.add(main);
            }

            Action brk = (Action)safe(() -> {
               return breakAction(c, info);
            });
            if (main != null && main != HANDLED && main.input() == Action.Input.USE && c.main().getItem() instanceof BlockItem) {
               hints.add(Action.sneakUse(Verb.PLACE, "place_block"));
            }

            if (block instanceof ScaffoldingBlock) {
               hints.add(Action.sneak(Verb.DESCEND, "descend"));
            }

            List<Action> actions = new ArrayList(warnings);
            actions.addAll(uses);
            if (brk != null) {
               actions.add(brk);
            }

            actions.addAll(info);
            actions.addAll(hints);
            VoxelShape shape = state.getShape(level, pos, CollisionContext.of(mc.player));
            AABB own = shape.isEmpty() ? new AABB(pos) : shape.bounds().move((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
            Object key = pos;
            int half = RealOutline.half(state);
            BlockPos bedPartner;
            if (half != 0) {
               bedPartner = half < 0 ? pos.above() : pos.below();
               BlockState os = level.getBlockState(bedPartner);
               if (os.getBlock() == block && RealOutline.half(os) == -half) {
                  VoxelShape s2 = os.getShape(level, bedPartner, CollisionContext.of(mc.player));
                  AABB b2 = s2.isEmpty() ? new AABB(bedPartner) : s2.bounds().move((double)bedPartner.getX(), (double)bedPartner.getY(), (double)bedPartner.getZ());
                  own = own.minmax(b2);
                  key = half < 0 ? pos.immutable() : bedPartner.immutable();
               }
            }

            bedPartner = RealOutline.bedPartner(level, pos, state);
            if (bedPartner != null) {
               VoxelShape s2 = level.getBlockState(bedPartner).getShape(level, bedPartner, CollisionContext.of(mc.player));
               AABB b2 = s2.isEmpty() ? new AABB(bedPartner) : s2.bounds().move((double)bedPartner.getX(), (double)bedPartner.getY(), (double)bedPartner.getZ());
               own = own.minmax(b2);
               key = RealOutline.isBedFoot(state) ? pos.immutable() : bedPartner;
            }

            final var combinedBounds = own;
      return new TargetInfo(key, (Component)name, mod, actions, (pt) -> {
               return combinedBounds;
            });
         }
      }
   }

   private static <T> T safe(Unsafe<T> s) {
      try {
         return s.get();
      } catch (Throwable var2) {
         return null;
      }
   }

   private static void heldItemActions(Ctx c, List<Action> out) {
      toolAction(c, out, ItemAbilities.AXE_STRIP, Verb.AXE, "strip");
      toolAction(c, out, ItemAbilities.AXE_SCRAPE, Verb.AXE, "scrape");
      toolAction(c, out, ItemAbilities.AXE_WAX_OFF, Verb.AXE, "wax_off");
      toolAction(c, out, ItemAbilities.HOE_TILL, Verb.HOE, "till");
      toolAction(c, out, ItemAbilities.SHOVEL_FLATTEN, Verb.SHOVEL, "flatten");
      if (c.block instanceof PumpkinBlock && c.holds((s) -> {
         return s.canPerformAction(ItemAbilities.SHEARS_CARVE);
      })) {
         out.add(Action.use(Verb.SHEARS, "carve"));
      }

      if (c.holds(Items.HONEYCOMB) && safe(() -> {
         return HoneycombItem.getWaxed(c.state).isPresent();
      }) == Boolean.TRUE) {
         out.add(Action.use(Verb.WAX, "wax"));
      }

      boolean igniter = c.holds((s) -> {
         return s.getItem() instanceof FlintAndSteelItem || s.getItem() instanceof FireChargeItem;
      });
      if (igniter) {
         if (canLightPortal(c)) {
            out.add(Action.use(Verb.PORTAL, "activate_portal"));
         } else if (canIgnite(c)) {
            out.add(Action.use(Verb.IGNITE, "ignite"));
         }
      }

      if (c.holds((s) -> {
         return s.getItem() instanceof BoneMealItem;
      })) {
         Block var4 = c.block;
         if (var4 instanceof BonemealableBlock) {
            BonemealableBlock b = (BonemealableBlock)var4;
            if (b.isValidBonemealTarget(c.level, c.pos, c.state)) {
               out.add(Action.use(Verb.BONEMEAL, "bonemeal"));
            }
         }
      }

   }

   private static void toolAction(Ctx c, List<Action> out, ItemAbility action, Verb verb, String key) {
      InteractionHand hand = c.hand((s) -> {
         return s.canPerformAction(action);
      });
      if (hand != null) {
         BlockState result = (BlockState)safe(() -> {
            return c.state.getToolModifiedState(new UseOnContext(c.player, hand, c.hit), action, true);
         });
         if (result != null && result != c.state) {
            out.add(Action.use(verb, key));
         }
      }

   }

   private static boolean canIgnite(Ctx c) {
      if (c.block instanceof TntBlock) {
         return true;
      } else if (c.block instanceof CampfireBlock && CampfireBlock.canLight(c.state)) {
         return true;
      } else {
         return c.block instanceof CandleBlock && CandleBlock.canLight(c.state) ? true : c.block instanceof CandleCakeBlock && CandleCakeBlock.canLight(c.state);
      }
   }

   private static boolean canLightPortal(Ctx c) {
      if (c.level.dimension() != Level.OVERWORLD && c.level.dimension() != Level.NETHER) {
         return false;
      } else {
         BlockPos fire = c.pos.relative(c.hit.getDirection());
         if (!c.level.getBlockState(fire).isAir()) {
            return false;
         } else {
            Boolean ok = (Boolean)safe(() -> {
               return PortalShape.findEmptyPortalShape(c.level, fire, Axis.X).isPresent();
            });
            return ok == Boolean.TRUE;
         }
      }
   }

   private static Action mainUse(Ctx c, List<Action> warnings, List<Action> info) {
      Block b = c.block;
      BlockState s = c.state;
      if (b != Blocks.IRON_DOOR && b != Blocks.IRON_TRAPDOOR) {
         boolean lit = (Boolean)c.get(BlockStateProperties.LIT, false);
         if (b instanceof CampfireBlock && lit) {
            return Action.use(Verb.EXTINGUISH, "extinguish_shovel");
         } else if (b instanceof AbstractCandleBlock && lit) {
            return Action.use(Verb.EXTINGUISH, "extinguish");
         } else if (!(b instanceof DoorBlock) && !(b instanceof TrapDoorBlock) && !(b instanceof FenceGateBlock)) {
            if (b instanceof ButtonBlock) {
               return Action.use(Verb.BUTTON, "press");
            } else if (b instanceof LeverBlock) {
               return Action.use(Verb.LEVER, (Boolean)c.get(BlockStateProperties.POWERED, false) ? "turn_off" : "turn_on");
            } else if (b instanceof BedBlock) {
               return Action.use(Verb.SLEEP, "sleep");
            } else {
               int level;
               if (b instanceof RespawnAnchorBlock) {
                  level = (Integer)c.get(RespawnAnchorBlock.CHARGE, 0);
                  if (level < 4 && c.holds(Items.GLOWSTONE)) {
                     return Action.use(Verb.USE, "charge");
                  } else {
                     return level <= 0 ? Action.use(Verb.USE, "charge") : Action.use(Verb.SLEEP, "set_spawn");
                  }
               } else if (b instanceof EndPortalFrameBlock) {
                  return (Boolean)c.get(EndPortalFrameBlock.HAS_EYE, true) ? HANDLED : Action.use(Verb.EYE, "place_eye");
               } else if (b == Blocks.CRAFTING_TABLE) {
                  return Action.use(Verb.CRAFT, "craft");
               } else if (b instanceof FletchingTableBlock) {
                  return HANDLED;
               } else if (b instanceof SmithingTableBlock) {
                  return Action.use(Verb.SMITHING, "upgrade");
               } else if (b instanceof CartographyTableBlock) {
                  return Action.use(Verb.MAP, "maps");
               } else if (b instanceof SmokerBlock) {
                  return Action.use(Verb.SMOKER, "smoke");
               } else if (b instanceof BlastFurnaceBlock) {
                  return Action.use(Verb.BLAST, "blast");
               } else if (b instanceof AbstractFurnaceBlock) {
                  return Action.use(Verb.FURNACE, "smelt");
               } else if (b instanceof BrewingStandBlock) {
                  return Action.use(Verb.BREW, "brew");
               } else if (b instanceof EnchantingTableBlock) {
                  return Action.use(Verb.ENCHANT, "enchant");
               } else if (b instanceof AnvilBlock) {
                  return Action.use(Verb.ANVIL, "repair");
               } else if (b instanceof GrindstoneBlock) {
                  return Action.use(Verb.GRINDSTONE, "disenchant");
               } else if (b instanceof LoomBlock) {
                  return Action.use(Verb.LOOM, "weave");
               } else if (b instanceof StonecutterBlock) {
                  return Action.use(Verb.STONECUTTER, "cut_stone");
               } else if (b instanceof BeaconBlock) {
                  return Action.use(Verb.BEACON, "configure");
               } else if (b instanceof NoteBlock) {
                  return Action.use(Verb.USE, "tune");
               } else if (b instanceof RepeaterBlock) {
                  return Action.use(Verb.USE, "adjust_delay", c.get(RepeaterBlock.DELAY, 1));
               } else if (b instanceof ComparatorBlock) {
                  return Action.use(Verb.USE, c.get(ComparatorBlock.MODE, ComparatorMode.COMPARE) == ComparatorMode.SUBTRACT ? "mode_subtract" : "mode_compare");
               } else if (b instanceof DaylightDetectorBlock) {
                  return Action.use(Verb.USE, "toggle");
               } else if (b instanceof BellBlock) {
                  return Action.use(Verb.USE, "ring");
               } else if (b instanceof CakeBlock) {
                  return Action.use(Verb.USE, "eat_slices", 7 - (Integer)c.get(CakeBlock.BITES, 0));
               } else if (b instanceof SignBlock) {
                  BlockEntity var8 = c.be;
                  if (var8 instanceof SignBlockEntity) {
                     SignBlockEntity sign = (SignBlockEntity)var8;
                     if (sign.isWaxed()) {
                        return HANDLED;
                     }
                  }

                  if (c.holds((st) -> {
                     return st.getItem() instanceof DyeItem;
                  })) {
                     return Action.use(Verb.DYE, "dye");
                  } else {
                     return c.holds(Items.GLOW_INK_SAC) ? Action.use(Verb.USE, "glow") : Action.use(Verb.USE, "edit");
                  }
               } else if (b instanceof JukeboxBlock) {
                  if ((Boolean)c.get(JukeboxBlock.HAS_RECORD, false)) {
                     return Action.use(Verb.DISC, "eject");
                  } else {
                     return c.holds((st) -> {
                        return st.has(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE);
                     }) ? Action.use(Verb.DISC, "insert_disc") : HANDLED;
                  }
               } else if (b instanceof LecternBlock) {
                  if ((Boolean)c.get(LecternBlock.HAS_BOOK, false)) {
                     return Action.use(Verb.BOOK, "read");
                  } else {
                     return c.holds((st) -> {
                        return st.is(ItemTags.LECTERN_BOOKS);
                     }) ? Action.use(Verb.BOOK, "place_book") : HANDLED;
                  }
               } else if (b instanceof ChiseledBookShelfBlock) {
                  return chiseledShelf(c);
               } else if (b instanceof ComposterBlock) {
                  level = (Integer)c.get(ComposterBlock.LEVEL, 0);
                  if (level >= 8) {
                     return Action.use(Verb.COMPOST, "collect_bonemeal");
                  } else {
                     return level < 7 && c.holds((st) -> {
                        return ComposterBlock.COMPOSTABLES.containsKey(st.getItem());
                     }) ? Action.use(Verb.COMPOST, "compost") : HANDLED;
                  }
               } else if (b instanceof BeehiveBlock) {
                  if ((Integer)c.get(BeehiveBlock.HONEY_LEVEL, 0) < 5) {
                     return HANDLED;
                  } else if (c.holds(Items.GLASS_BOTTLE)) {
                     return Action.use(Verb.HONEY, "collect_honey");
                  } else if (c.holds((st) -> {
                     return st.canPerformAction(ItemAbilities.SHEARS_HARVEST);
                  })) {
                     return Action.use(Verb.SHEARS, "collect_comb");
                  } else {
                     info.add(Action.info(Verb.HONEY, "honey_ready"));
                     return HANDLED;
                  }
               } else if (b instanceof SweetBerryBushBlock) {
                  return (Integer)c.get(SweetBerryBushBlock.AGE, 0) > 1 ? Action.use(Verb.BERRIES, "pick_berries") : HANDLED;
               } else if (b instanceof CaveVines) {
                  return CaveVines.hasGlowBerries(s) ? Action.use(Verb.BERRIES, "pick_berries") : HANDLED;
               } else if (b instanceof FlowerPotBlock) {
                  FlowerPotBlock pot = (FlowerPotBlock)b;
                  return flowerPot(c, pot);
               } else if (b instanceof BrushableBlock) {
                  return Action.holdUse(Verb.BRUSH, "brush");
               } else if (b instanceof AbstractCauldronBlock) {
                  return cauldron(c);
               } else if (b instanceof SculkShriekerBlock) {
                  return HANDLED;
               } else {
                  MenuProvider menu = (MenuProvider)safe(() -> {
                     return s.getMenuProvider(c.level, c.pos);
                  });
                  if (menu == null && !(c.be instanceof MenuProvider)) {
                     if (!(b instanceof RedStoneOreBlock) && !isCrop(b)) {
                        return overridesUse(b) ? Action.use(Verb.USE, "interact") : null;
                     } else {
                        return HANDLED;
                     }
                  } else {
                     return Action.use(Verb.CHEST, "open");
                  }
               }
            }
         } else {
            return Action.use(Verb.DOOR, (Boolean)c.get(BlockStateProperties.OPEN, false) ? "close" : "open");
         }
      } else {
         return HANDLED;
      }
   }

   private static Action chiseledShelf(Ctx c) {
      Direction facing = (Direction)c.get(HorizontalDirectionalBlock.FACING, Direction.NORTH);
      if (c.hit.getDirection() != facing) {
         return HANDLED;
      } else {
         BlockPos front = c.pos.relative(facing);
         Vec3 v = c.hit.getLocation().subtract((double)front.getX(), (double)front.getY(), (double)front.getZ());
         double var10000;
         switch (facing) {
            case NORTH:
               var10000 = 1.0 - v.x;
               break;
            case SOUTH:
               var10000 = v.x;
               break;
            case WEST:
               var10000 = v.z;
               break;
            case EAST:
               var10000 = 1.0 - v.z;
               break;
            default:
               var10000 = -1.0;
         }

         double x = var10000;
         if (x < 0.0) {
            return HANDLED;
         } else {
            int column = x < 0.375 ? 0 : (x < 0.6875 ? 1 : 2);
            int row = v.y >= 0.5 ? 0 : 1;
            int slot = column + row * 3;
            BooleanProperty occupied = (BooleanProperty)ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(slot);
            if ((Boolean)c.get(occupied, false)) {
               return Action.use(Verb.BOOK, "take_book");
            } else {
               return c.holds((st) -> {
                  return st.is(ItemTags.BOOKSHELF_BOOKS);
               }) ? Action.use(Verb.BOOK, "place_book") : HANDLED;
            }
         }
      }
   }

   private static Action flowerPot(Ctx c, FlowerPotBlock pot) {
      if (pot.getPotted() != Blocks.AIR) {
         return Action.use(Verb.POT, "take_plant");
      } else {
         ItemStack held = c.main();
         Item var4 = held.getItem();
         if (var4 instanceof BlockItem) {
            BlockItem bi = (BlockItem)var4;
            ResourceLocation plant = BuiltInRegistries.BLOCK.getKey(bi.getBlock());
            Block empty = pot.getEmptyPot();
            if (plant != null && empty instanceof FlowerPotBlock) {
               FlowerPotBlock emptyPot = (FlowerPotBlock)empty;
               if (emptyPot.getFullPotsView().containsKey(plant)) {
                  return Action.use(Verb.POT, "plant");
               }
            }
         }

         return HANDLED;
      }
   }

   private static Action cauldron(Ctx c) {
      Block b = c.block;
      if (c.holds(Items.BUCKET)) {
         LayeredCauldronBlock layered;
         if (b == Blocks.WATER_CAULDRON && b instanceof LayeredCauldronBlock) {
            layered = (LayeredCauldronBlock)b;
            if (layered.isFull(c.state)) {
               return Action.use(Verb.BUCKET, "take_water");
            }
         }

         if (b == Blocks.POWDER_SNOW_CAULDRON && b instanceof LayeredCauldronBlock) {
            layered = (LayeredCauldronBlock)b;
            if (layered.isFull(c.state)) {
               return Action.use(Verb.BUCKET, "take_snow");
            }
         }

         if (b == Blocks.LAVA_CAULDRON) {
            return Action.use(Verb.BUCKET, "take_lava");
         }
      }

      return b instanceof CauldronBlock && c.holds((st) -> {
         Item patt25556$temp = st.getItem();
         if (patt25556$temp instanceof BucketItem bucket) {
            if (bucket.content != Fluids.EMPTY) {
               return true;
            }
         }

         return false;
      }) ? Action.use(Verb.BUCKET, "fill") : HANDLED;
   }

   private static Tool preferredTool(BlockState state) {
      Block block = state.getBlock();
      if (block != Blocks.COBWEB && !state.is(BlockTags.WOOL)) {
         if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            return PICKAXE;
         } else if (state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return AXE;
         } else if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return SHOVEL;
         } else if (state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return HOE;
         } else {
            return block instanceof IShearable ? SHEARS : HAND;
         }
      } else {
         return SHEARS;
      }
   }

   private static Action breakAction(Ctx c, List<Action> info) {
      BlockState state = c.state;
      float hardness = state.getDestroySpeed(c.level, c.pos);
      if (hardness < 0.0F) {
         return null;
      } else if (c.block instanceof BaseFireBlock) {
         return Action.click(Verb.EXTINGUISH, "extinguish");
      } else if (!isCrop(c.block)) {
         Tool tool = preferredTool(state);
         if (c.player.getAbilities().instabuild) {
            return Action.click(tool.verb(), "break");
         } else {
            Action action = hardness == 0.0F ? Action.click(tool.verb(), tool.key()) : Action.hold(tool.verb(), tool.key());
            if (state.requiresCorrectToolForDrops()) {
               action = action.withBlocked(!c.player.hasCorrectToolForDrops(state));
            }

            return action;
         }
      } else {
         int[] age = age(state);
         Block var7 = c.block;
         boolean var10000;
         if (var7 instanceof CropBlock) {
            CropBlock crop = (CropBlock)var7;
            var10000 = crop.isMaxAge(state);
         } else {
            var10000 = age != null && age[0] >= age[1];
         }

         boolean ripe = var10000;
         if (ripe) {
            return Action.click(Verb.HARVEST, "harvest_crop");
         } else {
            if (age != null && age[1] > 0) {
               info.add(Action.info(Verb.SPROUT, "growing", age[0] * 100 / age[1]));
            }

            return null;
         }
      }
   }

   private static boolean isCrop(Block b) {
      return b instanceof CropBlock || b instanceof NetherWartBlock || b instanceof CocoaBlock;
   }

   private static int[] age(BlockState state) {
      Iterator var1 = state.getProperties().iterator();

      while(var1.hasNext()) {
         Property<?> p = (Property)var1.next();
         if (p instanceof IntegerProperty ip) {
            if ("age".equals(p.getName())) {
               int max = 0;

               Integer v;
               for(Iterator var5 = ip.getPossibleValues().iterator(); var5.hasNext(); max = Math.max(max, v)) {
                  v = (Integer)var5.next();
               }

               return new int[]{(Integer)state.getValue(ip), max};
            }
         }
      }

      return null;
   }

   private static boolean overridesUse(Block block) {
      return (Boolean)USE_CACHE.computeIfAbsent(block.getClass(), (cls) -> {
         try {
            for(Class<?> c = cls; c != null && c != Block.class && c != Object.class; c = c.getSuperclass()) {
               Method[] var2 = c.getDeclaredMethods();
               int var3 = var2.length;

               for(int var4 = 0; var4 < var3; ++var4) {
                  Method m = var2[var4];
                  if (m.getReturnType() == InteractionResult.class && Arrays.equals((Object[])m.getParameterTypes(), (Object[])USE_SIGNATURE)) {
                     return true;
                  }
               }
            }
         } catch (Throwable var6) {
         }

         return false;
      });
   }

   private TargetResolver() {
   }

   static {
      HANDLED = Action.info(Verb.USE, "interact");
      PICKAXE = new Tool(Verb.PICKAXE, "mine");
      AXE = new Tool(Verb.AXE, "chop");
      SHOVEL = new Tool(Verb.SHOVEL, "dig");
      HOE = new Tool(Verb.HOE, "harvest");
      SHEARS = new Tool(Verb.SHEARS, "shear");
      HAND = new Tool(Verb.HAND, "break");
      USE_SIGNATURE = new Class[]{BlockState.class, Level.class, BlockPos.class, Player.class, InteractionHand.class, BlockHitResult.class};
      USE_CACHE = new ConcurrentHashMap();
   }

   private static record Ctx(Minecraft mc, Level level, BlockPos pos, BlockState state, Block block, BlockEntity be, BlockHitResult hit, Player player) {
      private Ctx(Minecraft mc, Level level, BlockPos pos, BlockState state, Block block, BlockEntity be, BlockHitResult hit, Player player) {
         this.mc = mc;
         this.level = level;
         this.pos = pos;
         this.state = state;
         this.block = block;
         this.be = be;
         this.hit = hit;
         this.player = player;
      }

      ItemStack main() {
         return this.player.getMainHandItem();
      }

      InteractionHand hand(Predicate<ItemStack> test) {
         if (test.test(this.player.getMainHandItem())) {
            return InteractionHand.MAIN_HAND;
         } else {
            return test.test(this.player.getOffhandItem()) ? InteractionHand.OFF_HAND : null;
         }
      }

      boolean holds(Predicate<ItemStack> test) {
         return this.hand(test) != null;
      }

      boolean holds(Item item) {
         return this.holds((s) -> {
            return s.is(item);
         });
      }

      <T extends Comparable<T>> T get(Property<T> property, T fallback) {
         return this.state.hasProperty(property) ? this.state.getValue(property) : fallback;
      }

      public Minecraft mc() {
         return this.mc;
      }

      public Level level() {
         return this.level;
      }

      public BlockPos pos() {
         return this.pos;
      }

      public BlockState state() {
         return this.state;
      }

      public Block block() {
         return this.block;
      }

      public BlockEntity be() {
         return this.be;
      }

      public BlockHitResult hit() {
         return this.hit;
      }

      public Player player() {
         return this.player;
      }
   }

   private interface Unsafe<T> {
      T get() throws Throwable;
   }

   private static record Tool(Verb verb, String key) {
      private Tool(Verb verb, String key) {
         this.verb = verb;
         this.key = key;
      }

      public Verb verb() {
         return this.verb;
      }

      public String key() {
         return this.key;
      }
   }
}
