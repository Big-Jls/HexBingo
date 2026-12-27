/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package com.castbingo.hexbingo.client;

import com.castbingo.hexbingo.network.HexDemonPactSacrificePayload;
import com.castbingo.hexbingo.network.HexDemonPactStatePayload;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** 恶魔契约献祭界面：左侧展示玩家模型，右侧选择要献祭的眼睛 / 腿 / 手 / 心。 */
public class HexDemonPactScreen extends Screen {
   private static final String[] PART_IDS = new String[]{"eye", "legs", "hands", "heart"};
   private static final int[] PART_BITS = new int[]{
      HexDemonPactStatePayload.PART_EYE,
      HexDemonPactStatePayload.PART_LEGS,
      HexDemonPactStatePayload.PART_HANDS,
      HexDemonPactStatePayload.PART_HEART
   };
   private static final int PANEL_W = 360;
   private static final int PANEL_H = 220;
   private static final int MODEL_W = 150;
   private static final int MODEL_H = 170;
   private static final int COL_W = 178;
   private static final int ROW_H = 24;
   private static final int ROW_GAP = 5;
   private int parts;
   private int selected = -1;
   private boolean pending;

   public HexDemonPactScreen(int var1) {
      super(Component.translatable("hexbingo.demon.title"));
      this.parts = var1;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   public void updateParts(int var1) {
      this.parts = var1;
      this.pending = false;
      if (this.selected >= 0 && (var1 & PART_BITS[this.selected]) != 0) {
         this.selected = -1;
      }
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor var1) {
      int var2 = var1.mouseX();
      int var3 = var1.mouseY();
      var1.fill(0, 0, this.width, this.height, -535818216);
      this.drawPanel(var1);
      this.drawModel(var1, var2, var3);
      this.drawParts(var1, var2, var3);
      this.drawConfirm(var1, var2, var3);
      this.drawInfo(var1, var2, var3);
      var1.centeredText(this.font, Component.translatable("hexbingo.demon.esc"), this.width / 2, this.height - 14, -8355712);
      var1.centeredText(this.font, Component.translatable("hexbingo.hex.demon_pact.name"), this.width / 2, Math.max(4, this.panelTop() - 24), -10496);
      var1.centeredText(this.font, Component.translatable("hexbingo.demon.subtitle"), this.width / 2, Math.max(14, this.panelTop() - 12), -4144960);
   }

   private void drawPanel(GuiGraphicsExtractor var1) {
      int var2 = this.panelLeft();
      int var3 = this.panelTop();
      var1.fill(var2 - 2, var3 - 2, var2 + PANEL_W + 2, var3 + PANEL_H + 2, -10496);
      var1.fill(var2, var3, var2 + PANEL_W, var3 + PANEL_H, -15198176);
      int var4 = this.modelX();
      int var5 = this.modelY();
      var1.fill(var4, var5, var4 + MODEL_W, var5 + MODEL_H, -13882310);
   }

   private void drawModel(GuiGraphicsExtractor var1, int var2, int var3) {
      if (this.minecraft != null && this.minecraft.player != null) {
         int var4 = this.modelX();
         int var5 = this.modelY();
         EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
            var1, var4, var5, var4 + MODEL_W, var5 + MODEL_H, 55.0F, 0.0625F, this.minecraft.player
         );
      }
   }

   private void drawParts(GuiGraphicsExtractor var1, int var2, int var3) {
      int var4 = this.columnX();
      int var5 = this.rowsY();

      for (int var6 = 0; var6 < PART_IDS.length; var6++) {
         int var7 = var5 + var6 * (ROW_H + ROW_GAP);
         boolean var8 = (this.parts & PART_BITS[var6]) != 0;
         boolean var9 = this.isOverRow(var2, var3, var6);
         boolean var10 = var6 == this.selected;
         int var11;
         int var12;
         if (var8) {
            var11 = -14013910;
            var12 = -7303024;
         } else if (var10) {
            var11 = -13669585;
            var12 = -1;
         } else if (var9) {
            var11 = -12677570;
            var12 = -10496;
         } else {
            var11 = -13669585;
            var12 = -2039584;
         }

         var1.fill(var4, var7, var4 + COL_W, var7 + ROW_H, var11);
         if (var10) {
            var1.fill(var4, var7, var4 + 2, var7 + ROW_H, -10496);
         }

         int var13 = var7 + (ROW_H - 8) / 2;
         var1.text(this.font, Component.translatable("hexbingo.demon.part." + PART_IDS[var6]), var4 + 8, var13, var8 ? -7303024 : -1, false);
         Component var14 = Component.translatable(var8 ? "hexbingo.demon.status.sacrificed" : "hexbingo.demon.status.ready");
         int var15 = this.font.width(var14);
         var1.text(this.font, var14, var4 + COL_W - 8 - var15, var13, var8 ? -5614081 : (var10 ? -10496 : -8355712), false);
      }
   }

