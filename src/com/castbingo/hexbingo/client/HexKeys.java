/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package com.castbingo.hexbingo.client;

import com.castbingo.hexbingo.HexBingo;
import com.castbingo.hexbingo.network.HexDemonPactOpenPayload;
import com.castbingo.hexbingo.network.HexMagnetTogglePayload;
import com.castbingo.hexbingo.network.HexMidasPayload;
import com.castbingo.hexbingo.network.HexAllInPayload;
import com.castbingo.hexbingo.network.HexRosterRequestPayload;
import com.castbingo.hexbingo.network.HexSpiderTogglePayload;
import com.castbingo.hexbingo.network.HexSwordFlyTogglePayload;
import com.castbingo.hexbingo.network.HexTrashPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public final class HexKeys {
   // 26.3 输入从 GLFW 换成 SDL，GLFW 键码不再有效，统一改用 InputConstants 常量
   public static final KeyMapping ROSTER = new KeyMapping("hexbingo.key.roster", InputConstants.KEY_K, Category.MISC);
   public static final KeyMapping SPIDER_TOGGLE = new KeyMapping("hexbingo.key.spider_toggle", InputConstants.KEY_V, Category.MISC);
   public static final KeyMapping MAGNET_TOGGLE = new KeyMapping("hexbingo.key.magnet_toggle", InputConstants.KEY_T, Category.MISC);
   public static final KeyMapping SWORD_FLY_TOGGLE = new KeyMapping("hexbingo.key.sword_fly_toggle", InputConstants.KEY_R, Category.MISC);
   public static final KeyMapping MIDAS = new KeyMapping("hexbingo.key.midas", InputConstants.KEY_G, Category.MISC);
   // 梭哈改用 I 键释放，右键不再触发
   public static final KeyMapping ALL_IN = new KeyMapping("hexbingo.key.all_in", InputConstants.KEY_I, Category.MISC);
   // 服务器娘垃圾桶改用 O 键，把 T 键完整留给吸铁石开关
   public static final KeyMapping TRASH = new KeyMapping("hexbingo.key.trash", InputConstants.KEY_O, Category.MISC);
   // 恶魔契约献祭界面：U 键在本模组与当前按键表中未占用
   public static final KeyMapping DEMON_PACT = new KeyMapping("hexbingo.key.demon_pact", InputConstants.KEY_U, Category.MISC);

   public static void register(RegisterKeyMappingsEvent var0) {
      var0.register(ROSTER);
      var0.register(SPIDER_TOGGLE);
      var0.register(MAGNET_TOGGLE);
      var0.register(SWORD_FLY_TOGGLE);
      var0.register(MIDAS);
      var0.register(ALL_IN);
      var0.register(TRASH);
      var0.register(DEMON_PACT);
   }

   @SubscribeEvent
   public static void clientTick(Post var0) {
      while (ROSTER.consumeClick()) {
         HexBingo.LOGGER.info("Hex roster key pressed");
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new HexRosterRequestPayload(), new CustomPacketPayload[0]);
         }
      }

      while (SPIDER_TOGGLE.consumeClick()) {
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new HexSpiderTogglePayload(), new CustomPacketPayload[0]);
         }
      }

      while (MAGNET_TOGGLE.consumeClick()) {
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new HexMagnetTogglePayload(), new CustomPacketPayload[0]);
         }
      }

      while (SWORD_FLY_TOGGLE.consumeClick()) {
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new HexSwordFlyTogglePayload(), new CustomPacketPayload[0]);
         }
      }

      while (MIDAS.consumeClick()) {
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new HexMidasPayload(), new CustomPacketPayload[0]);
         }
      }

      while (ALL_IN.consumeClick()) {
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new HexAllInPayload(), new CustomPacketPayload[0]);
         }
      }

      while (TRASH.consumeClick()) {
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new HexTrashPayload(), new CustomPacketPayload[0]);
         }
      }

      while (DEMON_PACT.consumeClick()) {
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new HexDemonPactOpenPayload(), new CustomPacketPayload[0]);
         }
      }
   }

   private HexKeys() {
   }
}
