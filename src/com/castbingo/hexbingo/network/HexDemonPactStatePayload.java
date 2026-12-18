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

/** 服务端 -> 客户端：同步恶魔契约已献祭的部位位图，并让客户端打开/刷新献祭界面。 */
public record HexDemonPactStatePayload(int parts) implements CustomPacketPayload {
   public static final int PART_EYE = 1;
   public static final int PART_LEGS = 2;
   public static final int PART_HANDS = 4;
   public static final int PART_HEART = 8;
   public static final int ALL_PARTS = PART_EYE | PART_LEGS | PART_HANDS | PART_HEART;
   public static final Type<HexDemonPactStatePayload> TYPE = new Type(Identifier.fromNamespaceAndPath("hexbingo", "hex_demon_pact_state"));
   public static final StreamCodec<RegistryFriendlyByteBuf, HexDemonPactStatePayload> STREAM_CODEC = StreamCodec.of(
      (var0, var1) -> var0.writeVarInt(var1.parts()), var0 -> new HexDemonPactStatePayload(var0.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