   private void drawConfirm(GuiGraphicsExtractor var1, int var2, int var3) {
      int var4 = this.columnX();
      int var5 = this.confirmY();
      boolean var6 = this.confirmEnabled();
      boolean var7 = var6 && this.isOverConfirm(var2, var3);
      int var8 = var6 ? (var7 ? -12677570 : -13669585) : -14013910;
      var1.fill(var4, var5, var4 + COL_W, var5 + ROW_H, var8);
      var1.centeredText(
         this.font,
         Component.translatable("hexbingo.demon.confirm"),
         var4 + COL_W / 2,
         var5 + (ROW_H - 8) / 2,
         var6 ? -1 : -8947849
      );
   }

   private void drawInfo(GuiGraphicsExtractor var1, int var2, int var3) {
      int var4 = this.panelLeft() + PANEL_W / 2;
      int var5 = this.confirmY() + ROW_H + 10;
      int var6 = -1;
      if (var2 >= this.modelX() && var2 < this.modelX() + MODEL_W && var3 >= this.modelY() && var3 < this.modelY() + MODEL_H) {
         var6 = this.selected;
      } else {
         for (int var7 = 0; var7 < PART_IDS.length; var7++) {
            if (this.isOverRow(var2, var3, var7)) {
               var6 = var7;
               break;
            }
         }
      }

      if (var6 < 0) {
         var6 = this.selected;
      }

      Component var8;
      if (var6 >= 0) {
         var8 = Component.translatable("hexbingo.demon.desc." + PART_IDS[var6]);
      } else {
         var8 = Component.translatable("hexbingo.demon.hint");
      }

      List<FormattedCharSequence> var9 = this.font.split(var8, PANEL_W - 24);
      int var10 = var5;

      for (FormattedCharSequence var12 : var9) {
         if (var10 > this.panelTop() + PANEL_H - 10) {
            break;
         }

         var1.centeredText(this.font, var12, var4, var10, -2039584);
         var10 += 9;
      }
   }

   private boolean confirmEnabled() {
      return !this.pending && this.selected >= 0 && (this.parts & PART_BITS[this.selected]) == 0;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (var1.button() == InputConstants.MOUSE_BUTTON_LEFT) {
         for (int var3 = 0; var3 < PART_IDS.length; var3++) {
            if (this.isOverRow((int)var1.x(), (int)var1.y(), var3)) {
               if ((this.parts & PART_BITS[var3]) == 0) {
                  this.selected = var3;
               }

               return true;
            }
         }

         if (this.confirmEnabled() && this.isOverConfirm((int)var1.x(), (int)var1.y())) {
            this.pending = true;
            ClientPacketDistributor.sendToServer(new HexDemonPactSacrificePayload(this.selected), new CustomPacketPayload[0]);
            return true;
         }
      }

      return super.mouseClicked(var1, var2);
   }

   private boolean isOverRow(int var1, int var2, int var3) {
      int var4 = this.columnX();
      int var5 = this.rowsY() + var3 * (ROW_H + ROW_GAP);
      return var1 >= var4 && var1 < var4 + COL_W && var2 >= var5 && var2 < var5 + ROW_H;
   }

   private boolean isOverConfirm(int var1, int var2) {
      int var3 = this.columnX();
      int var4 = this.confirmY();
      return var1 >= var3 && var1 < var3 + COL_W && var2 >= var4 && var2 < var4 + ROW_H;
   }

   private int panelLeft() {
      return (this.width - PANEL_W) / 2;
   }

   private int panelTop() {
      return Math.max(28, (this.height - PANEL_H) / 2);
   }

   private int modelX() {
      return this.panelLeft() + 10;
   }

   private int modelY() {
      return this.panelTop() + 12;
   }

   private int columnX() {
      return this.panelLeft() + 172;
   }

   private int rowsY() {
      return this.panelTop() + 12;
   }

   private int confirmY() {
      return this.rowsY() + PART_IDS.length * (ROW_H + ROW_GAP) + 4;
   }
}
