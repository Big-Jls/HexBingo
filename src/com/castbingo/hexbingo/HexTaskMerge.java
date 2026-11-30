/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package com.castbingo.hexbingo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.github.noeppi_noeppi.mods.bongo.data.task.GameTasks;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * ReBongo no longer ships the HexBingo-only {@code bongo.enchantment} tasks so that
 * standalone ReBongo can load normal/hard. When HexBingo is installed, append its
 * enchantment tasks to the already loaded {@code bongo:normal} / {@code bongo:hard}
 * task groups at runtime.
 *
 * <p>ReBongo's data pack wins over other mods for files under
 * {@code data/bongo/bingo_tasks/}, so a plain resource override cannot be used.</p>
 */
public final class HexTaskMerge {
   private static final String[] GROUPS = {"normal", "hard"};
   private static final int ENCHANT_TASKS = 43;
   private static boolean applied;

   private HexTaskMerge() {
   }

   public static void onServerStarted(ServerStartedEvent event) {
      apply(event.getServer());
   }

   public static void onServerTick(ServerTickEvent.Post event) {
      if (!applied) {
         apply(event.getServer());
      }
   }

   public static void onDatapackSync(OnDatapackSyncEvent event) {
      if (event.getPlayer() == null) {
         apply(event.getPlayerList().getServer());
      }
   }

   private static synchronized void apply(MinecraftServer server) {
      if (server == null) {
         return;
      }

      try {
         Field field = GameTasks.class.getDeclaredField("GAME_TASKS");
         field.setAccessible(true);
         @SuppressWarnings("unchecked")
         Map<Identifier, GameTasks> loaded = (Map<Identifier, GameTasks>) field.get(null);
         Map<Identifier, GameTasks> merged = new HashMap<>(loaded);
         boolean foundAny = false;
         boolean changed = false;

         for (String group : GROUPS) {
            Identifier id = Identifier.fromNamespaceAndPath("bongo", group);
            GameTasks base = merged.get(id);
            if (base == null) {
               continue;
            }
            foundAny = true;
            JsonElement encoded = GameTasks.CODEC.encodeStart(JsonOps.INSTANCE, base).result().orElse(null);
            if (!(encoded instanceof JsonObject baseJson) || !(baseJson.get("tasks") instanceof JsonArray tasks)) {
               HexBingo.LOGGER.warn("Could not encode bongo:{} tasks for HexBingo enchantment injection", group);
               continue;
            }
            if (countEnchantment(tasks) > 0) {
               continue;
            }

            JsonArray extra = loadExtra(server.getResourceManager(), group);
            if (extra == null || extra.isEmpty()) {
               continue;
            }
            for (JsonElement task : extra) {
               tasks.add(task);
            }
            GameTasks combined = GameTasks.CODEC.parse(JsonOps.INSTANCE, baseJson).result().orElse(null);
            if (combined != null) {
               merged.put(id, combined);
               changed = true;
               HexBingo.LOGGER.info("Injected {} bongo.enchantment tasks into bongo:{}", extra.size(), group);
            } else {
               HexBingo.LOGGER.warn("Could not decode merged bongo:{} tasks for HexBingo enchantment injection", group);
            }
         }

         if (changed) {
            field.set(null, merged);
         }
         if (foundAny) {
            applied = true;
         }
      } catch (ReflectiveOperationException | RuntimeException e) {
         HexBingo.LOGGER.error("Failed to inject HexBingo enchantment tasks into ReBongo", e);
         applied = true;
      }
   }

   private static int countEnchantment(JsonArray tasks) {
      int count = 0;
      for (JsonElement element : tasks) {
         if (element instanceof JsonObject task
            && task.get("type") != null
            && "bongo.enchantment".equals(task.get("type").getAsString())) {
            count++;
         }
      }
      return count;
   }

   private static JsonArray loadExtra(ResourceManager manager, String group) {
      Identifier id = Identifier.fromNamespaceAndPath("hexbingo", "bingo_tasks_extra/" + group + ".json");
      Optional<Resource> resource = manager.getResource(id);
      if (resource.isEmpty()) {
         HexBingo.LOGGER.warn("Missing HexBingo task file {}", id);
         return null;
      }
      try (InputStream in = resource.get().open();
           InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
         JsonElement json = JsonParser.parseReader(reader);
         if (json instanceof JsonObject object && object.get("tasks") instanceof JsonArray tasks) {
            if (tasks.size() != ENCHANT_TASKS) {
               HexBingo.LOGGER.warn("Expected {} tasks in {}, found {}", ENCHANT_TASKS, id, tasks.size());
            }
            return tasks;
         }
         HexBingo.LOGGER.warn("No tasks array in {}", id);
         return null;
      } catch (Exception e) {
         HexBingo.LOGGER.error("Failed to read HexBingo task file {}", id, e);
         return null;
      }
   }
}
