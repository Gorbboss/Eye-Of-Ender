package com.carnaleffigy.eyeofender.content.outline;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class ModelOutline {
   public static final float[] NONE = new float[0];
   private static final int MAX_SEGMENTS = 1500;
   private static final int OVERSAMPLE = 2;
   private static final int MAX_GRID = 256;
   private static final Map<Key, float[]> CACHE = new LinkedHashMap<Key, float[]>(64, 0.75F, true) {
      protected boolean removeEldestEntry(Map.Entry<Key, float[]> eldest) {
         return this.size() > 128;
      }
   };
   private static final Map<PairKey, float[]> PAIRS = new LinkedHashMap<PairKey, float[]>(16, 0.75F, true) {
      protected boolean removeEldestEntry(Map.Entry<PairKey, float[]> eldest) {
         return this.size() > 32;
      }
   };
   private static final int BRIDGE = 4;
   private static final float SEAM_BAND = 0.25F;

   public static void clear() {
      CACHE.clear();
      PAIRS.clear();
   }

   public static float[] ofPair(BlockState lower, BlockState upper, BlockPos lowerPos) {
      long seed = lower.getSeed(lowerPos);
      return (float[])PAIRS.computeIfAbsent(new PairKey(lower, upper, seed), (k) -> {
         try {
            List<BakedQuad> quads = quads(lower, seed);
            List<BakedQuad> top = quads(upper, seed);
            if (quads != null && top != null) {
               Iterator var7 = top.iterator();

               while(var7.hasNext()) {
                  BakedQuad q = (BakedQuad)var7.next();
                  quads.add(lifted(q, 1.0F));
               }

               return trace(quads, 1.0F);
            } else {
               return NONE;
            }
         } catch (Throwable var9) {
            return NONE;
         }
      });
   }

   private static BakedQuad lifted(BakedQuad quad, float dy) {
      int[] data = (int[])quad.getVertices().clone();
      int stride = data.length / 4;

      for(int i = 0; i < 4; ++i) {
         int o = i * stride + 1;
         data[o] = Float.floatToRawIntBits(Float.intBitsToFloat(data[o]) + dy);
      }

      return new BakedQuad(data, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
   }

   public static float[] of(BlockState state, BlockPos pos) {
      long seed = state.getSeed(pos);
      return (float[])CACHE.computeIfAbsent(new Key(state, seed), (k) -> {
         try {
            return build(state, seed);
         } catch (Throwable var5) {
            return NONE;
         }
      });
   }

   private static float[] build(BlockState state, long seed) {
      List<BakedQuad> quads = quads(state, seed);
      return quads == null ? NONE : trace(quads, 0.0F / 0.0F);
   }

   private static List<BakedQuad> quads(BlockState state, long seed) {
      BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
      if (model == null) {
         return null;
      } else {
         List<BakedQuad> quads = new ArrayList();
         RandomSource random = RandomSource.create();
         Direction[] var6 = Direction.values();
         int var7 = var6.length;

         for(int var8 = 0; var8 < var7; ++var8) {
            Direction dir = var6[var8];
            random.setSeed(seed);
            quads.addAll(model.getQuads(state, dir, random, ModelData.EMPTY, (RenderType)null));
         }

         random.setSeed(seed);
         quads.addAll(model.getQuads(state, (Direction)null, random, ModelData.EMPTY, (RenderType)null));
         return quads;
      }
   }

   private static float[] trace(List<BakedQuad> quads, float seamY) {
      if (quads.isEmpty()) {
         return NONE;
      } else {
         Map<String, List<Q>> planes = new LinkedHashMap();
         Iterator var3 = quads.iterator();

         while(var3.hasNext()) {
            BakedQuad quad = (BakedQuad)var3.next();
            Q q = ModelOutline.Q.of(quad);
            if (q == null) {
               return NONE;
            }

            ((List)planes.computeIfAbsent(q.planeKey(), (k) -> {
               return new ArrayList();
            })).add(q);
         }

         FloatList out = new FloatList();
         Iterator var7 = planes.values().iterator();

         do {
            if (!var7.hasNext()) {
               return out.toArray();
            }

            List<Q> plane = (List)var7.next();
            if (!tracePlane(plane, out, seamY)) {
               return NONE;
            }
         } while(out.size / 6 <= 1500);

         return NONE;
      }
   }

   private static boolean tracePlane(List<Q> plane, FloatList out, float seamY) {
      Q base = (Q)plane.get(0);
      Iterator var4 = plane.iterator();

      while(var4.hasNext()) {
         Q q = (Q)var4.next();
         if (q.area > base.area) {
            base = q;
         }
      }

      float minS = 3.4028235E38F;
      float maxS = -3.4028235E38F;
      float minT = 3.4028235E38F;
      float maxT = -3.4028235E38F;
      float[] st = new float[2];
      Iterator var9 = plane.iterator();

      int j;
      while(var9.hasNext()) {
         Q qx = (Q)var9.next();
         float[][] var11 = qx.p;
         int var12 = var11.length;

         for(j = 0; j < var12; ++j) {
            float[] p = var11[j];
            base.toST(p, st);
            minS = Math.min(minS, st[0]);
            maxS = Math.max(maxS, st[0]);
            minT = Math.min(minT, st[1]);
            maxT = Math.max(maxT, st[1]);
         }
      }

      int gw = (int)Math.ceil((double)((maxS - minS) * 2.0F) - 0.001) + 2;
      int gh = (int)Math.ceil((double)((maxT - minT) * 2.0F) - 0.001) + 2;
      if (gw >= 3 && gh >= 3) {
         if (gw <= 256 && gh <= 256) {
            boolean[] solid = new boolean[gw * gh];
            float[] p = new float[3];

            for(j = 1; j < gh - 1; ++j) {
               for(int i = 1; i < gw - 1; ++i) {
                  float s = minS + ((float)(i - 1) + 0.5F) / 2.0F;
                  float t = minT + ((float)(j - 1) + 0.5F) / 2.0F;
                  base.fromST(s, t, p);
                  Iterator var17 = plane.iterator();

                  while(var17.hasNext()) {
                     Q qx = (Q)var17.next();
                     if (qx.opaqueAt(p, st)) {
                        solid[j * gw + i] = true;
                        break;
                     }
                  }
               }
            }

            if (!Float.isNaN(seamY)) {
               bridgeSeam(solid, gw, gh, base, minS, minT, seamY);
            }

            boolean[] outside = new boolean[gw * gh];
            ArrayDeque<Integer> queue = new ArrayDeque();
            queue.add(0);
            outside[0] = true;

            int i;
            while(!queue.isEmpty()) {
               int c = (Integer)queue.poll();
               int x = c % gw;
               i = c / gw;
               int[] nb = new int[]{x > 0 ? c - 1 : -1, x < gw - 1 ? c + 1 : -1, i > 0 ? c - gw : -1, i < gh - 1 ? c + gw : -1};
               int[] var19 = nb;
               int var20 = nb.length;

               for(int var21 = 0; var21 < var20; ++var21) {
                  int n = var19[var21];
                  if (n >= 0 && !outside[n] && !solid[n]) {
                     outside[n] = true;
                     queue.add(n);
                  }
               }
            }

            float[] a = new float[3];
            float[] b = new float[3];

            int run;
            
            boolean edgex;
            float s;
            for(i = 1; i < gh; ++i) {
               run = -1;

               for(j = 0; j <= gw; ++j) {
                  edgex = j < gw && !outside[(i - 1) * gw + j] != !outside[i * gw + j];
                  if (edgex && run < 0) {
                     run = j;
                  }

                  if (!edgex && run >= 0) {
                     s = minT + ((float)i - 1.0F) / 2.0F;
                     base.fromST(minS + ((float)run - 1.0F) / 2.0F, s, a);
                     base.fromST(minS + ((float)j - 1.0F) / 2.0F, s, b);
                     out.seg(a, b);
                     run = -1;
                  }
               }
            }

            for(i = 1; i < gw; ++i) {
               run = -1;

               for(j = 0; j <= gh; ++j) {
                  edgex = j < gh && !outside[j * gw + i - 1] != !outside[j * gw + i];
                  if (edgex && run < 0) {
                     run = j;
                  }

                  if (!edgex && run >= 0) {
                     s = minS + ((float)i - 1.0F) / 2.0F;
                     base.fromST(s, minT + ((float)run - 1.0F) / 2.0F, a);
                     base.fromST(s, minT + ((float)j - 1.0F) / 2.0F, b);
                     out.seg(a, b);
                     run = -1;
                  }
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   private static void bridgeSeam(boolean[] solid, int gw, int gh, Q base, float minS, float minT, float seamY) {
      boolean[] band = new boolean[gw * gh];
      boolean any = false;
      float[] p = new float[3];

      int j;
      for(j = 1; j < gh - 1; ++j) {
         for(int i = 1; i < gw - 1; ++i) {
            base.fromST(minS + ((float)(i - 1) + 0.5F) / 2.0F, minT + ((float)(j - 1) + 0.5F) / 2.0F, p);
            if (Math.abs(p[1] - seamY) <= 0.25F) {
               band[j * gw + i] = true;
               any = true;
            }
         }
      }

      if (any) {
         boolean[] grown = new boolean[gw * gh];

         int i;
         for(j = 1; j < gh - 1; ++j) {
            for(i = 1; i < gw - 1; ++i) {
               grown[j * gw + i] = near(solid, gw, gh, i, j, true);
            }
         }

         for(j = 1; j < gh - 1; ++j) {
            for(i = 1; i < gw - 1; ++i) {
               int c = j * gw + i;
               if (band[c] && !solid[c] && !near(grown, gw, gh, i, j, false)) {
                  solid[c] = true;
               }
            }
         }
      }

   }

   private static boolean near(boolean[] g, int gw, int gh, int i, int j, boolean want) {
      for(int dj = -4; dj <= 4; ++dj) {
         int y = j + dj;

         for(int di = -4; di <= 4; ++di) {
            int x = i + di;
            boolean v = x >= 1 && y >= 1 && x < gw - 1 && y < gh - 1 && g[y * gw + x];
            if (v == want) {
               return true;
            }
         }
      }

      return false;
   }

   private static float dot(float[] a, float[] b) {
      return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
   }

   private static float[] sub(float[] a, float[] b) {
      return new float[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]};
   }

   private ModelOutline() {
   }

   private static record PairKey(BlockState lower, BlockState upper, long seed) {
      private PairKey(BlockState lower, BlockState upper, long seed) {
         this.lower = lower;
         this.upper = upper;
         this.seed = seed;
      }

      public BlockState lower() {
         return this.lower;
      }

      public BlockState upper() {
         return this.upper;
      }

      public long seed() {
         return this.seed;
      }
   }

   private static record Key(BlockState state, long seed) {
      private Key(BlockState state, long seed) {
         this.state = state;
         this.seed = seed;
      }

      public BlockState state() {
         return this.state;
      }

      public long seed() {
         return this.seed;
      }
   }

   private static final class Q {
      final float[][] p = new float[4][3];
      final float[] es = new float[3];
      final float[] et = new float[3];
      final float[] n = new float[3];
      float s0;
      float t0;
      float minS;
      float maxS;
      float minT;
      float maxT;
      float d;
      float area;
      float gss;
      float gst;
      float gtt;
      float ginv;
      SpriteContents tex;
      int texW;
      int texH;

      static Q of(BakedQuad quad) {
         int[] data = quad.getVertices();
         int stride = data.length / 4;
         if (stride < 6) {
            return null;
         } else {
            Q q = new Q();
            float[][] st = new float[4][2];
            TextureAtlasSprite sprite = quad.getSprite();
            float su0 = 0.0F;
            float su1 = 1.0F;
            float sv0 = 0.0F;
            float sv1 = 1.0F;
            if (sprite != null) {
               su0 = sprite.getU0();
               su1 = sprite.getU1();
               sv0 = sprite.getV0();
               sv1 = sprite.getV1();
               q.tex = sprite.contents();
            }

            q.texW = q.tex != null ? q.tex.width() : 16;
            q.texH = q.tex != null ? q.tex.height() : 16;
            if (su1 != su0 && sv1 != sv0) {
               float ds2;
               float dt2;
               for(int i = 0; i < 4; ++i) {
                  int o = i * stride;
                  q.p[i][0] = Float.intBitsToFloat(data[o]);
                  q.p[i][1] = Float.intBitsToFloat(data[o + 1]);
                  q.p[i][2] = Float.intBitsToFloat(data[o + 2]);
                  ds2 = Float.intBitsToFloat(data[o + 4]);
                  dt2 = Float.intBitsToFloat(data[o + 5]);
                  st[i][0] = (ds2 - su0) / (su1 - su0) * (float)q.texW;
                  st[i][1] = (dt2 - sv0) / (sv1 - sv0) * (float)q.texH;
               }

               float ds1 = st[1][0] - st[0][0];
               float dt1 = st[1][1] - st[0][1];
               ds2 = st[2][0] - st[0][0];
               dt2 = st[2][1] - st[0][1];
               float det = ds1 * dt2 - ds2 * dt1;
               if (Math.abs(det) < 1.0E-4F) {
                  return null;
               } else {
                  float inv = 1.0F / det;

                  for(int k = 0; k < 3; ++k) {
                     float e1 = q.p[1][k] - q.p[0][k];
                     float e2 = q.p[2][k] - q.p[0][k];
                     q.es[k] = (e1 * dt2 - e2 * dt1) * inv;
                     q.et[k] = (e2 * ds1 - e1 * ds2) * inv;
                  }

                  q.s0 = st[0][0];
                  q.t0 = st[0][1];
                  q.minS = q.maxS = st[0][0];
                  q.minT = q.maxT = st[0][1];
                  float[][] var25 = st;
                  int var27 = st.length;

                  float[] c;
                  for(int var29 = 0; var29 < var27; ++var29) {
                     c = var25[var29];
                     q.minS = Math.min(q.minS, c[0]);
                     q.maxS = Math.max(q.maxS, c[0]);
                     q.minT = Math.min(q.minT, c[1]);
                     q.maxT = Math.max(q.maxT, c[1]);
                  }

                  q.gss = ModelOutline.dot(q.es, q.es);
                  q.gst = ModelOutline.dot(q.es, q.et);
                  q.gtt = ModelOutline.dot(q.et, q.et);
                  float g = q.gss * q.gtt - q.gst * q.gst;
                  if (Math.abs(g) < 1.0E-12F) {
                     return null;
                  } else {
                     q.ginv = 1.0F / g;
                     float[] e1 = ModelOutline.sub(q.p[1], q.p[0]);
                     float[] e2 = ModelOutline.sub(q.p[2], q.p[0]);
                     c = new float[]{e1[1] * e2[2] - e1[2] * e2[1], e1[2] * e2[0] - e1[0] * e2[2], e1[0] * e2[1] - e1[1] * e2[0]};
                     float len = (float)Math.sqrt((double)ModelOutline.dot(c, c));
                     if (len < 1.0E-7F) {
                        return null;
                     } else {
                        q.area = len;

                        int k;
                        for(k = 0; k < 3; ++k) {
                           q.n[k] = c[k] / len;
                        }

                        for(k = 0; k < 3; ++k) {
                           if (Math.abs(q.n[k]) > 1.0E-4F) {
                              if (q.n[k] < 0.0F) {
                                 for(int m = 0; m < 3; ++m) {
                                    q.n[m] = -q.n[m];
                                 }
                              }
                              break;
                           }
                        }

                        q.d = ModelOutline.dot(q.n, q.p[0]);
                        return q;
                     }
                  }
               }
            } else {
               return null;
            }
         }
      }

      String planeKey() {
         int var10000 = Math.round(this.n[0] * 200.0F);
         return "" + var10000 + "," + Math.round(this.n[1] * 200.0F) + "," + Math.round(this.n[2] * 200.0F) + "," + Math.round(this.d * 400.0F);
      }

      void fromST(float s, float t, float[] out) {
         float a = s - this.s0;
         float b = t - this.t0;

         for(int k = 0; k < 3; ++k) {
            out[k] = this.p[0][k] + this.es[k] * a + this.et[k] * b;
         }

      }

      void toST(float[] point, float[] out) {
         float[] r = ModelOutline.sub(point, this.p[0]);
         float rs = ModelOutline.dot(this.es, r);
         float rt = ModelOutline.dot(this.et, r);
         out[0] = this.s0 + (this.gtt * rs - this.gst * rt) * this.ginv;
         out[1] = this.t0 + (this.gss * rt - this.gst * rs) * this.ginv;
      }

      boolean opaqueAt(float[] point, float[] st) {
         this.toST(point, st);
         float eps = 0.001F;
         if (!(st[0] < this.minS - eps) && !(st[0] > this.maxS + eps) && !(st[1] < this.minT - eps) && !(st[1] > this.maxT + eps)) {
            if (this.tex == null) {
               return true;
            } else {
               int x = Math.max(0, Math.min(this.texW - 1, (int)Math.floor((double)st[0])));
               int y = Math.max(0, Math.min(this.texH - 1, (int)Math.floor((double)st[1])));
               return !this.tex.isTransparent(0, x, y);
            }
         } else {
            return false;
         }
      }
   }

   private static final class FloatList {
      float[] data = new float[96];
      int size;

      void seg(float[] a, float[] b) {
         if (this.size + 6 > this.data.length) {
            this.data = Arrays.copyOf(this.data, this.data.length * 2);
         }

         this.data[this.size++] = a[0];
         this.data[this.size++] = a[1];
         this.data[this.size++] = a[2];
         this.data[this.size++] = b[0];
         this.data[this.size++] = b[1];
         this.data[this.size++] = b[2];
      }

      float[] toArray() {
         return this.size == 0 ? ModelOutline.NONE : Arrays.copyOf(this.data, this.size);
      }
   }
}
