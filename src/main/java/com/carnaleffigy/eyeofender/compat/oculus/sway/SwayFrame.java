package com.carnaleffigy.eyeofender.compat.oculus.sway;

public record SwayFrame(float time, int worldTime, long worldDay, float rain, float wetness, float rainFactor, float snowy, float eyeLight, boolean overworld, boolean nether, double cameraX, double cameraY, double cameraZ, double lookX, double lookY, double lookZ, double eyeX, double eyeY, double eyeZ) {
   public SwayFrame(float time, int worldTime, long worldDay, float rain, float wetness, float rainFactor, float snowy, float eyeLight, boolean overworld, boolean nether, double cameraX, double cameraY, double cameraZ, double lookX, double lookY, double lookZ, double eyeX, double eyeY, double eyeZ) {
      this.time = time;
      this.worldTime = worldTime;
      this.worldDay = worldDay;
      this.rain = rain;
      this.wetness = wetness;
      this.rainFactor = rainFactor;
      this.snowy = snowy;
      this.eyeLight = eyeLight;
      this.overworld = overworld;
      this.nether = nether;
      this.cameraX = cameraX;
      this.cameraY = cameraY;
      this.cameraZ = cameraZ;
      this.lookX = lookX;
      this.lookY = lookY;
      this.lookZ = lookZ;
      this.eyeX = eyeX;
      this.eyeY = eyeY;
      this.eyeZ = eyeZ;
   }

   public double depth(double x, double y, double z) {
      return (x - this.cameraX) * this.lookX + (y - this.cameraY) * this.lookY + (z - this.cameraZ) * this.lookZ;
   }

   public double flatDistance(double x, double z) {
      double dx = x - this.cameraX;
      double dz = z - this.cameraZ;
      return Math.sqrt(dx * dx + dz * dz);
   }

   public float time() {
      return this.time;
   }

   public int worldTime() {
      return this.worldTime;
   }

   public long worldDay() {
      return this.worldDay;
   }

   public float rain() {
      return this.rain;
   }

   public float wetness() {
      return this.wetness;
   }

   public float rainFactor() {
      return this.rainFactor;
   }

   public float snowy() {
      return this.snowy;
   }

   public float eyeLight() {
      return this.eyeLight;
   }

   public boolean overworld() {
      return this.overworld;
   }

   public boolean nether() {
      return this.nether;
   }

   public double cameraX() {
      return this.cameraX;
   }

   public double cameraY() {
      return this.cameraY;
   }

   public double cameraZ() {
      return this.cameraZ;
   }

   public double lookX() {
      return this.lookX;
   }

   public double lookY() {
      return this.lookY;
   }

   public double lookZ() {
      return this.lookZ;
   }

   public double eyeX() {
      return this.eyeX;
   }

   public double eyeY() {
      return this.eyeY;
   }

   public double eyeZ() {
      return this.eyeZ;
   }
}
