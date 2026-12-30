package com.carnaleffigy.eyeofender.content.label;

import net.minecraft.network.chat.Component;

public record Action(Input input, Verb verb, Component label, boolean hold, boolean sneak, boolean blocked) {
   public Action(Input input, Verb verb, Component label, boolean hold, boolean sneak, boolean blocked) {
      this.input = input;
      this.verb = verb;
      this.label = label;
      this.hold = hold;
      this.sneak = sneak;
      this.blocked = blocked;
   }

   public static Component text(String key, Object... args) {
      return Component.translatable("eyeofender.action." + key, args);
   }

   public static Action use(Verb verb, String key, Object... args) {
      return new Action(Action.Input.USE, verb, text(key, args), false, false, false);
   }

   public static Action holdUse(Verb verb, String key, Object... args) {
      return new Action(Action.Input.USE, verb, text(key, args), true, false, false);
   }

   public static Action sneakUse(Verb verb, String key, Object... args) {
      return new Action(Action.Input.USE, verb, text(key, args), false, true, false);
   }

   public static Action sneak(Verb verb, String key, Object... args) {
      return new Action(Action.Input.SNEAK, verb, text(key, args), false, false, false);
   }

   public static Action click(Verb verb, String key, Object... args) {
      return new Action(Action.Input.ATTACK, verb, text(key, args), false, false, false);
   }

   public static Action hold(Verb verb, String key, Object... args) {
      return new Action(Action.Input.ATTACK, verb, text(key, args), true, false, false);
   }

   public static Action info(Verb verb, String key, Object... args) {
      return new Action(Action.Input.NONE, verb, text(key, args), false, false, false);
   }

   public Action withLabel(Component newLabel) {
      return new Action(this.input, this.verb, newLabel, this.hold, this.sneak, this.blocked);
   }

   public Action withBlocked(boolean isBlocked) {
      return new Action(this.input, this.verb, this.label, this.hold, this.sneak, isBlocked);
   }

   public boolean isMining() {
      return this.input == Action.Input.ATTACK && this.hold;
   }

   public Input input() {
      return this.input;
   }

   public Verb verb() {
      return this.verb;
   }

   public Component label() {
      return this.label;
   }

   public boolean hold() {
      return this.hold;
   }

   public boolean sneak() {
      return this.sneak;
   }

   public boolean blocked() {
      return this.blocked;
   }

   public static enum Input {
      USE,
      ATTACK,
      SNEAK,
      NONE;
   }
}
