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

/** 恶魔契约：客户端在献祭界面选择要献祭的部位（0 眼睛 / 1 腿 / 2 手 / 3 心）。 */
public record HexDemonPactSacrificePayload(int part) implements CustomPacketPayload {
   public static final Type<HexDemonPactSacrificePayload> TYPE = new Type(Identifier.fromNamespaceAndPath("hexbingo", "hex_demon_pact_sacrifice"));
   public static final StreamCodec<RegistryFriendlyByteBuf, HexDemonPactSacrificePayload> STREAM_CODEC = StreamCodec.of(
      (var0, var1) -> var0.writeVarInt(var1.part()), var0 -> new HexDemonPactSacrificePayload(var0.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
