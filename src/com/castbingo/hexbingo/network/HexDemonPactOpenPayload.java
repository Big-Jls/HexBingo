/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package com.castbingo.hexbingo.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

/** 恶魔契约：客户端按下 U 键请求打开献祭界面。 */
public record HexDemonPactOpenPayload() implements CustomPacketPayload {
   public static final Type<HexDemonPactOpenPayload> TYPE = new Type(Identifier.fromNamespaceAndPath("hexbingo", "hex_demon_pact_open"));
   public static final StreamCodec<RegistryFriendlyByteBuf, HexDemonPactOpenPayload> STREAM_CODEC = StreamCodec.of(
      (var0, var1) -> {
      }, var0 -> new HexDemonPactOpenPayload()
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
