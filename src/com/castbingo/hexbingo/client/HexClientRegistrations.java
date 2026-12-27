/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package com.castbingo.hexbingo.client;

import com.castbingo.hexbingo.HexMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

/**
 * 26.4 客户端注册表入口。单独成类，避免专用服务端在 HexBingo 类初始化时解析仅客户端存在的
 * ClientRegistries / 菜单界面类。
 */
@OnlyIn(Dist.CLIENT)
public final class HexClientRegistrations {
   private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens("hexbingo");

   public static void register(IEventBus modBus) {
      // 自定义菜单类型必须注册界面构造器，否则原版 handleOpenScreen 找不到界面，既不建 containerMenu 也不开界面
      MENU_SCREENS.register(modBus);
      MENU_SCREENS.registerScreen(HexMenus.DRAGON, HexDragonScreen::new);
   }

   private HexClientRegistrations() {
   }
}
