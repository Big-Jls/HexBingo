/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package com.castbingo.hexbingo;

import com.mojang.datafixers.util.Pair;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.noeppi_noeppi.mods.bongo.Bingo;
import io.github.noeppi_noeppi.mods.bongo.data.Team;
import io.github.noeppi_noeppi.mods.bongo.data.WinCondition;
import io.github.noeppi_noeppi.mods.bongo.data.task.GameTasks;
import io.github.noeppi_noeppi.mods.bongo.event.BingoTaskEvent;
import io.github.noeppi_noeppi.mods.bongo.task.Task;
import io.github.noeppi_noeppi.mods.bongo.task.TaskType;
import io.github.noeppi_noeppi.mods.bongo.task.TaskTypeAdvancement;
import io.github.noeppi_noeppi.mods.bongo.task.TaskTypeBiome;
import io.github.noeppi_noeppi.mods.bongo.task.TaskTypeEmpty;
import io.github.noeppi_noeppi.mods.bongo.task.TaskTypeEnchantment;
import io.github.noeppi_noeppi.mods.bongo.task.TaskTypeItem;
import io.github.noeppi_noeppi.mods.bongo.util.TagWithCount;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Unit;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatVariant;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.parrot.Parrot.Variant;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShelfMushroomBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import net.minecraft.world.phys.Vec3;
import com.castbingo.hexbingo.network.HexDiceRollPayload;
import com.castbingo.hexbingo.network.HexDemonPactStatePayload;
import com.castbingo.hexbingo.network.HexSealPayload;
import com.castbingo.hexbingo.network.HexAllMineLockPayload;
import com.castbingo.hexbingo.network.HexDragonGrowthPayload;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import io.github.noeppi_noeppi.mods.bongo.data.TeamBackpack;
import net.minecraft.util.Prediction;

/**
 * 海克斯效果实现集合。
 * <p>hexes.json 的 effects[].type 对应这里的处理逻辑：</p>
 * <ul>
 *   <li>即时效果：applyImmediate 中的 switch case；</li>
 *   <li>被动/特殊效果（无 case，由 tick 或事件驱动）：bone_meal_spray（每 10 秒催熟）、
 *   dice_roll（定时骰子）、magnet（吸附掉落物）、spider_man（爬墙）、random_teleport（/bingo rtp）、
 *   sheep_wool（羊额外掉羊毛）、homeguard_speed（家园卫士移速）、craft_refund（大法师合成返还）、
 *   no_crafting_table（回归基本功禁用工作台）、kill_random_buff（飞升仪式击杀随机 buff）、
 *   kill_stack_crate（叠角龙击杀叠加）、drop_multiplier（玻璃大炮/回归基本功掉落倍率）。</li>
 * </ul>
 * <p>通用类型 effect / attribute / item 的子键分别由 effect() / attribute() / item() 解析。</p>
 */
public final class HexEffects {
   private static final ThreadLocal<Boolean> THORNS = ThreadLocal.withInitial(() -> Boolean.FALSE);
   // 防止在容器关闭事件里读取 Lootr 战利品槽位时，Lootr 关闭容器再次触发同一事件导致无限递归
   private static final ThreadLocal<Boolean> EXTRACTING = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final Map<UUID, HexEffects.Temp> TEMP_DAMAGE = new HashMap<>();
   private static final Map<UUID, HexEffects.Temp> TEMP_LIFESTEAL = new HashMap<>();
   private static final Map<UUID, Long> RTP_COOLDOWN = new HashMap<>();
   private static final Map<UUID, Long> HOOK_COOLDOWN = new HashMap<>();
   private static final long HOOK_COOLDOWN_MS = 5000L;
   private static final Map<UUID, Long> DASH_COOLDOWN = new HashMap<>();
   private static final long DASH_COOLDOWN_MS = 30000L;
   private static final long DASH_DURATION_MS = 5000L;
   private static final Map<UUID, HexEffects.DashState> DASHING = new HashMap<>();
   private static final Map<UUID, HexEffects.PortableFurnace> PORTABLE_FURNACES = new HashMap<>();
   private static final Map<UUID, List<BlockPos>> BOOSTED_FURNACES = new HashMap<>();
   private static final Map<UUID, HexEffects.SoulState> SOULS = new HashMap<>();
   private static final Set<UUID> VOYAGE_ACTIVE = new HashSet<>();
   private static final Map<UUID, Long> JAM_COOLDOWN = new HashMap<>();
   private static final Map<DyeColor, Long> BP_JAM = new HashMap<>();
   private static final Map<UUID, Long> BP_JAM_PLAYER = new HashMap<>();
   private static final Map<UUID, Long> SHIELD_READY = new HashMap<>();
   private static final long SHIELD_COOLDOWN_MS = 180000L;
   private static final Map<UUID, HexEffects.BanishState> BANISHED = new HashMap<>();
   private static final Map<UUID, Long> BANISH_COOLDOWN = new HashMap<>();
   private static long DAY_NIGHT_UNTIL = 0L;
   private static final Map<Mob, Vec3> THE_WORLD_MOBS = new LinkedHashMap<>();
   private static long THE_WORLD_UNTIL = 0L;
   private static final Map<UUID, Long> THE_WORLD_COOLDOWN = new HashMap<>();
   private static final long THE_WORLD_COOLDOWN_MS = 180000L;
   private static final Map<UUID, ItemStack> PUMPKIN_HEADS = new HashMap<>();
   private static final ThreadLocal<Boolean> PUMPKIN_GUARD = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final Map<UUID, Long> EYE_MARK = new HashMap<>();
   private static final List<Item> FLOWERS = List.of(
      Items.DANDELION,
      Items.POPPY,
      Items.BLUE_ORCHID,
      Items.ALLIUM,
      Items.AZURE_BLUET,
      Items.RED_TULIP,
      Items.ORANGE_TULIP,
      Items.WHITE_TULIP,
      Items.PINK_TULIP,
      Items.OXEYE_DAISY,
      Items.CORNFLOWER,
      Items.LILY_OF_THE_VALLEY,
      Items.SUNFLOWER,
      Items.LILAC,
      Items.ROSE_BUSH,
      Items.PEONY,
      Items.TORCHFLOWER,
      Items.PITCHER_PLANT
   );
   private static final Map<UUID, Holder<MobEffect>> SONG_BUFFS = new HashMap<>();
   // 间谍：一次性使用标记由 HexGameData 持久化（跨重启保留）
   private static final Set<String> BOUND_ITEM_NAMES = Set.of("转到我眩晕了", "ok回力镖", "玻璃大炮锁定槽", "中国人会飞·鞘翅", "中国人会飞·烟花", "和我一起困在这里", "精怪魔法", "冲冲冲", "随身工作台", "便携熔炉", "The World", "维度放逐", "对方不在服务区", "海神", "你摸不到", "混沌智", "目标封锁", "致盲", "蝙蝠形态", "精神控制", "矿物透视", "镜像复制", "空白格", "缩小术", "背包小偷", "腐蚀背包", "钓鱼佬", "潘是对的", "封印", "全是我的");
   private static final Identifier WILDCARD_TEXTURE = Identifier.fromNamespaceAndPath("hexbingo", "textures/gui/wildcard.png");
   private static final String BLACK_MARKET_USED_TAG = "hexbingo_black_market_used";
   private static final Map<UUID, Long> DICE_NEXT = new HashMap<>();
   private static final Map<UUID, HexEffects.DicePending> DICE_PENDING = new HashMap<>();

   /** 掷骰动画期间的待结算结果：动画结束后才生效。 */
   private static final class DicePending {
      final int outcome;
      final boolean destiny;
      int ticksLeft;

      DicePending(int var1, boolean var2, int var3) {
         this.outcome = var1;
         this.destiny = var2;
         this.ticksLeft = var3;
      }
   }
   private static final long DICE_INTERVAL_MS = 300000L;
   private static final Set<UUID> LOUIS_PENDING = new HashSet<>();
   private static final Set<UUID> MIRROR_USED = new HashSet<>();
   private static final Set<UUID> BLANK_USED = new HashSet<>();
   // 夺金：已移除，相关逻辑保留注释，不再生成/触发
   // private static final Map<UUID, Long> GOLD_RUSH = new HashMap<>();
   // 服务器娘：3×9 垃圾桶（27 格，类箱子界面）与下一次清扫时间
   private static final SimpleContainer SERVER_GIRL_TRASH = new SimpleContainer(27);
   private static final long SERVER_GIRL_INTERVAL_MS = 180000L;
   private static final double SERVER_GIRL_RADIUS = 32.0;
   private static long SERVER_GIRL_NEXT_SWEEP = 0L;
   private static final Set<UUID> HEX_BEES = new HashSet<>();
   private static final Map<UUID, UUID> BEE_TARGETS = new HashMap<>();
   private static final Map<UUID, Integer> PET_TIMER = new HashMap<>();
   private static final Map<UUID, Long> UNTOUCHABLE_COOLDOWN = new HashMap<>();
   private static final long UNTOUCHABLE_COOLDOWN_MS = 300000L;
   private static final Map<UUID, Long> CHAOS_MIND_COOLDOWN = new HashMap<>();
   private static final long CHAOS_MIND_COOLDOWN_MS = 480000L;
   private static final Set<UUID> SPIDER_CLIMB_OFF = new HashSet<>();
   private static final Set<UUID> MAGNET_OFF = new HashSet<>();
   // 踏剑飞行：开启状态 / 原飞行速度 / 耐久消耗累加器 / 脚下的剑展示实体
   private static final Set<UUID> SWORD_FLY_ON = new HashSet<>();
   private static final Map<UUID, Float> SWORD_FLY_SAVED_SPEED = new HashMap<>();
   private static final Map<UUID, Double> SWORD_FLY_CONSUME = new HashMap<>();
   private static final Map<UUID, Display.ItemDisplay> SWORD_FLY_DISPLAYS = new HashMap<>();
   private static final Map<UUID, Item> SWORD_FLY_DISPLAY_ITEM = new HashMap<>();
   private static final Set<Item> VALUABLE_PET_ITEMS = Set.of(
      Items.DIAMOND,
      Items.DIAMOND_BLOCK,
      Items.NETHERITE_INGOT,
      Items.NETHERITE_BLOCK,
      Items.NETHERITE_SCRAP,
      Items.ANCIENT_DEBRIS,
      Items.EMERALD,
      Items.EMERALD_BLOCK,
      Items.GOLD_BLOCK,
      Items.GOLD_INGOT,
      Items.GOLDEN_APPLE,
      Items.ENCHANTED_GOLDEN_APPLE,
      Items.ELYTRA,
      Items.TOTEM_OF_UNDYING,
      Items.NETHER_STAR,
      Items.WITHER_SKELETON_SKULL,
      Items.DRAGON_EGG,
      Items.ENCHANTED_BOOK,
      Items.SHULKER_SHELL,
      Items.ECHO_SHARD,
      Items.HEART_OF_THE_SEA,
      Items.TRIDENT,
      Items.END_CRYSTAL,
      Items.BEACON,
      Items.CONDUIT
   );
   private static final Set<Item> PET_ITEM_BLACKLIST = Set.of(
      Items.COMMAND_BLOCK,
      Items.CHAIN_COMMAND_BLOCK,
      Items.REPEATING_COMMAND_BLOCK,
      Items.COMMAND_BLOCK_MINECART,
      Items.STRUCTURE_BLOCK,
      Items.STRUCTURE_VOID,
      Items.JIGSAW,
      Items.BARRIER,
      Items.LIGHT,
      Items.DEBUG_STICK,
      Items.BEDROCK,
      Items.SPAWNER,
      Items.TRIAL_SPAWNER,
      Items.VAULT,
      Items.END_PORTAL_FRAME,
      Items.KNOWLEDGE_BOOK,
      Items.INFESTED_STONE,
      Items.INFESTED_COBBLESTONE,
      Items.INFESTED_STONE_BRICKS,
      Items.INFESTED_MOSSY_STONE_BRICKS,
      Items.INFESTED_CRACKED_STONE_BRICKS,
      Items.INFESTED_CHISELED_STONE_BRICKS,
      Items.INFESTED_DEEPSLATE
   );
   private static List<Item> PET_ITEM_POOL;
   private static int[] PET_ITEM_WEIGHTS;
   private static int PET_ITEM_TOTAL_WEIGHT;
   private static final Map<UUID, Integer> VOYAGE_LOCK_MASK = new HashMap<>();
   private static final Map<UUID, Double> VOYAGE_START_Y = new HashMap<>();
   private static final Set<UUID> NETHER_SENT = new HashSet<>();
   private static final Set<UUID> NETHER_ESCAPED = new HashSet<>();
   private static final Map<UUID, TeleportOrigin> NETHER_ORIGIN = new HashMap<>();
   // 在地狱死亡后待处理的玩家：重生时送回地狱，死亡不算“活着返回主世界”
   private static final Set<UUID> NETHER_DIED = new HashSet<>();
   private static final Map<UUID, BlockPos> NETHER_DEATH_POS = new HashMap<>();
   // 对局世界维度：BingoWorld 会把对局传送到资源世界，而 Bingo 数据仍保存在主世界
   private static final Map<MinecraftServer, ResourceKey<Level>> GAME_LEVEL_KEYS = new WeakHashMap<>();
   private static final TagKey<Structure> ANCIENT_CITY = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "ancient_city")
   );
   private static final TagKey<Structure> PILLAGER_OUTPOST = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "pillager_outpost")
   );
   private static final TagKey<Structure> ABANDONED_CAMP = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "abandoned_camp")
   );
   // 26.3 废弃营地的 18 个群系变体；生成兜底时按当前群系选对应的结构 id
   private static final Set<String> ABANDONED_CAMP_BIOMES = Set.of(
      "bamboo_jungle",
      "birch_forest",
      "cherry_grove",
      "dappled_forest",
      "flower_forest",
      "forest",
      "meadow",
      "old_growth_birch_forest",
      "old_growth_pine_taiga",
      "old_growth_spruce_taiga",
      "pale_garden",
      "savanna",
      "snowy_taiga",
      "sparse_jungle",
      "swamp",
      "taiga",
      "windswept_forest",
      "wooded_badlands"
   );
   private static final TagKey<Structure> DESERT_PYRAMID = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "desert_pyramid")
   );
   private static final TagKey<Structure> JUNGLE_PYRAMID = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "jungle_pyramid")
   );
   private static final TagKey<Structure> TRIAL_CHAMBERS = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "trial_chambers")
   );
   private static final TagKey<Structure> BASTION_REMNANT = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "bastion_remnant")
   );
   private static final TagKey<Structure> NETHER_FORTRESS = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "fortress")
   );
   private static final TagKey<Structure> NETHER_RUINED_PORTAL = TagKey.create(
      Registries.STRUCTURE, Identifier.fromNamespaceAndPath("hexbingo", "nether_ruined_portal")
   );
   private static final Map<UUID, HexEffects.HomeguardState> HOMEGUARD = new HashMap<>();
   private static final Map<UUID, Long> BREAK_LOCK = new HashMap<>();
   private static final Map<UUID, Integer> KILL_STACKS = new HashMap<>();
   // 陨石：正在坠落的陨石
   private static final List<HexEffects.MeteorState> METEORS = new ArrayList<>();
   // 陨石坑生成的骷髅：与海克斯小蜜蜂一样可以无视无敌伤害玩家
   private static final String METEOR_SKELETON_TAG = "hexbingo_meteor_skeleton";
   // 陨石引发的地震：逐格崩塌
   private static final List<HexEffects.QuakeState> QUAKES = new ArrayList<>();
   // 预支胜利：临时点亮的格子
   private static final List<HexEffects.AdvanceState> ADVANCES = new ArrayList<>();
   // 驯龙高手：环绕玩家的幼龙
   private static final Map<UUID, Phantom> DRAGON_PETS = new HashMap<>();
   // 宠物龙标记：写在实体标签里（随 NBT 保存、跨维度传送保留），避免靠名字判定被普通幻翼冒充
   private static final String DRAGON_TAG = "hexbingo_dragon";
   private static final Map<UUID, Double> DRAGON_ANGLES = new HashMap<>();
   private static final Map<UUID, Integer> DRAGON_SOUND_TIMER = new HashMap<>();
   // 驯龙高手：成长进度（tick，满 18000 即成年）、鞍、骑乘输入与飞行速度
   private static final Map<UUID, Integer> DRAGON_GROWTH = new HashMap<>();
   private static final Map<UUID, ItemStack> DRAGON_SADDLE = new HashMap<>();
   private static final Map<UUID, Vec3> DRAGON_VELOCITY = new HashMap<>();
   private static final Map<UUID, boolean[]> DRAGON_INPUT = new HashMap<>();
   private static final int DRAGON_GROWTH_TICKS = 18000;
   // 每次投喂固定推进 300 tick（约占 15 分钟成长条的 1.67%）
   private static final int DRAGON_FEED_GROWTH = 300;
   private static final List<HexEffects.EggIncubation> INCUBATIONS = new ArrayList<>();
   private static final long DRAGON_INCUBATION_MS = 180000L;
   // TextDisplay 的 setText 在 26.2 中是 private，只能用反射调用
   private static Method TEXT_DISPLAY_SET_TEXT;
   // 幻翼的 moveTargetPoint 是 private，写入后交给原版 PhantomMoveControl 飞行
   private static Field PHANTOM_MOVE_TARGET;
   // PhantomMoveControl 的速度上限也是 private，成长条只能靠反射调节
   private static Field PHANTOM_MOVE_SPEED;
   private static final SoundEvent BABY_DRAGON_SOUND = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("hexbingo", "baby_dragon"));
   // 致盲
   private static final Map<UUID, Long> BLIND_COOLDOWN = new HashMap<>();
   // 结束了？：被放逐到末地外岛
   private static final Map<UUID, HexEffects.ExileState> END_EXILE = new HashMap<>();
   // 点石成金
   private static final Map<UUID, Long> MIDAS_COOLDOWN = new HashMap<>();
   // 蝙蝠形态
   private static final Map<UUID, Long> BAT_UNTIL = new HashMap<>();
   private static final Map<UUID, Long> BAT_COOLDOWN = new HashMap<>();
   private static final Map<UUID, Float> BAT_FLYING_SPEED = new HashMap<>();
   private static final Map<UUID, Bat> BAT_DISGUISES = new HashMap<>();
   // 精神控制
   private static final Map<UUID, HexEffects.MindState> MIND_CONTROL = new HashMap<>();
   private static final Map<UUID, Long> MIND_COOLDOWN = new HashMap<>();
   // 目标封锁
   private static HexEffects.DenyState OBJECTIVE_DENY;
   private static final Map<UUID, Long> DENY_COOLDOWN = new HashMap<>();
   // 被目标封锁退回后临时上锁的队伍 -> 格子：避免持续生效的药水效果反复触发“完成→退回”刷屏
   private static final Map<DyeColor, Integer> DENY_LOCKED = new HashMap<>();
   // 透视
   private static final Map<UUID, Long> XRAY_UNTIL = new HashMap<>();
   private static final Map<UUID, Long> XRAY_COOLDOWN = new HashMap<>();
   private static final Map<UUID, List<Shulker>> XRAY_MARKERS = new HashMap<>();
   private static final String XRAY_TAG = "hexbingo_xray_marker";
   // 全是我的：已使用玩家与被锁定任务下标由 HexGameData 持久化（跨重启保留小锁）
   // 缩小术：被缩小玩家 -> 到期时间
   private static final Map<UUID, Long> SHRINK_UNTIL = new HashMap<>();
   private static final Map<UUID, Long> SHRINK_COOLDOWN = new HashMap<>();
   // 背包小偷
   private static final Map<UUID, Long> THIEF_COOLDOWN = new HashMap<>();
   // 腐蚀背包
   private static final Map<UUID, Long> CORRUPT_COOLDOWN = new HashMap<>();
   // 行窃预兆：目标生物 30 秒冷却；键为「攻击者:目标」的上一次达标命中时间
   private static final Map<UUID, Long> STEAL_OMEN_COOLDOWN = new HashMap<>();
   private static final Map<String, Long> STEAL_OMEN_LAST_HIT = new HashMap<>();
   private static final long STEAL_OMEN_COOLDOWN_MS = 30000L;
   private static final long STEAL_OMEN_WINDOW_MS = 4000L;
   // 矿脉嗅觉：可触发的石头类方块与随机矿石
   private static final Set<Block> ORE_SENSE_BLOCKS = Set.of(
      Blocks.STONE,
      Blocks.DEEPSLATE,
      Blocks.COBBLESTONE,
      Blocks.COBBLED_DEEPSLATE,
      Blocks.GRANITE,
      Blocks.DIORITE,
      Blocks.ANDESITE,
      Blocks.TUFF,
      Blocks.CALCITE
   );
   private static final Set<Item> ORE_SENSE_DROPS = Set.of(
      Items.RAW_IRON, Items.RAW_COPPER, Items.RAW_GOLD, Items.COAL, Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.REDSTONE
   );
   /**
    * 梭哈赌输重建剩余海克斯时跳过的「获得即结算」效果。
    * 只重放属性/永久效果/技能物品/宠物这类 clearAll 会清掉、必须补回的状态；
    * 传送、奖励、改任务、改别人背包这类一次性副作用一律不重放。
    */
   private static final Set<String> ALL_IN_SKIP_REPLAY = Set.of(
      // 传送类：重放会把玩家再传一次
      "wormhole",
      "nearest_village",
      "nearest_shipwreck",
      "nearest_ruined_portal",
      "gaze_abyss",
      "pillager_outpost",
      "cherry_grove",
      "camping",
      "ancient_ruins",
      "nether_start",
      "star_voyage",
      "trial_chambers",
      "journey_core",
      "great_migration",
      // 奖励类：箱子、物品、经验、海克斯、附魔
      "airdrop",
      "ultimate_refresh",
      "random_enchant",
      "random_items",
      "random_wood",
      "random_spawn_eggs",
      "xp_lapis",
      "seed_gift",
      "sniffer_egg",
      "loot_hunter",
      "grant_random_hex",
      "extra_choice",
      "quality_up",
      "forge_master",
      "dechi_song",
      "reroll_hexes",
      "black_market",
      "totem_bulk",
      "louis_xvi",
      "pale_garden_map",
      "mangrove_map",
      "end_portal_locator",
      "absorption_respawn",
      "backpack_item",
      "teleports",
      // 任务/棋盘/其他玩家副作用
      "task_complete",
      "random_bingo",
      "task_copy",
      "reroll_tasks",
      "swap_tasks",
      "task_shield",
      "mushroom_scout",
      "snow_pumpkin",
      "common_wealth",
      "chaos_shift",
      "amnesia",
      "wildcard",
      "cell_swap",
      "advance_victory",
      "is_it_over",
      "day_night_flip",
      "meteor",
      "lock_hexes",
      "inventory_transform",
      "card_shuffle",
      "card_recast",
      "destiny_dice",
      "ascetic",
      // 获得即结算、且 clearAll 不会回收/重放的副作用：重建时跳过，避免重复发物品、重复刷怪或重掷结果
      "item",
      "summon_bees",
      "travel_frog",
      "raven_mouth",
      "utopia",
      "soul_out",
      "dragon_rider"
   );
   // 潘是对的：一次性全队重掷标记
   private static final Set<UUID> PAN_USED = new HashSet<>();
   // 封印：被永久封印的任务下标由 HexGameData 持久化（跨重启保留）
   // 封印：已使用过（一局内一次性，用掉后不再补发）
   private static final Set<UUID> SEAL_USED = new HashSet<>();
   // 黑石行者：临时黑石 -> 还原回岩浆的时间
   private static final List<HexEffects.BlackstoneEntry> BLACKSTONE_PENDING = new ArrayList<>();

   private static final class BlackstoneEntry {
      final ServerLevel level;
      final BlockPos pos;
      final long revertMs;

      BlackstoneEntry(ServerLevel var0, BlockPos var1, long var2) {
         this.level = var0;
         this.pos = var1;
         this.revertMs = var2;
      }
   }

   // 任务护盾：队伍 -> 受保护的卡牌
   private static final Map<String, Set<Task>> TASK_SHIELDS = new HashMap<>();
   private static final Map<UUID, HexEffects.TransformState> TRANSFORMS = new HashMap<>();
   private static final Map<UUID, TamableAnimal> PETS = new HashMap<>();
   // 猫猫神教 / 汪汪队召唤的猫狗：按主人记录，clearAll 时统一回收，避免重抽海克斯后残留
   private static final Map<UUID, List<Entity>> SUMMONED_PETS = new HashMap<>();
   // 被 /kill 移除的宠物不再自动补发，直到下一局重新获得该海克斯
   private static final Set<UUID> PET_DISMISSED = new HashSet<>();
   private static final Map<UUID, HexEffects.BeaconState> BEACONS = new HashMap<>();
   private static final Map<UUID, HexEffects.BoomerangState> BOOMERANGS = new HashMap<>();
   private static final Map<UUID, Long> FAE_UNTIL = new HashMap<>();
   private static final Map<UUID, Mob> FAE_DISGUISES = new HashMap<>();
   private static final Map<UUID, Long> FAE_COOLDOWN = new HashMap<>();
   private static final long FAE_DURATION_MS = 60000L;
   private static final long FAE_COOLDOWN_MS = 300000L;
   private static HexEffects.TrapRoom TRAP;
   private static final Map<UUID, Long> TRAP_COOLDOWN = new HashMap<>();
   private static final int TRAP_HALF = 3;
   private static final int TRAP_DURATION_TICKS = 200;
   private static final long TRAP_COOLDOWN_MS = 180000L;
   private static final ThreadLocal<Integer> GRANT_DEPTH = ThreadLocal.withInitial(() -> 0);
   private static final List<Item> RANDOM_ITEMS = List.of(
      Items.IRON_INGOT,
      Items.GOLD_INGOT,
      Items.COPPER_INGOT,
      Items.DIAMOND,
      Items.EMERALD,
      Items.REDSTONE,
      Items.LAPIS_LAZULI,
      Items.COAL,
      Items.GOLDEN_APPLE,
      Items.ENDER_PEARL,
      Items.ARROW,
      Items.COOKED_BEEF,
      Items.BREAD,
      Items.OAK_PLANKS,
      Items.STONE,
      Items.TORCH,
      Items.IRON_PICKAXE,
      Items.SHIELD,
      Items.WATER_BUCKET,
      Items.EXPERIENCE_BOTTLE,
      Items.SNOWBALL,
      Items.OAK_LOG,
      Items.STRING,
      Items.LEATHER,
      Items.BOOK,
      Items.SUGAR,
      Items.GUNPOWDER
   );
   private static final List<Item> WOODS = List.of(
      Items.OAK_LOG,
      Items.SPRUCE_LOG,
      Items.BIRCH_LOG,
      Items.JUNGLE_LOG,
      Items.ACACIA_LOG,
      Items.DARK_OAK_LOG,
      Items.MANGROVE_LOG,
      Items.CHERRY_LOG,
      Items.CRIMSON_STEM,
      Items.WARPED_STEM
   );
   private static final Holder<Attribute>[] ALL_ATTRIBUTES = new Holder[]{
      Attributes.MAX_HEALTH,
      Attributes.ARMOR,
      Attributes.ARMOR_TOUGHNESS,
      Attributes.ATTACK_DAMAGE,
      Attributes.ATTACK_SPEED,
      Attributes.MOVEMENT_SPEED,
      Attributes.KNOCKBACK_RESISTANCE,
      Attributes.LUCK,
      Attributes.BLOCK_BREAK_SPEED,
      Attributes.BLOCK_INTERACTION_RANGE,
      Attributes.ENTITY_INTERACTION_RANGE,
      Attributes.SCALE,
      Attributes.GRAVITY,
      Attributes.JUMP_STRENGTH
   };
   private static final List<EntityType<? extends Mob>> FAE_TYPES = List.of(EntityTypes.WOLF, EntityTypes.CAT, EntityTypes.FOX, EntityTypes.RABBIT);
   // 饕餮盛宴：累计进食次数 -> 体型加成
   private static final Map<UUID, Integer> FEAST_SCALE = new HashMap<>();
   private static final Holder<MobEffect>[] ALL_EFFECTS = new Holder[]{
      MobEffects.SPEED,
      MobEffects.HASTE,
      MobEffects.STRENGTH,
      MobEffects.RESISTANCE,
      MobEffects.REGENERATION,
      MobEffects.ABSORPTION,
      MobEffects.NIGHT_VISION,
      MobEffects.WATER_BREATHING,
      MobEffects.FIRE_RESISTANCE,
      MobEffects.JUMP_BOOST,
      MobEffects.SLOW_FALLING,
      MobEffects.DOLPHINS_GRACE,
      MobEffects.HUNGER,
      MobEffects.HERO_OF_THE_VILLAGE,
      MobEffects.SLOWNESS,
      MobEffects.MINING_FATIGUE,
      MobEffects.DARKNESS,
      MobEffects.BLINDNESS,
      MobEffects.NAUSEA
   };
   private static final Holder<MobEffect>[] FEAST_BUFFS = new Holder[]{
      MobEffects.SPEED,
      MobEffects.HASTE,
      MobEffects.STRENGTH,
      MobEffects.RESISTANCE,
      MobEffects.REGENERATION,
      MobEffects.ABSORPTION,
      MobEffects.JUMP_BOOST,
      MobEffects.FIRE_RESISTANCE,
      MobEffects.WATER_BREATHING,
      MobEffects.NIGHT_VISION,
      MobEffects.SLOW_FALLING,
      MobEffects.DOLPHINS_GRACE
   };

   public static void apply(ServerPlayer var0, Hex var1) {
      List var2 = var1.effects();

      for (int var3 = 0; var3 < var2.size(); var3++) {
         applyImmediate(var0, var1.id(), var3, (HexEffect)var2.get(var3));
      }
   }

   private static void applyImmediate(ServerPlayer var0, String var1, int var2, HexEffect var3) {
      switch (var3.type) {
         // 更万用瞄准镜、更更万用瞄准镜、更更更万用瞄准镜、歌莉娅巨人
         case "attribute":
            applyAttribute(var0, var1, var2, var3);
            break;
         // 练腿日、大力、饕餮盛宴、回归基本功、练手日、村庄英雄、跳跳虎
         case "effect":
            applyPermanentEffect(var0, var3);
            break;
         // 珍珠储备、灵魂炸弹
         case "item":
            Item var6 = item(var3.key);
            if (var6 != null && var3.count > 0) {
               var0.addItem(new ItemStack(var6, var3.count));
            }
            break;
         // 旧版：团队传送次数（当前数据未使用）
         case "teleports":
            Team var7 = team(var0);
            if (var7 != null) {
               var7.teleportsLeft(var7.teleportsLeft() + (int)var3.amount);
            }
            break;
         // 旧版：吸收与复活保护（当前数据未使用）
         case "absorption_respawn":
            applyAbsorption(var0, var3.amount, 6000);
            break;
         // 旧版：给队伍背包发物品（当前数据未使用）
         case "backpack_item":
            Team var8 = team(var0);
            Item var9 = item(var3.key);
            if (var8 != null && var9 != null && var3.count > 0) {
               giveTeamItem(var8, var0, var9, var3.count);
            }
            break;
         // 旧版：全队属性加成（当前数据未使用）
         case "team_hex_buff":
            Team var10 = team(var0);
            if (var10 != null) {
               for (ServerPlayer var18 : onlineTeamPlayers(var0.level().getServer(), var10)) {
                  Holder var19 = attribute(var3.key);
                  if (var19 != null) {
                     AttributeInstance var20 = var18.getAttribute(var19);
                     if (var20 != null) {
                        var20.addOrReplacePermanentModifier(new AttributeModifier(modifierId(var1, var2), var3.amount, operation(var3.operation)));
                     }
                  }
               }
            }
            break;
         // 旧版：额外选海克斯次数（当前数据未使用）
         case "extra_choice":
            HexGameData.get(var0.level().getServer()).setExtraChoice(var0.getUUID());
            break;
         // 品质提升：下一次三选一保证至少出现 1 个彩色海克斯
         case "quality_up":
            HexGameData.get(var0.level().getServer()).addQualityUp(var0.getUUID(), Math.max(1, (int)var3.amount));
            break;
         // 质变黄金阶、质变棱彩阶、质变白银阶（count 为发放数量，默认 1）
         case "grant_random_hex": {
            int var20 = Math.max(1, var3.count);

            for (int var21 = 0; var21 < var20; var21++) {
               grantRandomHex(var0, var3.key.isEmpty() ? "gold" : var3.key, "transformed");
            }
            break;
         }
         // 我想要、我很想要、我真的很想要
         case "random_items":
            giveRandomItems(var0, Math.max(1, var3.count));
            break;
         // 经验专精
         case "xp_lapis":
            var0.giveExperiencePoints(Math.max(1, (int)var3.amount));
            int var11 = Math.max(1, var3.min) + ThreadLocalRandom.current().nextInt(Math.max(1, Math.max(var3.min, var3.max) - Math.max(1, var3.min) + 1));
            var0.addItem(new ItemStack(Items.LAPIS_LAZULI, var11));
            var0.sendSystemMessage(
               Component.translatable("hexbingo.msg.xp_lapis", new Object[]{Component.literal(Integer.toString(var11))}).withStyle(ChatFormatting.AQUA)
            );
            break;
         // 枯木生花
         case "random_wood":
            giveRandomWoodAndFlowers(var0);
            break;
         // 换位思考
         case "swap_tasks":
            swapTasks(var0);
            break;
         // 迅捷斥候
         case "mushroom_scout":
            growMushrooms(var0);
            break;
         // 虫洞
         case "wormhole":
            wormhole(var0);
            break;
         // 飞天猫猫神教
         case "summon_cats":
            summonCats(var0);
            break;
         // 汪汪队
         case "summon_wolves":
            summonWolves(var0);
            break;
         // 对方不在服务区
         case "jam_bp":
            giveJamItem(var0);
            break;
         // 淘金热
         case "sand_gold":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.sand_gold").withStyle(ChatFormatting.GOLD));
            break;
         // 滴滴打眼
         case "eye_taxi":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.eye_taxi").withStyle(ChatFormatting.AQUA));
            break;
         // 步步生花
         case "flowers_walk":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.flowers_walk").withStyle(ChatFormatting.LIGHT_PURPLE));
            break;
         // 锻造大师
         case "forge_master":
            replaceTools(var0);
            break;
         // 条条大路通罗马
         case "nearest_village":
            nearestVillage(var0);
            break;
         // 旅行青蛙
         case "travel_frog":
            summonTravelFrog(var0);
            break;
         // 健忘症
         case "amnesia":
            amnesia(var0);
            break;
         // 冰！
         case "ice_boots":
            giveIceBoots(var0);
            break;
         // 雪傀儡互助会
         case "snow_pumpkin":
            givePumpkins(var0);
            break;
         // 宝可梦大师
         case "random_spawn_eggs":
            giveSpawnEggs(var0);
            break;
         // 乌鸦嘴
         case "raven_mouth":
            ravenMouth(var0);
            break;
         // 和朋友一起困在这里
         case "friend_aura":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.friend_aura").withStyle(ChatFormatting.LIGHT_PURPLE));
            break;
         // 共同富裕
         case "common_wealth":
            commonWealth(var0);
            break;
         // 质变混沌
         case "chaos_shift":
            chaosShift(var0);
            break;
         // 地狱无门闯进来
         case "nether_start":
            startNetherStart(var0);
            break;
         // 星际航行
         case "star_voyage":
            startVoyage(var0);
            break;
         // 小蜜蜂
         case "summon_bees":
            summonBees(var0, Math.max(1, var3.count));
            break;
         // 随便
         case "random_bingo":
            randomBingo(var0);
            break;
         // 致敬爱情（沉船只在主世界）
         case "nearest_shipwreck": {
            MinecraftServer var17 = var0.level().getServer();
            if (var17 != null) {
               ServerLevel var18 = gameLevel(var0);
               if (var18 != null) {
                  teleportToStructure(
                     var0,
                     var18,
                     StructureTags.SHIPWRECK,
                     "hexbingo.msg.love_tribute",
                     "hexbingo.msg.love_tribute_none",
                     "minecraft:shipwreck"
                  );
               }
            }
            break;
         }
         // 地狱开局（地狱找废弃地狱门，其它维度回主世界找）
         case "nearest_ruined_portal": {
            MinecraftServer var17 = var0.level().getServer();
            if (var17 != null) {
               ServerLevel var18 = var0.level().dimension() == Level.NETHER ? var17.getLevel(Level.NETHER) : gameLevel(var0);
               teleportToStructure(
                  var0,
                  var18 == null ? var17.overworld() : var18,
                  StructureTags.RUINED_PORTAL,
                  "hexbingo.msg.ruined_portal",
                  "hexbingo.msg.ruined_portal_none",
                  "minecraft:ruined_portal"
               );
            }
            break;
         }
         // 凝视深渊：传送到最近的 deep_dark 群系
         case "gaze_abyss":
            gazeAbyss(var0);
            break;
         // 谁才是掠夺者：传送到最近的掠夺者前哨站
         case "pillager_outpost":
            pillagerOutpost(var0);
            break;
         // 故乡的樱花开了：传送到最近的樱花群系
         case "cherry_grove":
            cherryGrove(var0);
            break;
         // 露营：传送到最近的废弃营地
         case "camping":
            camping(var0);
            break;
         // 一二三木头人：给予最近苍白花园群系的地图
         case "pale_garden_map":
            givePaleGardenMap(var0);
            break;
         // 初音未来：给予最近红树林群系的地图
         case "mangrove_map":
            giveMangroveMap(var0);
            break;
         // 尖端发明家：技能型海克斯冷却缩短 50%
         case "cutting_edge":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.cutting_edge").withStyle(ChatFormatting.AQUA));
            break;
         // 古代遗迹
         case "ancient_ruins":
            ancientRuins(var0);
            break;
         // 静水监狱
         case "lock_hexes":
            MinecraftServer var12 = var0.level().getServer();
            if (var12 != null) {
               HexGameData var13 = HexGameData.get(var12);
               var13.lockAllHexes();
               HashSet<UUID> var14 = new HashSet<>();
               var14.add(var0.getUUID());

               for (Team var16 : Bingo.get(var12.overworld()).getTeams()) {
                  var14.addAll(var16.getPlayers());
               }

               for (ServerPlayer var24 : var12.getPlayerList().getPlayers()) {
                  var14.add(var24.getUUID());
               }

               for (UUID var23 : var14) {
                  var13.lockHexes(var23);
                  var13.clearPending(var23);
                  var13.clearOffer(var23);
               }

               for (ServerPlayer var24 : var12.getPlayerList().getPlayers()) {
                  var24.sendSystemMessage(Component.translatable("hexbingo.msg.hex_locked").withStyle(ChatFormatting.DARK_GRAY));
               }
            }
            break;
         // 潘多拉的盒子
         case "reroll_hexes":
            rerollHexes(var0);
            break;
         // 孤勇者（已禁用：音频移除）
         // case "play_song_buff":
         //    playSongBuff(var0);
         //    break;
         // 得吃小曲
         case "dechi_song":
            playDechiSong(var0, var3.seconds);
            break;
         // 理想国
         case "utopia":
            utopia(var0);
            break;
         // 你摸不到：改为右键技能物品
         case "block_break_block":
            giveUntouchableItem(var0);
            break;
         // 超强大脑
         case "inventory_transform":
            startInventoryTransform(var0, var3.seconds);
            break;
         // 尖端发明家
         case "random_enchant":
            enchantGear(var0);
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.inventor").withStyle(ChatFormatting.AQUA));
            break;
         // 仆从大师
         case "pet_companion":
            summonPet(var0);
            break;
         // 尊我为王
         case "beacon_target":
            placeBeacon(var0);
            break;
         // 掀桌子！、掀桌子？
         case "reroll_tasks":
            rerollTasks(var0, var3.mode);
            break;
         // ok回力镖
         case "boomerang_biome":
            giveBoomerangItem(var0);
            break;
         // 和我一起困在这里
         case "trap_room":
            giveTrapItem(var0);
            break;
         // 精怪魔法
         case "fae_magic":
            giveFaeItem(var0);
            break;
         // 间谍
         case "spy_swap":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.spy_usage").withStyle(ChatFormatting.LIGHT_PURPLE));
            break;
         // 转到我眩晕了
         case "grapple_hook":
            giveHookItem(var0);
            break;
         // 冲冲冲
         case "dash_charge":
            giveDashItem(var0);
            break;
         // 随身工作台
         case "portable_bench":
            givePortableBench(var0);
            break;
         // 灵魂出窍
         case "soul_out":
            startSoulOut(var0);
            break;
         // CV工程师
         case "task_copy":
            copyOpponentTask(var0);
            break;
         // 中国人会飞
         case "elytra_flight":
            giveFlightKit(var0);
            break;
         // 旧版：末地传送门定位（当前数据未使用）
         case "end_portal_locator":
            locateEndPortal(var0);
            break;
         // 旧版：直接完成随机任务（当前数据未使用）
         case "task_complete":
            completeRandomTasks(var0, (int)var3.amount);
            break;
         // 玻璃大炮任务版生命上限（当前数据未使用）
         case "glass_cannon_task":
            applyNegativeAttribute(var0, var1, var2, Attributes.MAX_HEALTH, -var3.percent, Operation.ADD_MULTIPLIED_BASE);
            break;
         // 无甲任务版护甲降低（当前数据未使用）
         case "no_armor_task_xp":
            applyNegativeAttribute(var0, var1, var2, Attributes.ARMOR, -var3.amount, Operation.ADD_VALUE);
            break;
         // 种子礼包
         case "seed_gift":
            giveSeedGift(var0);
            break;
         // 考古刷
         case "archaeology_brush":
            giveBrush(var0);
            break;
         // 免疫护盾
         case "immunity_shield":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.immunity_shield").withStyle(ChatFormatting.AQUA));
            break;
         // 九九八十一难
         case "trial_chambers":
            teleportTrialChambers(var0);
            break;
         // 昼夜颠倒
         case "day_night_flip":
            flipDayNight(var0);
            break;
         // 混沌智：改为右键技能物品
         case "inventory_shuffle":
            giveChaosMindItem(var0);
            break;
         // 维度放逐
         case "nether_banish":
            giveBanishItem(var0);
            break;
         // 万能牌
         case "wildcard":
            wildcard(var0);
            break;
         // 预支胜利
         case "advance_victory":
            startAdvanceVictory(var0, Math.max(1, var3.seconds));
            break;
         // 偷天换日
         case "cell_swap":
            cellSwap(var0);
            break;
         // 地心游记
         case "journey_core":
            journeyCore(var0);
            break;
         // 苦行者
         case "ascetic":
            ascetic(var0, Math.max(1, var3.count));
            break;
         // 命运骰子
         case "destiny_dice":
            destinyDice(var0);
            break;
         // 随机大迁徙
         case "great_migration":
            greatMigration(var0, var3.radius > 0.0 ? var3.radius : 500.0);
            break;
         // 驯龙高手
         case "dragon_rider":
            giveDragonEgg(var0);
            break;
         // 空白格
         case "blank_cell":
            giveBlankCellItem(var0);
            break;
         // The World！
         case "the_world":
            giveWorldItem(var0);
            break;
         // 腐蚀背包
         case "corrupt_inventory":
            giveCorruptItem(var0);
            break;
         // 梭哈：不再发放金粒物品，获得时仅聊天栏提示按 I 键使用
         case "all_in":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.all_in_item").withStyle(ChatFormatting.GOLD));
            break;
         // 黑市开张
         case "black_market":
            grantBlackMarket(var0);
            break;
         // 恶魔契约
         case "demon_pact":
            applyDemonPact(var0, var1, var2);
            break;
         // 终极刷新
         case "ultimate_refresh":
            grantUltimateRefresh(var0);
            break;
         // 便携熔炉
         case "portable_furnace":
            givePortableFurnace(var0);
            break;
         // 工具箱
         case "toolbox":
            giveToolbox(var0);
            break;
         // DJ
         case "dj":
            giveDj(var0);
            break;
         // 黑石行者
         case "blackstone_walker":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.blackstone_walker").withStyle(ChatFormatting.GOLD));
            break;
         // 缩小术
         case "shrink":
            giveShrinkItem(var0);
            break;
         // 兼容灾厄
         case "bad_omen":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.bad_omen").withStyle(ChatFormatting.GRAY));
            break;
         // 背包小偷
         case "backpack_thief":
            giveThiefItem(var0);
            break;
         // 潘是对的
         case "pan_is_right":
            givePanItem(var0);
            break;
         // 服务器娘：每隔 3 分钟把玩家附近的掉落物与敌对生物扫进 /bingo tong
         case "server_girl":
            SERVER_GIRL_NEXT_SWEEP = System.currentTimeMillis() + SERVER_GIRL_INTERVAL_MS;
            announceServerGirlPick(var0);
            break;
         // 战利品猎人
         case "loot_hunter":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.loot_hunter_info").withStyle(ChatFormatting.GOLD));
            break;
         // 兄弟你好香：给予一个嗅探兽可孵化的蛋
         case "sniffer_egg":
            giveSnifferEgg(var0);
            break;
         // 临门一脚
         case "near_line":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.near_line").withStyle(ChatFormatting.GOLD));
            break;
         // 卡牌重铸
         case "card_recast":
            recastCard(var0);
            break;
         // 封印
         case "seal":
            giveSealItem(var0);
            break;
         // 踏剑飞行
         case "sword_fly":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.sword_fly").withStyle(ChatFormatting.GOLD));
            break;
         // 隐藏夹层：开战利品箱 3% 概率在身边生成随机战利品箱（被动，见 tryHiddenPocket）
         case "hidden_pocket":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.hidden_pocket_info").withStyle(ChatFormatting.GOLD));
            break;
         // 收集者：攻击直接斩杀生命值低于 3% 的目标（被动，见 damagePost）
         case "collector":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.collector").withStyle(ChatFormatting.GOLD));
            break;
         // 全是我的：一次性技能，右键道具打开任务选择
         case "all_mine":
            giveAllMineItem(var0);
            break;
         // 钓鱼佬：发放海之眷顾 X 鱼竿，钓鱼掉落改为随机物品（除鱼外）
         case "fisherman":
            giveFishermanRod(var0);
            break;
         // 结束了！：击杀末影龙直接结束比赛（本队将在末地持续受到伤害）
         case "ended":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.ended_info").withStyle(ChatFormatting.LIGHT_PURPLE));
            break;
         // 路易十六
         case "louis_xvi":
            LOUIS_PENDING.add(var0.getUUID());
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.louis_xvi_ready").withStyle(ChatFormatting.GOLD));
            break;
         // 快递到了
         case "airdrop":
            airdrop(var0);
            break;
         // 海神
         case "sea_god":
            giveSeaGod(var0);
            break;
         // 陨石
         case "meteor":
            castMeteor(var0, var3);
            break;
         // 致盲
         case "blind":
            giveBlindItem(var0);
            break;
         // 结束了？
         case "is_it_over":
            startEndExile(var0, Math.max(1, var3.seconds));
            break;
         // 自动熔炼
         case "auto_smelt":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.auto_smelt").withStyle(ChatFormatting.GOLD));
            break;
         // 任务护盾
         case "task_shield":
            applyTaskShield(var0, Math.max(1, var3.count));
            break;
         // 点石成金
         case "midas_touch":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.midas_info").withStyle(ChatFormatting.GOLD));
            break;
         // 蝙蝠形态
         case "bat_form":
            giveBatItem(var0);
            break;
         // 精神控制
         case "mind_control":
            giveMindItem(var0);
            break;
         // 目标封锁
         case "objective_deny":
            giveDenyItem(var0);
            break;
         // 透视
         case "xray":
            giveXrayItem(var0);
            break;
         // 拾荒者
         case "scavenger":
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.scavenger").withStyle(ChatFormatting.GOLD));
            break;
         // 洗牌
         case "card_shuffle":
            cardShuffle(var0);
            break;
         // 镜像复制
         case "mirror_hex":
            giveMirrorItem(var0);
            break;
         // 图腾批发
         case "totem_bulk":
            giveTotems(var0);
      }
   }

   private static void applyAttribute(ServerPlayer var0, String var1, int var2, HexEffect var3) {
      Holder var4 = attribute(var3.key);
      if (var4 != null) {
         AttributeInstance var5 = var0.getAttribute(var4);
         if (var5 != null) {
            var5.addOrUpdateTransientModifier(new AttributeModifier(modifierId(var1, var2), var3.amount, operation(var3.operation)));
         }
      }
   }

   private static void applyNegativeAttribute(ServerPlayer var0, String var1, int var2, Holder<Attribute> var3, double var4, Operation var6) {
      AttributeInstance var7 = var0.getAttribute(var3);
      if (var7 != null) {
         var7.addOrUpdateTransientModifier(new AttributeModifier(modifierId(var1, var2), var4, var6));
      }
   }

   private static void applyPermanentEffect(ServerPlayer var0, HexEffect var1) {
      Holder var2 = effect(var1.key);
      if (var2 != null) {
         MobEffectInstance var3 = var0.getEffect(var2);
         // 已有同强度以上的永久效果时不重复 addEffect：NeoForge 每次 addEffect 都会触发 MobEffectEvent.Added，
         // 会让 ReBongo 反复检查药水任务，遇到被封印/封锁的药水任务时形成“完成→退回”的死循环消息风暴
         if (var3 == null || !var3.isInfiniteDuration() || var3.getAmplifier() < var1.amplifier) {
            var0.addEffect(new MobEffectInstance(var2, -1, var1.amplifier, true, false, false));
         }
      }
   }

   /**
    * 仅当目标没有该效果、强度更低或剩余时间不足时才补发。
    * NeoForge 每次 addEffect 都会触发 MobEffectEvent.Added（即使效果已存在且只是刷新），
    * 周期性地重复 addEffect 会让 ReBongo 反复检查药水任务，必须避免无意义的重复补发。
    */
   private static void addEffectIfNeeded(
      LivingEntity var0, Holder<MobEffect> var1, int var2, int var3, int var4, boolean var5, boolean var6, boolean var7
   ) {
      MobEffectInstance var8 = var0.getEffect(var1);
      if (var8 == null || var8.getAmplifier() < var3 || !var8.isInfiniteDuration() && var8.getDuration() < var4) {
         var0.addEffect(new MobEffectInstance(var1, var2, var3, var5, var6, var7));
      }
   }

   public static void feastFoodBuff(ServerPlayer var0) {
      if (hasHex(var0, "gluttonous_feast")) {
         Holder var1 = FEAST_BUFFS[ThreadLocalRandom.current().nextInt(FEAST_BUFFS.length)];
         var0.addEffect(new MobEffectInstance(var1, 300, 1, false, true, true));
         growFeastScale(var0);
         var0.sendOverlayMessage(
            Component.translatable("hexbingo.msg.feast_buff", new Object[]{((MobEffect)var1.value()).getDisplayName()}).withStyle(ChatFormatting.GOLD)
         );
      }
   }

   // 饕餮盛宴：吃下的食物越多身体越大（每次 +2%，最多 +50%）
   private static void growFeastScale(ServerPlayer var0) {
      FEAST_SCALE.merge(var0.getUUID(), 1, Integer::sum);
      applyFeastScale(var0);
   }

   private static void applyFeastScale(ServerPlayer var0) {
      Integer var1 = FEAST_SCALE.get(var0.getUUID());
      if (var1 != null && var1 > 0) {
         double var2 = Math.min(0.5, 0.02 * var1);
         var0.getAttribute(Attributes.SCALE)
            .addOrUpdateTransientModifier(new AttributeModifier(modifierId("gluttonous_feast_scale", 0), var2, Operation.ADD_VALUE));
      }
   }

   public static void checkEnchantedItemTasks(ServerPlayer var0) {
      Bingo var1 = Bingo.get(var0.level());
      if (var1.canCompleteTasks(var0)) {
         List<ItemStack> var2 = var1.getElementsOf(TaskTypeItem.INSTANCE).toList();
         if (!var2.isEmpty()) {
            NonNullList<ItemStack> var3 = var0.getInventory().getNonEquipmentItems();

            for (ItemStack var5 : var2) {
               int var6 = 0;

               for (ItemStack var7 : var3) {
                  if (!var7.isEmpty() && !isHexGranted(var7) && matchesItemIgnoringEnchantments(var7, var5)) {
                     var6 += var7.getCount();
                  }
               }

               if (var6 > 0) {
                  ItemStack var8 = var5.copy();
                  var8.setCount(var6);
                  var1.checkCompleted(TaskTypeItem.INSTANCE, var0, var8);
               }
            }
         }
      }
   }

   private static boolean matchesItemIgnoringEnchantments(ItemStack var0, ItemStack var1) {
      if (var0.isEmpty() || var1.isEmpty()) {
         return false;
      } else if (var0.is(Items.ENCHANTED_BOOK) && var1.is(Items.ENCHANTED_BOOK)) {
         // 附魔书任务：任意附魔、任意附加组件都算获得
         return true;
      } else if (ItemStack.isSameItemSameComponents(var0, var1)) {
         return true;
      } else if (var1.has(DataComponents.ENCHANTMENTS) || var1.has(DataComponents.STORED_ENCHANTMENTS)) {
         return false;
      } else {
         ItemStack var2 = var0.copy();
         var2.remove(DataComponents.ENCHANTMENTS);
         var2.remove(DataComponents.STORED_ENCHANTMENTS);
         var2.remove(DataComponents.REPAIR_COST);
         return ItemStack.isSameItemSameComponents(var2, var1);
      }
   }

   public static void feastHunger(ServerPlayer var0) {
      if (hasHex(var0, "gluttonous_feast") && var0.tickCount % 10 == 0) {
         MinecraftServer var1 = var0.level().getServer();
         if (var1 != null) {
            Bingo var2 = Bingo.get(var1.overworld());
            if (var2.running() && var2.getTeam(var0) != null && var2.getSettings().game().invulnerable()) {
               FoodData var3 = var0.getFoodData();
               if (var3.getFoodLevel() >= 20) {
                  var3.setFoodLevel(19);
               }
            }
         }
      }
   }

   public static void reapply(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         HexGameData var2 = HexGameData.get(var1);
         if (var2.mayhem()) {
            for (String var4 : var2.hexes(var0.getUUID())) {
               Hex var5 = HexRegistry.byId(var4);
               if (var5 != null) {
                  List var6 = var5.effects();

                  for (int var7 = 0; var7 < var6.size(); var7++) {
                     HexEffect var8 = (HexEffect)var6.get(var7);
                     switch (var8.type) {
                        case "attribute":
                           applyAttribute(var0, var4, var7, var8);
                           break;
                        case "effect":
                           applyPermanentEffect(var0, var8);
                           break;
                        case "absorption_respawn":
                           applyAbsorption(var0, var8.amount, 6000);
                           break;
                        case "feast_buff":
                           applyFeastScale(var0);
                           break;
                        case "glass_cannon_task":
                           applyNegativeAttribute(var0, var4, var7, Attributes.MAX_HEALTH, -var8.percent, Operation.ADD_MULTIPLIED_BASE);
                           break;
                        case "no_armor_task_xp":
                           applyNegativeAttribute(var0, var4, var7, Attributes.ARMOR, -var8.amount, Operation.ADD_VALUE);
                           break;
                        // 孤勇者已禁用
                        // case "play_song_buff":
                        //    ensureSongBuff(var0);
                        //    break;
                        case "elytra_flight":
                           ensureFlightRocket(var0);
                           break;
                        case "demon_pact":
                           applyDemonPactState(var0, var4, var7);
                     }
                  }
               }
            }
         }
      }
   }

   public static void clearAll(ServerPlayer var0) {
      clearAll(var0, null);
   }

   /**
    * keepHexes 不为 null 时表示「梭哈赌输后仍保留的海克斯」：
    * 这些海克斯对应的持久状态（龙、灵魂出窍、任务护盾、终极刷新次数、饕餮体型等）需要保留，不能被 clearAll 清掉。
    */
   public static void clearAll(ServerPlayer var0, Collection<String> keepHexes) {
      boolean keepFeast = keepHexes != null && keepHexes.contains("gluttonous_feast");
      boolean keepLouis = keepHexes != null && keepHexes.contains("louis_xvi");
      boolean keepUltimate = keepHexes != null && keepHexes.contains("ultimate_refresh");
      boolean keepTaskShield = keepHexes != null && keepHexes.contains("task_shield");
      boolean keepDragon = keepHexes != null && keepHexes.contains("dragon_rider");
      boolean keepSoulOut = keepHexes != null && keepHexes.contains("soul_out");
      boolean keepAllMine = keepHexes != null && keepHexes.contains(HexRegistry.ALL_MINE);
      boolean keepDemonPact = keepHexes != null && keepHexes.contains("demon_pact");
      // 海克斯被换走/重抽/对局重置时，回收该海克斯发放的技能物品
      removeGrantedItems(var0);
      restoreFae(var0);
      if (!keepFeast) {
         FEAST_SCALE.remove(var0.getUUID());
      }

      restorePumpkin(var0);
      if (!keepSoulOut) {
         endSoulOut(var0);
      }
      FAE_COOLDOWN.remove(var0.getUUID());
      HOOK_COOLDOWN.remove(var0.getUUID());
      DASH_COOLDOWN.remove(var0.getUUID());
      DASHING.remove(var0.getUUID());
      if (BOOMERANGS.containsKey(var0.getUUID())) {
         BOOMERANGS.remove(var0.getUUID()).entity.discard();
      }
      HexEffects.PortableFurnace var8 = PORTABLE_FURNACES.remove(var0.getUUID());
      if (var8 != null) {
         MinecraftServer var9 = var0.level().getServer();
         if (var9 != null) {
            HexGameData.get(var9).setPortableFurnace(var0.getUUID(), var8.save());
         }
      }
      BOOSTED_FURNACES.remove(var0.getUUID());
      JAM_COOLDOWN.remove(var0.getUUID());
      CORRUPT_COOLDOWN.remove(var0.getUUID());
      EYE_MARK.remove(var0.getUUID());
      VOYAGE_ACTIVE.remove(var0.getUUID());
      clearLockedSlotMarkers(var0);
      HOMEGUARD.remove(var0.getUUID());
      SONG_BUFFS.remove(var0.getUUID());
      NETHER_SENT.remove(var0.getUUID());
      NETHER_ESCAPED.remove(var0.getUUID());
      NETHER_ORIGIN.remove(var0.getUUID());
      NETHER_DIED.remove(var0.getUUID());
      NETHER_DEATH_POS.remove(var0.getUUID());
      SHIELD_READY.remove(var0.getUUID());
      BP_JAM_PLAYER.remove(var0.getUUID());
      var0.removeTag(BLACK_MARKET_USED_TAG);
      DICE_NEXT.remove(var0.getUUID());
      if (!keepLouis) {
         LOUIS_PENDING.remove(var0.getUUID());
      }

      MIRROR_USED.remove(var0.getUUID());
      BLANK_USED.remove(var0.getUUID());
      restoreTransform(var0);
      TamableAnimal var13 = PETS.remove(var0.getUUID());
      if (var13 != null) {
         var13.discard();
      }

      PET_TIMER.remove(var0.getUUID());
      PET_DISMISSED.remove(var0.getUUID());
      discardSummonedPets(var0);
      if (!keepDragon) {
         Phantom var14 = DRAGON_PETS.remove(var0.getUUID());
         if (var14 != null) {
            if (var0.getVehicle() == var14) {
               var0.stopRiding();
            }

            var14.discard();
         }

         DRAGON_GROWTH.remove(var0.getUUID());
         ItemStack var15 = DRAGON_SADDLE.remove(var0.getUUID());
         if (var15 != null && !var15.isEmpty()) {
            var0.addItem(var15);
         }

         if (!var0.hasDisconnected()) {
            clearDragonGrowth(var0);
         }

         cancelIncubation(var0.getUUID(), false);
      }

      DRAGON_ANGLES.remove(var0.getUUID());
      DRAGON_SOUND_TIMER.remove(var0.getUUID());
      DRAGON_VELOCITY.remove(var0.getUUID());
      DRAGON_INPUT.remove(var0.getUUID());
      endBatForm(var0, false);
      endSwordFly(var0, false);
      endEndExile(var0, false);
      clearXrayMarkers(var0);
      BLIND_COOLDOWN.remove(var0.getUUID());
      MIDAS_COOLDOWN.remove(var0.getUUID());
      MIND_COOLDOWN.remove(var0.getUUID());
      DENY_COOLDOWN.remove(var0.getUUID());
      XRAY_UNTIL.remove(var0.getUUID());
      XRAY_COOLDOWN.remove(var0.getUUID());
      MIND_CONTROL.remove(var0.getUUID());
      MIND_CONTROL.entrySet().removeIf(var1 -> var1.getValue().target.equals(var0.getUUID()));
      // 补齐一次性标记与冷却的清理，避免重抽海克斯/对局重置后跨局残留
      RTP_COOLDOWN.remove(var0.getUUID());
      UNTOUCHABLE_COOLDOWN.remove(var0.getUUID());
      CHAOS_MIND_COOLDOWN.remove(var0.getUUID());
      SPIDER_CLIMB_OFF.remove(var0.getUUID());
      MAGNET_OFF.remove(var0.getUUID());
      DICE_PENDING.remove(var0.getUUID());
      BANISH_COOLDOWN.remove(var0.getUUID());
      THE_WORLD_COOLDOWN.remove(var0.getUUID());
      if (BANISHED.containsKey(var0.getUUID())) {
         returnFromBanish(var0, BANISHED.remove(var0.getUUID()));
      }
      KILL_STACKS.remove(var0.getUUID());
      if (BEACONS.containsKey(var0.getUUID())) {
         clearBeaconFor(var0);
      }
      VOYAGE_LOCK_MASK.remove(var0.getUUID());
      VOYAGE_START_Y.remove(var0.getUUID());
      SEAL_USED.remove(var0.getUUID());

      // 终极刷新：清掉尚未使用的刷新次数，避免海克斯被换掉后仍显示可刷新
      MinecraftServer var17 = var0.level().getServer();
      if (var17 != null) {
         HexGameData var30 = HexGameData.get(var17);
         if (!keepDemonPact) {
            int varDemonParts = var30.demonPactParts(var0.getUUID());
            if (varDemonParts != 0) {
               if ((varDemonParts & HexDemonPactStatePayload.PART_EYE) != 0) {
                  var0.removeEffect(MobEffects.NAUSEA);
                  var0.removeEffect(MobEffects.BLINDNESS);
               }

               var30.clearDemonPact(var0.getUUID());
            }
         }

         if (!keepUltimate) {
            var30.clearRefreshCharges(var0.getUUID());
         }

         if (!keepAllMine) {
            var30.clearAllMineUsed(var0.getUUID());
         }

         var30.clearSpyUsed(var0.getUUID());
      }

      // 任务护盾：本队已无人持有该海克斯时释放锁定任务，避免换掉海克斯后任务永久锁死
      Team var16 = team(var0);
      if (var16 != null) {
         boolean var18 = keepTaskShield;
         if (!var18 && var17 != null) {
            for (UUID var19 : var16.getPlayers()) {
               if (!var19.equals(var0.getUUID())) {
                  ServerPlayer var20 = var17.getPlayerList().getPlayer(var19);
                  if (var20 != null && hasHex(var20, "task_shield")) {
                     var18 = true;
                     break;
                  }
               }
            }
         }

         if (!var18) {
            TASK_SHIELDS.remove(var16.color.getName());
         }
      }

      for (Holder var4 : ALL_ATTRIBUTES) {
         AttributeInstance var5 = var0.getAttribute(var4);
         if (var5 != null) {
            for (AttributeModifier var7 : new ArrayList<AttributeModifier>(var5.getModifiers())) {
               if (var7.id().getNamespace().equals("hexbingo")) {
                  var5.removeModifier(var7.id());
               }
            }
         }
      }

      for (Holder var11 : ALL_EFFECTS) {
         if (var11 != MobEffects.NIGHT_VISION) {
            MobEffectInstance var12 = var0.getEffect(var11);
            if (var12 != null && var12.isInfiniteDuration()) {
               var0.removeEffect(var11);
            }
         }
      }

      // 饕餮盛宴：属性修饰符已被上面统一清掉，保留海克斯时按原层数补回体型加成
      if (keepFeast) {
         applyFeastScale(var0);
      }
   }

   public static void tick(MinecraftServer var0) {
      long var1 = System.currentTimeMillis();
      TEMP_DAMAGE.entrySet().removeIf(var2 -> var2.getValue().until() < var1);
      TEMP_LIFESTEAL.entrySet().removeIf(var2 -> var2.getValue().until() < var1);
      // 夺金：已移除，冷却清理同步注释
      // GOLD_RUSH.entrySet().removeIf(var2 -> var2.getValue() < var1);
      tickTheWorld(var0);
      tickHexBees(var0);
      tickServerGirl(var0);
      tickEndExile(var0);
      if (DAY_NIGHT_UNTIL > 0L && var1 >= DAY_NIGHT_UNTIL) {
         DAY_NIGHT_UNTIL = 0L;
         Registry<WorldClock> var21 = var0.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK);
         var0.clockManager().setPaused(var21.getOrThrow(WorldClocks.OVERWORLD), false);
      }

      Iterator<Map.Entry<UUID, HexEffects.BanishState>> var22 = BANISHED.entrySet().iterator();

      while (var22.hasNext()) {
         Map.Entry<UUID, HexEffects.BanishState> var23 = var22.next();
         HexEffects.BanishState var24 = var23.getValue();
         if (var1 >= var24.until) {
            ServerPlayer var25 = var0.getPlayerList().getPlayer(var23.getKey());
            if (var25 == null) {
               // 玩家离线：保留放逐记录，重登后由下一 tick 送回原位，避免永久留在下界
               continue;
            }

            ServerLevel var26 = var0.getLevel(var24.dimension);
            if (var26 != null) {
               var25.teleportTo(var26, var24.x, var24.y, var24.z, Set.of(), var24.yaw, var24.pitch, false);
               var25.resetFallDistance();
               var25.setRemainingFireTicks(0);
            }

            var25.sendSystemMessage(Component.translatable("hexbingo.msg.banish_return").withStyle(ChatFormatting.GREEN));
            var22.remove();
         }
      }

      Bingo var3 = Bingo.get(var0.overworld());

      for (ServerPlayer var5 : var0.getPlayerList().getPlayers()) {
         UUID var20 = var5.getUUID();
         if (NETHER_SENT.contains(var20) && !NETHER_ESCAPED.contains(var20) && !isNetherOrEnd(var5.level())) {
            NETHER_ESCAPED.add(var20);
            NETHER_ORIGIN.remove(var20);
            NETHER_DIED.remove(var20);
            NETHER_DEATH_POS.remove(var20);
            var5.sendSystemMessage(Component.translatable("hexbingo.msg.nether_return").withStyle(ChatFormatting.GREEN));
         }

         List<Hex> var6 = hexes(var5);
         tickXray(var5);
         boolean var7 = false;
         if (var6.isEmpty()) {
            clearLockedSlotMarkers(var5);
         } else {
            Team var8 = var3.getTeam(var5);
            int var9 = var8 == null ? 0 : var8.completion().count();

            for (Hex var11 : var6) {
               List var12 = var11.effects();

               for (int var13 = 0; var13 < var12.size(); var13++) {
                  HexEffect var14 = (HexEffect)var12.get(var13);
                  switch (var14.type) {
                     // 常量药水效果：每 tick 补发，防止被覆盖或移除
                     case "effect":
                        applyPermanentEffect(var5, var14);
                        break;
                     // 持续回血（每 5 秒）
                     // 注意：tick() 由 20 tick 采样驱动，玩家 tickCount 每次采样固定 +20，
                     // 必须用 /20 换算成“采样次数”，否则 tickCount % N 只对登录刻恰好对齐的玩家成立
                     case "regen":
                        if (var5.tickCount / 20 % 5 == 0) {
                           var5.heal((float)var14.amount);
                        }
                        break;
                     // 永不饥饿：饥饿度始终补满
                     case "no_hunger":
                        FoodData var17 = var5.getFoodData();
                        var17.setFoodLevel(20);
                        var17.setSaturation(20.0F);
                        break;
                     // 饕餮盛宴：锁饱食度到 6，靠进食触发回血
                     case "feast_buff":
                        FoodData var19 = var5.getFoodData();
                        if (var19.getFoodLevel() > 6 && !(var3.running() && var3.getTeam(var5) != null && var3.getSettings().game().invulnerable())) {
                           var19.setFoodLevel(6);
                           var19.setSaturation(0.0F);
                        }
                        break;
                     // 净化解：定期移除负面状态
                     case "cleanse":
                        if (var5.tickCount / 20 % 5 == 0) {
                           cleanse(var5);
                        }
                        break;
                     // 光环：给范围内自身与队友上药水
                     case "aura":
                        if (var5.tickCount / 20 % 2 == 0) {
                           aura(var5, var8, var14);
                        }
                        break;
                     // 敌方高亮：玩家与怪物发光
                     case "glow_enemies":
                     case "enemy_scout":
                        if (var5.tickCount / 20 % 2 == 0) {
                           glowEnemies(var5, var8, var14);
                        }
                        break;
                     // 随团队完成数成长的属性
                     case "scaling_attribute":
                        updateScalingAttribute(var5, var11.id(), var13, var14, var9);
                        break;
                     // 随附近队友数成长的属性
                     case "team_count_attr":
                        updateTeamCountAttribute(var5, var11.id(), var13, var14, var8);
                        break;
                     // 手持任务物品时提速
                     case "holding_item_speed":
                        updateHoldingItemSpeed(var5, var11.id(), var13, var14, var3, var8);
                        break;
                     // 定期补给雪球
                     case "snowball_supply":
                        int var18 = Math.max(1, var14.interval);
                        if (var5.tickCount / 20 % var18 == 0) {
                           var5.addItem(new ItemStack(Items.SNOWBALL));
                        }
                        break;
                     // 超强大脑：倒计时结束还原背包
                     case "inventory_transform":
                        tickInventoryTransform(var5);
                        break;
                     // 仆从大师：维持宠物并定期补给
                     case "pet_companion":
                        tickPet(var5, var14);
                        break;
                     // 尊我为王：靠近信标发放奖励
                     case "beacon_target":
                        tickBeacon(var5);
                        break;
                     // 精怪魔法 / 未知类型：无每 tick 逻辑
                     case "fae_magic":
                     default:
                        break;
                     // 孤勇者已禁用（音频移除）
                     // case "play_song_buff":
                     //    ensureSongBuff(var5);
                     //    break;
                     // 中国人会飞：补充飞行烟花
                     case "elytra_flight":
                        ensureFlightRocket(var5);
                        break;
                     // 玻璃大炮：维持锁定槽标记
                     case "locked_slots":
                        var7 = true;
                        enforceLockedSlots(var5, var14);
                        break;
                     // 星际航行：落地结算
                     case "star_voyage":
                        tickVoyage(var5);
                        break;
                     // 和朋友一起：附近队友加成
                     case "friend_aura":
                        updateFriendAura(var5, var11.id(), var13, var14);
                        break;
                     // 步步生花：脚下生成花朵
                     case "flowers_walk":
                        tickFlowersWalk(var5);
                        break;
                     // 黑石行者：已改为 serverTick 每 tick 驱动（tickBlackstoneWalkers），此处不重复执行
                     case "blackstone_walker":
                        break;
                     // 兼容灾厄：每 30 秒不祥之兆 +1 级（最高 III）
                     case "bad_omen":
                        if (var5.tickCount / 20 % 30 == 0) {
                           tickBadOmen(var5);
                        }
                        break;
                     // 临门一脚：只差 1 格成线时全队获得急迫 II 与速度 I
                     case "near_line":
                        if (var5.tickCount / 20 % 2 == 0 && var8 != null && isNearLine(var8, var3.tasks().size())) {
                           addEffectIfNeeded(var5, MobEffects.HASTE, 100, 1, 20, false, false, true);
                           addEffectIfNeeded(var5, MobEffects.SPEED, 100, 0, 20, false, false, true);
                        }
                        break;
                  }
               }
            }

            if (!var7) {
               clearLockedSlotMarkers(var5);
            }
         }
      }

      tickBoomerangs(var0);
   }

   private static void updateScalingAttribute(ServerPlayer var0, String var1, int var2, HexEffect var3, int var4) {
      Holder var5 = attribute(var3.key);
      if (var5 != null) {
         AttributeInstance var6 = var0.getAttribute(var5);
         if (var6 != null) {
            double var7 = Math.min(var3.cap <= 0.0 ? Double.MAX_VALUE : var3.cap, var3.perTask * var4);
            if (var7 <= 0.0) {
               var6.removeModifier(modifierId(var1, var2));
            } else {
               var6.addOrUpdateTransientModifier(new AttributeModifier(modifierId(var1, var2), var7, operation(var3.operation)));
            }
         }
      }
   }

   private static void updateTeamCountAttribute(ServerPlayer var0, String var1, int var2, HexEffect var3, Team var4) {
      Holder var5 = attribute(var3.key);
      if (var5 != null && var4 != null) {
         AttributeInstance var6 = var0.getAttribute(var5);
         if (var6 != null) {
            double var7 = var3.radius > 0.0 ? var3.radius : 16.0;
            double var9 = var7 * var7;
            int var11 = 0;
            if (var0.level() instanceof ServerLevel var12) {
               for (ServerPlayer var14 : var12.players()) {
                  if (var14 != var0 && var4.hasPlayer(var14) && var14.distanceToSqr(var0) <= var9) {
                     var11++;
                  }
               }
            }

            double var15 = Math.min(var3.cap <= 0.0 ? Double.MAX_VALUE : var3.cap, var3.amount * var11);
            if (var15 <= 0.0) {
               var6.removeModifier(modifierId(var1, var2));
            } else {
               var6.addOrUpdateTransientModifier(new AttributeModifier(modifierId(var1, var2), var15, operation(var3.operation)));
            }
         }
      }
   }

   private static void updateHoldingItemSpeed(ServerPlayer var0, String var1, int var2, HexEffect var3, Bingo var4, Team var5) {
      AttributeInstance var6 = var0.getAttribute(Attributes.MOVEMENT_SPEED);
      if (var6 != null && var5 != null) {
         boolean var7 = false;

         for (int var9 : incompleteTasks(var4, var5)) {
            Task var10 = var4.task(var9);
            if (var10.getType() == TaskTypeItem.INSTANCE) {
               ItemStack var11 = itemTaskStack(var10);
               if (var11 != null && holdsItem(var0, var11.getItem())) {
                  var7 = true;
                  break;
               }
            }
         }

         if (var7) {
            var6.addOrUpdateTransientModifier(new AttributeModifier(modifierId(var1, var2), var3.percent, Operation.ADD_MULTIPLIED_BASE));
         } else {
            var6.removeModifier(modifierId(var1, var2));
         }
      }
   }

   private static boolean holdsItem(ServerPlayer var0, Item var1) {
      for (ItemStack var3 : var0.getInventory().getNonEquipmentItems()) {
         if (!var3.isEmpty() && var3.getItem() == var1) {
            return true;
         }
      }

      return false;
   }

   private static void cleanse(ServerPlayer var0) {
      Holder[] var1 = new Holder[]{
         MobEffects.SLOWNESS,
         MobEffects.MINING_FATIGUE,
         MobEffects.WEAKNESS,
         MobEffects.POISON,
         MobEffects.WITHER,
         MobEffects.BLINDNESS,
         MobEffects.NAUSEA,
         MobEffects.HUNGER,
         MobEffects.LEVITATION,
         MobEffects.DARKNESS,
         MobEffects.UNLUCK
      };

      for (Holder var5 : var1) {
         var0.removeEffect(var5);
      }
   }

   private static void aura(ServerPlayer var0, Team var1, HexEffect var2) {
      Holder var3 = effect(var2.key);
      if (var3 != null) {
         double var4 = var2.radius > 0.0 ? var2.radius : 12.0;
         double var6 = var4 * var4;
         if (var0.level() instanceof ServerLevel var8) {
            for (ServerPlayer var10 : var8.players()) {
               if (!(var10.distanceToSqr(var0) > var6) && (var10 == var0 || var1 != null && var1.hasPlayer(var10))) {
                  addEffectIfNeeded(var10, var3, 80, var2.amplifier, 20, true, false, false);
               }
            }
         }
      }
   }

   private static void glowEnemies(ServerPlayer var0, Team var1, HexEffect var2) {
      double var3 = var2.radius > 0.0 ? var2.radius : 20.0;
      double var5 = var3 * var3;
      // 持续时间取配置的 seconds（默认 4 秒），保证在 2 秒一次的刷新间隔内不断档
      int var11 = var2.seconds > 0 ? var2.seconds * 20 : 80;
      if (var0.level() instanceof ServerLevel var7) {
         for (ServerPlayer var9 : var7.players()) {
            if (var9 != var0 && !(var9.distanceToSqr(var0) > var5) && (var1 == null || !var1.hasPlayer(var9))) {
               addEffectIfNeeded(var9, MobEffects.GLOWING, var11, 0, 20, false, false, false);
            }
         }

         for (Entity var13 : var7.getEntities(var0, var0.getBoundingBox().inflate(var3))) {
            if (var13 instanceof Monster var10 && var10.isAlive()) {
               addEffectIfNeeded(var10, MobEffects.GLOWING, var11, 0, 20, false, false, false);
            }
         }
      }
   }

   public static void onTask(BingoTaskEvent var0) {
      ServerPlayer var1 = var0.getPlayer();
      MinecraftServer var2 = var1.level().getServer();
      if (var2 != null) {
         HexGameData var3 = HexGameData.get(var2);
         if (var3.mayhem()) {
            Bingo var4 = var0.getBingo();
            Team var5 = var4.getTeam(var1);
            if (var5 != null) {
               int var6 = var4.tasks().indexOf(var0.getTask());
               markAdvanceGenuine(var5, var6);
               int var7 = var5.completion().count();
               List<ServerPlayer> var8 = onlineTeamPlayers(var2, var5);
               ThreadLocalRandom var9 = ThreadLocalRandom.current();

               for (Hex var11 : hexes(var1)) {
                  for (HexEffect var13 : var11.effects()) {
                     switch (var13.type) {
                        // 连锁完成：概率自动完成相邻格子
                        case "task_chain":
                           double var16 = var13.chance + var13.perTask * var7;
                           if (var13.cap > 0.0) {
                              var16 = Math.min(var13.cap, var16);
                           }

                           if (var9.nextDouble() < var16) {
                              for (int var31 = 0; var31 < Math.max(1, (int)var13.amount); var31++) {
                                 int var35 = randomAdjacent(var4, var5, var6);
                                 if (var35 >= 0) {
                                    completeTask(var2, var4, var5, var35);
                                 }
                              }
                           }
                           break;
                        // 每完成 N 格，锁定敌方若干格
                        case "task_lock_enemy":
                           if (var13.tasks > 0 && var7 % var13.tasks == 0) {
                              lockEnemyTasks(var4, var5, Math.max(1, (int)var13.amount));
                           }
                           break;
                        // 每完成 N 格，揭示己方若干隐藏格
                        case "task_reveal":
                           if (var13.tasks > 0 && var7 % var13.tasks == 0) {
                              revealTasks(var2, var4, var5, Math.max(1, (int)var13.amount));
                           }
                           break;
                        // 复制/返还任务物品
                        case "item_copy":
                        case "item_back":
                           if (var9.nextDouble() < (var13.chance <= 0.0 ? 1.0 : var13.chance)) {
                              ItemStack var30 = itemTaskStack(var0.getTask());
                              if (var30 != null) {
                                 var1.addItem(var30.copy());
                              }
                           }
                           break;
                        // 每完成 N 格发放补给
                        case "task_supply":
                           if (var13.tasks > 0 && var7 % var13.tasks == 0) {
                              grantReward(var2, var5, var1, var13);
                           }
                           break;
                        // 每完成 N 格增加团队传送次数
                        case "task_teleport":
                           if (var13.tasks > 0 && var7 % var13.tasks == 0) {
                              var5.teleportsLeft(var5.teleportsLeft() + Math.max(1, (int)var13.amount));
                           }
                           break;
                        // 完成指定类型任务时给经验
                        case "task_type_xp":
                           if (!var13.key.isEmpty() && var13.key.equals(var0.getTask().getType().id())) {
                              var1.giveExperiencePoints(Math.max(1, (int)var13.amount));
                           }
                           break;
                        // 完成任意任务时给经验
                        case "task_any_xp":
                           var1.giveExperiencePoints(Math.max(1, (int)var13.amount));
                           break;
                        // 完成后上短暂正面药水
                        case "task_power":
                           applyTimedEffect(var1, var13);
                           break;
                        // 完成后自身加速
                        case "task_speed_self":
                           applySpeed(var1, var13.seconds, var13.amplifier);
                           break;
                        // 完成后自身回血
                        case "task_heal_self":
                           var1.heal((float)var13.amount);
                           break;
                        // 完成后自身套盾
                        case "task_shield_self":
                           applyAbsorption(var1, var13.amount, 600);
                           break;
                        // 完成中心格额外奖励
                        case "center_bonus":
                           if (var6 == 12) {
                              grantReward(var2, var5, var1, var13);
                           }
                           break;
                        // 全队回血
                        case "team_heal":
                           for (ServerPlayer var34 : var8) {
                              var34.heal((float)var13.amount);
                           }
                           break;
                        // 全队套盾
                        case "team_shield":
                           for (ServerPlayer var33 : var8) {
                              applyAbsorption(var33, var13.amount, 600);
                           }
                           break;
                        // 全队加速
                        case "team_speed":
                           for (ServerPlayer var32 : var8) {
                              applySpeed(var32, var13.seconds, var13.amplifier);
                           }
                           break;
                        // 全队经验
                        case "team_xp":
                           for (ServerPlayer var19 : var8) {
                              var19.giveExperiencePoints(Math.max(1, (int)var13.amount));
                           }
                           break;
                        // 全队侦察敌人
                        case "team_scout":
                           scoutEnemies(var1, var5, var13);
                           break;
                        // 完成任务后短时间吸血
                        case "task_lifesteal":
                           TEMP_LIFESTEAL.put(var1.getUUID(), new HexEffects.Temp((float)var13.percent, System.currentTimeMillis() + var13.seconds * 1000L));
                           break;
                        // 完成任务后短时间增伤
                        case "task_damage_boost":
                           TEMP_DAMAGE.put(var1.getUUID(), new HexEffects.Temp((float)var13.percent, System.currentTimeMillis() + var13.seconds * 1000L));
                           break;
                        // 低血量时完成任务回血
                        case "low_health_task_heal":
                           if (var1.getHealth() < var1.getMaxHealth() * (var13.percent > 0.0 ? var13.percent : 0.4)) {
                              var1.heal((float)var13.amount);
                           }
                           break;
                        // 无护甲完成任务给经验补偿
                        case "no_armor_task_xp":
                           var1.giveExperiencePoints(Math.max(1, var13.count));
                           break;
                        // 玻璃大炮完成任务给短时增伤
                        case "glass_cannon_task":
                           TEMP_DAMAGE.put(var1.getUUID(), new HexEffects.Temp((float)var13.amount, System.currentTimeMillis() + var13.seconds * 1000L));
                     }
                  }
               }

               for (ServerPlayer var21 : var8) {
                  if (var21 != var1) {
                     for (Hex var23 : hexes(var21)) {
                        for (HexEffect var25 : var23.effects()) {
                           if (var25.type.equals("team_rally")) {
                              Holder var26 = effect(var25.key);
                              if (var26 != null) {
                                 var21.addEffect(new MobEffectInstance(var26, var25.seconds * 20, var25.amplifier, true, false, false));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void applyTimedEffect(ServerPlayer var0, HexEffect var1) {
      Holder var2 = effect(var1.key);
      if (var2 != null && var1.seconds > 0) {
         var0.addEffect(new MobEffectInstance(var2, var1.seconds * 20, var1.amplifier, true, false, false));
      }
   }

   private static void applySpeed(ServerPlayer var0, int var1, int var2) {
      if (var1 <= 0) {
         var1 = 5;
      }

      var0.addEffect(new MobEffectInstance(MobEffects.SPEED, var1 * 20, var2, true, false, false));
   }

   private static void scoutEnemies(ServerPlayer var0, Team var1, HexEffect var2) {
      double var3 = var2.radius > 0.0 ? var2.radius : 24.0;
      double var5 = var3 * var3;
      if (var0.level() instanceof ServerLevel var7) {
         int var11 = var2.seconds > 0 ? var2.seconds : 8;

         for (ServerPlayer var10 : var7.players()) {
            if (var10 != var0 && !(var10.distanceToSqr(var0) > var5) && (var1 == null || !var1.hasPlayer(var10))) {
               var10.addEffect(new MobEffectInstance(MobEffects.GLOWING, var11 * 20, 0, false, false, false));
            }
         }
      }
   }

   private static void rerollTasks(ServerPlayer var0, String var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null) {
         Bingo var3 = Bingo.get(var2.overworld());
         if (var3.running()) {
            ArrayList<Task> var4 = new ArrayList<>(var3.tasks());
            int var5 = var4.size();
            if (var5 != 0) {
               ArrayList<Task> var6 = new ArrayList<>();

               for (GameTasks var8 : GameTasks.gameTasks().values()) {
                  var8.getBingoTasks().ifLeft(var6::addAll);
               }

               LinkedHashMap<String, Task> var16 = new LinkedHashMap<>();

               for (Task var9 : var6) {
                  if (var9 != null && var9 != Task.EMPTY) {
                     var16.putIfAbsent(var9.contentName(var2).getString(), var9);
                  }
               }

               for (Task var20 : var4) {
                  var16.remove(var20.contentName(var2).getString());
               }

               if (!var16.isEmpty()) {
                  ArrayList<Task> var19 = new ArrayList<>(var16.values());
                  ThreadLocalRandom var21 = ThreadLocalRandom.current();
                  boolean[] var10 = new boolean[var5];

                  for (Team var12 : var3.getTeams()) {
                     for (int var13 = 0; var13 < var5; var13++) {
                        if (var12.completed(var13)) {
                           var10[var13] = true;
                        }
                     }
                  }

                  ArrayList<Component> var22 = new ArrayList<>();
                  if ("all_incomplete".equals(var1)) {
                     for (int var24 = 0; var24 < var5; var24++) {
                        if (!var10[var24] && !var19.isEmpty() && !taskShieldedByAnyTeam(var3, (Task)var4.get(var24))) {
                           Task var28 = (Task)var4.get(var24);
                           Task var30 = (Task)var19.remove(var21.nextInt(var19.size()));
                           var4.set(var24, var30);
                           var22.add(taskChangeMessage(var2, var28, var30));
                        }
                     }

                     if (var22.isEmpty()) {
                        return;
                     }

                     var3.setTasks(var4);
                     var3.markDirty(true);
                     var3.checkWin();
                     var0.sendSystemMessage(
                        Component.translatable("hexbingo.msg.flip_tasks", new Object[]{var22.size()}).withStyle(ChatFormatting.LIGHT_PURPLE)
                     );
                  } else {
                     ArrayList<Integer> var23 = new ArrayList<>();

                     for (int var26 = 0; var26 < var5; var26++) {
                        if (!var10[var26] && !taskShieldedByAnyTeam(var3, (Task)var4.get(var26))) {
                           var23.add(var26);
                        }
                     }

                     if (var23.isEmpty()) {
                        return;
                     }

                     int var27 = (Integer)var23.get(var21.nextInt(var23.size()));
                     Task var14 = (Task)var4.get(var27);
                     Task var15 = (Task)var19.get(var21.nextInt(var19.size()));
                     var4.set(var27, var15);
                     var3.setTasks(var4);
                     var3.markDirty(true);
                     var3.checkWin();
                     var22.add(taskChangeMessage(var2, var14, var15));
                  }

                  for (Component var29 : var22) {
                     var0.sendSystemMessage(var29);
                  }
               }
            }
         }
      }
   }

   private static Component taskChangeMessage(MinecraftServer var0, Task var1, Task var2) {
      return Component.translatable("hexbingo.msg.flip_task_changed", new Object[]{var1.contentName(var0), var2.contentName(var0)})
         .withStyle(ChatFormatting.GRAY);
   }

   private static int completeRandomTasks(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      int var7 = -1;
      if (var2 != null) {
         Bingo var3 = Bingo.get(var2.overworld());
         Team var4 = var3.getTeam(var0);
         if (var4 != null) {
            for (int var5 = 0; var5 < var1; var5++) {
               int var6 = randomIncomplete(var3, var4);
               if (var6 < 0) {
                  return var7;
               }

               completeTask(var2, var3, var4, var6);
               var7 = var6;
            }
         }
      }

      return var7;
   }

   private static int randomAdjacent(Bingo var0, Team var1, int var2) {
      if (var2 >= 0 && var0.tasks().size() == 25) {
         ArrayList<Integer> var3 = new ArrayList<>(4);
         int var4 = var2 / 5;
         int var5 = var2 % 5;
         if (var4 > 0) {
            var3.add(var2 - 5);
         }

         if (var4 < 4) {
            var3.add(var2 + 5);
         }

         if (var5 > 0) {
            var3.add(var2 - 1);
         }

         if (var5 < 4) {
            var3.add(var2 + 1);
         }

         var3.removeIf(var1x -> var1.completed(var1x) || var1.locked(var1x));
         return var3.isEmpty() ? randomIncomplete(var0, var1) : (Integer)var3.get(ThreadLocalRandom.current().nextInt(var3.size()));
      } else {
         return randomIncomplete(var0, var1);
      }
   }

   private static int randomIncomplete(Bingo var0, Team var1) {
      List var2 = incompleteTasks(var0, var1);
      return var2.isEmpty() ? -1 : (Integer)var2.get(ThreadLocalRandom.current().nextInt(var2.size()));
   }

   private static List<Integer> incompleteTasks(Bingo var0, Team var1) {
      ArrayList var2 = new ArrayList();
      int var3 = var0.tasks().size();

      for (int var4 = 0; var4 < var3; var4++) {
         if (!var1.completed(var4) && !var1.locked(var4)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   private static void completeTask(MinecraftServer var0, Bingo var1, Team var2, int var3) {
      if (var3 >= 0 && var3 < var1.tasks().size() && !var2.completed(var3) && !var2.locked(var3) && !isSealed(var0, var3)) {
         var2.complete(var3);
         var1.checkWin();
      }
   }

   private static void lockEnemyTasks(Bingo var0, Team var1, int var2) {
      for (Team var4 : var0.getTeams()) {
         if (var4 != var1 && !var4.getPlayers().isEmpty()) {
            for (int var5 = 0; var5 < var2; var5++) {
               ArrayList var6 = new ArrayList();

               for (int var7 = 0; var7 < var0.tasks().size(); var7++) {
                  if (!var4.completed(var7) && !var4.locked(var7)) {
                     var6.add(var7);
                  }
               }

               if (var6.isEmpty()) {
                  break;
               }

               var4.lock((Integer)var6.get(ThreadLocalRandom.current().nextInt(var6.size())));
            }
         }
      }
   }

   private static void revealTasks(MinecraftServer var0, Bingo var1, Team var2, int var3) {
      List var4 = incompleteTasks(var1, var2);
      if (!var4.isEmpty()) {
         MutableComponent var5 = Component.literal("[海克斯] 未完成任务: ");

         for (int var6 = 0; var6 < var3 && !var4.isEmpty(); var6++) {
            int var7 = (Integer)var4.remove(ThreadLocalRandom.current().nextInt(var4.size()));
            if (var6 > 0) {
               var5.append(Component.literal("、"));
            }

            var5.append(var1.task(var7).contentName(var0));
         }

         for (ServerPlayer var9 : onlineTeamPlayers(var0, var2)) {
            var9.sendSystemMessage(var5);
         }
      }
   }

   private static void grantReward(MinecraftServer var0, Team var1, ServerPlayer var2, HexEffect var3) {
      switch (var3.reward) {
         case "item":
            Item var6 = item(var3.key);
            if (var6 != null) {
               int var10 = var3.count > 0 ? var3.count : Math.max(1, (int)var3.amount);
               giveTeamItem(var1, var2, var6, var10);
            }
            break;
         case "xp":
            int var7 = Math.max(1, (int)(var3.amount > 0.0 ? var3.amount : var3.count));

            for (ServerPlayer var12 : onlineTeamPlayers(var0, var1)) {
               var12.giveExperiencePoints(var7);
            }
            break;
         case "teleport":
            var1.teleportsLeft(var1.teleportsLeft() + Math.max(1, (int)var3.amount));
            break;
         case "shield":
            for (ServerPlayer var9 : onlineTeamPlayers(var0, var1)) {
               applyAbsorption(var9, var3.amount > 0.0 ? var3.amount : var3.count, 600);
            }
      }
   }

   private static void giveTeamItem(Team var0, ServerPlayer var1, Item var2, int var3) {
      ItemStack var4 = new ItemStack(var2, var3);
      TeamBackpack var5 = var0.getBackPack();

      for (int var6 = 0; var6 < var5.getSlots(); var6++) {
         if (var5.getStackInSlot(var6).isEmpty()) {
            var5.setStackInSlot(var6, var4);
            var0.setDirty();
            return;
         }
      }

      var1.addItem(var4);
   }

   private static ItemStack itemTaskStack(Task var0) {
      if (var0.getType() != TaskTypeItem.INSTANCE) {
         return null;
      } else {
         return taskElement(var0) instanceof ItemStack var1 ? var1 : null;
      }
   }

   private static Object taskElement(Task var0) {
      return var0.getElement(var0.getType()).orElse(null);
   }

   public static void incomingDamage(LivingIncomingDamageEvent var0) {
      // 无敌小宠物：拦截创造模式等绕过无敌的伤害，但放行 /kill（generic_kill）
      if (isProtectedPet(var0.getEntity()) && !var0.getSource().is(DamageTypes.GENERIC_KILL)) {
         var0.setCanceled(true);
         return;
      }

      if (var0.getEntity() instanceof ServerPlayer var1) {
         List<Hex> var19 = hexes(var1);
         if (!var19.isEmpty()) {
            DamageSource var3 = var0.getSource();
            Entity var4 = var3.getEntity();
            float var5 = var0.getAmount();
            boolean var6 = var1.getHealth() < var1.getMaxHealth() * 0.4F;
            ThreadLocalRandom var7 = ThreadLocalRandom.current();
            boolean var8 = isBehind(var1);

            for (Hex var10 : var19) {
               for (HexEffect var12 : var10.effects()) {
                  switch (var12.type) {
                     case "fall_immune":
                        if (var3.is(DamageTypeTags.IS_FALL)) {
                           var0.setCanceled(true);
                        }
                        break;
                     case "fire_immune":
                        if (var3.is(DamageTypeTags.IS_FIRE)) {
                           var0.setCanceled(true);
                        }
                        break;
                     case "projectile_dodge":
                        if (var3.is(DamageTypeTags.IS_PROJECTILE) && var7.nextDouble() < var12.chance) {
                           var0.setCanceled(true);
                        }
                        break;
                     case "low_health_resist":
                        if (var6) {
                           var0.setAmount((float)(var0.getAmount() * (1.0 - var12.percent)));
                        }
                        break;
                     case "behind_resist":
                        if (var8) {
                           var0.setAmount((float)(var0.getAmount() * (1.0 - var12.percent)));
                        }
                        break;
                     case "thorns":
                        if (var4 instanceof LivingEntity var20 && var4 != var1 && !THORNS.get()) {
                           THORNS.set(Boolean.TRUE);

                           try {
                              var20.hurtServer(var1.level(), var1.damageSources().thorns(var1), (float)(var5 * var12.percent));
                           } finally {
                              THORNS.set(Boolean.FALSE);
                           }
                        }
                        break;
                     case "slow_attacker":
                        if (var4 instanceof LivingEntity var15 && var7.nextDouble() < var12.chance) {
                           var15.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, var12.seconds * 20, var12.amplifier, false, false, false));
                        }
                        break;
                     case "ignite_attacker":
                        if (var4 != null && var7.nextDouble() < var12.chance) {
                           var4.setRemainingFireTicks(var12.seconds * 20);
                        }
                  }
               }
            }
         }
      }
   }

   public static void damageDealt(Pre var0) {
      if (var0.getSource().getEntity() instanceof ServerPlayer var1) {
         // 蝙蝠形态无法攻击
         if (isBatForm(var1)) {
            var0.setNewDamage(0.0F);
            return;
         }

         HexEffects.Temp var7 = TEMP_DAMAGE.get(var1.getUUID());
         if (var7 != null && var7.active()) {
            var0.setNewDamage(var0.getNewDamage() * (1.0F + var7.value()));
         }

         if (isAhead(var1)) {
            for (Hex var4 : hexes(var1)) {
               for (HexEffect var6 : var4.effects()) {
                  if (var6.type.equals("ahead_power")) {
                     var0.setNewDamage((float)(var0.getNewDamage() * (1.0 + var6.percent)));
                  }
               }
            }
         }
      }
   }

   public static void damagePost(Post var0) {
      if (var0.getSource().getEntity() instanceof ServerPlayer var1) {
         List<Hex> var18 = hexes(var1);
         HexEffects.Temp var3 = TEMP_LIFESTEAL.get(var1.getUUID());
         if (var3 != null && var3.active()) {
            var1.heal(var0.getHealthDamage() * var3.value());
         }

         if (!var18.isEmpty()) {
            LivingEntity var4 = var0.getEntity();
            ThreadLocalRandom var5 = ThreadLocalRandom.current();

            for (Hex var7 : var18) {
               for (HexEffect var9 : var7.effects()) {
                  switch (var9.type) {
                     case "lifesteal":
                        var1.heal((float)(var0.getHealthDamage() * var9.percent));
                        break;
                     // 夺金：已移除（hexes.json 不再提供该海克斯）
                     /*
                     case "gold_on_hit":
                        if (!(var4 instanceof LivingEntity var10) || var4 instanceof ServerPlayer) {
                           break;
                        }

                        long var13 = System.currentTimeMillis();
                        Long var15 = GOLD_RUSH.get(var10.getUUID());
                        if (var15 == null || var13 >= var15) {
                           GOLD_RUSH.put(var10.getUUID(), var13 + Math.max(1, var9.cooldown) * 1000L);
                           int var19 = Math.max(1, var9.min);
                           int var17 = Math.max(var19, var9.max);
                           var1.addItem(new ItemStack(Items.GOLD_NUGGET, var19 + var5.nextInt(var17 - var19 + 1)));
                        }
                        break;
                     */
                     case "collector":
                        // 收集者：击杀生命值低于 3% 的生物和玩家
                        if (var4 != var1 && !var4.isDeadOrDying() && var4.getHealth() > 0.0F && var4.getHealth() < var4.getMaxHealth() * 0.03F) {
                           var4.hurtServer(var1.level(), var1.damageSources().playerAttack(var1), Float.MAX_VALUE);
                        }
                        break;
                     case "poison_blade":
                        if (var4 instanceof LivingEntity var16 && var4 != var1 && var5.nextDouble() < var9.chance) {
                           var16.addEffect(new MobEffectInstance(MobEffects.POISON, var9.seconds * 20, var9.amplifier, false, false, false));
                        }
                        break;
                     case "steal_omen":
                        // 行窃预兆：4 秒内对同一生物连续 2 次造成 6 点以上伤害
                        if (var4 instanceof LivingEntity var17 && var4 != var1 && var0.getHealthDamage() > 6.0F) {
                           tryStealOmen(var1, var17);
                        }
                  }
               }
            }
         }
      }
   }

   public static void death(LivingDeathEvent var0) {
      // 蝙蝠形态：死亡立即结束，避免复活后仍隐形/缩小/漂浮直到计时结束
      if (var0.getEntity() instanceof ServerPlayer var23) {
         endBatForm(var23, false);
      }

      // 结束了！：击杀末影龙直接结束比赛（击杀者的队伍获胜）
      if (var0.getEntity() instanceof EnderDragon && var0.getSource().getEntity() instanceof ServerPlayer var22 && teamOwnsEnded(var22, team(var22))) {
         endGameWithWin(var22);
      }

      if (var0.getSource().getEntity() instanceof ServerPlayer var1 && var0.getEntity() != var1) {
         for (Hex var3 : hexes(var1)) {
            for (HexEffect var5 : var3.effects()) {
               if (var5.type.equals("heal_on_kill")) {
                  var1.heal((float)var5.amount);
               }

               if (var5.type.equals("kill_random_buff") && var0.getEntity() instanceof Monster) {
                  Holder var6 = randomBuff();
                  var1.addEffect(new MobEffectInstance(var6, 1200, ThreadLocalRandom.current().nextInt(2), true, false, false));
               }
            }
         }

         if (!(var0.getEntity() instanceof ServerPlayer)) {
            killStack(var1, var0.getEntity());
         }
      }
   }

   private static Holder<MobEffect> randomBuff() {
      Holder[] var0 = new Holder[]{
         MobEffects.SPEED, MobEffects.HASTE, MobEffects.STRENGTH, MobEffects.RESISTANCE, MobEffects.REGENERATION, MobEffects.ABSORPTION
      };
      return var0[ThreadLocalRandom.current().nextInt(var0.length)];
   }

   private static boolean isBehind(ServerPlayer var0) {
      Bingo var1 = Bingo.get(var0.level());
      Team var2 = var1.getTeam(var0);
      if (var2 == null) {
         return false;
      }

      int var3 = var2.completion().count();
      int var4 = 0;

      for (Team var6 : var1.getTeams()) {
         if (var6 != var2 && !var6.getPlayers().isEmpty()) {
            var4 = Math.max(var4, var6.completion().count());
         }
      }

      return var3 < var4;
   }

   private static boolean isAhead(ServerPlayer var0) {
      Bingo var1 = Bingo.get(var0.level());
      Team var2 = var1.getTeam(var0);
      if (var2 == null) {
         return false;
      }

      int var3 = var2.completion().count();
      int var4 = 0;

      for (Team var6 : var1.getTeams()) {
         if (var6 != var2 && !var6.getPlayers().isEmpty()) {
            var4 = Math.max(var4, var6.completion().count());
         }
      }

      return var3 > var4;
   }

   public static boolean hasHex(ServerPlayer var0, String var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return false;
      }

      HexGameData var3 = HexGameData.get(var2);
      return var3.mayhem() && var3.hexes(var0.getUUID()).contains(var1);
   }

   // 尖端发明家：所有技能型海克斯的冷却时间缩短 50%
   private static long skillCooldown(ServerPlayer var0, long var1) {
      return hasHex(var0, "cutting_edge") ? (long)(var1 * 0.5) : var1;
   }

   public static boolean randomTeleport(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null && hasHex(var0, "random_teleport")) {
         long var2 = System.currentTimeMillis();
         Long var4 = RTP_COOLDOWN.get(var0.getUUID());
         if (var4 != null && var2 < var4) {
            long var16 = (var4 - var2 + 999L) / 1000L;
            var0.sendSystemMessage(
               Component.translatable("hexbingo.rtp.cooldown", new Object[]{Component.literal(Long.toString(var16))}).withStyle(ChatFormatting.GOLD)
            );
            return true;
         } else if (!(var0.level() instanceof ServerLevel var5)) {
            return false;
         } else {
            ThreadLocalRandom var15 = ThreadLocalRandom.current();
            BlockPos var7 = null;
            int var8 = var0.blockPosition().getX();
            int var9 = var0.blockPosition().getZ();

            for (int var10 = 0; var10 < 32 && var7 == null; var10++) {
               int var11 = var8 + var15.nextInt(801) - 400;
               int var12 = var9 + var15.nextInt(801) - 400;
               // 未加载区块的 getHeight 会返回世界最低点：先加载区块再取高度
               var5.getChunk(var11 >> 4, var12 >> 4);
               int var13 = var5.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var11, var12);
               BlockPos var14 = new BlockPos(var11, var13, var12);
               if (var5.isInWorldBounds(var14)
                  && var5.getBlockState(var14).isAir()
                  && var5.getBlockState(var14.above()).isAir()
                  && var5.getBlockState(var14.below()).getFluidState().isEmpty()) {
                  var7 = var14;
               }
            }

            if (var7 == null) {
               var0.sendSystemMessage(Component.translatable("hexbingo.rtp.failed").withStyle(ChatFormatting.RED));
               return true;
            } else {
               var0.teleportTo(var5, var7.getX() + 0.5, var7.getY(), var7.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
               RTP_COOLDOWN.put(var0.getUUID(), var2 + skillCooldown(var0, 5000L));
               var0.sendSystemMessage(Component.translatable("hexbingo.rtp.success").withStyle(ChatFormatting.GREEN));
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static void giveRandomItems(ServerPlayer var0, int var1) {
      // 与仆从大师宠物同一个加权随机池（贵重物品概率更低）
      for (int var3 = 0; var3 < var1; var3++) {
         Item var4 = randomPetItem();
         if (var4 != null) {
            var0.addItem(new ItemStack(var4));
         }
      }
   }

   private static void givePetRandomItem(ServerPlayer var0) {
      Item var1 = randomPetItem();
      if (var1 != null) {
         var0.addItem(new ItemStack(var1));
      }
   }

   private static Item randomPetItem() {
      buildPetItemPool();
      if (PET_ITEM_TOTAL_WEIGHT <= 0) {
         return null;
      }

      int var0 = ThreadLocalRandom.current().nextInt(PET_ITEM_TOTAL_WEIGHT);

      for (int var1 = 0; var1 < PET_ITEM_POOL.size(); var1++) {
         var0 -= PET_ITEM_WEIGHTS[var1];
         if (var0 < 0) {
            return PET_ITEM_POOL.get(var1);
         }
      }

      return PET_ITEM_POOL.isEmpty() ? null : PET_ITEM_POOL.get(PET_ITEM_POOL.size() - 1);
   }

   private static void buildPetItemPool() {
      if (PET_ITEM_POOL != null) {
         return;
      }

      ArrayList<Item> var0 = new ArrayList<>();
      ArrayList<Integer> var1 = new ArrayList<>();
      int var2 = 0;

      for (Item var4 : BuiltInRegistries.ITEM.stream().toList()) {
         if (var4 == Items.AIR || PET_ITEM_BLACKLIST.contains(var4) || var4 instanceof SpawnEggItem) {
            continue;
         }

         ItemStack var5 = var4.getDefaultInstance();
         if (var5.isEmpty()) {
            continue;
         }

         int var6 = petItemWeight(var4, var5);
         if (var6 > 0) {
            var0.add(var4);
            var1.add(var6);
            var2 += var6;
         }
      }

      PET_ITEM_POOL = var0;
      PET_ITEM_WEIGHTS = new int[var1.size()];

      for (int var7 = 0; var7 < var1.size(); var7++) {
         PET_ITEM_WEIGHTS[var7] = var1.get(var7);
      }

      PET_ITEM_TOTAL_WEIGHT = var2;
   }

   private static int petItemWeight(Item var0, ItemStack var1) {
      if (VALUABLE_PET_ITEMS.contains(var0)) {
         return 1;
      }

      Rarity var2 = var1.getRarity();
      if (var2 == Rarity.COMMON) {
         return 30;
      } else if (var2 == Rarity.UNCOMMON) {
         return 8;
      } else if (var2 == Rarity.RARE) {
         return 3;
      } else {
         return var2 == Rarity.EPIC ? 2 : 30;
      }
   }

   private static void giveRandomWood(ServerPlayer var0) {
      ArrayList var1 = new ArrayList<>(WOODS);
      Collections.shuffle(var1, ThreadLocalRandom.current());

      for (int var2 = 0; var2 < 7 && var2 < var1.size(); var2++) {
         var0.addItem(new ItemStack((ItemLike)var1.get(var2), 5));
      }
   }

   private static void giveRandomFlowers(ServerPlayer var0) {
      ArrayList var1 = new ArrayList<>(FLOWERS);
      Collections.shuffle(var1, ThreadLocalRandom.current());

      for (int var2 = 0; var2 < 7 && var2 < var1.size(); var2++) {
         var0.addItem(new ItemStack((ItemLike)var1.get(var2), 3));
      }
   }

   private static void giveRandomWoodAndFlowers(ServerPlayer var0) {
      ArrayList var1 = new ArrayList<>(WOODS);
      Collections.shuffle(var1, ThreadLocalRandom.current());
      ArrayList var2 = new ArrayList<>(FLOWERS);
      Collections.shuffle(var2, ThreadLocalRandom.current());
      ThreadLocalRandom var3 = ThreadLocalRandom.current();

      for (int var4 = 0; var4 < 5 && var4 < var1.size(); var4++) {
         var0.addItem(new ItemStack((ItemLike)var1.get(var4), 1 + var3.nextInt(5)));
      }

      for (int var5 = 0; var5 < 5 && var5 < var2.size(); var5++) {
         var0.addItem(new ItemStack((ItemLike)var2.get(var5), 1 + var3.nextInt(5)));
      }
   }

   private static boolean hasEffect(ServerPlayer var0, String var1) {
      for (Hex var3 : hexes(var0)) {
         for (HexEffect var5 : var3.effects()) {
            if (var5.type.equals(var1)) {
               return true;
            }
         }
      }

      return false;
   }

   private static void swapTasks(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         Bingo var2 = Bingo.get(var1.overworld());
         if (var2.running()) {
            ArrayList var3 = new ArrayList(var2.tasks());
            if (var3.size() >= 2) {
               ThreadLocalRandom var4 = ThreadLocalRandom.current();
               // 任务护盾：受保护的任务不参与交换
               ArrayList<Integer> var11 = new ArrayList<>();

               for (int var12 = 0; var12 < var3.size(); var12++) {
                  if (!taskShieldedByAnyTeam(var2, (Task)var3.get(var12))) {
                     var11.add(var12);
                  }
               }

               if (var11.size() < 2) {
                  return;
               }

               int var5 = (Integer)var11.remove(var4.nextInt(var11.size()));
               int var6 = (Integer)var11.get(var4.nextInt(var11.size()));

               Task var7 = (Task)var3.get(var5);
               var3.set(var5, (Task)var3.get(var6));
               var3.set(var6, var7);
               var2.setTasks(var3);
               var2.markDirty(true);
               var2.checkWin();
               var0.sendSystemMessage(
                  Component.translatable("hexbingo.msg.swap_tasks", new Object[]{var7.contentName(var1), ((Task)var3.get(var5)).contentName(var1)})
                     .withStyle(ChatFormatting.LIGHT_PURPLE)
               );
            }
         }
      }
   }

   private static void growMushrooms(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         ThreadLocalRandom var9 = ThreadLocalRandom.current();
         ItemLike[] var3 = new ItemLike[]{Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM, Blocks.CRIMSON_FUNGUS, Blocks.WARPED_FUNGUS};
         BlockPos var4 = var0.blockPosition();

         for (int var5 = -3; var5 <= 3; var5++) {
            for (int var6 = -1; var6 <= 1; var6++) {
               for (int var7 = -3; var7 <= 3; var7++) {
                  BlockPos var8 = var4.offset(var5, var6, var7);
                  if (var1.getBlockState(var8).isAir()
                     && !var1.getBlockState(var8.below()).isAir()
                     && var1.getBlockState(var8.below()).getFluidState().isEmpty()
                     && var9.nextDouble() < 0.35) {
                     var1.setBlockAndUpdate(var8, ((Block)var3[var9.nextInt(var3.length)]).defaultBlockState());
                  }
               }
            }
         }

         // 26.3 新增的架状蘑菇：必须贴在固体方块侧面，不能像地面蘑菇一样直接放在空气里
         Direction[] var10 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
         int var11 = 0;

         for (int var12 = -3; var12 <= 3 && var11 < 8; var12++) {
            for (int var13 = -1; var13 <= 1 && var11 < 8; var13++) {
               for (int var14 = -3; var14 <= 3 && var11 < 8; var14++) {
                  BlockPos var15 = var4.offset(var12, var13, var14);
                  if (!var1.getBlockState(var15).isAir() || !(var9.nextDouble() < 0.18)) {
                     continue;
                  }

                  for (Direction var16 : var10) {
                     BlockPos var17 = var15.relative(var16.getOpposite());
                     if (!var1.getBlockState(var17).isFaceSturdy(var1, var17, var16)) {
                        continue;
                     }

                     BlockState var18 = Blocks.SHELF_MUSHROOM.defaultBlockState()
                        .setValue(ShelfMushroomBlock.FACING, var16)
                        .setValue(ShelfMushroomBlock.AGE, var9.nextInt(2));
                     if (var18.canSurvive(var1, var15)) {
                        var1.setBlockAndUpdate(var15, var18);
                        var11++;
                     }
                     break;
                  }
               }
            }
         }

         var0.sendSystemMessage(Component.translatable("hexbingo.msg.mushrooms").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   private static void wormhole(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         ThreadLocalRandom var12 = ThreadLocalRandom.current();
         BlockPos var3 = null;

         for (int var4 = 0; var4 < 48 && var3 == null; var4++) {
            double var5 = var12.nextDouble() * Math.PI * 2.0;
            int var7 = 1 + var12.nextInt(1000);
            int var8 = var0.blockPosition().getX() + (int)Math.round(Math.cos(var5) * var7);
            int var9 = var0.blockPosition().getZ() + (int)Math.round(Math.sin(var5) * var7);
            // 未加载区块的 getHeight 会返回世界最低点：先加载区块再取高度
            var1.getChunk(var8 >> 4, var9 >> 4);
            int var10 = var1.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var8, var9);
            BlockPos var11 = new BlockPos(var8, var10, var9);
            BlockState var13 = var1.getBlockState(var11.below());
            if (var1.isInWorldBounds(var11)
               && var1.getBlockState(var11).isAir()
               && var1.getBlockState(var11.above()).isAir()
               // 脚下必须是实体方块：越界/虚空列读出来是空气，否则会被丢到虚空里摔死
               && !var13.isAir()
               && var13.getFluidState().isEmpty()
               // 下界高度图会取到基岩顶（y=128），传送上去等于卡在基岩上方
               && (var1.dimension() != Level.NETHER || var10 <= 120)) {
               var3 = var11;
            }
         }

         if (var3 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.rtp.failed").withStyle(ChatFormatting.RED));
         } else {
            var0.teleportTo(var1, var3.getX() + 0.5, var3.getY(), var3.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.wormhole").withStyle(ChatFormatting.AQUA));
         }
      }
   }

   private static void setVariant(Entity var0, Class<?> var1, String var2, Object var3) {
      try {
         Field var4 = var1.getDeclaredField(var2);
         var4.setAccessible(true);
         Object var5 = var4.get(null);
         var0.getEntityData().set((EntityDataAccessor)var5, var3);
      } catch (Exception var6) {
      }
   }

   private static void summonCats(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         Registry var12 = var1.registryAccess().lookupOrThrow(Registries.CAT_VARIANT);
         ThreadLocalRandom var3 = ThreadLocalRandom.current();
         String[] var4 = new String[]{"all_black", "black", "british_shorthair", "calico", "jellie", "persian", "ragdoll", "red", "siamese", "tabby", "white"};
         int var5 = 0;
         List<Entity> var13 = SUMMONED_PETS.computeIfAbsent(var0.getUUID(), var6 -> new ArrayList<>());

         for (String var9 : var4) {
            CatVariant var10 = (CatVariant)var12.getValue(Identifier.fromNamespaceAndPath("minecraft", var9));
            if (var10 != null) {
               Cat var11 = (Cat)EntityTypes.CAT.create(var1, EntitySpawnReason.MOB_SUMMONED);
               if (var11 != null) {
                  var11.setPos(var0.getX() + var3.nextDouble() * 6.0 - 3.0, var0.getY(), var0.getZ() + var3.nextDouble() * 6.0 - 3.0);
                  setVariant(var11, Cat.class, "DATA_VARIANT_ID", var12.wrapAsHolder(var10));
                  var11.setTame(true, true);
                  var11.setOwner(var0);
                  var11.setPersistenceRequired();
                  var1.addFreshEntity(var11);
                  var13.add(var11);
                  var5++;
               }
            }
         }

         var0.sendSystemMessage(Component.translatable("hexbingo.msg.cats", new Object[]{var5}).withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   private static void summonWolves(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         Registry var12 = var1.registryAccess().lookupOrThrow(Registries.WOLF_VARIANT);
         ThreadLocalRandom var3 = ThreadLocalRandom.current();
         String[] var4 = new String[]{"ashen", "black", "chestnut", "pale", "rusty", "snowy", "spotted", "striped", "woods"};
         int var5 = 0;
         List<Entity> var13 = SUMMONED_PETS.computeIfAbsent(var0.getUUID(), var6 -> new ArrayList<>());

         for (String var9 : var4) {
            WolfVariant var10 = (WolfVariant)var12.getValue(Identifier.fromNamespaceAndPath("minecraft", var9));
            if (var10 != null) {
               Wolf var11 = (Wolf)EntityTypes.WOLF.create(var1, EntitySpawnReason.MOB_SUMMONED);
               if (var11 != null) {
                  var11.setPos(var0.getX() + var3.nextDouble() * 6.0 - 3.0, var0.getY(), var0.getZ() + var3.nextDouble() * 6.0 - 3.0);
                  setVariant(var11, Wolf.class, "DATA_VARIANT_ID", var12.wrapAsHolder(var10));
                  var11.setTame(true, true);
                  var11.setOwner(var0);
                  var11.setPersistenceRequired();
                  var1.addFreshEntity(var11);
                  var13.add(var11);
                  var5++;
               }
            }
         }

         var0.sendSystemMessage(Component.translatable("hexbingo.msg.wolves", new Object[]{var5}).withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   // 回收猫猫神教 / 汪汪队召唤的猫狗
   private static void discardSummonedPets(ServerPlayer var0) {
      List<Entity> var1 = SUMMONED_PETS.remove(var0.getUUID());
      if (var1 != null) {
         for (Entity var3 : var1) {
            var3.discard();
         }
      }
   }

   private static void giveJamItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "对方不在服务区")) {
         var0.addItem(questItem(Items.RECOVERY_COMPASS, "对方不在服务区", "hexbingo.item.jam.lore"));
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.jam_item").withStyle(ChatFormatting.LIGHT_PURPLE));
   }

   public static boolean castJam(ServerPlayer var0) {
      if (!hasHex(var0, "jam_bp")) {
         return false;
      }

      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return false;
      }

      long var2 = System.currentTimeMillis();
      Long var4 = JAM_COOLDOWN.get(var0.getUUID());
      if (var4 != null && var2 < var4) {
         long var9 = (var4 - var2 + 999L) / 1000L;
         var0.sendSystemMessage(
            Component.translatable("hexbingo.jam.cooldown", new Object[]{Component.literal(Long.toString(var9))}).withStyle(ChatFormatting.GRAY)
         );
         return true;
      }

      Team var5 = team(var0);
      int var6 = 0;

      for (Team var8 : Bingo.get(var1.overworld()).getTeams()) {
         if (var8 != var5 && !var8.getPlayers().isEmpty()) {
            long jamEnd = var2 + 180000L;
            BP_JAM.put(var8.color, jamEnd);

            for (UUID id : var8.getPlayers()) {
               ServerPlayer member = var1.getPlayerList().getPlayer(id);
               if (member != null && shieldBlocks(member, "jam_bp")) {
                  BP_JAM_PLAYER.put(id, jamEnd);
               }
            }

            var6++;
         }
      }

      if (var6 == 0) {
         var0.sendSystemMessage(Component.translatable("hexbingo.jam.none").withStyle(ChatFormatting.GRAY));
         return true;
      } else {
         JAM_COOLDOWN.put(var0.getUUID(), var2 + skillCooldown(var0, 540000L));
         HexBingo.LOGGER.info("BP jam cast by {} against {} teams for 180s", var0.getScoreboardName(), var6);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.jam_cast", new Object[]{var6}).withStyle(ChatFormatting.LIGHT_PURPLE));
         return true;
      }
   }

   public static boolean isBpJammed(ServerPlayer var0) {
      Long var3 = BP_JAM_PLAYER.get(var0.getUUID());
      if (var3 != null && System.currentTimeMillis() < var3) {
         return false;
      }

      Team var1 = team(var0);
      if (var1 == null) {
         return false;
      }

      Long var2 = BP_JAM.get(var1.color);
      return var2 != null && System.currentTimeMillis() < var2;
   }

   public static void clearJams() {
      BP_JAM.clear();
      BP_JAM_PLAYER.clear();
   }

   private static void replaceTools(ServerPlayer var0) {
      ThreadLocalRandom var1 = ThreadLocalRandom.current();

      for (int var2 = 0; var2 < var0.getInventory().getContainerSize(); var2++) {
         ItemStack var3 = var0.getInventory().getItem(var2);
         if (!var3.isEmpty()) {
            Item var4 = randomTierTool(var3, var1);
            if (var4 != null) {
               var0.getInventory().setItem(var2, markHexGranted(new ItemStack(var4)));
            }
         }
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.forge_master").withStyle(ChatFormatting.LIGHT_PURPLE));
   }

   private static Item randomTierTool(ItemStack var0, ThreadLocalRandom var1) {
      Item[] var2;
      if (var0.is(ItemTags.SWORDS)) {
         var2 = new Item[]{Items.WOODEN_SWORD, Items.STONE_SWORD, Items.IRON_SWORD, Items.GOLDEN_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD};
      } else if (var0.is(ItemTags.PICKAXES)) {
         var2 = new Item[]{Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.GOLDEN_PICKAXE, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE};
      } else if (var0.is(ItemTags.AXES)) {
         var2 = new Item[]{Items.WOODEN_AXE, Items.STONE_AXE, Items.IRON_AXE, Items.GOLDEN_AXE, Items.DIAMOND_AXE, Items.NETHERITE_AXE};
      } else if (var0.is(ItemTags.SHOVELS)) {
         var2 = new Item[]{Items.WOODEN_SHOVEL, Items.STONE_SHOVEL, Items.IRON_SHOVEL, Items.GOLDEN_SHOVEL, Items.DIAMOND_SHOVEL, Items.NETHERITE_SHOVEL};
      } else {
         if (!var0.is(ItemTags.HOES)) {
            return null;
         }

         var2 = new Item[]{Items.WOODEN_HOE, Items.STONE_HOE, Items.IRON_HOE, Items.GOLDEN_HOE, Items.DIAMOND_HOE, Items.NETHERITE_HOE};
      }

      return var2[var1.nextInt(var2.length)];
   }

   /** BingoStartEvent.Level：记录本局实际使用的维度（BingoWorld 会把它换成资源世界）。 */
   public static void onGameStart(ServerLevel var0) {
      if (var0 != null && var0.getServer() != null) {
         GAME_LEVEL_KEYS.put(var0.getServer(), var0.dimension());
         HexBingo.LOGGER.info("HexBingo match world: {}", var0.dimension().identifier());
      }
   }

   /** BingoStopEvent.Level / 服务器关闭：清理对局维度，避免下一局之前误用旧维度。 */
   public static void onGameStop(MinecraftServer var0) {
      if (var0 != null) {
         GAME_LEVEL_KEYS.remove(var0);
      }
   }

   /** 下界/末地不是对局主世界；BingoWorld 的资源世界属于主世界类维度。 */
   private static boolean isNetherOrEnd(Level var0) {
      return var0.dimension().equals(Level.NETHER) || var0.dimension().equals(Level.END);
   }

   /**
    * 海克斯应作用的“对局世界”。
    * 26.3 起 BingoWorld 会把对局传送到独立的资源世界（bingo_world:bingo_world），
    * 但 Bingo 的数据仍存在主世界，所以不能直接拿 server.overworld() 当传送/定位目标。
    */
   private static ServerLevel gameLevel(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return var0.level() instanceof ServerLevel var2 ? var2 : null;
      }

      ResourceKey<Level> var2 = GAME_LEVEL_KEYS.get(var1);
      if (var2 != null) {
         ServerLevel var3 = var1.getLevel(var2);
         if (var3 != null) {
            return var3;
         }
      }

      if (var0.level() instanceof ServerLevel var3 && !isNetherOrEnd(var3)) {
         return var3;
      }

      return var1.overworld();
   }

   private static void nearestVillage(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         ServerLevel var2 = gameLevel(var0);
         if (var2 == null) {
            return;
         }
         if (handleExiledStructure(var0, var2, StructureTags.VILLAGE, "minecraft:village")) {
            return;
         }
         BlockPos var3 = var2.findNearestMapStructure(StructureTags.VILLAGE, var0.blockPosition(), 100, false);
         if (var3 == null) {
            if (!generateStructure(var0, var2, "minecraft:village", "hexbingo.msg.village_tp")) {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.village_none").withStyle(ChatFormatting.GRAY));
            }
         } else {
            BlockPos var4 = structureCenter(var2, var3, StructureTags.VILLAGE);
            BlockPos var5 = var4 == null ? null : findSpotNear(var2, var4, 16, 8);
            if (var5 != null) {
               var0.teleportTo(var2, var5.getX() + 0.5, var5.getY(), var5.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.village_tp").withStyle(ChatFormatting.GOLD));
            } else {
               var2.getChunk(var3.getX() >> 4, var3.getZ() >> 4);
               int var6 = var2.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var3.getX(), var3.getZ());
               int var7 = safeGroundY(var2, var3.getX(), var3.getZ(), var6 + 2);
               if (var7 < 0) {
                  if (!generateStructure(var0, var2, "minecraft:village", "hexbingo.msg.village_tp")) {
                     var0.sendSystemMessage(Component.translatable("hexbingo.msg.village_fail").withStyle(ChatFormatting.RED));
                  }
               } else {
                  var0.teleportTo(var2, var3.getX() + 0.5, var7, var3.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
                  var0.sendSystemMessage(Component.translatable("hexbingo.msg.village_tp").withStyle(ChatFormatting.GOLD));
               }
            }
         }
      }
   }

   // 凝视深渊：传送到最近的 deep_dark 群系
   private static void gazeAbyss(ServerPlayer var0) {
      if (isTeleportExiled(var0)) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.exile_no_tp").withStyle(ChatFormatting.RED));
         return;
      }

      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      ServerLevel var2 = gameLevel(var0);
      if (var2 == null) {
         return;
      }

      Pair<BlockPos, Holder<Biome>> var3 = var2.findClosestBiome3d(var0x -> var0x.is(Biomes.DEEP_DARK), var0.blockPosition(), 12800, 32, 96);
      if (var3 == null) {
         BlockPos var5 = createArtificialDeepDark(var2, var0, 500);
         if (var5 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.gaze_abyss_none").withStyle(ChatFormatting.GRAY));
            return;
         }

         var0.teleportTo(var2, var5.getX() + 0.5, var5.getY(), var5.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
         var0.resetFallDistance();
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.gaze_abyss").withStyle(ChatFormatting.DARK_PURPLE));
         return;
      }

      BlockPos var4 = findDeepDarkSpot(var2, var3.getFirst());
      var0.teleportTo(var2, var4.getX() + 0.5, var4.getY(), var4.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
      var0.resetFallDistance();
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.gaze_abyss").withStyle(ChatFormatting.DARK_PURPLE));
   }

   private static BlockPos findDeepDarkSpot(ServerLevel var0, BlockPos var1) {
      // 先加载目标附近区块，避免读取到未生成的空气
      for (int var7 = -1; var7 <= 1; var7++) {
         for (int var8 = -1; var8 <= 1; var8++) {
            var0.getChunk((var1.getX() >> 4) + var7, (var1.getZ() >> 4) + var8);
         }
      }

      int var6 = var0.getMinY() + 2;

      for (int var2 = Math.min(var0.getMaxY() - 2, var1.getY() + 24); var2 >= var6; var2 -= 2) {
         for (int var3 = -8; var3 <= 8; var3 += 2) {
            for (int var4 = -8; var4 <= 8; var4 += 2) {
               BlockPos var5 = var1.offset(var3, var2 - var1.getY(), var4);
               if (var0.getBlockState(var5).isAir()
                  && var0.getBlockState(var5.above()).isAir()
                  && !var0.getBlockState(var5.below()).isAir()
                  && var0.getBiome(var5).is(Biomes.DEEP_DARK)) {
                  return var5;
               }
            }
         }
      }

      // 没有现成洞穴时，在深暗层高度直接挖一个安全落脚点
      return carveSafeSpot(var0, new BlockPos(var1.getX(), Math.max(var0.getMinY() + 20, -51), var1.getZ()));
   }

   // 谁才是掠夺者：传送到最近的掠夺者前哨站，找不到就在 8 个方向 200 格外生成一座
   private static void pillagerOutpost(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      ServerLevel var2 = gameLevel(var0);
      if (var2 == null) {
         return;
      }

      if (handleExiledStructure(var0, var2, PILLAGER_OUTPOST, "minecraft:pillager_outpost")) {
         return;
      }
      BlockPos var3 = var2.findNearestMapStructure(PILLAGER_OUTPOST, var0.blockPosition(), 100, false);
      if (var3 != null) {
         BlockPos var4 = structureCenter(var2, var3, PILLAGER_OUTPOST);
         BlockPos var7 = var4 == null ? null : findSpotNear(var2, var4, 24, 8);
         if (var7 != null) {
            var0.teleportTo(var2, var7.getX() + 0.5, var7.getY(), var7.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
            var0.resetFallDistance();
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.pillager_outpost").withStyle(ChatFormatting.GOLD));
            return;
         }

         BlockPos var5 = safeSurfaceSpot(var2, var3);
         if (var5 != null) {
            teleportSurface(var0, var2, var5, "hexbingo.msg.pillager_outpost");
            return;
         }
      }

      BlockPos var5 = generatePillagerOutpostAt(var2, var0, 200);
      if (var5 == null) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.pillager_outpost_none").withStyle(ChatFormatting.GRAY));
         return;
      }

      BlockPos var6 = safeSurfaceSpot(var2, var5);
      if (var6 == null) {
         int var7 = Math.max(var2.getMinY() + 2, var5.getY() + 1);
         var6 = carveSafeSpot(var2, new BlockPos(var5.getX(), var7, var5.getZ()));
      }

      teleportSurface(var0, var2, var6, "hexbingo.msg.pillager_outpost");
   }

   // 兜底生成：按 8 个方位各 200 格寻找陆地，实在找不到再退化为任意地表
   private static BlockPos generatePillagerOutpostAt(ServerLevel var2, ServerPlayer var0, int var1) {
      MinecraftServer var3 = var2.getServer();
      if (var3 == null) {
         return null;
      }

      int var4 = var0.getBlockX();
      int var5 = var0.getBlockZ();

      for (int var6 = 0; var6 < 2; var6++) {
         for (int var7 = 0; var7 < 8; var7++) {
            double var8 = (Math.PI * 2.0) * (double)var7 / 8.0;
            int var10 = var4 + (int)Math.round(Math.cos(var8) * (double)var1);
            int var11 = var5 + (int)Math.round(Math.sin(var8) * (double)var1);
            var2.getChunk(var10 >> 4, var11 >> 4);
            int var12 = var2.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var10, var11);

            if (var6 == 0) {
               Holder<Biome> var13 = var2.getBiome(new BlockPos(var10, var12, var11));
               if (var13.is(BiomeTags.IS_OCEAN) || var13.is(BiomeTags.IS_RIVER) || var13.is(BiomeTags.IS_BEACH)) {
                  continue;
               }

               if (!var2.getBlockState(new BlockPos(var10, var12 - 1, var11)).getFluidState().isEmpty()) {
                  continue;
               }
            }

            BlockPos var16 = new BlockPos(var10, var12, var11);
            CommandSourceStack var14 = var3.createCommandSourceStack().withLevel(var2).withPosition(Vec3.atCenterOf(var16)).withSuppressedOutput();
            int var15 = executeCommand(var3, var14, "place structure minecraft:pillager_outpost " + var10 + " " + var12 + " " + var11);

            if (var15 > 0) {
               return var16;
            }
         }
      }

      return null;
   }

   // 故乡的樱花开了：传送到最近的樱花群系
   private static void cherryGrove(ServerPlayer var0) {
      if (isTeleportExiled(var0)) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.exile_no_tp").withStyle(ChatFormatting.RED));
         return;
      }

      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      ServerLevel var2 = gameLevel(var0);
      if (var2 == null) {
         return;
      }

      Pair<BlockPos, Holder<Biome>> var3 = var2.findClosestBiome3d(var0x -> var0x.is(Biomes.CHERRY_GROVE), var0.blockPosition(), 12800, 32, 96);
      if (var3 == null) {
         BlockPos var6 = createArtificialBiome(var2, var0, 500, "minecraft:cherry_grove", "cherry");
         if (var6 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.cherry_grove_none").withStyle(ChatFormatting.GRAY));
            return;
         }

         teleportSurface(var0, var2, var6, "hexbingo.msg.cherry_grove");
         return;
      }

      BlockPos var4 = safeSurfaceSpot(var2, var3.getFirst());
      if (var4 == null) {
         int var5 = Math.max(var2.getMinY() + 2, var3.getFirst().getY());
         var4 = carveSafeSpot(var2, new BlockPos(var3.getFirst().getX(), var5, var3.getFirst().getZ()));
      }

      teleportSurface(var0, var2, var4, "hexbingo.msg.cherry_grove");
   }

   // 露营：传送到最近的废弃营地；附近没有时按当前群系生成一座再传送
   private static void camping(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      ServerLevel var2 = gameLevel(var0);
      if (var2 == null) {
         return;
      }

      if (handleExiledStructure(var0, var2, ABANDONED_CAMP, "minecraft:abandoned_camp")) {
         return;
      }
      BlockPos var3 = var2.findNearestMapStructure(ABANDONED_CAMP, var0.blockPosition(), 100, false);
      if (var3 != null) {
         BlockPos var4 = structureCenter(var2, var3, ABANDONED_CAMP);
         BlockPos var6 = var4 == null ? null : findSpotNear(var2, var4, 12, 6);
         if (var6 != null) {
            var0.teleportTo(var2, var6.getX() + 0.5, var6.getY(), var6.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
            var0.resetFallDistance();
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.camping").withStyle(ChatFormatting.GOLD));
            return;
         }

         BlockPos var7 = safeSurfaceSpot(var2, var3);
         if (var7 != null) {
            teleportSurface(var0, var2, var7, "hexbingo.msg.camping");
            return;
         }
      }

      if (!generateStructure(var0, var2, "minecraft:abandoned_camp", "hexbingo.msg.camping")) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.camping_none").withStyle(ChatFormatting.GRAY));
      }
   }

   // 一二三木头人：给予一张指向最近苍白花园群系的地图
   private static void givePaleGardenMap(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      ServerLevel var2 = gameLevel(var0);
      if (var2 == null) {
         return;
      }

      Pair<BlockPos, Holder<Biome>> var3 = var2.findClosestBiome3d(var0x -> var0x.is(Biomes.PALE_GARDEN), var0.blockPosition(), 12800, 32, 96);
      if (var3 == null) {
         BlockPos var6 = createArtificialBiome(var2, var0, 500, "minecraft:pale_garden", "pale");
         if (var6 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.pale_garden_none").withStyle(ChatFormatting.GRAY));
            return;
         }

         var0.addItem(paleGardenMap(var2, var6.getX(), var6.getZ()));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.pale_garden_map").withStyle(ChatFormatting.GOLD));
         return;
      }

      BlockPos var4 = var3.getFirst();
      var0.addItem(paleGardenMap(var2, var4.getX(), var4.getZ()));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.pale_garden_map").withStyle(ChatFormatting.GOLD));
   }

   private static ItemStack paleGardenMap(ServerLevel var0, int var1, int var2) {
      var0.getChunk(var1 >> 4, var2 >> 4);
      ItemStack var3 = MapItem.create(var0, var1, var2, (byte)1, true, true);
      var3.set(DataComponents.CUSTOM_NAME, Component.translatable("hexbingo.item.pale_garden_map"));
      int var4 = var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1, var2);
      MapItemSavedData.addTargetDecoration(var3, new BlockPos(var1, var4, var2), "+", MapDecorationTypes.RED_X);
      return var3;
   }

   // 初音未来：给予一张指向最近红树林群系的地图
   private static void giveMangroveMap(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      ServerLevel var2 = gameLevel(var0);
      if (var2 == null) {
         return;
      }

      Pair<BlockPos, Holder<Biome>> var3 = var2.findClosestBiome3d(var0x -> var0x.is(Biomes.MANGROVE_SWAMP), var0.blockPosition(), 12800, 32, 96);
      if (var3 == null) {
         BlockPos var6 = createArtificialBiome(var2, var0, 500, "minecraft:mangrove_swamp", "mangrove");
         if (var6 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.mangrove_map_none").withStyle(ChatFormatting.GRAY));
            return;
         }

         var0.addItem(mangroveMap(var2, var6.getX(), var6.getZ()));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.mangrove_map").withStyle(ChatFormatting.GOLD));
         return;
      }

      BlockPos var4 = var3.getFirst();
      var0.addItem(mangroveMap(var2, var4.getX(), var4.getZ()));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.mangrove_map").withStyle(ChatFormatting.GOLD));
   }

   private static ItemStack mangroveMap(ServerLevel var0, int var1, int var2) {
      var0.getChunk(var1 >> 4, var2 >> 4);
      ItemStack var3 = MapItem.create(var0, var1, var2, (byte)1, true, true);
      var3.set(DataComponents.CUSTOM_NAME, Component.translatable("hexbingo.item.mangrove_map"));
      int var4 = var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1, var2);
      MapItemSavedData.addTargetDecoration(var3, new BlockPos(var1, var4, var2), "+", MapDecorationTypes.RED_X);
      return var3;
   }

   // 群系兜底：在玩家 500 格外选一块陆地，改造成目标群系并补种对应植被
   private static BlockPos createArtificialBiome(ServerLevel var2, ServerPlayer var0, int var1, String var3, String var4) {
      MinecraftServer var5 = var2.getServer();
      if (var5 == null) {
         return null;
      }

      BlockPos var6 = findLandSpot(var2, var0, var1);
      if (var6 == null) {
         return null;
      }

      int var7 = var6.getX();
      int var8 = var6.getY();
      int var9 = var6.getZ();
      int var10 = var7 - 16;
      int var11 = var7 + 15;
      int var12 = var9 - 16;
      int var13 = var9 + 15;
      // 先清掉地表植被和树木，给新树腾出空间
      runCommand(var5, var2, var6, "fill " + var10 + " " + (var8 + 1) + " " + var12 + " " + var11 + " " + (var8 + 14) + " " + var13 + " air");
      // 把这一片区域的群系改成目标群系
      runCommand(var5, var2, var6, "fillbiome " + var10 + " " + (var8 - 8) + " " + var12 + " " + var11 + " " + (var8 + 8) + " " + var13 + " " + var3);

      if (var4.equals("cherry")) {
         runCommand(var5, var2, var6, "place feature minecraft:trees_cherry " + (var7 - 4) + " " + var8 + " " + (var9 - 4));
         runCommand(var5, var2, var6, "place feature minecraft:trees_cherry " + (var7 + 4) + " " + var8 + " " + (var9 + 4));
         runCommand(var5, var2, var6, "place feature minecraft:flower_cherry " + var7 + " " + var8 + " " + var9);
      } else if (var4.equals("mangrove")) {
         int[][] var14 = new int[][]{{-8, -8}, {-3, -9}, {4, -7}, {9, -8}, {-9, 3}, {-2, 5}, {5, 4}, {9, 2}, {-7, 9}, {0, 10}, {6, 9}};

         for (int[] var15 : var14) {
            runCommand(var5, var2, var6, "place feature minecraft:trees_mangrove " + (var7 + var15[0]) + " " + var8 + " " + (var9 + var15[1]));
         }
      } else {
         int[][] var14 = new int[][]{{-10, -10}, {-4, -11}, {3, -9}, {10, -10}, {-11, 2}, {-5, 4}, {4, 3}, {11, 1}, {-9, 10}, {-2, 11}, {5, 10}, {10, 11}};

         for (int[] var15 : var14) {
            runCommand(var5, var2, var6, "place feature minecraft:pale_oak_creaking_checked " + (var7 + var15[0]) + " " + var8 + " " + (var9 + var15[1]));
         }

         runCommand(var5, var2, var6, "place feature minecraft:pale_moss_patch " + (var7 - 6) + " " + var8 + " " + (var9 - 6));
         runCommand(var5, var2, var6, "place feature minecraft:pale_moss_patch " + (var7 + 6) + " " + var8 + " " + (var9 + 6));
         runCommand(var5, var2, var6, "place feature minecraft:pale_garden_vegetation " + var7 + " " + var8 + " " + var9);
      }

      BlockPos var16 = safeSurfaceSpot(var2, new BlockPos(var7, var8, var9));
      return var16 == null ? new BlockPos(var7, var8, var9) : var16;
   }

   // 回力镖兜底：任意群系都在 500 格外生成一块目标群系区域
   private static BlockPos createArtificialBiomeGeneric(ServerLevel var0, ServerPlayer var1, String var2) {
      MinecraftServer var3 = var0.getServer();
      if (var3 == null) {
         return null;
      }

      BlockPos var4 = findLandSpot(var0, var1, 500);
      if (var4 == null) {
         return null;
      }

      int var5 = var4.getX();
      int var6 = var4.getY();
      int var7 = var4.getZ();
      runCommand(var3, var0, var4, "fillbiome " + (var5 - 16) + " " + (var6 - 8) + " " + (var7 - 16) + " " + (var5 + 15) + " " + (var6 + 8) + " " + (var7 + 15) + " " + var2);
      return var4;
   }

   private static BlockPos findLandSpot(ServerLevel var2, ServerPlayer var0, int var1) {
      for (int var3 = 0; var3 < 8; var3++) {
         double var4 = (Math.PI * 2.0) * (double)var3 / 8.0;
         int var6 = var0.getBlockX() + (int)Math.round(Math.cos(var4) * (double)var1);
         int var7 = var0.getBlockZ() + (int)Math.round(Math.sin(var4) * (double)var1);
         var2.getChunk(var6 >> 4, var7 >> 4);
         int var8 = var2.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var6, var7);
         if (var8 <= var2.getMinY() + 2 || var8 >= var2.getMaxY() - 2) {
            continue;
         }

         if (!var2.getBlockState(new BlockPos(var6, var8 - 1, var7)).getFluidState().isEmpty()) {
            continue;
         }

         // 只选草方块/泥土类地表，保证樱花树与苍白橡树能正常生长
         if (!var2.getBlockState(new BlockPos(var6, var8 - 1, var7)).is(BlockTags.DIRT)) {
            continue;
         }

         String var9 = var2.getBiome(new BlockPos(var6, var8, var7))
            .unwrapKey()
            .map(var10 -> var10.identifier().getPath())
            .orElse("");
         if (var9.contains("ocean")
            || var9.contains("river")
            || var9.contains("beach")
            || var9.contains("desert")
            || var9.contains("badlands")
            || var9.contains("snow")
            || var9.contains("frozen")
            || var9.contains("icy")) {
            continue;
         }

         return new BlockPos(var6, var8, var7);
      }

      return null;
   }

   private static int runCommand(MinecraftServer var0, ServerLevel var1, BlockPos var2, String var3) {
      CommandSourceStack var4 = var0.createCommandSourceStack().withLevel(var1).withPosition(Vec3.atCenterOf(var2)).withSuppressedOutput();
      return executeCommand(var0, var4, var3);
   }

   /** 26.4：Commands 不再暴露 getDispatcher()，通过 CommandResultCallback 获取命令返回值。 */
   private static int executeCommand(MinecraftServer var0, CommandSourceStack var1, String var2) {
      int[] var3 = new int[]{0};
      CommandSourceStack var4 = var1.withCallback(new CommandResultCallback() {
         @Override
         public void onResult(boolean var1x, int var2x) {
            if (var1x) {
               var3[0] = var2x;
            }
         }
      });
      var0.getCommands().performPrefixedCommand(var4, var2);
      return var3[0];
   }

   // 深暗兜底：在 500 格外地下挖一间深板岩洞穴，改成 deep_dark 并铺幽匿块
   private static BlockPos createArtificialDeepDark(ServerLevel var2, ServerPlayer var0, int var1) {
      MinecraftServer var3 = var2.getServer();
      if (var3 == null) {
         return null;
      }

      BlockPos var4 = findLandSpot(var2, var0, var1);
      if (var4 == null) {
         return null;
      }

      int var5 = var4.getX();
      int var6 = var4.getZ();
      int var7 = Math.max(var2.getMinY() + 20, -44);
      var2.getChunk(var5 >> 4, var6 >> 4);
      BlockPos var8 = new BlockPos(var5, var7, var6);
      // 挖出 17×7×17 的洞穴，并铺深板岩地板与天花板
      runCommand(var3, var2, var8, "fill " + (var5 - 8) + " " + var7 + " " + (var6 - 8) + " " + (var5 + 8) + " " + (var7 + 6) + " " + (var6 + 8) + " air");
      runCommand(
         var3, var2, var8, "fill " + (var5 - 8) + " " + (var7 - 1) + " " + (var6 - 8) + " " + (var5 + 8) + " " + (var7 - 1) + " " + (var6 + 8) + " minecraft:deepslate"
      );
      runCommand(
         var3, var2, var8, "fill " + (var5 - 8) + " " + (var7 + 7) + " " + (var6 - 8) + " " + (var5 + 8) + " " + (var7 + 7) + " " + (var6 + 8) + " minecraft:deepslate"
      );
      // 群系覆盖整个洞穴及外围一圈
      runCommand(
         var3, var2, var8, "fillbiome " + (var5 - 8) + " " + (var7 - 8) + " " + (var6 - 8) + " " + (var5 + 8) + " " + (var7 + 16) + " " + (var6 + 8) + " minecraft:deep_dark"
      );
      ThreadLocalRandom var9 = ThreadLocalRandom.current();

      for (int var10 = 0; var10 < 80; var10++) {
         int var11 = var5 + var9.nextInt(17) - 8;
         int var12 = var6 + var9.nextInt(17) - 8;
         BlockPos var13 = new BlockPos(var11, var7 - 1, var12);
         if (!var2.getBlockState(var13).isAir()) {
            var2.setBlockAndUpdate(var13, Blocks.SCULK.defaultBlockState());
            if (var9.nextDouble() < 0.6) {
               var2.setBlockAndUpdate(var13.above(), Blocks.SCULK_VEIN.defaultBlockState());
            }
         }
      }

      var2.setBlockAndUpdate(new BlockPos(var5, var7, var6), Blocks.SCULK_CATALYST.defaultBlockState());
      var2.setBlockAndUpdate(new BlockPos(var5 - 4, var7, var6 + 3), Blocks.SCULK_SENSOR.defaultBlockState());
      var2.setBlockAndUpdate(new BlockPos(var5 + 5, var7, var6 - 2), Blocks.SCULK_SENSOR.defaultBlockState());
      return new BlockPos(var5, var7, var6);
   }

   private static BlockPos safeSurfaceSpot(ServerLevel var0, BlockPos var1) {
      var0.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
      int var2 = var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1.getX(), var1.getZ());
      int var3 = safeGroundY(var0, var1.getX(), var1.getZ(), var2 + 2);
      return var3 < 0 ? null : new BlockPos(var1.getX(), var3, var1.getZ());
   }

   private static void teleportSurface(ServerPlayer var0, ServerLevel var1, BlockPos var2, String var3) {
      var0.teleportTo(var1, var2.getX() + 0.5, var2.getY(), var2.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
      var0.resetFallDistance();
      var0.sendSystemMessage(Component.translatable(var3).withStyle(ChatFormatting.GOLD));
   }

   private static void summonTravelFrog(ServerPlayer var0) {
      spawnTravelFrog(var0, true);
   }

   private static void spawnTravelFrog(ServerPlayer var0, boolean var1) {
      if (var0.level() instanceof ServerLevel var2) {
         Frog var3 = (Frog)EntityTypes.FROG.create(var2, EntitySpawnReason.MOB_SUMMONED);
         if (var3 != null) {
            var3.setPos(var0.getX() + 1.0, var0.getY(), var0.getZ());
            var3.setCustomName(Component.literal("旅行青蛙"));
            var3.setCustomNameVisible(true);
            var3.setPersistenceRequired();
            var3.setPermanentlyInvulnerable(true);
            var2.addFreshEntity(var3);
            // 登记为召唤物：重抽海克斯 / 死亡清理时一并回收，避免永久无敌青蛙残留
            SUMMONED_PETS.computeIfAbsent(var0.getUUID(), var6 -> new ArrayList<>()).add(var3);
            if (var1) {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.frog_summon").withStyle(ChatFormatting.AQUA));
            }
         }
      }
   }

   public static void tradeFrog(ServerPlayer var0, Frog var1) {
      ItemStack var2 = var0.getMainHandItem();
      if (var2.getCount() >= 32 && var2.has(DataComponents.FOOD)) {
         ItemStack var3 = treasureMap(var0);
         if (var3 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.frog_none").withStyle(ChatFormatting.GRAY));
            return;
         }

         var2.shrink(32);
         var0.addItem(var3);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.frog_map").withStyle(ChatFormatting.GOLD));
         var1.discard();
      } else {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.frog_food").withStyle(ChatFormatting.GRAY));
      }
   }

   private static ItemStack treasureMap(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return null;
      } else {
         boolean var2 = var0.level().dimension() == Level.NETHER;
         ServerLevel var3 = var2 ? var1.getLevel(Level.NETHER) : gameLevel(var0);
         if (var3 == null) {
            return null;
         } else {
            TagKey<Structure>[] var4;
            String[] var5;
            int[] var6;
            String var7;
            if (var2) {
               var4 = new TagKey[]{BASTION_REMNANT, NETHER_FORTRESS, NETHER_RUINED_PORTAL};
               var5 = new String[]{"猪灵堡垒地图", "地狱堡垒地图", "废弃地狱门地图"};
               var6 = new int[]{1, 1, 1};
               var7 = "minecraft:fortress";
            } else {
               boolean var8 = var0.level()
                  .getBiome(var0.blockPosition())
                  .unwrapKey()
                  .map(var9 -> var9.identifier().getPath())
                  .orElse("")
                  .contains("dark_forest");
               var4 = new TagKey[]{
                  StructureTags.ON_TREASURE_MAPS,
                  StructureTags.EYE_OF_ENDER_LOCATED,
                  StructureTags.ON_WOODLAND_MANSION_MAPS,
                  StructureTags.VILLAGE,
                  ANCIENT_CITY,
                  PILLAGER_OUTPOST,
                  DESERT_PYRAMID,
                  JUNGLE_PYRAMID
               };
               var5 = new String[]{"沉船藏宝图", "末地遗迹地图", "林地府邸地图", "村庄地图", "幽匿城市地图", "前哨站地图", "沙漠神殿地图", "丛林神庙地图"};
               var6 = new int[]{5, 1, var8 ? 2 : 1, 3, 1, 2, 2, 2};
               var7 = "minecraft:village";
            }

            int var8 = 0;

            for (int var9 : var6) {
               var8 += var9;
            }

            boolean[] var18 = new boolean[var4.length];

            for (int var10 = 0; var10 < var4.length; var10++) {
               int var11 = ThreadLocalRandom.current().nextInt(var8);
               int var12 = -1;

               for (int var13 = 0; var13 < var4.length; var13++) {
                  if (!var18[var13]) {
                     if (var11 < var6[var13]) {
                        var12 = var13;
                        break;
                     }

                     var11 -= var6[var13];
                  }
               }

               if (var12 < 0) {
                  for (int var19 = 0; var19 < var4.length; var19++) {
                     if (!var18[var19]) {
                        var12 = var19;
                        break;
                     }
                  }
               }

               var18[var12] = true;
               var8 -= var6[var12];
               BlockPos var20 = var3.findNearestMapStructure(var4[var12], var0.blockPosition(), 100, false);
               if (var20 != null) {
                  return structureMap(var3, var20.getX(), var20.getZ(), var5[var12], structureDecoration(var3, var4[var12], var20));
               }
            }

            BlockPos var21 = generateStructureAt(var3, var0, var7, 200);
            return var21 == null
               ? null
               : structureMap(var3, var21.getX(), var21.getZ(), var2 ? "地狱堡垒地图" : "村庄地图", var2 ? MapDecorationTypes.RED_X : villageDecoration(var3, var21));
         }
      }
   }

   private static ItemStack structureMap(ServerLevel var0, int var1, int var2, String var3, Holder<MapDecorationType> var4) {
      ItemStack var5 = MapItem.create(var0, var1, var2, (byte)1, true, true);
      var5.set(DataComponents.CUSTOM_NAME, Component.literal(var3));
      // 未加载区块的 getHeight 会返回世界最低点：先加载区块再取高度
      var0.getChunk(var1 >> 4, var2 >> 4);
      MapItemSavedData.addTargetDecoration(
         var5, new BlockPos(var1, var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1, var2), var2), "+", var4
      );
      return var5;
   }

   // 26.3 为各类结构提供了专用地图图标：旅行青蛙按目标结构选择，找不到专用图标的仍用红叉
   private static Holder<MapDecorationType> structureDecoration(ServerLevel var0, TagKey<Structure> var1, BlockPos var2) {
      if (var1 == StructureTags.ON_TREASURE_MAPS) {
         return MapDecorationTypes.RED_X;
      } else if (var1 == StructureTags.EYE_OF_ENDER_LOCATED) {
         return MapDecorationTypes.TARGET_X;
      } else if (var1 == StructureTags.ON_WOODLAND_MANSION_MAPS) {
         return MapDecorationTypes.WOODLAND_MANSION;
      } else if (var1 == StructureTags.VILLAGE) {
         return villageDecoration(var0, var2);
      } else if (var1 == ANCIENT_CITY) {
         return MapDecorationTypes.ANCIENT_CITY;
      } else if (var1 == DESERT_PYRAMID) {
         return MapDecorationTypes.DESERT_PYRAMID;
      } else if (var1 == JUNGLE_PYRAMID) {
         return MapDecorationTypes.JUNGLE_TEMPLE;
      } else {
         // 前哨站、堡垒、要塞、废弃地狱门在 26.3 没有专用地图图标
         return MapDecorationTypes.RED_X;
      }
   }

   private static Holder<MapDecorationType> villageDecoration(ServerLevel var0, BlockPos var1) {
      var0.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
      int var2 = var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1.getX(), var1.getZ());
      Holder<Biome> var3 = var0.getBiome(new BlockPos(var1.getX(), var2, var1.getZ()));
      if (var3.is(Biomes.DESERT)) {
         return MapDecorationTypes.DESERT_VILLAGE;
      } else if (var3.is(Biomes.SAVANNA) || var3.is(Biomes.SAVANNA_PLATEAU) || var3.is(Biomes.WINDSWEPT_SAVANNA)) {
         return MapDecorationTypes.SAVANNA_VILLAGE;
      } else if (var3.is(Biomes.SNOWY_PLAINS) || var3.is(Biomes.SNOWY_TAIGA) || var3.is(Biomes.ICE_SPIKES)) {
         return MapDecorationTypes.SNOWY_VILLAGE;
      } else if (var3.is(Biomes.TAIGA) || var3.is(Biomes.OLD_GROWTH_PINE_TAIGA) || var3.is(Biomes.OLD_GROWTH_SPRUCE_TAIGA)) {
         return MapDecorationTypes.TAIGA_VILLAGE;
      } else {
         return MapDecorationTypes.PLAINS_VILLAGE;
      }
   }

   private static void amnesia(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         Bingo var2 = Bingo.get(var1.overworld());
         Team var3 = var2.getTeam(var0);
         // 只收集真正能被退回的格子：被任务护盾锁定的格子跳过，否则会静默失败却提示成功
         ArrayList<Team> var4 = new ArrayList<>();
         ArrayList<Integer> var5 = new ArrayList<>();

         for (Team var6 : var2.getTeams()) {
            if (var6 != var3) {
               for (int var9 = 0; var9 < 25; var9++) {
                  if (var6.completed(var9) && !isTaskShielded(var6, var2, var9)) {
                     var4.add(var6);
                     var5.add(var9);
                  }
               }
            }
         }

         if (var4.isEmpty()) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.amnesia_none").withStyle(ChatFormatting.GRAY));
            return;
         }

         int var10 = ThreadLocalRandom.current().nextInt(var4.size());
         Team var7 = var4.get(var10);
         int var8 = var5.get(var10);
         uncompleteSlot(var1, var2, var7, var8);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.amnesia", new Object[]{var2.task(var8).contentName(var1)}).withStyle(ChatFormatting.GOLD));
      }
   }

   private static boolean hasCompleted(Team var0) {
      for (int var1 = 0; var1 < 25; var1++) {
         if (var0.completed(var1)) {
            return true;
         }
      }

      return false;
   }

   private static int randomCompleted(Team var0) {
      ArrayList var1 = new ArrayList();

      for (int var2 = 0; var2 < 25; var2++) {
         if (var0.completed(var2)) {
            var1.add(var2);
         }
      }

      return var1.isEmpty() ? -1 : (Integer)var1.get(ThreadLocalRandom.current().nextInt(var1.size()));
   }

   private static void uncompleteSlot(MinecraftServer var0, Bingo var1, Team var2, int var3) {
      if (var3 >= 0) {
         // 任务护盾：被锁定的卡牌不会被退回
         if (isTaskShielded(var2, var1, var3)) {
            return;
         }

         ArrayList<Integer> var4 = new ArrayList<>();

         for (int var5 = 0; var5 < 25; var5++) {
            if (var2.completed(var5)) {
               var4.add(var5);
            }
         }

         clearTaskItems(var0, var1, var2, var3);
         var2.resetCompleted();

         for (int var6 : var4) {
            if (var6 != var3) {
               var2.complete(var6);
            }
         }

         // 占点/锁王模式：被退回的队伍在该格可能因其它队伍的占点而处于锁定状态，清除后才能重新完成
         releaseTeamSlotLock(var1, var2, var3);
         var1.markDirty(true);
         var1.checkWin();
      }
   }

   private static void releaseTeamSlotLock(Bingo var0, Team var1, int var2) {
      if (var2 < 0 || !(var0.getSettings().game().lockout() || var0.getSettings().game().winCondition() == WinCondition.LOCK)) {
         return;
      }

      unlockTeamSlot(var1, var2);
   }

   /** 把指定格子从队伍的锁定集合中移除，保留其它锁定格子。 */
   private static void unlockTeamSlot(Team var0, int var1) {
      if (var1 >= 0 && var0.locked(var1)) {
         ArrayList<Integer> var2 = new ArrayList<>();

         for (int var3 = 0; var3 < 25; var3++) {
            if (var0.locked(var3)) {
               var2.add(var3);
            }
         }

         var0.resetLocked();
         for (int var3 : var2) {
            if (var3 != var1) {
               var0.lock(var3);
            }
         }
      }
   }

   /**
    * 被封印/目标封锁退回的格子对该队上锁：ReBongo 的 checkCompleted 会跳过已锁定格子，
    * 从而打断“药水效果刷新 → 完成任务 → 被退回并全服广播 → 效果再次刷新 → …”的无限循环。
    */
   private static void lockBlockedSlot(Team var0, int var1) {
      if (!var0.locked(var1)) {
         var0.lock(var1);
      }
   }

   private static void releaseDeniedLocks(Bingo var0) {
      if (!DENY_LOCKED.isEmpty()) {
         for (Map.Entry<DyeColor, Integer> var1 : DENY_LOCKED.entrySet()) {
            Team var2 = var0.getTeam(var1.getKey());
            if (var2 != null) {
               unlockTeamSlot(var2, var1.getValue());
            }
         }

         DENY_LOCKED.clear();
      }
   }

   private static void clearTaskItems(MinecraftServer var0, Bingo var1, Team var2, int var3) {
      Task var4 = var1.task(var3);
      if (var4 != null) {
         Object var5 = taskElement(var4);
         if (var5 instanceof ItemStack var6) {
            for (ServerPlayer var10 : onlineTeamPlayers(var0, var2)) {
               removeMatchingItems(var10, var1x -> ItemStack.isSameItemSameComponents(var1x, var6));
            }
         } else if (var5 instanceof TagWithCount var7) {
            for (ServerPlayer var22 : onlineTeamPlayers(var0, var2)) {
               removeMatchingItems(var22, var1x -> var7.contains(var1x.getItem()));
            }
         } else if (var4.getType() == TaskTypeEnchantment.INSTANCE && var5 instanceof Identifier var8) {
            Registry var21 = var0.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Enchantment var23 = (Enchantment)var21.getValue(var8);
            if (var23 != null) {
               Holder var11 = var21.wrapAsHolder(var23);

               for (ServerPlayer var13 : onlineTeamPlayers(var0, var2)) {
                  boolean var14 = false;

                  for (ItemStack var16 : var13.getInventory().getNonEquipmentItems()) {
                     if (!var16.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(var11, var16) > 0) {
                        stripEnchantment(var16, var11);
                        var14 = true;
                     }
                  }

                  for (EquipmentSlot var18 : EquipmentSlot.values()) {
                     ItemStack var19 = var13.getItemBySlot(var18);
                     if (!var19.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(var11, var19) > 0) {
                        stripEnchantment(var19, var11);
                        var14 = true;
                     }
                  }

                  if (var14) {
                     var13.containerMenu.broadcastChanges();
                  }
               }
            }
         }
      }
   }

   private static void stripEnchantment(ItemStack var0, Holder<Enchantment> var1) {
      EnchantmentHelper.updateEnchantments(var0, var1x -> var1x.set(var1, 0));
   }

   private static void removeMatchingItems(ServerPlayer var0, Predicate<ItemStack> var1) {
      NonNullList var2 = var0.getInventory().getNonEquipmentItems();
      boolean var3 = false;

      for (int var4 = 0; var4 < var2.size(); var4++) {
         ItemStack var5 = (ItemStack)var2.get(var4);
         if (!var5.isEmpty() && var1.test(var5)) {
            var2.set(var4, ItemStack.EMPTY);
            var3 = true;
         }
      }

      if (var3) {
         var0.containerMenu.broadcastChanges();
      }
   }

   private static void giveIceBoots(ServerPlayer var0) {
      // 冰！：几种冰各 1-5 个 + 冰霜行者 I 铁靴
      ThreadLocalRandom var1 = ThreadLocalRandom.current();
      Item[] var2 = new Item[]{Items.ICE, Items.PACKED_ICE, Items.BLUE_ICE};

      for (Item var6 : var2) {
         var0.addItem(markHexGranted(new ItemStack(var6, 1 + var1.nextInt(5))));
      }

      Registry<Enchantment> var3 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      ItemStack var4 = new ItemStack(Items.IRON_BOOTS);
      var4.enchant(var3.wrapAsHolder((Enchantment)var3.getValueOrThrow(Enchantments.FROST_WALKER)), 1);
      var0.addItem(markHexGranted(var4));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.ice_boots").withStyle(ChatFormatting.AQUA));
   }

   private static void givePumpkins(ServerPlayer var0) {
      Team var1 = team(var0);
      if (var1 != null && var0.level() instanceof ServerLevel var2) {
         MinecraftServer var10 = var2.getServer();
         int var4 = 0;

         for (Team var6 : Bingo.get(var10.overworld()).getTeams()) {
            if (var6 != var1) {
               for (UUID var8 : var6.getPlayers()) {
                  ServerPlayer var9 = var10.getPlayerList().getPlayer(var8);
                  if (var9 != null) {
                     if (shieldBlocks(var9, "snow_pumpkin")) {
                        continue;
                     }

                     // 只备份一次真实头盔，避免重复施放时把诅咒南瓜当作备份覆盖掉原装备
                     PUMPKIN_HEADS.putIfAbsent(var8, var9.getItemBySlot(EquipmentSlot.HEAD).copy());
                     var9.setItemSlot(EquipmentSlot.HEAD, cursedPumpkin(var2));
                     var4++;
                  }
               }
            }
         }

         var0.sendSystemMessage(Component.translatable("hexbingo.msg.pumpkins", new Object[]{var4}).withStyle(ChatFormatting.GOLD));
      }
   }

   private static ItemStack cursedPumpkin(ServerLevel var0) {
      ItemStack var1 = new ItemStack(Items.CARVED_PUMPKIN);
      Registry<Enchantment> var2 = var0.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      var1.enchant(var2.wrapAsHolder((Enchantment)var2.getValueOrThrow(Enchantments.BINDING_CURSE)), 1);
      return var1;
   }

   public static boolean removePumpkin(ServerPlayer var0, ServerPlayer var1) {
      ItemStack var2 = PUMPKIN_HEADS.remove(var1.getUUID());
      if (var2 == null) {
         return false;
      }

      var1.setItemSlot(EquipmentSlot.HEAD, var2);
      var1.sendSystemMessage(Component.translatable("hexbingo.msg.pumpkin_off").withStyle(ChatFormatting.GREEN));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.pumpkin_off_other", new Object[]{var1.getDisplayName()}).withStyle(ChatFormatting.GREEN));
      return true;
   }

   public static void restorePumpkin(ServerPlayer var0) {
      ItemStack var1 = PUMPKIN_HEADS.remove(var0.getUUID());
      if (var1 != null) {
         var0.setItemSlot(EquipmentSlot.HEAD, var1);
      }
   }

   public static void enforcePumpkin(ServerPlayer var0) {
      if (PUMPKIN_HEADS.containsKey(var0.getUUID()) && !PUMPKIN_GUARD.get()) {
         if (!var0.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) {
            PUMPKIN_GUARD.set(Boolean.TRUE);

            try {
               var0.setItemSlot(EquipmentSlot.HEAD, cursedPumpkin((ServerLevel)var0.level()));
               if (var0.containerMenu.getCarried().is(Items.CARVED_PUMPKIN)) {
                  var0.containerMenu.setCarried(ItemStack.EMPTY);
               }

               for (int var1 = 0; var1 < var0.getInventory().getContainerSize(); var1++) {
                  ItemStack var2 = var0.getInventory().getItem(var1);
                  if (var2.is(Items.CARVED_PUMPKIN)) {
                     var2.shrink(1);
                     if (var2.isEmpty()) {
                        var0.getInventory().setItem(var1, ItemStack.EMPTY);
                     }
                     break;
                  }
               }

               var0.sendOverlayMessage(Component.translatable("hexbingo.msg.pumpkin_locked").withStyle(ChatFormatting.GRAY));
            } finally {
               PUMPKIN_GUARD.set(Boolean.FALSE);
            }
         }
      }
   }

   public static boolean removePumpkinSelf(ServerPlayer var0) {
      if (!PUMPKIN_HEADS.containsKey(var0.getUUID())) {
         return false;
      }

      Team var1 = team(var0);
      MinecraftServer var2 = var0.level().getServer();
      int var3 = 0;
      if (var1 != null && var2 != null) {
         for (UUID var5 : var1.getPlayers()) {
            if (var2.getPlayerList().getPlayer(var5) != null) {
               var3++;
            }
         }
      }

      if (var3 > 1) {
         var0.sendOverlayMessage(Component.translatable("hexbingo.msg.pumpkin_need_teammate").withStyle(ChatFormatting.GRAY));
         return false;
      }

      ItemStack var6 = PUMPKIN_HEADS.remove(var0.getUUID());
      if (var6 == null) {
         return false;
      }

      var0.setItemSlot(EquipmentSlot.HEAD, var6);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.pumpkin_self").withStyle(ChatFormatting.GREEN));
      return true;
   }

   private static void giveSpawnEggs(ServerPlayer var0) {
      ArrayList var1 = new ArrayList();

      for (Item var3 : BuiltInRegistries.ITEM) {
         if (var3 instanceof SpawnEggItem) {
            var1.add(var3);
         }
      }

      if (!var1.isEmpty()) {
         ThreadLocalRandom var4 = ThreadLocalRandom.current();

         for (int var5 = 0; var5 < 6; var5++) {
            var0.addItem(new ItemStack((ItemLike)var1.get(var4.nextInt(var1.size())), 1));
         }

         var0.sendSystemMessage(Component.translatable("hexbingo.msg.spawn_eggs").withStyle(ChatFormatting.GOLD));
      }
   }

   private static void spawnRavenParrot(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var2) {
         Parrot var1 = (Parrot)EntityTypes.PARROT.create(var2, EntitySpawnReason.MOB_SUMMONED);
         if (var1 != null) {
            var1.setPos(var0.getX() + 1.0, var0.getY(), var0.getZ());
            var1.setCustomName(Component.literal("乌鸦嘴"));
            var1.setCustomNameVisible(true);
            var1.setPersistenceRequired();
            var1.setPermanentlyInvulnerable(true);
            setVariant(var1, Parrot.class, "DATA_VARIANT_ID", Variant.GRAY.getId());
            var2.addFreshEntity(var1);
            // 登记召唤物，让鹦鹉真正留在世界里（之前同 tick discard 导致玩家永远看不到它）
            SUMMONED_PETS.computeIfAbsent(var0.getUUID(), var6 -> new ArrayList<>()).add(var1);
         }
      }
   }

   private static void ravenMouth(ServerPlayer var0) {
      spawnRavenParrot(var0);
      MinecraftServer var7 = var0.level().getServer();
      if (var7 != null) {
         Bingo var8 = Bingo.get(var7.overworld());
         Team var4 = var8.getTeam(var0);
         if (var4 != null) {
            ThreadLocalRandom var5 = ThreadLocalRandom.current();
            if (var5.nextBoolean() && hasCompleted(var4)) {
               int var9 = randomCompleted(var4);
               uncompleteSlot(var7, var8, var4, var9);
               var0.sendSystemMessage(
                  Component.translatable("hexbingo.msg.raven_bad", new Object[]{var8.task(var9).contentName(var7)}).withStyle(ChatFormatting.DARK_PURPLE)
               );
            } else {
               int var6 = randomIncomplete(var8, var4);
               if (var6 >= 0) {
                  completeTask(var7, var8, var4, var6);
                  var0.sendSystemMessage(
                     Component.translatable("hexbingo.msg.raven_good", new Object[]{var8.task(var6).contentName(var7)}).withStyle(ChatFormatting.LIGHT_PURPLE)
                  );
               }
            }
         }
      }
   }

   private static void updateFriendAura(ServerPlayer var0, String var1, int var2, HexEffect var3) {
      Team var4 = team(var0);
      if (var4 != null) {
         double var5 = var3.radius > 0.0 ? var3.radius : 8.0;
         int var7 = 0;

         for (UUID var9 : var4.getPlayers()) {
            if (!var9.equals(var0.getUUID())) {
               ServerPlayer var10 = var0.level().getServer().getPlayerList().getPlayer(var9);
               if (var10 != null && var10.level() == var0.level() && var10.distanceToSqr(var0) <= var5 * var5) {
                  var7++;
               }
            }
         }

         AttributeInstance var11 = var0.getAttribute(Attributes.MOVEMENT_SPEED);
         if (var11 != null) {
            if (var7 > 0) {
               var11.addOrUpdateTransientModifier(new AttributeModifier(modifierId(var1, var2), 0.02 * Math.min(var7, 5), Operation.ADD_MULTIPLIED_BASE));
               // 与「临门一脚」叠加时取最高：已有更强的急迫就不要降级覆盖
               MobEffectInstance var20 = var0.getEffect(MobEffects.HASTE);
               if (var20 == null || var20.getAmplifier() < 0 || var20.getAmplifier() == 0 && var20.getDuration() < 60) {
                  var0.addEffect(new MobEffectInstance(MobEffects.HASTE, 60, 0, true, false, false));
               }
            } else {
               var11.removeModifier(modifierId(var1, var2));
               // 只清理自己这份短时急迫 I，不要把「临门一脚」的急迫 II 一起移除
               MobEffectInstance var20 = var0.getEffect(MobEffects.HASTE);
               if (var20 != null && var20.getAmplifier() == 0 && var20.getDuration() <= 60) {
                  var0.removeEffect(MobEffects.HASTE);
               }
            }
         }
      }
   }

   private static void tickFlowersWalk(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         BlockPos var5 = var0.blockPosition();
         BlockState var3 = var1.getBlockState(var5);
         if (var1.getBlockState(var5.below()).is(Blocks.GRASS_BLOCK)
            && (var3.isAir() || var3.is(Blocks.SHORT_GRASS))
            && ThreadLocalRandom.current().nextDouble() < 0.5) {
            ItemLike[] var4 = new ItemLike[]{
               Blocks.DANDELION,
               Blocks.POPPY,
               Blocks.AZURE_BLUET,
               Blocks.OXEYE_DAISY,
               Blocks.CORNFLOWER,
               Blocks.RED_TULIP,
               Blocks.ORANGE_TULIP,
               Blocks.WHITE_TULIP,
               Blocks.PINK_TULIP
            };
            var1.setBlockAndUpdate(var5, ((Block)var4[ThreadLocalRandom.current().nextInt(var4.length)]).defaultBlockState());
         }
      }
   }

   private static void commonWealth(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         ArrayList<ServerPlayer> var2 = new ArrayList<>();

         for (ServerPlayer var4 : var1.getPlayerList().getPlayers()) {
            if (!var4.isSpectator()) {
               var2.add(var4);
            }
         }

         if (var2.isEmpty()) {
            return;
         }

         ArrayList<ItemStack> var9 = new ArrayList<>();

         for (ServerPlayer var5 : var2) {
            for (int var6 = 0; var6 < var5.getInventory().getContainerSize(); var6++) {
               ItemStack var7 = var5.getInventory().getItem(var6);
               // 玻璃大炮的锁定槽标记留在原位，不被共同富裕洗走
               if (!var7.isEmpty() && !isBoundItem(var7) && !isLockMarker(var7)) {
                  var9.add(var7.copy());
                  var5.getInventory().setItem(var6, ItemStack.EMPTY);
               }
            }

            var5.containerMenu.broadcastChanges();
         }

         Collections.shuffle(var9, ThreadLocalRandom.current());
         int var11 = 0;

         for (ItemStack var14 : var9) {
            if (!var14.isEmpty()) {
               ServerPlayer var16 = (ServerPlayer)var2.get(var11 % var2.size());
               ItemStack var8 = var14.copy();
               if (!var16.getInventory().add(var8)) {
                  var16.drop(var8, false, Prediction.SERVER_ONLY);
               }

               var11++;
            }
         }

         for (ServerPlayer var15 : var2) {
            var15.containerMenu.broadcastChanges();
            var15.sendSystemMessage(Component.translatable("hexbingo.msg.common_wealth").withStyle(ChatFormatting.GOLD));
         }
      }
   }

   private static void chaosShift(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         HexGameData var2 = HexGameData.get(var1);
         if (var2.hexesLocked()) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.hex_locked").withStyle(ChatFormatting.DARK_GRAY));
            return;
         }

         ArrayList<Hex> var3 = new ArrayList<>();

         for (Hex var5 : HexRegistry.all()) {
            if (!var2.hexes(var0.getUUID()).contains(var5.id())
               && !var5.id().equals(HexRegistry.OFFER_UPGRADE)
               && !var5.id().equals(HexRegistry.ASCETIC)
               && !var5.id().equals(HexRegistry.ALL_MINE)
               && !(isEndExiled(var0) && var5.id().equals("star_voyage"))) {
               var3.add(var5);
            }
         }

         if (!var3.isEmpty()) {
            ThreadLocalRandom var8 = ThreadLocalRandom.current();
            ArrayList<Hex> var9 = new ArrayList<>();

            for (int var6 = 0; var6 < 2 && !var3.isEmpty(); var6++) {
               var9.add((Hex)var3.remove(var8.nextInt(var3.size())));
            }

            for (Hex var7 : var9) {
               if (var2.addHex(var0.getUUID(), var7.id())) {
                  var2.markGranted(var0.getUUID(), var7.id(), "transformed");
               }

               apply(var0, var7);
            }

            var0.sendSystemMessage(
               Component.translatable(
                     "hexbingo.msg.chaos",
                     new Object[]{
                        Component.translatable("hexbingo.hex." + ((Hex)var9.get(0)).id() + ".name"),
                        var9.size() > 1 ? Component.translatable("hexbingo.hex." + ((Hex)var9.get(1)).id() + ".name") : Component.empty()
                     }
                  )
                  .withStyle(ChatFormatting.LIGHT_PURPLE)
            );
         }
      }
   }

   private static int safeGroundY(ServerLevel var0, int var1, int var2, int var3) {
      var0.getChunk(var1 >> 4, var2 >> 4);

      for (int var4 = Math.min(var3, var0.getMaxY() - 2); var4 > var0.getMinY() + 1; var4--) {
         BlockState var5 = var0.getBlockState(new BlockPos(var1, var4 - 1, var2));
         if (!var5.isAir()
            && var5.getFluidState().isEmpty()
            && !var5.is(Blocks.BEDROCK)
            && !var5.is(BlockTags.LEAVES)
            && var0.getBlockState(new BlockPos(var1, var4, var2)).isAir()
            && var0.getBlockState(new BlockPos(var1, var4 + 1, var2)).isAir()) {
            return var4;
         }
      }

      return -1;
   }

   private static void startNetherStart(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         ServerLevel var2 = var1.getLevel(Level.NETHER);
         if (var2 != null) {
            int var3 = Mth.floor(var0.getX() / 8.0);
            int var4 = Mth.floor(var0.getZ() / 8.0);
            int var5 = safeGroundY(var2, var3, var4, 120);
            if (var5 < 0) {
               var5 = 100;
            }

            buildNetherPlatform(var2, var3, var5, var4);
            NETHER_ORIGIN.put(var0.getUUID(), new TeleportOrigin(var0.level().dimension(), var0.getX(), var0.getY(), var0.getZ()));
            var0.teleportTo(var2, var3 + 0.5, var5, var4 + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
            NETHER_SENT.add(var0.getUUID());
            NETHER_ESCAPED.remove(var0.getUUID());
            NETHER_DIED.remove(var0.getUUID());
            NETHER_DEATH_POS.remove(var0.getUUID());
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.nether_start").withStyle(ChatFormatting.RED));
         }
      }
   }

   /** 在指定坐标铺 3x3 圆石落脚平台，供进入地狱与死亡重生使用。 */
   private static void buildNetherPlatform(ServerLevel var0, int var1, int var2, int var3) {
      for (int var4 = -1; var4 <= 1; var4++) {
         for (int var5 = -1; var5 <= 1; var5++) {
            var0.setBlockAndUpdate(new BlockPos(var1 + var4, var2 - 1, var3 + var5), Blocks.COBBLESTONE.defaultBlockState());
            var0.setBlockAndUpdate(new BlockPos(var1 + var4, var2, var3 + var5), Blocks.AIR.defaultBlockState());
            var0.setBlockAndUpdate(new BlockPos(var1 + var4, var2 + 1, var3 + var5), Blocks.AIR.defaultBlockState());
         }
      }
   }

   /** 地狱无门闯进来：在地狱死亡时记录，重生后送回地狱，死亡不能作为返回主世界的解除条件。 */
   public static void onNetherDeath(ServerPlayer var0) {
      if (var0.level().dimension() == Level.NETHER && isNetherLocked(var0)) {
         NETHER_DIED.add(var0.getUUID());
         NETHER_DEATH_POS.put(var0.getUUID(), var0.blockPosition());
      }
   }

   public static void onNetherRespawn(ServerPlayer var0) {
      if (!NETHER_DIED.remove(var0.getUUID())) {
         return;
      }

      BlockPos var1 = NETHER_DEATH_POS.remove(var0.getUUID());
      if (!isNetherLocked(var0)) {
         return;
      }

      // 重生点仍在地狱（重生锚）：保持原位即可，限制继续生效
      if (var0.level().dimension() == Level.NETHER) {
         return;
      }

      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      ServerLevel var3 = var2.getLevel(Level.NETHER);
      if (var3 == null) {
         return;
      }

      int var4 = var1 != null ? var1.getX() : Mth.floor(var0.getX() / 8.0);
      int var5 = var1 != null ? var1.getZ() : Mth.floor(var0.getZ() / 8.0);
      int var6 = safeGroundY(var3, var4, var5, 120);
      if (var6 < 0) {
         var6 = 100;
      }

      buildNetherPlatform(var3, var4, var6, var5);
      var0.teleportTo(var3, var4 + 0.5, var6, var5 + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
      var0.resetFallDistance();
      var0.setRemainingFireTicks(0);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.nether_death_return").withStyle(ChatFormatting.RED));
   }

   public static boolean isNetherLocked(ServerPlayer var0) {
      return hasHex(var0, "nether_start") && NETHER_SENT.contains(var0.getUUID()) && !NETHER_ESCAPED.contains(var0.getUUID());
   }

   private static void randomBingo(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         Bingo var2 = Bingo.get(var1.overworld());
         Team var3 = var2.getTeam(var0);
         if (var3 != null) {
            int var4 = -1;
            if (ThreadLocalRandom.current().nextDouble() < 0.85 && hasCompleted(var3)) {
               var4 = randomCompleted(var3);
            } else {
               var4 = randomIncomplete(var2, var3);
               if (var4 >= 0) {
                  completeTask(var1, var2, var3, var4);
               }
            }

            if (var4 < 0) {
               var4 = randomCompleted(var3);
            }

            if (var4 >= 0) {
               var0.sendSystemMessage(
                  Component.translatable("hexbingo.msg.random_bingo", new Object[]{var2.task(var4).contentName(var1)}).withStyle(ChatFormatting.LIGHT_PURPLE)
               );
            } else {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.random_bingo_none").withStyle(ChatFormatting.GRAY));
            }
         }
      }
   }

   private static void teleportToStructure(ServerPlayer var0, ServerLevel var5, TagKey<Structure> var1, String var2, String var3, String var4) {
      if (handleExiledStructure(var0, var5, var1, var4)) {
         return;
      }
      BlockPos var6 = var5.findNearestMapStructure(var1, var0.blockPosition(), 100, false);
      if (var6 == null) {
         if (!generateStructure(var0, var5, var4, var2)) {
            var0.sendSystemMessage(Component.translatable(var3).withStyle(ChatFormatting.GRAY));
         }
      } else {
         // /locate 返回的 Y 恒为 0，必须取结构包围盒中心，否则地下结构会把玩家放到正上方地表
         BlockPos var7 = structureCenter(var5, var6, var1);
         BlockPos var8 = null;
         if ("minecraft:ruined_portal".equals(var4)) {
            // 废弃地狱门：先按黑曜石/地狱岩/金块等特征方块锁定传送门本体
            BlockPos var16 = findNearbyBlock(
               var5,
               var7 == null ? new BlockPos(var6.getX(), 32, var6.getZ()) : var7,
               12,
               var7 == null ? 96 : 32,
               HexEffects::isRuinedPortalBlock
            );
            if (var16 != null) {
               var8 = findSpotNear(var5, var16, 6, 4);
            }
         }

         if (var8 == null) {
            var8 = var7 == null ? null : findSpotNear(var5, var7, 24, 8);
         }
         if (var8 != null) {
            var0.teleportTo(var5, var8.getX() + 0.5, var8.getY(), var8.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
            var0.resetFallDistance();
            var0.sendSystemMessage(Component.translatable(var2).withStyle(ChatFormatting.GOLD));
         } else {
            // 未加载区块的 getHeight 会返回世界最低点：先加载区块再取高度
            var5.getChunk(var6.getX() >> 4, var6.getZ() >> 4);
            int var9 = var5.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var6.getX(), var6.getZ());
            boolean var10 = !var5.getBlockState(new BlockPos(var6.getX(), var9 - 1, var6.getZ())).getFluidState().isEmpty();
            if (var10) {
               // 水下结构（沉船/海底废弃门）找不到干燥落脚点：直接传送到水面上方
               var0.teleportTo(var5, var6.getX() + 0.5, var9 + 1, var6.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
               var0.resetFallDistance();
               var0.sendSystemMessage(Component.translatable(var2).withStyle(ChatFormatting.GOLD));
            } else {
               BlockPos var11 = safeSurfaceSpot(var5, var6);
               if (var11 != null) {
                  var0.teleportTo(var5, var11.getX() + 0.5, var11.getY(), var11.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
                  var0.resetFallDistance();
                  var0.sendSystemMessage(Component.translatable(var2).withStyle(ChatFormatting.GOLD));
               } else if (!generateStructure(var0, var5, var4, var2)) {
                  var0.sendSystemMessage(Component.translatable(var3).withStyle(ChatFormatting.GRAY));
               }
            }
         }
      }
   }

   // 由 /locate 返回的区块坐标反查结构实际包围盒中心（locate 的 Y 恒为 0）；按目标结构标签过滤，避免选中相邻的其它结构
   private static boolean isTeleportExiled(ServerPlayer var0) {
      return exileOrigin(var0) != null;
   }

   private static TeleportOrigin exileOrigin(ServerPlayer var0) {
      UUID var1 = var0.getUUID();
      ExileState var2 = END_EXILE.get(var1);
      if (var2 != null) {
         return new TeleportOrigin(var2.dimension(), var2.x(), var2.y(), var2.z());
      }
      BanishState var3 = BANISHED.get(var1);
      if (var3 != null) {
         return new TeleportOrigin(var3.dimension, var3.x, var3.y, var3.z);
      }
      if (NETHER_SENT.contains(var1) && !NETHER_ESCAPED.contains(var1)) {
         TeleportOrigin var4 = NETHER_ORIGIN.get(var1);
         if (var4 != null) {
            return var4;
         }
      }
      return null;
   }

   private static BlockPos originPos(TeleportOrigin var0, ServerLevel var1) {
      double var2 = var0.x();
      double var4 = var0.z();
      boolean var6 = var0.dimension().equals(Level.NETHER);
      boolean var7 = var1.dimension().equals(Level.NETHER);
      if (!var6 && var7) {
         var2 /= 8.0;
         var4 /= 8.0;
      } else if (var6 && !var7) {
         var2 *= 8.0;
         var4 *= 8.0;
      }
      return BlockPos.containing(var2, var0.y(), var4);
   }

   /**
    * Exiled players cannot be teleported: find/generate the structure from the
    * saved pre-exile position and only give the player a map.
    */
   private static boolean handleExiledStructure(ServerPlayer var0, ServerLevel var1, TagKey<Structure> var2, String var3) {
      TeleportOrigin var4 = exileOrigin(var0);
      if (var4 == null) {
         return false;
      }

      BlockPos var5 = originPos(var4, var1);
      BlockPos var6 = var1.findNearestMapStructure(var2, var5, 100, false);
      if (var6 == null) {
         var6 = generateStructurePosition(var1, var5.getX(), var5.getZ(), var3);
      }
      if (var6 == null) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.exile_structure_none").withStyle(ChatFormatting.GRAY));
         return true;
      }

      BlockPos var7 = structureCenter(var1, var6, var2);
      if (var7 != null) {
         var6 = var7;
      }
      var0.addItem(structureMap(var1, var6));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.exile_structure_map").withStyle(ChatFormatting.GOLD));
      return true;
   }

   private static ItemStack structureMap(ServerLevel var0, BlockPos var1) {
      var0.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
      ItemStack var2 = MapItem.create(var0, var1.getX(), var1.getZ(), (byte)1, true, true);
      var2.set(DataComponents.CUSTOM_NAME, Component.translatable("hexbingo.item.exile_structure_map"));
      int var3 = var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1.getX(), var1.getZ());
      MapItemSavedData.addTargetDecoration(var2, new BlockPos(var1.getX(), var3, var1.getZ()), "+", MapDecorationTypes.RED_X);
      return var2;
   }

   private static BlockPos generateStructurePosition(ServerLevel var0, int var1, int var2, String var3) {
      if (var3.equals("minecraft:shipwreck")) {
         return generateShipwreckAt(var0, var1, var2, 250);
      } else {
         return var3.equals("minecraft:trial_chambers")
            ? generateTrialChambers(var0, var1, var2, 200)
            : generateStructureAt(var0, var1, var2, var3, 200);
      }
   }

   // 由 /locate 返回的区块坐标反查结构实际包围盒中心（locate 的 Y 恒为 0）；按目标结构标签过滤，避免选中相邻的其它结构
   private static BlockPos structureCenter(ServerLevel var0, BlockPos var1, TagKey<Structure> var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;
      Registry<Structure> var5 = var0.registryAccess().lookupOrThrow(Registries.STRUCTURE);
      net.minecraft.core.HolderSet<Structure> var6 = var5.get(var2).orElseThrow();

      for (int var7 = -1; var7 <= 1; var7++) {
         for (int var8 = -1; var8 <= 1; var8++) {
            ChunkAccess var9 = var0.getChunk((var1.getX() >> 4) + var7, (var1.getZ() >> 4) + var8, ChunkStatus.STRUCTURE_STARTS);

            for (StructureStart var11 : var9.getAllStarts().values()) {
               if (!var11.getPieces().isEmpty() && var6.contains(var5.wrapAsHolder(var11.getStructure()))) {
                  BoundingBox var12 = var11.getBoundingBox();
                  BlockPos var13 = var12.getCenter();
                  double var14 = var13.distSqr(var1);
                  if (var14 < var4) {
                     var4 = var14;
                     var3 = var13;
                  }
               }
            }
         }
      }

      return var3;
   }

   // 在目标点附近寻找安全落脚点：两格空气、脚下为固体，优先靠近目标 Y
   private static BlockPos findSpotNear(ServerLevel var0, BlockPos var1, int var2, int var3) {
      for (int var4 = 0; var4 <= var2; var4++) {
         for (int var5 = 0; var5 < 2; var5++) {
            if (var4 != 0 || var5 != 1) {
               int var6 = var5 == 0 ? var1.getY() - var4 : var1.getY() + var4;
               if (var6 >= var0.getMinY() + 2 && var6 <= var0.getMaxY() - 2) {
                  for (int var7 = -var3; var7 <= var3; var7 += 2) {
                     for (int var8 = -var3; var8 <= var3; var8 += 2) {
                        BlockPos var9 = new BlockPos(var1.getX() + var7, var6, var1.getZ() + var8);
                        BlockState var10 = var0.getBlockState(var9.below());
                        if (var0.getBlockState(var9).isAir()
                           && var0.getBlockState(var9.above()).isAir()
                           && !var10.isAir()
                           && var10.getFluidState().isEmpty()
                           && !var10.is(Blocks.BEDROCK)
                           && !var10.is(BlockTags.LEAVES)) {
                           return var9;
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   // 废弃地狱门：黑曜石、哭泣的黑曜石、地狱岩、金块、岩浆块、地狱砖与石砖
   private static boolean isRuinedPortalBlock(BlockState var0) {
      return var0.is(Blocks.OBSIDIAN)
         || var0.is(Blocks.CRYING_OBSIDIAN)
         || var0.is(Blocks.NETHERRACK)
         || var0.is(Blocks.GOLD_BLOCK)
         || var0.is(Blocks.MAGMA_BLOCK)
         || var0.is(Blocks.NETHER_BRICKS)
         || var0.is(Blocks.STONE_BRICKS)
         || var0.is(Blocks.CHISELED_STONE_BRICKS);
   }

   // 试炼大厅：凝灰岩类方块、涂蜡铜块、铜格栅与铜灯
   private static boolean isTrialChamberBlock(BlockState var0) {
      String var1 = var0.getBlock().getDescriptionId();
      return var1.contains("tuff")
         || var1.contains("copper_grate")
         || var1.contains("copper_bulb")
         || var1.contains("waxed") && var1.contains("copper");
   }

   // 在定位点附近扫描特征方块，返回距离最近的一个
   private static BlockPos findNearbyBlock(ServerLevel var0, BlockPos var1, int var2, int var3, Predicate<BlockState> var4) {
      for (int var5 = -1; var5 <= 1; var5++) {
         for (int var6 = -1; var6 <= 1; var6++) {
            var0.getChunk((var1.getX() >> 4) + var5, (var1.getZ() >> 4) + var6);
         }
      }

      int var5 = Math.max(var0.getMinY() + 1, var1.getY() - var3);
      int var6 = Math.min(var0.getMaxY() - 2, var1.getY() + var3);
      BlockPos var7 = null;
      double var8 = Double.MAX_VALUE;

      for (int var10 = -var2; var10 <= var2; var10 += 2) {
         for (int var11 = -var2; var11 <= var2; var11 += 2) {
            for (int var12 = var5; var12 <= var6; var12++) {
               BlockPos var13 = new BlockPos(var1.getX() + var10, var12, var1.getZ() + var11);
               if (var4.test(var0.getBlockState(var13))) {
                  double var14 = var13.distSqr(var1);
                  if (var14 < var8) {
                     var8 = var14;
                     var7 = var13;
                  }
               }
            }
         }
      }

      return var7;
   }

   private static boolean generateStructure(ServerPlayer var0, ServerLevel var1, String var2, String var3) {
      BlockPos var4 = var2.equals("minecraft:shipwreck") ? generateShipwreckAt(var1, var0, 250) : generateStructureAt(var1, var0, var2, 200);
      if (var4 == null) {
         return false;
      } else {
         int var5 = safeGroundY(var1, var4.getX(), var4.getZ(), var4.getY() + 3);
         if (var5 < 0) {
            var5 = var4.getY() + 1;
         }

         var0.teleportTo(var1, var4.getX() + 0.5, var5, var4.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
         var0.sendSystemMessage(Component.translatable(var3).withStyle(ChatFormatting.GOLD));
         return true;
      }
   }

   // 致敬爱情兜底：沉船只在海洋/沙滩生物群系可放置，故由近及远搜寻合适位置再生成
   private static BlockPos generateShipwreckAt(ServerLevel var2, ServerPlayer var0, int var1) {
      return generateShipwreckAt(var2, var0.getBlockX(), var0.getBlockZ(), var1);
   }

   private static BlockPos generateShipwreckAt(ServerLevel var2, int var4, int var5, int var1) {
      MinecraftServer var3 = var2.getServer();
      if (var3 == null) {
         return null;
      }

      for (int var6 = 8; var6 <= var1; var6 += 8) {
         int var7 = Math.max(12, var6 / 2);

         for (int var8 = 0; var8 < var7; var8++) {
            double var9 = (double)var8 * Math.PI * 2.0 / (double)var7;
            int var10 = var4 + (int)Math.round(Math.cos(var9) * (double)var6);
            int var11 = var5 + (int)Math.round(Math.sin(var9) * (double)var6);
            Holder<Biome> var12 = var2.getBiome(new BlockPos(var10, 64, var11));
            boolean var13 = var12.is(BiomeTags.IS_OCEAN);
            boolean var14 = var12.is(BiomeTags.IS_BEACH);
            if (!var13 && !var14) {
               continue;
            }

            var2.getChunk(var10 >> 4, var11 >> 4);
            int var15 = var2.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var10, var11);
            BlockPos var16 = new BlockPos(var10, var15, var11);
            String var17 = var13 ? "minecraft:shipwreck" : "minecraft:shipwreck_beached";
            CommandSourceStack var18 = var3.createCommandSourceStack().withLevel(var2).withPosition(Vec3.atCenterOf(var16)).withSuppressedOutput();
            int var19 = executeCommand(var3, var18, "place structure " + var17 + " " + var10 + " " + var15 + " " + var11);

            if (var19 > 0) {
               return var16;
            }
         }
      }

      return null;
   }

   // 种子礼包：随机种子 1-8 个
   private static void giveSeedGift(ServerPlayer var0) {
      Item[] var1 = new Item[]{Items.WHEAT_SEEDS, Items.CARROT, Items.POTATO, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS};
      ThreadLocalRandom var2 = ThreadLocalRandom.current();
      int var3 = 0;

      for (int var4 = 0; var4 < var1.length; var4++) {
         if (var2.nextDouble() < 0.75) {
            int var5 = 1 + var2.nextInt(8);
            var0.addItem(new ItemStack(var1[var4], var5));
            var3 += var5;
         }
      }

      if (var3 == 0) {
         var3 = 1 + var2.nextInt(8);
         var0.addItem(new ItemStack(Items.WHEAT_SEEDS, var3));
      }

      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.seed_gift", new Object[]{Component.literal(Integer.toString(var3))}).withStyle(ChatFormatting.GOLD)
      );
   }

   // 考古刷：不可损坏刷子
   private static void giveBrush(ServerPlayer var0) {
      ItemStack var1 = new ItemStack(Items.BRUSH);
      var1.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
      var0.addItem(var1);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.brush_gift").withStyle(ChatFormatting.GOLD));
   }

   // 免疫护盾：消耗一次护盾并进入 60 秒冷却
   private static boolean shieldBlocks(ServerPlayer var0, String var1) {
      if (!hasHex(var0, "immunity_shield")) {
         return false;
      }

      long var2 = System.currentTimeMillis();
      Long var4 = SHIELD_READY.get(var0.getUUID());
      if (var4 != null && var2 < var4) {
         return false;
      }

      SHIELD_READY.put(var0.getUUID(), var2 + SHIELD_COOLDOWN_MS);
      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.shield_block", new Object[]{Component.translatable("hexbingo.hex." + var1 + ".name")})
            .withStyle(ChatFormatting.AQUA)
      );
      return true;
   }

   // 九九八十一难：定位或生成试炼大厅并安全传送
   private static void teleportTrialChambers(ServerPlayer var0) {
      MinecraftServer var6 = var0.level().getServer();
      ServerLevel var1 = var6 == null ? null : gameLevel(var0);
      if (var1 == null) {
         return;
      }

      if (handleExiledStructure(var0, var1, TRIAL_CHAMBERS, "minecraft:trial_chambers")) {
         return;
      }
      BlockPos var2 = var1.findNearestMapStructure(TRIAL_CHAMBERS, var0.blockPosition(), 100, false);
      if (var2 != null) {
         // 先按涂蜡铜块/凝灰岩等特征方块锁定试炼大厅内部，再找安全落脚点
         BlockPos var7 = structureCenter(var1, var2, TRIAL_CHAMBERS);
         BlockPos var8 = findNearbyBlock(
            var1,
            var7 == null ? new BlockPos(var2.getX(), 0, var2.getZ()) : var7,
            var7 == null ? 48 : 24,
            var7 == null ? 128 : 32,
            HexEffects::isTrialChamberBlock
         );
         BlockPos var3 = var8 == null ? null : findSpotNear(var1, var8, 8, 6);
         if (var3 == null) {
            var3 = findUndergroundSpot(var1, var2);
         }
         if (var3 != null) {
            teleportUnderground(var0, var1, var3);
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.trial_chambers").withStyle(ChatFormatting.GOLD));
            return;
         }
      }

      BlockPos var4 = generateTrialChambers(var1, var0, 200);
      if (var4 == null) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.trial_chambers_fail").withStyle(ChatFormatting.GRAY));
      } else {
         BlockPos var5 = findUndergroundSpot(var1, var4);
         if (var5 == null) {
            var5 = carveSafeSpot(var1, var4);
         }

         teleportUnderground(var0, var1, var5);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.trial_chambers").withStyle(ChatFormatting.GOLD));
      }
   }

   private static void teleportUnderground(ServerPlayer var0, ServerLevel var1, BlockPos var2) {
      var0.teleportTo(var1, var2.getX() + 0.5, var2.getY(), var2.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
      var0.resetFallDistance();
      var0.setRemainingFireTicks(0);
   }

   private static BlockPos findUndergroundSpot(ServerLevel var0, BlockPos var1) {
      int var2 = var0.getMinY() + 1;
      int[] var4 = new int[]{16, 32};

      for (int var5 : var4) {
         for (int var6 = -var5; var6 <= var5; var6 += 2) {
            for (int var7 = -var5; var7 <= var5; var7 += 2) {
               int var8 = var1.getX() + var6;
               int var9 = var1.getZ() + var7;
               var0.getChunk(var8 >> 4, var9 >> 4);

               // 试炼大厅生成在地底，从 Y=-5 向下找「脚下凝灰岩/铜地板 + 头顶两格空气」的内部落脚点
               for (int var12 = -5; var12 >= var2; var12--) {
                  BlockPos var13 = new BlockPos(var8, var12, var9);
                  if (var0.getBlockState(var13).isAir() && var0.getBlockState(var13.above()).isAir()) {
                     BlockState var14 = var0.getBlockState(var13.below());
                     if (isTrialFloor(var14)) {
                        return var13;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean isTrialFloor(BlockState var0) {
      String var1 = var0.getBlock().getDescriptionId();
      return var1.contains("tuff") || var1.contains("copper");
   }

   private static BlockPos carveSafeSpot(ServerLevel var0, BlockPos var1) {
      for (int var2 = -1; var2 <= 1; var2++) {
         for (int var3 = -1; var3 <= 1; var3++) {
            var0.setBlockAndUpdate(new BlockPos(var1.getX() + var2, var1.getY() - 1, var1.getZ() + var3), Blocks.COBBLESTONE.defaultBlockState());
            var0.setBlockAndUpdate(new BlockPos(var1.getX() + var2, var1.getY(), var1.getZ() + var3), Blocks.AIR.defaultBlockState());
            var0.setBlockAndUpdate(new BlockPos(var1.getX() + var2, var1.getY() + 1, var1.getZ() + var3), Blocks.AIR.defaultBlockState());
         }
      }

      return var1;
   }

   private static BlockPos generateTrialChambers(ServerLevel var2, ServerPlayer var0, int var1) {
      return generateTrialChambers(var2, var0.getBlockX(), var0.getBlockZ(), var1);
   }

   private static BlockPos generateTrialChambers(ServerLevel var2, int var8x, int var9x, int var1) {
      MinecraftServer var3 = var2.getServer();
      if (var3 == null) {
         return null;
      }

      ThreadLocalRandom var4 = ThreadLocalRandom.current();

      for (int var5 = 0; var5 < 8; var5++) {
         double var6 = var4.nextDouble() * Math.PI * 2.0;
         int var8 = var8x + (int)Math.round(Math.cos(var6) * (double)var1);
         int var9 = var9x + (int)Math.round(Math.sin(var6) * (double)var1);
         var2.getChunk(var8 >> 4, var9 >> 4);
         int var11 = -40;
         BlockPos var12 = new BlockPos(var8, var11, var9);
         CommandSourceStack var13 = var3.createCommandSourceStack().withLevel(var2).withPosition(Vec3.atCenterOf(var12)).withSuppressedOutput();
         int var14 = executeCommand(var3, var13, "place structure minecraft:trial_chambers " + var8 + " " + var11 + " " + var9);

         if (var14 > 0) {
            return var12;
         }
      }

      return null;
   }

   private static BlockPos generateStructureAt(ServerLevel var3, ServerPlayer var0, String var1, int var2) {
      return generateStructureAt(var3, var0.getBlockX(), var0.getBlockZ(), var1, var2);
   }

   private static BlockPos generateStructureAt(ServerLevel var3, int var9x, int var10x, String var1, int var2) {
      MinecraftServer var4 = var3.getServer();
      if (var4 == null) {
         return null;
      } else {
         ThreadLocalRandom var5 = ThreadLocalRandom.current();

         for (int var6 = 0; var6 < 8; var6++) {
            double var7 = var5.nextDouble() * Math.PI * 2.0;
            int var9 = var9x + (int)Math.round(Math.cos(var7) * (double)var2);
            int var10 = var10x + (int)Math.round(Math.sin(var7) * (double)var2);
            var3.getChunk(var9 >> 4, var10 >> 4);
            int var11 = var3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var9, var10);
            BlockPos var12 = new BlockPos(var9, var11, var10);
            String var13 = structureForBiome(var1, var3, var12);
            CommandSourceStack var14 = var4.createCommandSourceStack().withLevel(var3).withPosition(Vec3.atCenterOf(var12)).withSuppressedOutput();
            int var15 = executeCommand(var4, var14, "place structure " + var13 + " " + var9 + " " + var11 + " " + var10);

            if (var15 > 0) {
               return var12;
            }
         }

         return null;
      }
   }

   private static String structureForBiome(String var0, ServerLevel var1, BlockPos var2) {
      String var3 = var1.getBiome(var2).unwrapKey().map(var4 -> var4.identifier().getPath()).orElse("");
      if (var0.endsWith("village")) {
         if (var3.contains("desert")) {
            return "minecraft:village_desert";
         } else if (var3.contains("savanna")) {
            return "minecraft:village_savanna";
         } else if (var3.contains("snowy")) {
            return "minecraft:village_snowy";
         } else if (var3.contains("taiga")) {
            return "minecraft:village_taiga";
         } else {
            return "minecraft:village_plains";
         }
      } else if (var0.endsWith("ruined_portal")) {
         if (var1.dimension() == Level.NETHER) {
            return "minecraft:ruined_portal_nether";
         } else if (var3.contains("desert")) {
            return "minecraft:ruined_portal_desert";
         } else if (var3.contains("jungle")) {
            return "minecraft:ruined_portal_jungle";
         } else if (var3.contains("swamp")) {
            return "minecraft:ruined_portal_swamp";
         } else if (var3.contains("ocean")) {
            return "minecraft:ruined_portal_ocean";
         } else if (var3.contains("peak") || var3.contains("mountain") || var3.contains("windswept")) {
            return "minecraft:ruined_portal_mountain";
         } else {
            return "minecraft:ruined_portal";
         }
      } else if (var0.endsWith("abandoned_camp")) {
         return ABANDONED_CAMP_BIOMES.contains(var3) ? "minecraft:abandoned_camp_" + var3 : "minecraft:abandoned_camp_forest";
      } else if (var0.endsWith("fortress")) {
         return "minecraft:fortress";
      } else {
         return var3.contains("ocean") || var3.contains("river") ? "minecraft:shipwreck" : "minecraft:shipwreck_beached";
      }
   }

   private static void ancientRuins(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         ThreadLocalRandom var2 = ThreadLocalRandom.current();
         String[] var3 = new String[]{
            "archaeology/desert_pyramid",
            "archaeology/desert_well",
            "archaeology/ocean_ruin_cold",
            "archaeology/ocean_ruin_warm",
            "archaeology/trail_ruins_common",
            "archaeology/trail_ruins_rare"
         };
         int var4 = 4 + var2.nextInt(12);
         int var5 = 0;

         for (int var6 = 0; var6 < var4; var6++) {
            // 不平地时不能再按玩家高度随机取点：悬浮的沙砾/沙子会下落并摔碎，战利品也随之丢失
            int var7x = var0.blockPosition().getX() + var2.nextInt(11) - 5;
            int var7z = var0.blockPosition().getZ() + var2.nextInt(11) - 5;
            int var7y = safeGroundY(var1, var7x, var7z, var0.blockPosition().getY() + 3);
            if (var7y < 0 || !var1.getBlockState(new BlockPos(var7x, var7y + 1, var7z)).isAir()) {
               continue;
            }

            BlockPos var7 = new BlockPos(var7x, var7y, var7z);
            Block var9 = var2.nextBoolean() ? Blocks.SUSPICIOUS_GRAVEL : Blocks.SUSPICIOUS_SAND;
            if (var1.setBlockAndUpdate(var7, var9.defaultBlockState()) && var1.getBlockEntity(var7) instanceof BrushableBlockEntity var10) {
               ResourceKey<LootTable> var11 = ResourceKey.create(
                  Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("minecraft", var3[var2.nextInt(var3.length)])
               );
               var10.setLootTable(var11, var2.nextLong());
               var10.setChanged();
               var5++;
            }
         }

         var0.sendSystemMessage(Component.translatable("hexbingo.msg.ancient_ruins", new Object[]{var5}).withStyle(ChatFormatting.GOLD));
      }
   }

   private static void startVoyage(ServerPlayer var0) {
      // 放逐期间不再直接拒绝使用：改为在获取阶段排除，这里用 exileTeleport 绕过放逐期传送拦截
      if (var0.level() instanceof ServerLevel var1) {
         double var9 = var0.getX();
         double var4 = var0.getZ();
         // 以玩家当前高度为基准向上 256 格；不超出世界最高建筑高度
         double var8 = Math.min(var0.getY() + 256.0, var1.getMaxY() - 4.0);
         exileTeleport(var0, var1, var9, var8, var4, var0.getYRot(), var0.getXRot());
         BlockPos var6 = BlockPos.containing(var9, var8 - 1.0, var4);

         for (int var7 = -1; var7 <= 1; var7++) {
            for (int var8x = -1; var8x <= 1; var8x++) {
               var1.setBlockAndUpdate(var6.offset(var7, 0, var8x), Blocks.STONE.defaultBlockState());
               var1.setBlockAndUpdate(var6.offset(var7, 1, var8x), Blocks.AIR.defaultBlockState());
               var1.setBlockAndUpdate(var6.offset(var7, 2, var8x), Blocks.AIR.defaultBlockState());
            }
         }

         var0.addItem(new ItemStack(Items.WATER_BUCKET));
         VOYAGE_ACTIVE.add(var0.getUUID());
         VOYAGE_START_Y.put(var0.getUUID(), var0.getY());
         Team var10 = team(var0);
         VOYAGE_LOCK_MASK.put(var0.getUUID(), var10 == null ? 0 : lockedMask(var10));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.voyage_start").withStyle(ChatFormatting.AQUA));
      }
   }

   private static void tickVoyage(ServerPlayer var0) {
      if (VOYAGE_ACTIVE.contains(var0.getUUID())) {
         // 落回出发高度附近才算完成/失败（以传送前的高度为基准）
         double var11 = VOYAGE_START_Y.getOrDefault(var0.getUUID(), 250.0);
         if (var0.getY() < var11 - 6.0 && (var0.onGround() || var0.isInWater())) {
            VOYAGE_ACTIVE.remove(var0.getUUID());
            VOYAGE_START_Y.remove(var0.getUUID());
            if (!var0.isInWater() && var0.isAlive()) {
               var0.hurtServer(var0.level(), var0.damageSources().genericKill(), Float.MAX_VALUE);
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.voyage_fail").withStyle(ChatFormatting.RED));
            } else {
               int var2 = completeRandomTasks(var0, 1);
               VOYAGE_LOCK_MASK.remove(var0.getUUID());
               releaseSlotLock(var0, var2);
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.voyage_done").withStyle(ChatFormatting.AQUA));
            }
         }
      }
   }

   public static boolean isVoyageActive(ServerPlayer var0) {
      return VOYAGE_ACTIVE.contains(var0.getUUID());
   }

   public static void onVoyageDeath(ServerPlayer var0) {
      VOYAGE_ACTIVE.remove(var0.getUUID());
      VOYAGE_START_Y.remove(var0.getUUID());
   }

   private static int lockedMask(Team var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < 25; var2++) {
         if (var0.locked(var2)) {
            var1 |= 1 << var2;
         }
      }

      return var1;
   }

   /** 非占点模式下，星际航行完成格子后清除所有队伍对该格的锁定，避免其它队伍无法完成。 */
   private static void releaseSlotLock(ServerPlayer var0, int var1) {
      if (var1 < 0) {
         return;
      }

      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      Bingo var3 = Bingo.get(var2.overworld());
      if (var3.getSettings().game().lockout() || var3.getSettings().game().winCondition() == WinCondition.LOCK) {
         return;
      }

      for (Team var5 : var3.getTeams()) {
         if (var5.locked(var1)) {
            ArrayList<Integer> var6 = new ArrayList<>();

            for (int var7 = 0; var7 < var3.tasks().size(); var7++) {
               if (var7 != var1 && var5.locked(var7)) {
                  var6.add(var7);
               }
            }

            var5.resetLocked();

            for (int var7 : var6) {
               var5.lock(var7);
            }
         }
      }
   }

   /** 星际航行失败摔死时，撤销死亡导致的随机格子锁定，避免队友无法完成。 */
   public static void restoreVoyageDeathLock(ServerPlayer var0) {
      Integer var1 = VOYAGE_LOCK_MASK.remove(var0.getUUID());
      if (var1 == null) {
         return;
      }

      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      Bingo var3 = Bingo.get(var2.overworld());
      Team var4 = var3.getTeam(var0);
      if (var4 == null) {
         return;
      }

      int var5 = lockedMask(var4);
      int var6 = var5 & ~var1;
      if (var6 == 0) {
         return;
      }

      var4.resetLocked();

      for (int var7 = 0; var7 < 25; var7++) {
         if ((var5 & 1 << var7) != 0 && (var6 & 1 << var7) == 0) {
            var4.lock(var7);
         }
      }
   }

   public static void markEye(ServerPlayer var0) {
      EYE_MARK.put(var0.getUUID(), System.currentTimeMillis() + 1500L);
   }

   public static boolean hasEyeMark(ServerPlayer var0) {
      Long var1 = EYE_MARK.get(var0.getUUID());
      return var1 != null && System.currentTimeMillis() < var1;
   }

   public static void makeEyeSurvive(EyeOfEnder var0) {
      try {
         Field var1 = EyeOfEnder.class.getDeclaredField("surviveAfterDeath");
         var1.setAccessible(true);
         var1.setBoolean(var0, true);
      } catch (Exception var2) {
      }
   }

   private static void summonBees(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      Team var9 = team(var0);
      ArrayList var4 = new ArrayList();

      // 跨维度：目标是全服其他队伍玩家，不限于施法者所在维度
      for (ServerPlayer var6 : var2.getPlayerList().getPlayers()) {
         if (var6 != var0 && !var6.isSpectator() && (var9 == null || !var9.hasPlayer(var6)) && !shieldBlocks(var6, "bees")) {
            var4.add(var6);
         }
      }

      if (!var4.isEmpty()) {
         ThreadLocalRandom var10 = ThreadLocalRandom.current();

         for (int var11 = 0; var11 < var1; var11++) {
            ServerPlayer var7 = (ServerPlayer)var4.get(var11 % var4.size());
            if (!(var7.level() instanceof ServerLevel var3)) {
               continue;
            }

            // 蜂生成在目标玩家所在维度，否则跨维度目标永远收不到蜜蜂
            Bee var8 = (Bee)EntityTypes.BEE.create(var3, EntitySpawnReason.MOB_SUMMONED);
            if (var8 != null) {
               var8.setPos(var7.getX() + var10.nextDouble() * 4.0 - 2.0, var7.getY() + 1.0, var7.getZ() + var10.nextDouble() * 4.0 - 2.0);
               var3.addFreshEntity(var8);
               var8.setLastHurtByMob(var7);
               var8.setTarget(var7);
               var8.setPersistentAngerTarget(EntityReference.of(var7));
               var8.setPersistentAngerEndTime(var3.getGameTime() + 1200L);
               var8.startPersistentAngerTimer();
               HEX_BEES.add(var8.getUUID());
               BEE_TARGETS.put(var8.getUUID(), var7.getUUID());
            }
         }
      }
   }

   public static boolean isHexBee(Bee var0) {
      return HEX_BEES.contains(var0.getUUID());
   }

   public static boolean isMeteorSkeleton(Entity var0) {
      return var0 != null && var0.entityTags().contains(METEOR_SKELETON_TAG);
   }

   private static void discardMeteorSkeletons(MinecraftServer var0) {
      for (ServerLevel var1 : var0.getAllLevels()) {
         for (Entity var2 : var1.getAllEntities()) {
            if (isMeteorSkeleton(var2)) {
               var2.discard();
            }
         }
      }
   }

   // 伤害是否被对局设置关闭（无敌 或 关闭 PVP）
   public static boolean damageDisabled(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return false;
      }

      Bingo var2 = Bingo.get(var1.overworld());
      if (!var2.running() || var2.getTeam(var0) == null) {
         return false;
      }

      return var2.getSettings().game().invulnerable() || !var2.getSettings().game().pvp();
   }

   /** 每秒重新指定蜜蜂的仇人，防止蜜蜂丢失仇恨目标。 */
   private static void tickHexBees(MinecraftServer var0) {
      if (BEE_TARGETS.isEmpty()) {
         return;
      }

      Iterator<Map.Entry<UUID, UUID>> var1 = BEE_TARGETS.entrySet().iterator();

      while (var1.hasNext()) {
         Map.Entry<UUID, UUID> var2 = var1.next();
         ServerPlayer var3 = var0.getPlayerList().getPlayer(var2.getValue());
         if (var3 == null || !var3.isAlive() || var3.isSpectator()) {
            HEX_BEES.remove(var2.getKey());
            var1.remove();
            continue;
         }

         Entity var4 = null;

         for (ServerLevel var6 : var0.getAllLevels()) {
            var4 = var6.getEntity(var2.getKey());
            if (var4 != null) {
               break;
            }
         }

         if (!(var4 instanceof Bee var7) || !var7.isAlive()) {
            HEX_BEES.remove(var2.getKey());
            var1.remove();
         } else {
            if (var7.getTarget() != var3) {
               var7.setTarget(var3);
            }

            var7.setPersistentAngerTarget(EntityReference.of(var3));
            var7.setPersistentAngerEndTime(var7.level().getGameTime() + 1200L);
         }
      }
   }

   private static void rerollHexes(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null && GRANT_DEPTH.get() < 4) {
         HexGameData var2 = HexGameData.get(var1);
         if (var2.hexesLocked()) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.hex_locked").withStyle(ChatFormatting.DARK_GRAY));
            return;
         }

         if (var2.mayhem()) {
            UUID var3 = var0.getUUID();
            ArrayList<String> var4 = new ArrayList<>(var2.hexes(var3));
            if (!var4.isEmpty()) {
               boolean var5 = var4.contains("extra_choice_2");
               boolean var6 = var4.contains("quality_up_3");
               clearAll(var0);
               var2.hexes(var3).clear();
               var2.clearGranted(var3);
               var2.setDirty();
               ArrayList<Hex> var7 = new ArrayList<>();
               var7.addAll(HexRegistry.byColor(HexColor.SILVER));
               var7.addAll(HexRegistry.byColor(HexColor.GOLD));
               var7.addAll(HexRegistry.byColor(HexColor.PRISMATIC));
               var7.removeIf(
                  var1x -> var1x.id().equals("pandora")
                     || var1x.id().equals("pan_is_right")
                     || var1x.id().equals("still_water")
                     || var1x.id().equals(HexRegistry.OFFER_UPGRADE)
                     || var1x.id().equals(HexRegistry.ASCETIC)
                     || var1x.id().equals(HexRegistry.ALL_MINE)
                     || (isEndExiled(var0) && var1x.id().equals("star_voyage"))
                     || var4.contains(var1x.id())
               );
               GRANT_DEPTH.set(GRANT_DEPTH.get() + 1);
               ArrayList<Component> var8 = new ArrayList<>();

               try {
                  ThreadLocalRandom var9 = ThreadLocalRandom.current();

                  for (String var11 : var4) {
                     if (var7.isEmpty()) {
                        break;
                     }

                     Hex var12 = (Hex)var7.remove(var9.nextInt(var7.size()));
                     if (var2.addHex(var3, var12.id())) {
                        var2.markGranted(var3, var12.id(), "pandora");
                     }

                     List<HexEffect> var13 = var12.effects();

                     for (int var14 = 0; var14 < var13.size(); var14++) {
                        applyImmediate(var0, var12.id(), var14, (HexEffect)var13.get(var14));
                     }

                     Hex var21 = HexRegistry.byId(var11);
                     MutableComponent var15 = var21 == null ? Component.literal(var11) : Component.translatable("hexbingo.hex." + var11 + ".name");
                     var8.add(
                        Component.translatable(
                              "hexbingo.msg.pandora_changed", new Object[]{var15, Component.translatable("hexbingo.hex." + var12.id() + ".name")}
                           )
                           .withStyle(ChatFormatting.GRAY)
                     );
                  }
               } finally {
                  GRANT_DEPTH.set(GRANT_DEPTH.get() - 1);
               }

               if (var5) {
                  var2.clearExtraChoice(var3);
               }

               if (var6) {
                  var2.clearQualityUp(var3);
               }

               var0.sendSystemMessage(Component.translatable("hexbingo.msg.rerolled").withStyle(ChatFormatting.LIGHT_PURPLE));

               for (Component var20 : var8) {
                  var0.sendSystemMessage(var20);
               }
            }
         }
      }
   }

   private static void updateHomeguard(ServerPlayer var0) {
      HexEffects.HomeguardState var1 = HOMEGUARD.computeIfAbsent(var0.getUUID(), var0x -> new HexEffects.HomeguardState());
      double var2 = var0.getX();
      double var4 = var0.getZ();
      if (!var1.initialized) {
         var1.lastX = var2;
         var1.lastZ = var4;
         var1.initialized = true;
      } else {
         double var6 = Math.hypot(var2 - var1.lastX, var4 - var1.lastZ);
         var1.lastX = var2;
         var1.lastZ = var4;
         if (var6 > 0.03) {
            var1.idleTicks = 0;
            if (var1.runTicks == 0) {
               var1.amplifier = 1;
            }

            var1.runTicks++;
            if (var1.runTicks % 200 == 0 && var1.amplifier < 4) {
               var1.amplifier++;
            }
         } else {
            var1.idleTicks++;
            if (var1.idleTicks >= 4) {
               var1.runTicks = 0;
               var1.amplifier = 0;
            }
         }

         if (var1.amplifier > 0) {
            // 奔跑时每 tick 都 addEffect 会每 tick 触发一次 MobEffectEvent.Added（药水任务被封印/封锁时会死循环刷屏），
            // 仅在效果即将消失或强度不足时补发
            addEffectIfNeeded(var0, MobEffects.SPEED, 10, var1.amplifier - 1, 8, true, false, false);
         }
      }
   }

   public static void tickHomeguard(MinecraftServer var0) {
      for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
         if (hasHex(var2, "homeguard")) {
            updateHomeguard(var2);
         }
      }
   }

   public static void snowballDamage(LivingIncomingDamageEvent var0) {
      if (var0.getSource().getDirectEntity() instanceof Snowball var1 && var1.getOwner() instanceof ServerPlayer var2) {
         float var9 = 0.0F;

         for (Hex var5 : hexes(var2)) {
            for (HexEffect var7 : var5.effects()) {
               if (var7.type.equals("snowball_damage")) {
                  var9 += (float)var7.amount;
               }
            }
         }

         if (var9 > 0.0F) {
            var0.setAmount(var0.getAmount() + var9);
         }
      }
   }

   private static void startInventoryTransform(ServerPlayer var0, int var1) {
      UUID var2 = var0.getUUID();
      if (!TRANSFORMS.containsKey(var2)) {
         ArrayList var3 = new ArrayList();

         for (int var4 = 0; var4 < 36; var4++) {
            var3.add(var0.getInventory().getItem(var4).copy());
         }

         for (int var5 = 0; var5 < 36; var5++) {
            // 与仆从大师宠物同一全物品池随机；每格 1 件，避免一次刷出多件贵重物品
            Item var6 = randomPetItem();
            var0.getInventory().setItem(var5, markHexGranted(new ItemStack(var6 != null ? var6 : Items.STONE)));
         }

         TRANSFORMS.put(var2, new HexEffects.TransformState(var3, System.currentTimeMillis() + Math.max(1, var1) * 1000L));
         var0.containerMenu.broadcastChanges();
      }
   }

   private static void tickInventoryTransform(ServerPlayer var0) {
      HexEffects.TransformState var1 = TRANSFORMS.get(var0.getUUID());
      if (var1 != null && System.currentTimeMillis() >= var1.until) {
         restoreTransform(var0);
      }
   }

   public static void restoreTransform(ServerPlayer var0) {
      HexEffects.TransformState var1 = TRANSFORMS.remove(var0.getUUID());
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.snapshot.size(); var2++) {
            var0.getInventory().setItem(var2, var1.snapshot.get(var2));
         }

         var0.containerMenu.broadcastChanges();
      }
   }

   private static void enchantGear(ServerPlayer var0) {
      Registry<Enchantment> var1 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      // 排除诅咒类附魔（26.2 用 EnchantmentTags.CURSE 标签识别），避免给装备套上绑定/消失诅咒
      List<Holder<Enchantment>> var2 = var1.entrySet().stream()
         .map(var1x -> var1.wrapAsHolder((Enchantment)var1x.getValue()))
         .filter(var1x -> !var1x.is(net.minecraft.tags.EnchantmentTags.CURSE))
         .toList();
      if (!var2.isEmpty()) {
         ThreadLocalRandom var3 = ThreadLocalRandom.current();

         for (int var4 = 0; var4 < 36; var4++) {
            ItemStack var5 = var0.getInventory().getItem(var4);
            if (!var5.isEmpty() && var5.isDamageableItem()) {
               int var6 = 1 + var3.nextInt(5);

               for (int var7 = 0; var7 < var6; var7++) {
                  Holder<Enchantment> var8 = var2.get(var3.nextInt(var2.size()));
                  if (var8.value().canEnchant(var5)) {
                     var5.enchant(var8, 1 + var3.nextInt(3));
                  }
               }
            }
         }

         var0.containerMenu.broadcastChanges();
      }
   }

   private static void summonPet(ServerPlayer var0) {
      PET_DISMISSED.remove(var0.getUUID());
      // 清理同一玩家遗留的旧宠物（例如服务器重启后 PETS 丢失的存档实体），避免无限累积
      discardStrayPets(var0);
      // 先清理旧宠物，避免传送后重复生成
      TamableAnimal var2 = PETS.remove(var0.getUUID());
      if (var2 != null) {
         var2.discard();
      }

      if (var0.level() instanceof ServerLevel var1) {
         ThreadLocalRandom var4 = ThreadLocalRandom.current();
         TamableAnimal var3 = var4.nextBoolean()
            ? (TamableAnimal)EntityTypes.CAT.create(var1, EntitySpawnReason.MOB_SUMMONED)
            : (TamableAnimal)EntityTypes.WOLF.create(var1, EntitySpawnReason.MOB_SUMMONED);
         if (var3 != null) {
            var3.setPos(var0.getX() + var4.nextDouble() * 2.0 - 1.0, var0.getY(), var0.getZ() + var4.nextDouble() * 2.0 - 1.0);
            var3.setTame(true, true);
            var3.setOwner(var0);
            var3.setPermanentlyInvulnerable(true);
            var3.setPersistenceRequired();
            var3.setCustomName(Component.literal("无敌小宠物"));
            var3.setCustomNameVisible(true);
            var1.addFreshEntity(var3);
            PETS.put(var0.getUUID(), var3);
         }
      }
   }

   private static boolean isProtectedPet(Entity var0) {
      if (!(var0 instanceof TamableAnimal)) {
         return false;
      }

      if (PETS.containsValue(var0)) {
         return true;
      }

      // 只保护当前登记在册的宠物：旧版本残留的同名实体不再享受无敌，避免改名冒用
      return false;
   }

   private static void discardStrayPets(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         for (ServerLevel var2 : var1.getAllLevels()) {
            for (Entity var3 : var2.getAllEntities()) {
               if (var3 instanceof TamableAnimal var4
                  && "无敌小宠物".equals(var4.getCustomName() != null ? var4.getCustomName().getString() : "")
                  && var4.getOwnerReference() != null
                  && var0.getUUID().equals(var4.getOwnerReference().getUUID())
                  && !PETS.containsValue(var4)) {
                  var4.discard();
               }
            }
         }
      }
   }

   private static void discardAllStrayPets(MinecraftServer var0) {
      for (ServerLevel var1 : var0.getAllLevels()) {
         for (Entity var2 : var1.getAllEntities()) {
            if (var2 instanceof TamableAnimal var3
               && "无敌小宠物".equals(var3.getCustomName() != null ? var3.getCustomName().getString() : "")) {
               var3.discard();
            }
         }
      }
   }

   private static void tickPet(ServerPlayer var0, HexEffect var1) {
      if (PET_DISMISSED.contains(var0.getUUID())) {
         return;
      }

      TamableAnimal var2 = PETS.get(var0.getUUID());
      if (var2 == null) {
         summonPet(var0);
      } else if (!var2.isAlive()) {
         Entity.RemovalReason var6 = var2.getRemovalReason();
         if (var6 == Entity.RemovalReason.KILLED || var6 == Entity.RemovalReason.DISCARDED) {
            // 被 /kill 等方式真正击杀：按设计不再补发
            PETS.remove(var0.getUUID());
            PET_DISMISSED.add(var0.getUUID());
            return;
         }

         if (var6 == Entity.RemovalReason.CHANGED_DIMENSION) {
            // 跨维度传送遗留的旧实例：重新召唤一只，保证持续跟随
            summonPet(var0);
         }
         // 区块卸载（UNLOADED_TO_CHUNK / UNLOADED_WITH_PLAYER）：同一实例在区块重载后会自动复活，
         // 保留引用并继续计时，避免误判为死亡后永久不再补给
      } else if (var2.level() != var0.level()) {
         // 26.2 跨维度传送会重建实体实例（NBT 往返），旧引用会被移除：必须拿返回值更新引用，
         // 否则下一 tick 会把宠物误判为死亡并永久不再补发
         Entity var6 = var2.teleport(new TeleportTransition((ServerLevel)var0.level(), new Vec3(var0.getX(), var0.getY(), var0.getZ()), Vec3.ZERO, var0.getYRot(), var0.getXRot(), Set.of(), TeleportTransition.DO_NOTHING));
         if (var6 instanceof TamableAnimal var7) {
            PETS.put(var0.getUUID(), var7);
         }
      } else if (var2.distanceToSqr(var0) > 1024.0) {
         // 同维度远距离传送：直接拉回（同维度不重建实例）
         var2.teleportTo((ServerLevel)var0.level(), var0.getX(), var0.getY(), var0.getZ(), Set.of(), var0.getYRot(), var0.getXRot(), false);
      } else {
         // 兜底维持无敌状态，避免被绕过无敌的伤害击杀
         var2.setPermanentlyInvulnerable(true);
         if (var2.getHealth() < var2.getMaxHealth()) {
            var2.setHealth(var2.getMaxHealth());
         }
      }

      int var3 = Math.max(1, var1.interval);
      int var4 = PET_TIMER.getOrDefault(var0.getUUID(), 0) + 1;
      if (var4 >= var3) {
         var4 = 0;
         givePetRandomItem(var0);
      }

      PET_TIMER.put(var0.getUUID(), var4);
   }

   private static void placeBeacon(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         Team var10 = team(var0);
         ServerPlayer var3 = null;
         double var4 = Double.MAX_VALUE;

         for (ServerPlayer var7 : var1.players()) {
            if (var7 != var0 && (var10 == null || !var10.hasPlayer(var7))) {
               double var8 = var7.distanceToSqr(var0);
               if (var8 < var4) {
                  var4 = var8;
                  var3 = var7;
               }
            }
         }

         if (var3 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.beacon_none").withStyle(ChatFormatting.GRAY));
         } else {
            BlockPos var11 = var3.blockPosition();
            HashMap<BlockPos, BlockState> backup = new HashMap<>();

            for (int var12 = -1; var12 <= 1; var12++) {
               for (int var13 = -1; var13 <= 1; var13++) {
                  BlockPos var14 = var11.offset(var12, -1, var13).immutable();
                  backup.put(var14, var1.getBlockState(var14));
                  var1.setBlockAndUpdate(var14, Blocks.IRON_BLOCK.defaultBlockState());
               }
            }

            BlockPos var15 = var11.immutable();
            backup.put(var15, var1.getBlockState(var15));
            var1.setBlockAndUpdate(var15, Blocks.BEACON.defaultBlockState());
            BlockPos var16 = var11.above().immutable();
            backup.put(var16, var1.getBlockState(var16));
            var1.setBlockAndUpdate(var16, Blocks.AIR.defaultBlockState());
            BlockPos var17 = var11.above(2).immutable();
            backup.put(var17, var1.getBlockState(var17));
            var1.setBlockAndUpdate(var17, Blocks.AIR.defaultBlockState());
            HexEffects.BeaconState var18 = new HexEffects.BeaconState(var1, var15, backup);
            BEACONS.put(var0.getUUID(), var18);
            saveBeacon(var0, var18);
            var0.sendSystemMessage(
               Component.translatable(
                     "hexbingo.msg.beacon", new Object[]{Component.literal(var11.getX() + ", " + var11.getY() + ", " + var11.getZ())}
                  )
                  .withStyle(ChatFormatting.GOLD)
            );
         }
      }
   }

   private static void tickBeacon(ServerPlayer var0) {
      ensureBeacon(var0);
      HexEffects.BeaconState var1 = BEACONS.get(var0.getUUID());
      if (var1 != null && var0.level() == var1.level && !(var0.blockPosition().distSqr(var1.pos) > 64.0)) {
         BEACONS.remove(var0.getUUID());
         restoreBeacon(var1);
         MinecraftServer var2 = var0.level().getServer();
         if (var2 != null) {
            HexGameData.get(var2).clearBeacon(var0.getUUID());
         }

         grantRandomHex(var0, "prismatic", "beacon");
         giveBeaconGear(var0);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.beacon_reward").withStyle(ChatFormatting.GOLD));
      }
   }

   private static void saveBeacon(ServerPlayer var0, HexEffects.BeaconState var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null) {
         CompoundTag var3 = new CompoundTag();
         var3.putString("dim", var1.level.dimension().identifier().toString());
         var3.putInt("x", var1.pos.getX());
         var3.putInt("y", var1.pos.getY());
         var3.putInt("z", var1.pos.getZ());
         HexGameData.get(var2).setBeacon(var0.getUUID(), var3);
      }
   }

   private static void ensureBeacon(ServerPlayer var0) {
      if (BEACONS.containsKey(var0.getUUID())) {
         return;
      }

      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         CompoundTag var2 = HexGameData.get(var1).beacon(var0.getUUID());
         if (var2 != null) {
            String var3 = var2.getStringOr("dim", "");
            ServerLevel var4 = null;

            for (ServerLevel var5 : var1.getAllLevels()) {
               if (var5.dimension().identifier().toString().equals(var3)) {
                  var4 = var5;
                  break;
               }
            }

            if (var4 != null) {
               BlockPos var6 = new BlockPos(var2.getIntOr("x", 0), var2.getIntOr("y", 0), var2.getIntOr("z", 0));
               BEACONS.put(var0.getUUID(), new HexEffects.BeaconState(var4, var6, new HashMap<>()));
            }
         }
      }
   }

   private static void restoreBeacon(HexEffects.BeaconState var0) {
      if (var0 != null) {
         for (Map.Entry<BlockPos, BlockState> var1 : var0.backup.entrySet()) {
            var0.level.setBlockAndUpdate(var1.getKey(), var1.getValue());
         }
      }
   }

   private static void clearBeaconFor(ServerPlayer var0) {
      HexEffects.BeaconState var1 = BEACONS.remove(var0.getUUID());
      if (var1 != null) {
         restoreBeacon(var1);
      }

      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null) {
         HexGameData.get(var2).clearBeacon(var0.getUUID());
      }
   }

   private static void restoreAllBeacons() {
      for (HexEffects.BeaconState var1 : BEACONS.values()) {
         restoreBeacon(var1);
      }

      BEACONS.clear();
   }

   private static void giveBeaconGear(ServerPlayer var0) {
      Registry<Enchantment> var1 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      ItemStack var2 = new ItemStack(Items.DIAMOND_PICKAXE);
      var2.enchant(var1.wrapAsHolder((Enchantment)var1.getValueOrThrow(Enchantments.EFFICIENCY)), 4);
      var0.addItem(markHexGranted(var2));
      ItemStack var3 = new ItemStack(Items.DIAMOND_SWORD);
      var3.enchant(var1.wrapAsHolder((Enchantment)var1.getValueOrThrow(Enchantments.SHARPNESS)), 4);
      var3.enchant(var1.wrapAsHolder((Enchantment)var1.getValueOrThrow(Enchantments.FIRE_ASPECT)), 1);
      var0.addItem(markHexGranted(var3));

      for (Item var7 : new Item[]{Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}) {
         ItemStack var8 = new ItemStack(var7);
         enchantStack(var0, var8);
         var0.addItem(markHexGranted(var8));
      }
   }

   public static boolean grapple(ServerPlayer var0) {
      if (!hasHex(var0, "hook_dizzy")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = HOOK_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var6 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(
            Component.translatable("hexbingo.hook.cooldown", new Object[]{Component.literal(Long.toString(var6))}).withStyle(ChatFormatting.GRAY)
         );
         return true;
      }

      HitResult var4 = var0.pick(30.0, 0.0F, false);
      if (var4.getType() == Type.BLOCK) {
         Vec3 var5 = var4.getLocation().subtract(var0.position()).normalize();
         var0.setDeltaMovement(var5.x * 2.0, var5.y * 2.0 + 0.4, var5.z * 2.0);
         var0.syncVelocity = true;
         HOOK_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 5000L));
         var0.sendSystemMessage(Component.translatable("hexbingo.hook.success").withStyle(ChatFormatting.AQUA));
      } else {
         var0.sendSystemMessage(Component.translatable("hexbingo.hook.no_target").withStyle(ChatFormatting.GRAY));
      }

      return true;
   }

   private static void tickBoomerangs(MinecraftServer var0) {
      Iterator var1 = BOOMERANGS.entrySet().iterator();

      while (var1.hasNext()) {
         Entry var2 = (Entry)var1.next();
         HexEffects.BoomerangState var3 = (HexEffects.BoomerangState)var2.getValue();
         ServerPlayer var4 = var0.getPlayerList().getPlayer((UUID)var2.getKey());
         if (var4 == null || !var3.entity.isAlive()) {
            var3.entity.discard();
            var1.remove();
            continue;
         }

         var3.ticks++;
         if (var3.ticks >= 20) {
            var3.entity.discard();
            var1.remove();
            giveBoomerangItem(var4);
            continue;
         }

         var3.entity.setDeltaMovement(var3.direction.scale(1.0));
         if (var4.level() instanceof ServerLevel var9) {
            var9.sendParticles(ParticleTypes.END_ROD, var3.entity.getX(), var3.entity.getY(), var3.entity.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
         }
      }
   }

   private static void giveBoomerangItem(ServerPlayer var0) {
      var0.addItem(questItem(Items.NAUTILUS_SHELL, "ok回力镖", "hexbingo.item.boomerang.lore"));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.boomerang_item"));
   }

   private static void consumeBoomerang(ServerPlayer var0) {
      for (int var1 = 0; var1 < var0.getInventory().getContainerSize(); var1++) {
         ItemStack var2 = var0.getInventory().getItem(var1);
         if (!var2.isEmpty() && var2.getHoverName().getString().equals("ok回力镖")) {
            var2.shrink(1);
            return;
         }
      }
   }

   public static boolean launchBoomerang(ServerPlayer var0) {
      if (!hasHex(var0, "boomerang_biome")) {
         return false;
      }

      if (var0.level() instanceof ServerLevel var1) {
         Bingo var15 = Bingo.get(var1);
         Team var3 = var15.getTeam(var0);
         if (var3 == null) {
            return true;
         }

         ArrayList var4 = new ArrayList();

         for (int var5 = 0; var5 < var15.tasks().size(); var5++) {
            if (!var3.completed(var5) && !var3.locked(var5) && var15.task(var5).getType() == TaskTypeBiome.INSTANCE) {
               var4.add(var5);
            }
         }

         if (var4.isEmpty()) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.boomerang_none").withStyle(ChatFormatting.GRAY));
            return true;
         }

         int var16 = (Integer)var4.get(ThreadLocalRandom.current().nextInt(var4.size()));
         if (taskElement(var15.task(var16)) instanceof Identifier var6) {
            ResourceKey var17 = ResourceKey.create(Registries.BIOME, var6);
            Predicate<Holder<Biome>> var8 = var1x -> var1x.unwrapKey().map(var1xx -> var1xx.equals(var17)).orElse(false);
            Pair var9 = var1.findClosestBiome3d(var8, var0.blockPosition(), 12800, 32, 96);
            BlockPos var10;
            if (var9 == null) {
               // 附近找不到时直接在原地生成一处目标群系，保证回力镖一定能指向（不提示玩家）
               var10 = createArtificialBiomeGeneric(var1, var0, var6.toString());
               if (var10 == null) {
                  var0.sendSystemMessage(Component.translatable("hexbingo.msg.boomerang_none").withStyle(ChatFormatting.GRAY));
                  return true;
               }
            } else {
               var10 = (BlockPos)var9.getFirst();
            }

            Vec3 var11 = new Vec3(var10.getX() + 0.5 - var0.getX(), 0.0, var10.getZ() + 0.5 - var0.getZ()).normalize();
            ItemStack var12 = new ItemStack(Items.NAUTILUS_SHELL);
            var12.set(DataComponents.CUSTOM_NAME, Component.literal("ok回力镖"));
            ItemEntity var13 = new ItemEntity(var1, var0.getX(), var0.getEyeY(), var0.getZ(), var12);
            var13.setNoGravity(true);
            var13.setNeverPickUp();
            var13.setUnlimitedLifetime();
            var13.setDeltaMovement(var11.scale(1.5));
            var1.addFreshEntity(var13);
            BOOMERANGS.put(var0.getUUID(), new HexEffects.BoomerangState(var13, var11, 0));
            consumeBoomerang(var0);
            int var14 = (int)Math.sqrt(var0.distanceToSqr(var10.getX() + 0.5, var10.getY(), var10.getZ() + 0.5));
            var0.sendSystemMessage(
               Component.translatable("hexbingo.msg.boomerang", new Object[]{Component.literal(var6.toString()), Component.literal(Integer.toString(var14))})
                  .withStyle(ChatFormatting.AQUA)
            );
            return true;
         } else {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.boomerang_none").withStyle(ChatFormatting.GRAY));
            return true;
         }
      } else {
         return true;
      }
   }

   private static void giveHookItem(ServerPlayer var0) {
      var0.addItem(questItem(Items.FISHING_ROD, "转到我眩晕了", "hexbingo.item.hook.lore"));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.hook_item"));
   }

   private static void giveDashItem(ServerPlayer var0) {
      var0.addItem(questItem(Items.GOAT_HORN, "冲冲冲", "hexbingo.item.dash.lore"));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dash_item"));
   }

   public static boolean dashCharge(ServerPlayer var0) {
      if (!hasHex(var0, "dash_charge")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = DASH_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var21 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.dash_cooldown", new Object[]{Component.literal(Long.toString(var21))}).withStyle(ChatFormatting.GRAY)
         );
         return true;
      }

      if (!(var0.level() instanceof ServerLevel) || var0.isSpectator() || DASHING.containsKey(var0.getUUID())) {
         return true;
      }

      Vec3 var4 = var0.getLookAngle();
      double var5 = Math.sqrt(var4.x * var4.x + var4.z * var4.z);
      if (var5 < 1.0E-4) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.dash_none").withStyle(ChatFormatting.GRAY));
         return true;
      }

      DASHING.put(var0.getUUID(), new HexEffects.DashState(var1 + DASH_DURATION_MS, var0.getY(), var4.x / var5, var4.z / var5));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dash_start").withStyle(ChatFormatting.GOLD));
      return true;
   }

   public static void tickDash(MinecraftServer var0) {
      if (DASHING.isEmpty()) {
         return;
      }

      Iterator<Map.Entry<UUID, HexEffects.DashState>> var1 = DASHING.entrySet().iterator();

      while (var1.hasNext()) {
         Map.Entry<UUID, HexEffects.DashState> var2 = var1.next();
         HexEffects.DashState var3 = var2.getValue();
         ServerPlayer var4 = var0.getPlayerList().getPlayer(var2.getKey());
         if (var4 != null && hasHex(var4, "dash_charge") && var4.level() instanceof ServerLevel var5 && !var4.isSpectator() && !var4.isDeadOrDying()) {
            long var6 = System.currentTimeMillis();
            if (var6 >= var3.endsAt) {
               var1.remove();
               finishDash(var4, var3, var6);
            } else {
               Vec3 var8 = var4.getLookAngle();
               double var9 = Math.sqrt(var8.x * var8.x + var8.z * var8.z);
               if (var9 >= 1.0E-4) {
                  var3.dirX = var8.x / var9;
                  var3.dirZ = var8.z / var9;
               }

               double var11 = var4.getX() + var3.dirX * 0.6;
               double var13 = var4.getZ() + var3.dirZ * 0.6;
               int var15 = Mth.floor(var11);
               int var16 = Mth.floor(var3.y);
               int var17 = Mth.floor(var13);
               boolean var18 = false;

               for (int var19 = 0; var19 <= 1; var19++) {
                  BlockPos var20 = new BlockPos(var15, var16 + var19, var17);
                  BlockState var21 = var5.getBlockState(var20);
                  if (dashBlocked(var21, var5, var20)) {
                     var18 = true;
                     break;
                  }
               }

               if (var18) {
                  var1.remove();
                  var4.sendSystemMessage(Component.translatable("hexbingo.msg.dash_blocked").withStyle(ChatFormatting.GRAY));
                  finishDash(var4, var3, var6);
               } else {
                  for (int var28 = -1; var28 <= 1; var28++) {
                     for (int var29 = -1; var29 <= 1; var29++) {
                        for (int var30 = 0; var30 <= 1; var30++) {
                           BlockPos var31 = new BlockPos(var15 + var28, var16 + var30, var17 + var29);
                           BlockState var32 = var5.getBlockState(var31);
                           if (var32.isAir() || !var32.getFluidState().isEmpty() || dashBlocked(var32, var5, var31)) {
                              continue;
                           }

                           var5.destroyBlock(var31, true, var4);
                           var3.blocks++;
                        }
                     }
                  }

                  var4.teleportTo(var5, var11, var3.y, var13, Set.of(), var4.getYRot(), var4.getXRot(), false);
                  var4.setDeltaMovement(Vec3.ZERO);
                  var4.resetFallDistance();
                  var3.moved += 0.6;
                  AABB var24 = new AABB(var11 - 0.9, var3.y - 0.1, var13 - 0.9, var11 + 0.9, var3.y + 2.0, var13 + 0.9);

                  for (LivingEntity var26 : var5.getEntitiesOfClass(LivingEntity.class, var24, var27 -> var27 != var4 && var27.isAlive() && !var27.isSpectator())) {
                     if (var3.hit.add(var26.getUUID())) {
                        var26.hurtServer(var5, var4.damageSources().playerAttack(var4), 10.0F);
                        var3.mobs++;
                     }
                  }
               }
            }
         } else {
            var1.remove();
         }
      }
   }

   private static void finishDash(ServerPlayer var0, HexEffects.DashState var1, long var2) {
      DASH_COOLDOWN.put(var0.getUUID(), var2 + skillCooldown(var0, DASH_COOLDOWN_MS));
      var0.resetFallDistance();
      var0.sendSystemMessage(
         Component.translatable(
               "hexbingo.msg.dash",
               new Object[]{
                  Component.literal(Integer.toString(Math.round((float)var1.moved))),
                  Component.literal(Integer.toString(var1.blocks)),
                  Component.literal(Integer.toString(var1.mobs))
               }
            )
            .withStyle(ChatFormatting.GOLD)
      );
   }

   private static boolean dashBlocked(BlockState var0, ServerLevel var1, BlockPos var2) {
      return var0.is(Blocks.OBSIDIAN) || var0.is(Blocks.BEDROCK) || var0.getDestroySpeed(var1, var2) < 0.0F;
   }

   private static void givePortableBench(ServerPlayer var0) {
      var0.addItem(questItem(Items.CRAFTING_TABLE, "随身工作台", "hexbingo.item.portable_bench.lore"));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.portable_bench_item"));
   }

   public static boolean openPortableCrafting(ServerPlayer var0) {
      if (!hasHex(var0, "portable_bench")) {
         return false;
      }

      ServerPlayer var1 = var0;
      ContainerLevelAccess var2 = new ContainerLevelAccess() {
         public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> var0x) {
            return Optional.ofNullable(var0x.apply(var1.level(), var1.blockPosition()));
         }

         public <T> T evaluate(BiFunction<Level, BlockPos, T> var0x, T var1x) {
            return var1x;
         }

         public void execute(BiConsumer<Level, BlockPos> var0x) {
            var0x.accept(var1.level(), var1.blockPosition());
         }
      };
      var0.openMenu(
         new SimpleMenuProvider((var3, var4, var5) -> new CraftingMenu(var3, var4, var2), Component.translatable("hexbingo.menu.portable_bench"))
      );
      return true;
   }

   private static void givePortableFurnace(ServerPlayer var0) {
      var0.addItem(questItem(Items.FURNACE, "便携熔炉", "hexbingo.item.portable_furnace.lore"));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.portable_furnace_item"));
   }

   public static boolean openPortableFurnace(ServerPlayer var0) {
      if (!hasHex(var0, "portable_furnace")) {
         return false;
      }

      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return false;
      }

      HexEffects.PortableFurnace var2 = PORTABLE_FURNACES.computeIfAbsent(var0.getUUID(), var2x -> {
         HexEffects.PortableFurnace var3 = new HexEffects.PortableFurnace();
         var3.load(HexGameData.get(var1).portableFurnace(var2x));
         return var3;
      });
      var2.menu = null;
      var0.openMenu(
         new SimpleMenuProvider(
            (var3, var4, var5) -> {
               FurnaceMenu var6 = new FurnaceMenu(var3, var4, var2.items, var2);
               var2.menu = var6;
               return var6;
            },
            Component.translatable("hexbingo.menu.portable_furnace")
         )
      );
      return true;
   }

   public static void tickPortableFurnaces(MinecraftServer var0) {
      if (!PORTABLE_FURNACES.isEmpty()) {
         Iterator<Map.Entry<UUID, HexEffects.PortableFurnace>> var1 = PORTABLE_FURNACES.entrySet().iterator();

         while (var1.hasNext()) {
            Map.Entry<UUID, HexEffects.PortableFurnace> var2 = var1.next();
            ServerPlayer var3 = var0.getPlayerList().getPlayer(var2.getKey());
            HexEffects.PortableFurnace var4 = var2.getValue();
            if (var3 == null) {
               HexGameData.get(var0).setPortableFurnace(var2.getKey(), var4.save());
               var1.remove();
            } else {
               // 关闭界面后仍继续烧制：不再要求 containerMenu 与记录一致
               tickPortableFurnace(var3, var4);
               if (++var4.saveTicks >= 100) {
                  var4.saveTicks = 0;
                  HexGameData.get(var0).setPortableFurnace(var3.getUUID(), var4.save());
               }
            }
         }
      }
   }

   private static void tickPortableFurnace(ServerPlayer var0, HexEffects.PortableFurnace var1) {
      if (var0.level() instanceof ServerLevel var2) {
         ItemStack var3 = var1.items.getItem(0);
         ItemStack var4 = var1.items.getItem(1);
         ItemStack var5 = var1.items.getItem(2);
         ItemStack var6 = ItemStack.EMPTY;
         int var7 = 200;
         if (!var3.isEmpty()) {
            SingleRecipeInput var8 = new SingleRecipeInput(var3);
            Optional<RecipeHolder<SmeltingRecipe>> var9 = var2.recipeAccess().getRecipeFor(RecipeType.SMELTING, var8, var2);
            if (var9.isPresent()) {
               var6 = ((SmeltingRecipe)var9.get().value()).assemble(var8);
               var7 = ((SmeltingRecipe)var9.get().value()).cookingTime();
            }
         }

         boolean var10 = !var6.isEmpty()
            && (var5.isEmpty() || ItemStack.isSameItemSameComponents(var5, var6) && var5.getCount() + var6.getCount() <= var5.getMaxStackSize());
         if (var10 && var1.litTime <= 0 && !var4.isEmpty()) {
            // 26.3 移除 FuelValues，燃料燃烧时间改为物品的 cooking_fuel 数据组件
            LootContext var30 = new LootContext.Builder(new LootParams.Builder(var2).create(LootContextParamSets.EMPTY)).create(Optional.empty());
            int var11 = ResolvableInt.getFromItem(var4, DataComponents.COOKING_FUEL, CookingFuel::burnTime, var30, 0);
            if (var11 > 0) {
               ItemStackTemplate var12 = var4.getItem().getCraftingRemainder();
               var1.litTime = var11;
               var1.litTotal = var11;
               var4.shrink(1);
               if (var4.isEmpty() && var12 != null) {
                  var1.items.setItem(1, var12.create());
               }
            }
         }

         if (var1.litTime > 0) {
            var1.litTime--;
         }

         if (var10 && var1.litTime > 0) {
            var1.cookTotal = var7;
            var1.cookProgress += hasHex(var0, "smelt_speed") ? 2 : 1;
            if (var1.cookProgress >= var7) {
               var1.cookProgress = 0;
               var3.shrink(1);
               if (var5.isEmpty()) {
                  var1.items.setItem(2, var6.copy());
               } else {
                  var5.grow(var6.getCount());
               }
            }
         } else {
            var1.cookProgress = 0;
         }
      }
   }

   public static void tickSmeltBoost(MinecraftServer var0) {
      boolean var1 = false;

      for (ServerPlayer var3 : var0.getPlayerList().getPlayers()) {
         if (hasHex(var3, "smelt_speed")) {
            var1 = true;
            break;
         }
      }

      if (!var1) {
         BOOSTED_FURNACES.clear();
      } else {
         if (var0.overworld().getGameTime() % 20L == 0L) {
            scanFurnaces(var0);
         }

         HashSet<String> var2 = new HashSet<>();

         for (Map.Entry<UUID, List<BlockPos>> var4 : BOOSTED_FURNACES.entrySet()) {
            ServerPlayer var5 = var0.getPlayerList().getPlayer(var4.getKey());
            if (var5 != null && hasHex(var5, "smelt_speed") && var5.level() instanceof ServerLevel var6) {
               for (BlockPos var8 : var4.getValue()) {
                  if (!var6.isLoaded(var8)) {
                     continue;
                  }

                  if (!(var6.getBlockEntity(var8) instanceof AbstractFurnaceBlockEntity var9) || var9.isRemoved()) {
                     continue;
                  }

                  String var10 = var6.dimension().identifier() + "|" + var8.asLong();
                  if (var2.add(var10)) {
                     AbstractFurnaceBlockEntity.serverTick(var6, var8, var6.getBlockState(var8), var9);
                  }
               }
            }
         }
      }
   }

   private static void scanFurnaces(MinecraftServer var0) {
      BOOSTED_FURNACES.clear();

      for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
         if (hasHex(var2, "smelt_speed") && var2.level() instanceof ServerLevel var3) {
            int var4 = var2.blockPosition().getX() >> 4;
            int var5 = var2.blockPosition().getZ() >> 4;
            ArrayList<BlockPos> var6 = new ArrayList<>();

            for (int var7 = -2; var7 <= 2; var7++) {
               for (int var8 = -2; var8 <= 2; var8++) {
                  LevelChunk var9 = var3.getChunkSource().getChunkNow(var4 + var7, var5 + var8);
                  if (var9 != null) {
                     for (Map.Entry<BlockPos, BlockEntity> var11 : var9.getBlockEntities().entrySet()) {
                        if (var11.getValue() instanceof AbstractFurnaceBlockEntity) {
                           var6.add(var11.getKey().immutable());
                        }
                     }
                  }
               }
            }

            BOOSTED_FURNACES.put(var2.getUUID(), var6);
         }
      }
   }

   private static final class PortableFurnace implements ContainerData {
      private final SimpleContainer items = new SimpleContainer(3);
      private int litTime;
      private int litTotal;
      private int cookProgress;
      private int cookTotal = 200;
      private int saveTicks;
      private FurnaceMenu menu;

      public int get(int var1) {
         return switch (var1) {
            case 0 -> this.litTime;
            case 1 -> this.litTotal;
            case 2 -> this.cookProgress;
            case 3 -> this.cookTotal;
            default -> 0;
         };
      }

      public void set(int var1, int var2) {
         switch (var1) {
            case 0 -> this.litTime = var2;
            case 1 -> this.litTotal = var2;
            case 2 -> this.cookProgress = var2;
            case 3 -> this.cookTotal = var2;
         }
      }

      public int getCount() {
         return 4;
      }

      private void load(CompoundTag var1) {
         ListTag var2 = var1.getListOrEmpty("items");

         for (int var3 = 0; var3 < 3 && var3 < var2.size(); var3++) {
            int var4 = var3;
            ItemStack.OPTIONAL_CODEC.parse(NbtOps.INSTANCE, var2.get(var4)).result().ifPresent(var2x -> this.items.setItem(var4, var2x));
         }

         this.litTime = var1.getIntOr("litTime", 0);
         this.litTotal = var1.getIntOr("litTotal", 0);
         this.cookProgress = var1.getIntOr("cookProgress", 0);
         this.cookTotal = var1.getIntOr("cookTotal", 200);
      }

      private CompoundTag save() {
         CompoundTag var1 = new CompoundTag();
         ListTag var2 = new ListTag();

         for (int var3 = 0; var3 < 3; var3++) {
            ItemStack.OPTIONAL_CODEC.encodeStart(NbtOps.INSTANCE, this.items.getItem(var3)).result().ifPresent(var2::add);
         }

         var1.put("items", var2);
         var1.putInt("litTime", this.litTime);
         var1.putInt("litTotal", this.litTotal);
         var1.putInt("cookProgress", this.cookProgress);
         var1.putInt("cookTotal", this.cookTotal);
         return var1;
      }
   }

   private static void startSoulOut(ServerPlayer var0) {
      if (!SOULS.containsKey(var0.getUUID())) {
         GameType var1 = var0.gameMode();
         if (var1 != GameType.SPECTATOR) {
            SOULS.put(
               var0.getUUID(),
               new HexEffects.SoulState(
                  var0.level(),
                  var0.getX(),
                  var0.getY(),
                  var0.getZ(),
                  var0.getYRot(),
                  var0.getXRot(),
                  var1,
                  System.currentTimeMillis() + 30000L
               )
            );
            var0.setGameMode(GameType.SPECTATOR);
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.soul_out").withStyle(ChatFormatting.LIGHT_PURPLE));
         }
      }
   }

   public static void tickSoulOut(ServerPlayer var0) {
      HexEffects.SoulState var1 = SOULS.get(var0.getUUID());
      if (var1 != null && System.currentTimeMillis() >= var1.until) {
         endSoulOut(var0);
      }
   }

   public static void onSoulLogout(ServerPlayer var0) {
      if (SOULS.containsKey(var0.getUUID())) {
         endSoulOut(var0);
      }
   }

   public static void abortSouls(MinecraftServer var0) {
      for (UUID var2 : new ArrayList<>(SOULS.keySet())) {
         ServerPlayer var3 = var0.getPlayerList().getPlayer(var2);
         if (var3 != null) {
            endSoulOut(var3);
         } else {
            SOULS.remove(var2);
         }
      }
   }

   private static void endSoulOut(ServerPlayer var0) {
      HexEffects.SoulState var1 = SOULS.remove(var0.getUUID());
      if (var1 != null) {
         if (var0.gameMode() == GameType.SPECTATOR) {
            var0.setGameMode(var1.mode);
         }

         var0.teleportTo(var1.level, var1.x, var1.y, var1.z, Set.of(), var1.yaw, var1.pitch, false);
         var0.resetFallDistance();
         var0.setRemainingFireTicks(0);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.soul_return").withStyle(ChatFormatting.AQUA));
      }
   }

   // 催熟喷雾：每 10 秒自动催熟周围作物
   public static void boneMealSpray(ServerPlayer var0) {
      if (hasHex(var0, "bone_meal_spray") && var0.level() instanceof ServerLevel var1) {
         BlockPos var2 = var0.blockPosition();
         var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 0.5, var0.getZ(), 50, 6.0, 2.0, 6.0, 0.0);
         ArrayList<BlockPos> var3 = new ArrayList<>();

         for (int var4 = -9; var4 <= 9; var4++) {
            for (int var5 = -9; var5 <= 9; var5++) {
               if (var4 * var4 + var5 * var5 <= 81) {
                  for (int var6 = -3; var6 <= 3; var6++) {
                     BlockPos var7 = var2.offset(var4, var6, var5);
                     if (var1.getBlockState(var7).getBlock() instanceof BonemealableBlock) {
                        var3.add(var7.immutable());
                     }
                  }
               }
            }
         }

         if (!var3.isEmpty()) {
            Collections.shuffle(var3, ThreadLocalRandom.current());
            int var11 = 0;

            for (BlockPos var12 : var3) {
               if (BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), var1, var12)) {
                  BoneMealItem.addGrowthParticles(var1, var12, 15);
                  var11++;
                  if (var11 >= 12) {
                     break;
                  }
               }
            }
         }
      }
   }

   private static void copyOpponentTask(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      Bingo var2 = Bingo.get(var1.overworld());
      Team var3 = var2.getTeam(var0);
      if (var3 != null && var2.running()) {
         boolean var4 = var2.getSettings().game().lockout();
         ArrayList<Integer> var5 = new ArrayList<>();

         for (int var6 = 0; var6 < var2.tasks().size(); var6++) {
            if (!var3.completed(var6) && (var4 || !var3.locked(var6)) && !isSealed(var1, var6)) {
               for (Team var7 : var2.getTeams()) {
                  if (var7 != var3 && var7.completed(var6)) {
                     var5.add(var6);
                     break;
                  }
               }
            }
         }

         if (var5.isEmpty()) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.task_copy_none").withStyle(ChatFormatting.GRAY));
         } else {
            int var14 = (Integer)var5.get(ThreadLocalRandom.current().nextInt(var5.size()));
            var3.complete(var14);
            releaseTeamSlotLock(var2, var3, var14);
            if (var4) {
               for (Team var8 : var2.getTeams()) {
                  if (var8 != var3 && !var8.completed(var14) && !isTaskShielded(var8, var2, var14)) {
                     var8.lock(var14);
                  }
               }
            }

            var2.checkWin();
            Component var15 = var2.task(var14).contentName(var1);
            var0.sendSystemMessage(
               Component.translatable(var4 ? "hexbingo.msg.task_copy_lockout" : "hexbingo.msg.task_copy", new Object[]{var15})
                  .withStyle(var4 ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE)
            );
         }
      } else {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.task_copy_none").withStyle(ChatFormatting.GRAY));
      }
   }

   private static void giveFlightKit(ServerPlayer var0) {
      if (!hasNamedItem(var0, "中国人会飞·鞘翅")) {
         ItemStack var1 = questItem(Items.ELYTRA, "中国人会飞·鞘翅", "hexbingo.item.elytra.lore");
         var1.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
         var0.addItem(var1);
      }

      ensureFlightRocket(var0);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.flight_kit"));
   }

   private static void ensureFlightRocket(ServerPlayer var0) {
      if (!hasNamedItem(var0, "中国人会飞·烟花") && hasFreeSlot(var0)) {
         var0.addItem(questItem(Items.FIREWORK_ROCKET, "中国人会飞·烟花", "hexbingo.item.fly.lore"));
      }
   }

   private static void locateEndPortal(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         ServerLevel var2 = gameLevel(var0);
         if (var2 == null) {
            return;
         }

         BlockPos var3 = new BlockPos(var0.getBlockX(), var0.getBlockY(), var0.getBlockZ());
         BlockPos var4 = var2.findNearestMapStructure(StructureTags.EYE_OF_ENDER_LOCATED, var3, 100, false);
         if (var4 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.end_portal_none").withStyle(ChatFormatting.GRAY));
         } else {
            double var5 = var0.getX() - (var4.getX() + 0.5);
            double var7 = var0.getZ() - (var4.getZ() + 0.5);
            int var9 = (int)Math.sqrt(var5 * var5 + var7 * var7);
            var0.sendSystemMessage(
               Component.translatable(
                     "hexbingo.msg.end_portal", new Object[]{Component.literal(var4.getX() + ", " + var4.getZ()), Component.literal(Integer.toString(var9))}
                  )
                  .withStyle(ChatFormatting.AQUA)
            );
         }
      }
   }

   public static void ensureQuestItems(ServerPlayer var0) {
      if (hasHex(var0, "hook_dizzy") && !hasNamedItem(var0, "转到我眩晕了")) {
         giveHookItem(var0);
      }

      if (hasHex(var0, "boomerang_biome") && !hasNamedItem(var0, "ok回力镖")) {
         giveBoomerangItem(var0);
      }

      if (hasHex(var0, "the_world") && !hasNamedItem(var0, "The World")) {
         giveWorldItem(var0);
      }

      if (hasHex(var0, "dash_charge") && !hasNamedItem(var0, "冲冲冲")) {
         giveDashItem(var0);
      }

      if (hasHex(var0, "portable_bench") && !hasNamedItem(var0, "随身工作台")) {
         givePortableBench(var0);
      }

      if (hasHex(var0, "portable_furnace") && !hasNamedItem(var0, "便携熔炉")) {
         givePortableFurnace(var0);
      }

      if (hasHex(var0, "rainbow_duel") && !hasNamedItem(var0, "和我一起困在这里")) {
         giveTrapItem(var0);
      }

      if (hasHex(var0, "fae_magic") && !hasNamedItem(var0, "精怪魔法")) {
         giveFaeItem(var0);
      }

      if (hasHex(var0, "nether_banish") && !hasNamedItem(var0, "维度放逐")) {
         giveBanishItem(var0);
      }

      if (hasHex(var0, "jam_bp") && !hasNamedItem(var0, "对方不在服务区")) {
         giveJamItem(var0);
      }

      if (hasHex(var0, "sea_god") && !hasNamedItem(var0, "海神")) {
         giveSeaGod(var0);
      }

      if (hasHex(var0, "untouchable") && !hasNamedItem(var0, "你摸不到")) {
         giveUntouchableItem(var0);
      }

      if (hasHex(var0, "inventory_shuffle") && !hasNamedItem(var0, "混沌智")) {
         giveChaosMindItem(var0);
      }

      if (hasHex(var0, "crown_me_king")) {
         ensureBeacon(var0);
      }

      if (hasHex(var0, "all_mine") && !allMineUsedFor(var0) && !hasNamedItem(var0, "全是我的") && hasFreeSlot(var0)) {
         var0.addItem(questItem(Items.BARRIER, "全是我的", "hexbingo.item.all_mine.lore"));
      }

      if (hasHex(var0, "chinese_can_fly")) {
         ensureFlightRocket(var0);
      }

      if (hasHex(var0, "blind") && !hasNamedItem(var0, "致盲")) {
         giveBlindItem(var0);
      }

      if (hasHex(var0, "corrupt_inventory") && !hasNamedItem(var0, "腐蚀背包")) {
         giveCorruptItem(var0);
      }

      if (hasHex(var0, "bat_form") && !hasNamedItem(var0, "蝙蝠形态")) {
         giveBatItem(var0);
      }

      if (hasHex(var0, "mind_control") && !hasNamedItem(var0, "精神控制")) {
         giveMindItem(var0);
      }

      if (hasHex(var0, "objective_deny") && !hasNamedItem(var0, "目标封锁")) {
         giveDenyItem(var0);
      }

      if (hasHex(var0, "xray") && !hasNamedItem(var0, "矿物透视")) {
         giveXrayItem(var0);
      }

      if (hasHex(var0, "shrink") && !hasNamedItem(var0, "缩小术")) {
         giveShrinkItem(var0);
      }

      if (hasHex(var0, "backpack_thief") && !hasNamedItem(var0, "背包小偷")) {
         giveThiefItem(var0);
      }

      if (hasHex(var0, "pan_is_right") && !PAN_USED.contains(var0.getUUID()) && !hasNamedItem(var0, "潘是对的")) {
         givePanItem(var0);
      }

      if (hasHex(var0, "seal") && !SEAL_USED.contains(var0.getUUID()) && !hasNamedItem(var0, "封印")) {
         giveSealItem(var0);
      }

      if (hasHex(var0, "mirror_hex") && !MIRROR_USED.contains(var0.getUUID()) && !hasNamedItem(var0, "镜像复制")) {
         giveMirrorItem(var0);
      }

      if (hasHex(var0, "blank_cell") && !BLANK_USED.contains(var0.getUUID()) && !hasNamedItem(var0, "空白格")) {
         giveBlankCellItem(var0);
      }

      if (hasHex(var0, "fisherman") && !hasNamedItem(var0, "钓鱼佬")) {
         giveFishermanRod(var0);
      }
   }

   private static boolean hasNamedItem(ServerPlayer var0, String var1) {
      for (int var2 = 0; var2 < var0.getInventory().getContainerSize(); var2++) {
         ItemStack var3 = var0.getInventory().getItem(var2);
         if (!var3.isEmpty() && var3.getHoverName().getString().equals(var1)) {
            return true;
         }
      }

      return false;
   }

   private static ItemStack questItem(Item var0, String var1, String var2) {
      ItemStack var3 = new ItemStack(var0);
      var3.set(DataComponents.CUSTOM_NAME, Component.literal(var1));
      var3.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
      var3.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable(var2).withStyle(ChatFormatting.GRAY))));
      return markHexGranted(var3);
   }

   private static ItemStack markHexGranted(ItemStack var0) {
      CustomData.update(DataComponents.CUSTOM_DATA, var0, var1 -> var1.putBoolean("hexbingo_granted", true));
      return var0;
   }

   private static boolean isHexGranted(ItemStack var0) {
      CustomData var1 = var0.get(DataComponents.CUSTOM_DATA);
      return var1 != null && var1.copyTag().getBooleanOr("hexbingo_granted", false);
   }

   /** 回收背包内所有由海克斯发放的技能物品（任务物品不受影响，因为没有该标记）。 */
   private static void removeGrantedItems(ServerPlayer var0) {
      for (int var1 = 0; var1 < var0.getInventory().getContainerSize(); var1++) {
         ItemStack var2 = var0.getInventory().getItem(var1);
         if (!var2.isEmpty() && isHexGranted(var2)) {
            var0.getInventory().setItem(var1, ItemStack.EMPTY);
         }
      }
   }

   private static boolean hasFreeSlot(ServerPlayer var0) {
      for (int var1 = 0; var1 < var0.getInventory().getContainerSize(); var1++) {
         if (var0.getInventory().getItem(var1).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private static void giveTrapItem(ServerPlayer var0) {
      var0.addItem(questItem(Items.IRON_CHAIN, "和我一起困在这里", "hexbingo.item.trap.lore"));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.trap_item"));
   }

   public static boolean startTrap(ServerPlayer var0) {
      if (!hasHex(var0, "rainbow_duel")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = TRAP_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var11 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.trap_cooldown", new Object[]{Component.literal(Long.toString(var11))}).withStyle(ChatFormatting.GOLD)
         );
         return true;
      }

      if (TRAP != null) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.trap_busy").withStyle(ChatFormatting.GRAY));
         return true;
      }

      if (var0.level() instanceof ServerLevel var4 && !var0.isSpectator()) {
         ServerPlayer var12 = findTrapTarget(var0, var4);
         if (var12 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.trap_none").withStyle(ChatFormatting.GRAY));
            return true;
         } else {
            if (shieldBlocks(var12, "rainbow_duel")) {
               // 目标被免疫护盾抵挡：效果被挡，但技能已发动，仍进入冷却
               TRAP_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 180000L));
               var0.sendSystemMessage(
                  Component.translatable("hexbingo.msg.shield_attacker", new Object[]{Component.translatable("hexbingo.hex.rainbow_duel.name")})
                     .withStyle(ChatFormatting.GRAY)
               );
               return true;
            }

            int var6 = (var0.getBlockX() + var12.getBlockX()) / 2;
            int var7 = (var0.getBlockZ() + var12.getBlockZ()) / 2;
            int var8 = Math.min(Math.max(var0.getBlockY(), var12.getBlockY()) + 30, var4.getMaxY() - 10);
            HexEffects.TrapRoom var9 = new HexEffects.TrapRoom(var0, var12, var4, var6, var7, var8);
            TRAP = var9;
            var9.pvpWasAllowed = var4.getGameRules().get(GameRules.PVP);
            if (!var9.pvpWasAllowed) {
               var4.getGameRules().set(GameRules.PVP, true, var4.getServer());
            }

            buildTrapRoom(var9);
            var0.teleportTo(var4, var6 + 0.5, var8 + 2.0, var7 - 1.5, Set.of(), 0.0F, 0.0F, false);
            var12.teleportTo(var4, var6 + 0.5, var8 + 2.0, var7 + 1.5, Set.of(), 180.0F, 0.0F, false);
            var0.resetFallDistance();
            var12.resetFallDistance();
            var0.setRemainingFireTicks(0);
            var12.setRemainingFireTicks(0);
            TRAP_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 180000L));
            MutableComponent var10 = Component.translatable("hexbingo.msg.trap_start").withStyle(ChatFormatting.LIGHT_PURPLE);
            var0.sendSystemMessage(var10);
            var12.sendSystemMessage(var10);
            return true;
         }
      } else {
         return true;
      }
   }

   private static ServerPlayer findTrapTarget(ServerPlayer var0, ServerLevel var1) {
      Team var2 = team(var0);
      ServerPlayer var3 = null;
      double var4 = Double.MAX_VALUE;

      for (ServerPlayer var7 : var1.players()) {
         if (var7 != var0 && !var7.isSpectator() && (var2 == null || !var2.hasPlayer(var7))) {
            double var8 = var7.distanceToSqr(var0);
            if (var8 < var4) {
               var4 = var8;
               var3 = var7;
            }
         }
      }

      return var3;
   }

   private static void buildTrapRoom(HexEffects.TrapRoom var0) {
      for (int var1 = -3; var1 <= 3; var1++) {
         for (int var2 = -3; var2 <= 3; var2++) {
            BlockPos var3 = new BlockPos(var0.centerX + var1, var0.floorY, var0.centerZ + var2);
            trapSet(var0, var3, Blocks.BEDROCK.defaultBlockState());
            boolean var4 = Math.abs(var1) == 3 || Math.abs(var2) == 3;

            for (int var5 = 1; var5 <= 3; var5++) {
               trapSet(var0, var3.above(var5), var4 ? Blocks.BEDROCK.defaultBlockState() : Blocks.AIR.defaultBlockState());
            }

            trapSet(var0, var3.above(4), Blocks.BEDROCK.defaultBlockState());
         }
      }
   }

   private static void trapSet(HexEffects.TrapRoom var0, BlockPos var1, BlockState var2) {
      BlockPos var3 = var1.immutable();
      var0.backup.putIfAbsent(var3, var0.roomLevel.getBlockState(var3));
      var0.roomLevel.setBlockAndUpdate(var3, var2);
   }

   public static void tickTrap(MinecraftServer var0) {
      HexEffects.TrapRoom var1 = TRAP;
      if (var1 != null) {
         if (var1.loserId != null) {
            ServerPlayer var4 = var0.getPlayerList().getPlayer(var1.loserId);
            if (var4 == null) {
               finishTrap(var0, var1, false);
            } else if (var1.penaltyStarted && var4.isAlive()) {
               var1.penaltyTicks++;
               if (var1.penaltyTicks % 20 == 0) {
                  int var5 = Math.max(0, (400 - var1.penaltyTicks + 19) / 20);
                  var4.sendOverlayMessage(Component.translatable("hexbingo.msg.trap_penalty", new Object[]{var5}).withStyle(ChatFormatting.RED));
               }

               if (var1.penaltyTicks >= 400) {
                  finishTrap(var0, var1, true);
               }
            }
         } else {
            ServerPlayer var2 = var0.getPlayerList().getPlayer(var1.firstId);
            ServerPlayer var3 = var0.getPlayerList().getPlayer(var1.secondId);
            if (var2 != null && var3 != null) {
               // 决斗期间双方都不允许自然回血：每 tick 压掉 Bingo 无敌模式补满的饥饿值
               suppressTrapRegen(var2);
               suppressTrapRegen(var3);
               var1.ticks++;
               // 超时与 PVP 无关：PVP 发生后双方若停手，也必须能靠超时结束决斗，否则永久困在基岩房
               if (var1.ticks >= 6000) {
                  finishTrap(var0, var1, true);
               }
            } else {
               finishTrap(var0, var1, false);
            }
         }
      }
   }

   public static void trapIncomingDamage(LivingIncomingDamageEvent var0) {
      HexEffects.TrapRoom var1 = TRAP;
      if (var1 != null && var0.getEntity() instanceof ServerPlayer var2 && var1.involves(var2.getUUID())) {
         Entity var3 = var0.getSource().getEntity();
         if (var3 == null) {
            var3 = var0.getSource().getDirectEntity();
         }

         ServerPlayer var4 = null;
         if (var3 instanceof ServerPlayer var5) {
            var4 = var5;
         } else if (var3 instanceof Projectile var6 && var6.getOwner() instanceof ServerPlayer var7) {
            var4 = var7;
         }

         if (var4 != null && var4 != var2 && var1.involves(var4.getUUID())) {
            var0.setCanceled(false);
            var1.pvpOccurred = true;
         }
      }
   }

   // 决斗期间禁止自然回血：饥饿值压到 17 以下，并将饱和度清零
   private static void suppressTrapRegen(ServerPlayer var0) {
      FoodData var1 = var0.getFoodData();
      if (var1.getFoodLevel() > 17) {
         var1.setFoodLevel(17);
      }

      var1.setSaturation(0.0F);
   }

   private static void teleportTrapHome(ServerPlayer var0, HexEffects.TrapRoom var1) {
      boolean var2 = var1.firstId.equals(var0.getUUID());
      ServerLevel var3 = var2 ? var1.firstLevel : var1.secondLevel;
      Vec3 var4 = var2 ? var1.firstHome : var1.secondHome;
      float var5 = var2 ? var1.firstYaw : var1.secondYaw;
      float var6 = var2 ? var1.firstPitch : var1.secondPitch;
      var0.teleportTo(var3, var4.x, var4.y, var4.z, Set.of(), var5, var6, false);
      var0.resetFallDistance();
      var0.setRemainingFireTicks(0);
   }

   public static void onTrapLogout(ServerPlayer var0) {
      HexEffects.TrapRoom var1 = TRAP;
      if (var1 != null && var1.involves(var0.getUUID())) {
         MinecraftServer var2 = var0.level().getServer();
         if (var2 != null) {
            finishTrap(var2, var1, false);
         }
      }
   }

   public static void onTrapDeath(ServerPlayer var0) {
      HexEffects.TrapRoom var1 = TRAP;
      if (var1 != null && var1.involves(var0.getUUID()) && var1.loserId == null) {
         MinecraftServer var2 = var0.level().getServer();
         if (var2 != null) {
            var1.loserId = var0.getUUID();
            var1.penaltyTicks = 0;
            var1.penaltyStarted = false;
            UUID var3 = var1.firstId.equals(var0.getUUID()) ? var1.secondId : var1.firstId;
            var1.releasedId = var3;
            ServerPlayer var4 = var2.getPlayerList().getPlayer(var3);
            if (var4 != null) {
               var4.sendSystemMessage(Component.translatable("hexbingo.msg.trap_win").withStyle(ChatFormatting.GREEN));
               teleportTrapHome(var4, var1);
            }

            restoreTrapPvp(var1, var2);
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.trap_lose", new Object[]{20}).withStyle(ChatFormatting.RED));
         }
      }
   }

   public static void onTrapRespawn(ServerPlayer var0) {
      HexEffects.TrapRoom var1 = TRAP;
      if (var1 != null && var1.loserId != null && var1.loserId.equals(var0.getUUID())) {
         var0.teleportTo(var1.roomLevel, var1.centerX + 0.5, var1.floorY + 1, var1.centerZ + 0.5, Set.of(), 0.0F, 0.0F, false);
         var0.resetFallDistance();
         var0.setRemainingFireTicks(0);
         var1.penaltyTicks = 0;
         var1.penaltyStarted = true;
         var0.sendOverlayMessage(Component.translatable("hexbingo.msg.trap_penalty", new Object[]{20}).withStyle(ChatFormatting.RED));
      }
   }

   private static void restoreTrapPvp(HexEffects.TrapRoom var0, MinecraftServer var1) {
      if (!var0.pvpRestored) {
         var0.pvpRestored = true;
         var0.roomLevel.getGameRules().set(GameRules.PVP, var0.pvpWasAllowed, var1);
      }
   }

   public static void abortTrap(MinecraftServer var0) {
      if (TRAP != null) {
         finishTrap(var0, TRAP, false);
      }
   }

   public static void resetTrapCooldown() {
      TRAP_COOLDOWN.clear();
   }

   private static void finishTrap(MinecraftServer var0, HexEffects.TrapRoom var1, boolean var2) {
      if (TRAP == var1) {
         TRAP = null;
         restoreTrapPvp(var1, var0);
         ServerPlayer var3 = var0.getPlayerList().getPlayer(var1.firstId);
         ServerPlayer var4 = var0.getPlayerList().getPlayer(var1.secondId);
         if (var3 != null && var3.isAlive() && !var3.getUUID().equals(var1.releasedId)) {
            teleportTrapHome(var3, var1);
         }

         if (var4 != null && var4.isAlive() && !var4.getUUID().equals(var1.releasedId)) {
            teleportTrapHome(var4, var1);
         }

         for (Entry var6 : var1.backup.entrySet()) {
            var1.roomLevel.setBlockAndUpdate((BlockPos)var6.getKey(), (BlockState)var6.getValue());
         }

         var1.backup.clear();
         if (var2) {
            MutableComponent var7 = Component.translatable("hexbingo.msg.trap_end").withStyle(ChatFormatting.GRAY);
            if (var3 != null && !var3.getUUID().equals(var1.releasedId)) {
               var3.sendSystemMessage(var7);
            }

            if (var4 != null && !var4.getUUID().equals(var1.releasedId)) {
               var4.sendSystemMessage(var7);
            }
         }
      }
   }

   public static boolean spySwap(ServerPlayer var0, ServerPlayer var1, ServerPlayer var2) {
      if (!hasHex(var0, "spy")) {
         return false;
      }

      MinecraftServer var3 = var0.level().getServer();
      if (var3 == null) {
         return true;
      }

      if (HexGameData.get(var3).spyUsed().contains(var0.getUUID())) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.spy_used").withStyle(ChatFormatting.GRAY));
         return true;
      }

      Bingo var4 = Bingo.get(var3.overworld());
      Team var5 = var4.getTeam(var0);
      Team var6 = var4.getTeam(var2);
      boolean var7 = var5 == null
         || var6 == null
         || var2 == var1
         || !var5.hasPlayer(var1)
         || var5.hasPlayer(var2)
         || !var0.isAlive()
         || !var1.isAlive()
         || !var2.isAlive()
         || var1.isSpectator()
         || var2.isSpectator()
         || TRAP != null && (TRAP.involves(var1.getUUID()) || TRAP.involves(var2.getUUID()));
      if (var7) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.spy_invalid").withStyle(ChatFormatting.GRAY));
         return true;
      }

      if (shieldBlocks(var2, "spy")) {
         // 目标被免疫护盾抵挡：技能已消耗，标记为已使用
         HexGameData.get(var3).addSpyUsed(var0.getUUID());
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.shield_spy").withStyle(ChatFormatting.GRAY));
         return true;
      }

      List var8 = snapshotInventory(var1);
      List var9 = snapshotInventory(var2);
      List var10 = emptyInventory(var1);
      List var11 = emptyInventory(var2);

      for (int var12 = 0; var12 < var8.size() && var12 < var9.size(); var12++) {
         ItemStack var13 = (ItemStack)var8.get(var12);
         ItemStack var14 = (ItemStack)var9.get(var12);
         // 绑定物品与玻璃大炮锁定槽标记留在原主人原位，不参与交换
         if (isBoundItem(var13) || isLockMarker(var13)) {
            var10.set(var12, var13);
         }

         if (isBoundItem(var14) || isLockMarker(var14)) {
            var11.set(var12, var14);
         }
      }

      ArrayList<ItemStack> var31 = new ArrayList<>();
      ArrayList<ItemStack> var32 = new ArrayList<>();
      int var33 = Math.min(var8.size(), var9.size());

      for (int var15 = 0; var15 < var33; var15++) {
         ItemStack var16 = (ItemStack)var8.get(var15);
         ItemStack var17 = (ItemStack)var9.get(var15);
         if (!var16.isEmpty() && !isBoundItem(var16) && !isLockMarker(var16)) {
            if (((ItemStack)var11.get(var15)).isEmpty()) {
               var11.set(var15, var16);
            } else {
               var31.add(var16);
            }
         }

         if (!var17.isEmpty() && !isBoundItem(var17) && !isLockMarker(var17)) {
            if (((ItemStack)var10.get(var15)).isEmpty()) {
               var10.set(var15, var17);
            } else {
               var32.add(var17);
            }
         }
      }

      List<ItemStack> var34 = fillEmptySlots(var11, var31);
      List<ItemStack> var35 = fillEmptySlots(var10, var32);
      ServerLevel var36 = var1.level();
      ServerLevel var18 = var2.level();
      Vec3 var19 = var1.position();
      Vec3 var20 = var2.position();
      float var21 = var1.getYRot();
      float var22 = var1.getXRot();
      float var23 = var2.getYRot();
      float var24 = var2.getXRot();
      applyInventory(var1, var10);
      applyInventory(var2, var11);
      var1.teleportTo(var18, var20.x, var20.y, var20.z, Set.of(), var23, var24, false);
      var2.teleportTo(var36, var19.x, var19.y, var19.z, Set.of(), var21, var22, false);
      var1.resetFallDistance();
      var2.resetFallDistance();
      var1.setRemainingFireTicks(0);
      var2.setRemainingFireTicks(0);

      // 溢出的物品掉落到双方当前脚下（交换后），而不是交换前的位置；跨维度时重新取实例，避免旧引用掉落位置错误
      ServerPlayer var41 = var3.getPlayerList().getPlayer(var1.getUUID());
      ServerPlayer var42 = var3.getPlayerList().getPlayer(var2.getUUID());

      if (var41 != null) {
         for (ItemStack var26 : var34) {
            var41.drop(var26, false, Prediction.SERVER_ONLY);
         }
      }

      if (var42 != null) {
         for (ItemStack var39 : var35) {
            var42.drop(var39, false, Prediction.SERVER_ONLY);
         }
      }

      HexGameData.get(var3).addSpyUsed(var0.getUUID());
      MutableComponent var38 = Component.translatable("hexbingo.msg.spy_success", new Object[]{var1.getDisplayName(), var2.getDisplayName()})
         .withStyle(ChatFormatting.LIGHT_PURPLE);
      HashSet var40 = new HashSet();

      for (ServerPlayer var30 : new ServerPlayer[]{var0, var1, var2}) {
         if (var40.add(var30.getUUID())) {
            var30.sendSystemMessage(var38);
         }
      }

      return true;
   }

   private static void applyInventory(ServerPlayer var0, List<ItemStack> var1) {
      for (int var2 = 0; var2 < var1.size(); var2++) {
         var0.getInventory().setItem(var2, (ItemStack)var1.get(var2));
      }

      var0.containerMenu.broadcastChanges();
   }

   private static List<ItemStack> snapshotInventory(ServerPlayer var0) {
      ArrayList var1 = new ArrayList();
      int var2 = var0.getInventory().getContainerSize();

      for (int var3 = 0; var3 < var2; var3++) {
         var1.add(var0.getInventory().getItem(var3).copy());
      }

      return var1;
   }

   private static List<ItemStack> emptyInventory(ServerPlayer var0) {
      ArrayList var1 = new ArrayList();
      int var2 = var0.getInventory().getContainerSize();

      for (int var3 = 0; var3 < var2; var3++) {
         var1.add(ItemStack.EMPTY);
      }

      return var1;
   }

   private static List<ItemStack> fillEmptySlots(List<ItemStack> var0, List<ItemStack> var1) {
      ArrayList var2 = new ArrayList();
      int var3 = 0;

      for (ItemStack var5 : var1) {
         while (var3 < var0.size() && !((ItemStack)var0.get(var3)).isEmpty()) {
            var3++;
         }

         if (var3 < var0.size()) {
            var0.set(var3, var5);
            var3++;
         } else {
            var2.add(var5);
         }
      }

      return var2;
   }

   public static boolean isBoundItem(ItemStack var0) {
      return var0.isEmpty() ? false : BOUND_ITEM_NAMES.contains(var0.getHoverName().getString());
   }

   public static void sendBoundNoDrop(ServerPlayer var0) {
      var0.sendOverlayMessage(Component.translatable("hexbingo.msg.bound_no_drop"));
   }

   public static void sendBoundNoStore(ServerPlayer var0) {
      var0.sendOverlayMessage(Component.translatable("hexbingo.msg.bound_no_store"));
   }

   public static void onItemToss(ItemTossEvent var0) {
      if (var0.getPlayer() instanceof ServerPlayer var1 && isBoundItem(var0.getEntity().getItem())) {
         ItemStack var2 = var0.getEntity().getItem().copy();
         // 背包界面按 Ctrl+Q 整组丢弃时，原版 AbstractContainerMenu#doClick 会循环“safeTake → drop”，
         // 直到传入的 stack 变空或槽位不再是同种物品；若取消掉落后物品被放回原槽位而原 stack 仍非空，
         // 循环永不结束（服务端主线程死循环、世界卡死）。实体持有的就是原版循环里的那个 stack，先清空它让循环退出
         var0.getEntity().getItem().setCount(0);
         // 锁定槽标记由 tickLockedSlots 每 tick 维护；这里回包会与 tick 的补位叠加，导致背包数量持续增长
         if (isLockMarker(var2)) {
            var0.getEntity().discard();
            var0.setCanceled(true);
            var1.containerMenu.broadcastFullState();
            sendBoundNoDrop(var1);
            return;
         }

         // 26.3 的 PREDICTED 掉落可能在取消事件后仍保留实体：先判断能否回包，再显式回收实体，避免“地上一个 + 背包一个”
         if (!hasNamedItem(var1, var2.getHoverName().getString())) {
            var1.getInventory().add(var2);
            if (!var2.isEmpty()) {
               // 背包放不下：用绑定物品替换第一个非绑定槽位，被替换的物品直接丢到脚下
               int var3 = firstReplaceableSlot(var1);
               if (var3 >= 0) {
                  ItemStack var4 = var1.getInventory().getItem(var3).copy();
                  var1.getInventory().setItem(var3, var2.copy());
                  var1.drop(var4, false, Prediction.SERVER_ONLY);
                  var0.getEntity().discard();
                  var1.containerMenu.broadcastFullState();
                  var0.setCanceled(true);
                  var1.sendOverlayMessage(
                     Component.translatable("hexbingo.msg.bound_swap", var4.getHoverName()).withStyle(ChatFormatting.GRAY)
                  );
                  return;
               }

               // 所有槽位都是绑定物品：剩余部分留在原物品实体上并允许正常落地，避免被删除
               var0.getEntity().setItem(var2);
               var1.sendOverlayMessage(Component.translatable("hexbingo.msg.bound_no_space").withStyle(ChatFormatting.RED));
               return;
            }
         }

         // 物品已回包（或背包里已有同名绑定物品）：回收掉地上的预测实体，并强制全量同步，确保客户端只剩一份
         var0.getEntity().discard();
         var0.setCanceled(true);
         var1.containerMenu.broadcastFullState();
         sendBoundNoDrop(var1);
      }
   }

   /** 背包 0-35 格中第一个可以替换的非绑定槽位；没有则返回 -1。 */
   private static int firstReplaceableSlot(ServerPlayer var0) {
      int var1 = Math.min(36, var0.getInventory().getContainerSize());

      for (int var2 = 0; var2 < var1; var2++) {
         ItemStack var3 = var0.getInventory().getItem(var2);
         if (!var3.isEmpty() && !isBoundItem(var3)) {
            return var2;
         }
      }

      return -1;
   }

   public static void onItemStackedOnOther(ItemStackedOnOtherEvent var0) {
      if (var0.getPlayer() instanceof ServerPlayer var1) {
         Slot var2 = var0.getSlot();
         boolean var3 = isBoundItem(var0.getCarriedItem())
            && (var2.container != var1.getInventory() || var2.getItem().has(DataComponents.BUNDLE_CONTENTS));
         boolean var4 = isBoundItem(var0.getStackedOnItem()) && var0.getCarriedItem().has(DataComponents.BUNDLE_CONTENTS);
         if (var3 || var4) {
            var0.setCanceled(true);
            var0.setCancellationResult(true);
            sendBoundNoStore(var1);
         }
      }
   }

   public static void tickBoundItems(ServerPlayer var0) {
      // 只扫描玩家自己的背包界面；远程容器在关闭时统一提取，避免读取槽位触发
      // Lootr 的 unpackLootTable → closeContainers → 再次触发 Close 事件
      if (var0.containerMenu == var0.inventoryMenu) {
         extractBoundItems(var0, var0.containerMenu, true);
      }
   }

   public static void extractBoundItems(ServerPlayer var0, AbstractContainerMenu var1, boolean var2sync) {
      if (var1 == null || EXTRACTING.get()) {
         return;
      }

      EXTRACTING.set(Boolean.TRUE);

      try {
         extractBoundItems0(var0, var1, var2sync);
      } finally {
         EXTRACTING.set(Boolean.FALSE);
      }
   }

   private static void extractBoundItems0(ServerPlayer var0, AbstractContainerMenu var1, boolean var2sync) {
      boolean var2 = false;

      for (int var3 = 0; var3 < var1.slots.size(); var3++) {
         Slot var4 = var1.slots.get(var3);
         if (var4.container != var0.getInventory() && isBoundItem(var4.getItem())) {
            ItemStack var5 = var4.getItem().copy();
            var4.set(ItemStack.EMPTY);
            var4.setChanged();
            if (var0.getInventory().add(var5)) {
               var2 = true;
            } else {
               var4.set(var5);
               var4.setChanged();
            }
         }
      }

      if (var2) {
         if (var2sync) {
            var1.broadcastChanges();
         }
         sendBoundNoStore(var0);
      }
   }

   public static void resetSpy(MinecraftServer var0) {
      HexGameData.get(var0).clearSpyUsed();
   }

   private static void giveFaeItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "精怪魔法")) {
         var0.addItem(questItem(Items.AMETHYST_SHARD, "精怪魔法", "hexbingo.item.fae.lore"));
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.fae_item").withStyle(ChatFormatting.LIGHT_PURPLE));
   }

   public static boolean castFae(ServerPlayer var0) {
      if (!hasHex(var0, "fae_magic")) {
         return false;
      } else {
         long var1 = System.currentTimeMillis();
         Long var3 = FAE_COOLDOWN.get(var0.getUUID());
         if (var3 != null && var1 < var3) {
            long var11 = (var3 - var1 + 999L) / 1000L;
            var0.sendSystemMessage(
               Component.translatable("hexbingo.msg.fae_cooldown", new Object[]{Component.literal(Long.toString(var11))}).withStyle(ChatFormatting.GRAY)
            );
            return true;
         } else if (!(var0.level() instanceof ServerLevel var4)) {
            return false;
         } else {
            Team var12 = team(var0);
            ArrayList<ServerPlayer> var6 = new ArrayList<>();

            // 先收集所有有效的敌方目标（不判断护盾），用于判断技能是否“有目标发动”
            for (ServerPlayer var8 : var4.players()) {
               if (var8 != var0 && !var8.isSpectator() && (var12 == null || !var12.hasPlayer(var8))) {
                  var6.add(var8);
               }
            }

            if (var6.isEmpty()) {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.fae_no_target").withStyle(ChatFormatting.GRAY));
               return true;
            }

            // 有目标即视为技能已发动：先进入冷却；免疫护盾仅抵挡个别目标的诅咒效果
            FAE_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 300000L));
            long var13 = var1 + 60000L;
            int var14 = 0;

            for (ServerPlayer var10 : var6) {
               if (!shieldBlocks(var10, "fae_magic")) {
                  curseFae(var10, var13);
                  var14++;
               }
            }

            var0.sendSystemMessage(
               Component.translatable("hexbingo.msg.fae_cast", new Object[]{Component.literal(Integer.toString(var14))})
                  .withStyle(ChatFormatting.LIGHT_PURPLE)
            );
            return true;
         }
      }
   }

   private static void curseFae(ServerPlayer var0, long var1) {
      boolean var3 = !FAE_UNTIL.containsKey(var0.getUUID());
      FAE_UNTIL.put(var0.getUUID(), var1);
      var0.setInvisible(true);
      AttributeInstance var4 = var0.getAttribute(Attributes.MAX_HEALTH);
      if (var4 != null) {
         var4.addOrUpdateTransientModifier(new AttributeModifier(faeModifierId(var0, 0), -0.5, Operation.ADD_MULTIPLIED_BASE));
      }

      AttributeInstance var5 = var0.getAttribute(Attributes.MOVEMENT_SPEED);
      if (var5 != null) {
         var5.addOrUpdateTransientModifier(new AttributeModifier(faeModifierId(var0, 1), 0.15, Operation.ADD_MULTIPLIED_BASE));
      }

      AttributeInstance var6 = var0.getAttribute(Attributes.SCALE);
      if (var6 != null) {
         var6.addOrUpdateTransientModifier(new AttributeModifier(faeModifierId(var0, 2), -0.3, Operation.ADD_MULTIPLIED_BASE));
      }

      if (var0.getHealth() > var0.getMaxHealth()) {
         var0.setHealth(var0.getMaxHealth());
      }

      ensureFaeDisguise(var0);
      if (var3) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.fae_cursed").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   private static void ensureFaeDisguise(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         Mob var5 = FAE_DISGUISES.get(var0.getUUID());
         if (var5 != null && var5.isAlive()) {
            // 已有伪装：跨维度时直接带过去，避免在旧维度遗留无 AI 生物
            if (var5.level() != var1) {
               // 26.2 跨维度传送会重建实体实例：拿返回值更新引用，并重设 noPhysics（不在 NBT 里）
               Entity var6 = var5.teleport(new TeleportTransition(var1, new Vec3(var0.getX(), var0.getY(), var0.getZ()), Vec3.ZERO, var5.getYRot(), var5.getXRot(), Set.of(), TeleportTransition.DO_NOTHING));
               if (var6 instanceof Mob var7) {
                  var7.noPhysics = true;
                  FAE_DISGUISES.put(var0.getUUID(), var7);
               }
            }

            return;
         }

         if (var5 != null) {
            var5.discard();
         }

         EntityType var3 = FAE_TYPES.get(ThreadLocalRandom.current().nextInt(FAE_TYPES.size()));
         Mob var4 = (Mob)var3.create(var1, EntitySpawnReason.MOB_SUMMONED);
         if (var4 != null) {
            var4.setPos(var0.getX(), var0.getY(), var0.getZ());
            var4.setYRot(var0.getYRot());
            var4.setYHeadRot(var0.getYHeadRot());
            var4.setNoAi(true);
            var4.setNoGravity(true);
            var4.setPermanentlyInvulnerable(true);
            var4.setSilent(true);
            var4.setPersistenceRequired();
            var4.noPhysics = true;
            var4.setCustomName(Component.literal("精怪魔法"));
            var4.setCustomNameVisible(false);
            var1.addFreshEntity(var4);
            FAE_DISGUISES.put(var0.getUUID(), var4);
         }
      }
   }

   public static void tickFaeDisguises(MinecraftServer var0) {
      if (!FAE_UNTIL.isEmpty()) {
         long var1 = System.currentTimeMillis();

         for (UUID var4 : new ArrayList<>(FAE_UNTIL.keySet())) {
            ServerPlayer var5 = var0.getPlayerList().getPlayer(var4);
            Long var6 = FAE_UNTIL.get(var4);
            Mob var7 = FAE_DISGUISES.get(var4);
            if (var5 == null) {
               if (var7 != null) {
                  var7.discard();
                  FAE_DISGUISES.remove(var4);
               }

               // 玩家离线时保留到期时间：重登后 ensureFae 会续上伪装或调用 restoreFae 收尾，
               // 否则隐形标志会随玩家存档永久保留
            } else if (var6 != null && var1 < var6) {
               if (var7 != null && var7.isAlive()) {
                  if (var7.level() != var5.level()) {
                     // 跨维度时把伪装一起带过去，避免旧维度留下无 AI 生物；26.2 会重建实例，必须更新引用
                     Entity var8 = var7.teleport(new TeleportTransition((ServerLevel)var5.level(), new Vec3(var5.getX(), var5.getY(), var5.getZ()), Vec3.ZERO, var7.getYRot(), var7.getXRot(), Set.of(), TeleportTransition.DO_NOTHING));
                     if (var8 instanceof Mob var9) {
                        var9.noPhysics = true;
                        FAE_DISGUISES.put(var4, var9);
                        var7 = var9;
                     } else {
                        continue;
                     }
                  }

                  var7.setPos(var5.getX(), var5.getY(), var5.getZ());
                  var7.setYRot(var5.getYRot());
                  var7.setYHeadRot(var5.getYHeadRot());
                  var7.setXRot(0.0F);
                  var7.setDeltaMovement(Vec3.ZERO);
               } else {
                  if (var7 != null) {
                     var7.discard();
                     FAE_DISGUISES.remove(var4);
                  }

                  ensureFaeDisguise(var5);
               }
            } else {
               restoreFae(var5);
               if (var6 != null) {
                  var5.sendSystemMessage(Component.translatable("hexbingo.msg.fae_end").withStyle(ChatFormatting.LIGHT_PURPLE));
               }
            }

            if (var5 != null && var6 != null && var1 < var6 && var0.getTickCount() % 20 == 0) {
               int var8 = Math.max(0, (int)((var6 - var1 + 999L) / 1000L));
               var5.sendOverlayMessage(Component.translatable("hexbingo.msg.fae_timer", new Object[]{var8}).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
         }
      }
   }

   public static void ensureFae(ServerPlayer var0) {
      Long var1 = FAE_UNTIL.get(var0.getUUID());
      if (var1 != null) {
         if (System.currentTimeMillis() >= var1) {
            restoreFae(var0);
         } else {
            curseFae(var0, var1);
         }
      }
   }

   public static void onFaeDeath(ServerPlayer var0) {
      Mob var1 = FAE_DISGUISES.remove(var0.getUUID());
      if (var1 != null) {
         var1.discard();
      }
   }

   public static void onFaeLogout(ServerPlayer var0) {
      Mob var1 = FAE_DISGUISES.remove(var0.getUUID());
      if (var1 != null) {
         var1.discard();
      }
   }

   public static void restoreFae(ServerPlayer var0) {
      FAE_UNTIL.remove(var0.getUUID());
      Mob var2 = FAE_DISGUISES.remove(var0.getUUID());
      if (var2 != null) {
         var2.discard();
      }

      // 无条件清除隐形：离线/重启后记录可能已丢失，不能只依赖 FAE_UNTIL 是否存在
      var0.setInvisible(false);

      removeFaeModifier(var0, Attributes.MAX_HEALTH, 0);
      removeFaeModifier(var0, Attributes.MOVEMENT_SPEED, 1);
      removeFaeModifier(var0, Attributes.SCALE, 2);
      if (var0.getHealth() > var0.getMaxHealth()) {
         var0.setHealth(var0.getMaxHealth());
      }
   }

   /** 每个目标独立的精怪魔法修饰符 ID，避免不同施法者的诅咒在属性上互相覆盖。 */
   private static Identifier faeModifierId(ServerPlayer var0, int var1) {
      return modifierId("fae_magic_" + Long.toHexString(var0.getUUID().getLeastSignificantBits()), var1);
   }

   private static void removeFaeModifier(ServerPlayer var0, Holder<Attribute> var1, int var2) {
      AttributeInstance var3 = var0.getAttribute(var1);
      if (var3 != null) {
         var3.removeModifier(faeModifierId(var0, var2));
      }
   }

   private static void enforceLockedSlots(ServerPlayer var0, HexEffect var1) {
      int var2 = Math.max(0, var1.min);
      int var3 = Math.min(35, var1.max);
      if (var3 >= var2) {
         boolean var4 = false;

         for (int var5 = var2; var5 <= var3; var5++) {
            ItemStack var6 = var0.getInventory().getItem(var5);
            if (!isLockMarker(var6)) {
               if (!var6.isEmpty()) {
                  ItemStack var7 = var6.copy();
                  var0.getInventory().setItem(var5, ItemStack.EMPTY);
                  int var8 = -1;

                  for (int var9 = 0; var9 < var2; var9++) {
                     if (var0.getInventory().getItem(var9).isEmpty()) {
                        var8 = var9;
                        break;
                     }
                  }

                  if (var8 >= 0) {
                     var0.getInventory().setItem(var8, var7);
                  } else {
                     var0.drop(var7, false, Prediction.SERVER_ONLY);
                  }
               }

               var0.getInventory().setItem(var5, lockMarker());
               var4 = true;
            }
         }

         for (int var10 = 0; var10 < var0.getInventory().getContainerSize(); var10++) {
            if ((var10 < var2 || var10 > var3) && isLockMarker(var0.getInventory().getItem(var10))) {
               var0.getInventory().setItem(var10, ItemStack.EMPTY);
               var4 = true;
            }
         }

         if (var4) {
            var0.containerMenu.broadcastChanges();
         }
      }
   }

   public static void tickLockedSlots(MinecraftServer var0) {
      for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
         for (Hex var4 : hexes(var2)) {
            for (HexEffect var6 : var4.effects()) {
               if ("locked_slots".equals(var6.type)) {
                  enforceLockedSlots(var2, var6);
               }
            }
         }
      }
   }

   public static void clearLockedSlotMarkers(ServerPlayer var0) {
      boolean var1 = false;

      for (int var2 = 0; var2 < var0.getInventory().getContainerSize(); var2++) {
         if (isLockMarker(var0.getInventory().getItem(var2))) {
            var0.getInventory().setItem(var2, ItemStack.EMPTY);
            var1 = true;
         }
      }

      if (var1) {
         var0.containerMenu.broadcastChanges();
      }
   }

   private static ItemStack lockMarker() {
      ItemStack var0 = new ItemStack(Items.BARRIER);
      var0.set(DataComponents.CUSTOM_NAME, Component.literal("玻璃大炮锁定槽"));
      return var0;
   }

   private static boolean isLockMarker(ItemStack var0) {
      return var0.is(Items.BARRIER) && var0.getHoverName().getString().equals("玻璃大炮锁定槽");
   }

   private static void lockEnemyBreaking(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null) {
         Team var8 = team(var0);
         long var4 = System.currentTimeMillis() + Math.max(1, var1) * 1000L;

         for (ServerPlayer var7 : var2.getPlayerList().getPlayers()) {
            if (var7 != var0 && (var8 == null || !var8.hasPlayer(var7))) {
               if (shieldBlocks(var7, "block_break_block")) {
                  continue;
               }

               BREAK_LOCK.put(var7.getUUID(), var4);
               var7.sendSystemMessage(Component.translatable("hexbingo.msg.break_locked", new Object[]{var1}).withStyle(ChatFormatting.RED));
            }
         }
      }
   }

   private static void giveUntouchableItem(ServerPlayer var0) {
      var0.addItem(questItem(Items.BARRIER, "你摸不到", "hexbingo.item.untouchable.lore"));
   }

   public static boolean castUntouchable(ServerPlayer var0) {
      if (!hasHex(var0, "untouchable")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = UNTOUCHABLE_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.untouchable_cooldown", new Object[]{Component.literal(Long.toString(var4))})
               .withStyle(ChatFormatting.GRAY)
         );
         return true;
      }

      lockEnemyBreaking(var0, 30);
      UNTOUCHABLE_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, UNTOUCHABLE_COOLDOWN_MS));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.untouchable_used").withStyle(ChatFormatting.AQUA));
      return true;
   }

   public static long breakLockRemainingMs(ServerPlayer var0) {
      Long var1 = BREAK_LOCK.get(var0.getUUID());
      if (var1 == null) {
         return 0L;
      }

      long var2 = var1 - System.currentTimeMillis();
      return Math.max(0L, var2);
   }

   public static boolean isBreakLocked(ServerPlayer var0) {
      Long var1 = BREAK_LOCK.get(var0.getUUID());
      return var1 != null && System.currentTimeMillis() < var1;
   }

   public static void clearBreakLocks() {
      BREAK_LOCK.clear();
   }

   public static boolean isCraftingBlocked(ServerPlayer var0) {
      return hasHex(var0, "back_to_basics");
   }

   private static void playSongBuff(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      SoundEvent var2 = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("hexbingo", "guyongzhe"));
      if (var1 != null) {
         for (ServerPlayer var4 : var1.getPlayerList().getPlayers()) {
            var4.level().playSound(null, var4.getX(), var4.getY(), var4.getZ(), var2, SoundSource.RECORDS, 1.0F, 1.0F);
         }
      }

      Holder var5 = randomSongBuff(var0);
      SONG_BUFFS.put(var0.getUUID(), var5);
      var0.addEffect(new MobEffectInstance(var5, -1, 0, true, false, false));
      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.song_buff", new Object[]{((MobEffect)var5.value()).getDisplayName()}).withStyle(ChatFormatting.LIGHT_PURPLE)
      );
   }

   private static void playDechiSong(ServerPlayer var0, int var1) {
      SoundEvent var2 = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("hexbingo", "dechi_song"));
      var0.connection
         .send(
            new ClientboundSoundPacket(
               Holder.direct(var2), SoundSource.RECORDS, var0.getX(), var0.getY(), var0.getZ(), 1.0F, 1.0F, var0.getRandom().nextLong()
            )
         );

      var0.addEffect(new MobEffectInstance(MobEffects.LUCK, Math.max(1, var1) * 20, 2 + ThreadLocalRandom.current().nextInt(3), false, true, true));
      Registry<Enchantment> var6 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      Holder<Enchantment> var7 = var6.wrapAsHolder((Enchantment)var6.getValueOrThrow(Enchantments.FORTUNE));
      int var8 = 0;

      for (int var9 = 0; var9 < var0.getInventory().getContainerSize(); var9++) {
         // 副手也在 getContainerSize() 范围内，留到下面单独处理，避免同一把镐被附魔两次
         if (var9 == Inventory.SLOT_OFFHAND) {
            continue;
         }

         ItemStack var10 = var0.getInventory().getItem(var9);
         if (!var10.isEmpty() && var10.is(ItemTags.PICKAXES)) {
            int var11 = Math.max(2 + ThreadLocalRandom.current().nextInt(2), EnchantmentHelper.getItemEnchantmentLevel(var7, var10));
            EnchantmentHelper.updateEnchantments(var10, var12 -> var12.set(var7, var11));
            var8++;
         }
      }

      ItemStack var13 = var0.getOffhandItem();
      if (!var13.isEmpty() && var13.is(ItemTags.PICKAXES)) {
         int var14 = Math.max(2 + ThreadLocalRandom.current().nextInt(2), EnchantmentHelper.getItemEnchantmentLevel(var7, var13));
         EnchantmentHelper.updateEnchantments(var13, var15 -> var15.set(var7, var14));
         var8++;
      }

      var0.containerMenu.broadcastChanges();
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dechi_song", new Object[]{var8}).withStyle(ChatFormatting.GOLD));
   }

   private static void ensureSongBuff(ServerPlayer var0) {
      Holder var1 = SONG_BUFFS.get(var0.getUUID());
      if (var1 == null) {
         var1 = randomSongBuff(var0);
         SONG_BUFFS.put(var0.getUUID(), var1);
      }

      if (var0.getEffect(var1) == null) {
         var0.addEffect(new MobEffectInstance(var1, -1, 0, true, false, false));
      }
   }

   private static Holder<MobEffect> randomSongBuff(ServerPlayer var0) {
      Holder<MobEffect>[] var1 = new Holder[]{
         MobEffects.SPEED,
         MobEffects.HASTE,
         MobEffects.STRENGTH,
         MobEffects.RESISTANCE,
         MobEffects.REGENERATION,
         MobEffects.ABSORPTION,
         MobEffects.NIGHT_VISION,
         MobEffects.WATER_BREATHING,
         MobEffects.FIRE_RESISTANCE,
         MobEffects.JUMP_BOOST
      };
      ArrayList<Holder<MobEffect>> var2 = new ArrayList<>();

      for (Holder<MobEffect> var3 : var1) {
         MobEffectInstance var4 = var0.getEffect(var3);
         if (var4 == null || !var4.isInfiniteDuration()) {
            var2.add(var3);
         }
      }

      if (var2.isEmpty()) {
         for (Holder<MobEffect> var6 : var1) {
            var2.add(var6);
         }
      }

      return var2.get(ThreadLocalRandom.current().nextInt(var2.size()));
   }

   private static void utopia(ServerPlayer var0) {
      for (MobEffectInstance var2 : new ArrayList<>(var0.getActiveEffects())) {
         var0.removeEffect(var2.getEffect());
      }

      Holder<MobEffect>[] var3 = new Holder[]{
         MobEffects.SPEED,
         MobEffects.HASTE,
         MobEffects.STRENGTH,
         MobEffects.RESISTANCE,
         MobEffects.REGENERATION,
         MobEffects.ABSORPTION,
         MobEffects.NIGHT_VISION,
         MobEffects.WATER_BREATHING,
         MobEffects.FIRE_RESISTANCE,
         MobEffects.JUMP_BOOST,
         MobEffects.LUCK,
         MobEffects.HEALTH_BOOST,
         MobEffects.SATURATION,
         MobEffects.DOLPHINS_GRACE,
         MobEffects.SLOW_FALLING,
         MobEffects.SLOWNESS,
         MobEffects.MINING_FATIGUE,
         MobEffects.WEAKNESS,
         MobEffects.POISON,
         MobEffects.HUNGER,
         MobEffects.NAUSEA,
         MobEffects.BLINDNESS,
         MobEffects.DARKNESS,
         MobEffects.UNLUCK
      };
      ArrayList<Holder<MobEffect>> var4 = new ArrayList<>();

      for (Holder<MobEffect> var8 : var3) {
         var4.add(var8);
      }

      MutableComponent var5 = Component.empty();
      int var6 = Math.min(5, var4.size());

      for (int var7 = 0; var7 < var6; var7++) {
         Holder<MobEffect> var9 = var4.remove(ThreadLocalRandom.current().nextInt(var4.size()));
         var0.addEffect(new MobEffectInstance(var9, -1, 0, true, false, false));
         if (var7 > 0) {
            var5.append(Component.literal("、"));
         }

         var5.append(((MobEffect)var9.value()).getDisplayName());
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.utopia", new Object[]{var5}).withStyle(ChatFormatting.GOLD));
   }

   private static void killStack(ServerPlayer var0, LivingEntity var1) {
      int var2 = 50;
      boolean var3 = false;

      for (Hex var5 : hexes(var0)) {
         for (HexEffect var7 : var5.effects()) {
            if (var7.type.equals("kill_stack_crate")) {
               var3 = true;
               if (var7.interval > 0) {
                  var2 = var7.interval;
               }
            }
         }
      }

      if (var3) {
         int var8 = KILL_STACKS.merge(var0.getUUID(), 1, Integer::sum);
         if (var8 % Math.max(1, var2) == 0) {
            spawnLootChest(var0, var8 / Math.max(1, var2));
            giveStackExtras(var0, var8);
         }

         if (var8 == 165) {
            grantRandomHex(var0, "prismatic", "stack");
         }

         // 叠角龙：超过 250 层时提前警告全服并播放龙吼；300 层仍然直接判胜
         if (var8 == 251) {
            stackDragonWarning(var0);
         }

         if (var8 == 300) {
            stackDragonVictory(var0);
         }
      }
   }

   // 叠角龙：>250 层警告（全服聊天 + 每个人位置播放一声龙吼）
   private static void stackDragonWarning(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      if (Bingo.get(var0.level()).running()) {
         Component var2 = Component.translatable("hexbingo.msg.stack_dragon_win").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
         for (ServerPlayer var3 : var1.getPlayerList().getPlayers()) {
            var3.sendSystemMessage(var2);
            var3.level().playSound(null, var3.getX(), var3.getY(), var3.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 1.0F, 0.8F);
         }
      }
   }

   private static void stackDragonVictory(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         Bingo var2 = Bingo.get(var0.level());
         if (var2.running()) {
            Team var3 = var2.getTeam(var0);
            if (var3 != null) {
               try {
                  Method var5 = Bingo.class.getDeclaredMethod("setWin", Team.class);
                  var5.setAccessible(true);
                  var5.invoke(var2, var3);
               } catch (Exception var6) {
                  HexBingo.LOGGER.error("Failed to force a stack dragon victory", var6);
               }
            }
         }
      }
   }

   private static void giveStackExtras(ServerPlayer var0, int var1) {
      ThreadLocalRandom var2 = ThreadLocalRandom.current();
      if (var1 >= 60) {
         var0.addItem(stackBook(var0, 2 + var2.nextInt(4)));
      }

      if (var1 >= 105) {
         Item[] var3 = new Item[]{
            Items.NETHERITE_HELMET,
            Items.NETHERITE_CHESTPLATE,
            Items.NETHERITE_LEGGINGS,
            Items.NETHERITE_BOOTS,
            Items.NETHERITE_SWORD,
            Items.NETHERITE_PICKAXE,
            Items.NETHERITE_AXE
         };
         var0.addItem(new ItemStack(var3[var2.nextInt(var3.length)]));
      }

      if (var1 >= 120) {
         var0.addItem(new ItemStack(Items.BLAZE_POWDER, 4 + var2.nextInt(5)));
      }

      if (var1 >= 135) {
         var0.addItem(new ItemStack(Items.WITHER_SKELETON_SKULL));
      }

      if (var1 >= 150) {
         var0.addItem(new ItemStack(Items.NETHER_STAR));
      }
   }

   private static ItemStack stackBook(ServerPlayer var0, int var1) {
      ItemStack var2 = new ItemStack(Items.ENCHANTED_BOOK);
      Registry<Enchantment> var3 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      List<Holder<Enchantment>> var4 = new ArrayList<>(var3.listElements().toList());
      Collections.shuffle(var4, ThreadLocalRandom.current());
      ItemEnchantments.Mutable var5 = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);

      for (int var6 = 0; var6 < Math.min(var1, var4.size()); var6++) {
         var5.set(var4.get(var6), 1 + ThreadLocalRandom.current().nextInt(3));
      }

      var2.set(DataComponents.STORED_ENCHANTMENTS, var5.toImmutable());
      return var2;
   }

   /** 箱子生成位置：空气或水源方块都可以（水中直接把水替换成箱子）。 */
   private static boolean canPlaceChest(ServerLevel var0, BlockPos var1) {
      BlockState var2 = var0.getBlockState(var1);
      return var2.isAir() || var2.is(Blocks.WATER);
   }

   private static void spawnLootChest(ServerPlayer var0, int var1) {
      if (var0.level() instanceof ServerLevel var2) {
         ThreadLocalRandom var11 = ThreadLocalRandom.current();
         BlockPos var4 = var0.blockPosition();

         for (int var5 = 0; var5 < 16; var5++) {
            BlockPos var6 = var4.offset(var11.nextInt(5) - 2, var11.nextInt(3), var11.nextInt(5) - 2);
            if (canPlaceChest(var2, var6)) {
               var2.setBlockAndUpdate(var6, Blocks.CHEST.defaultBlockState());
               if (var2.getBlockEntity(var6) instanceof ChestBlockEntity var7) {
                  int var13 = Math.min(27, 3 + var1 * 2);

                  for (int var9 = 0; var9 < var13; var9++) {
                     Item var10 = lootItem(var11, var1);
                     var7.setItem(var9, new ItemStack(var10, 1 + var11.nextInt(3)));
                  }

                  var7.setChanged();
                  // 叠角龙开箱：不死图腾粒子 + 经验“叮”声
                  var2.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, var6.getX() + 0.5, var6.getY() + 1.0, var6.getZ() + 0.5, 40, 0.6, 0.8, 0.6, 0.45);
                  var2.playSound(
                     null, var6.getX() + 0.5, var6.getY() + 0.5, var6.getZ() + 0.5, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.2F
                  );
                  var0.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
                  return;
               }
            }
         }

         for (int var12 = 0; var12 < 3 + var1; var12++) {
            var0.addItem(new ItemStack(lootItem(var11, var1)));
         }
      }
   }

   private static Item lootItem(ThreadLocalRandom var0, int var1) {
      ArrayList var2 = new ArrayList<>(RANDOM_ITEMS);
      if (var1 >= 2) {
         var2.add(Items.DIAMOND);
         var2.add(Items.EMERALD);
         var2.add(Items.GOLDEN_APPLE);
         var2.add(Items.ENDER_PEARL);
      }

      if (var1 >= 4) {
         var2.add(Items.NETHERITE_SCRAP);
         var2.add(Items.ENCHANTED_GOLDEN_APPLE);
      }

      // 叠角龙箱子：约 40% 概率产出加权装备（武器 + 全套护甲），等级越高越好
      if (var0.nextInt(100) < 40) {
         return stackGearItem(var0, var1);
      }

      return (Item)var2.get(var0.nextInt(var2.size()));
   }

   /**
    * 叠角龙箱子装备池：皮革/木/石/金/锁链/铁/钻石/下界合金按箱子等级加权。
    * 每个等级先按权重选材质，再在该材质的武器或护甲中随机。
    */
   private static Item stackGearItem(ThreadLocalRandom var0, int var1) {
      Item[][] var2 = new Item[][]{
         {Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS},
         {Items.WOODEN_SWORD, Items.WOODEN_AXE},
         {Items.STONE_SWORD, Items.STONE_AXE},
         {Items.GOLDEN_SWORD, Items.GOLDEN_AXE},
         {Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS},
         {Items.IRON_SWORD, Items.IRON_AXE},
         {Items.DIAMOND_SWORD, Items.DIAMOND_AXE},
         {Items.NETHERITE_SWORD, Items.NETHERITE_AXE}
      };
      // 行 = 箱子等级 1/2/3/4+；列对应上面的 皮革/木/石/金/锁链/铁/钻石/下界合金
      int[][] var3 = new int[][]{
         {30, 25, 20, 12, 8, 5, 0, 0},
         {15, 10, 20, 15, 15, 20, 5, 0},
         {5, 3, 10, 10, 12, 30, 25, 5},
         {0, 0, 5, 5, 5, 20, 45, 20}
      };
      int var4 = Math.min(Math.max(1, var1), 4) - 1;
      int var5 = 0;

      for (int var6 = 0; var6 < var2.length; var6++) {
         var5 += var3[var4][var6];
      }

      int var7 = var0.nextInt(Math.max(1, var5));

      for (int var8 = 0; var8 < var2.length; var8++) {
         var7 -= var3[var4][var8];
         if (var7 < 0) {
            return var2[var8][var0.nextInt(var2[var8].length)];
         }
      }

      return Items.IRON_SWORD;
   }

   public static void blockDrops(BlockDropsEvent var0) {
      if (var0.getBreaker() instanceof ServerPlayer var1) {
         double var4 = dropMultiplier(var1, var0.getTool(), true);
         if (var4 > 1.0) {
            multiplyDrops(var0.getLevel(), var0.getDrops(), var4);
         }

         if (hasEffect(var1, "sand_gold") && var0.getState().is(BlockTags.SAND) && ThreadLocalRandom.current().nextDouble() < 0.1333) {
            var0.getDrops()
               .add(
                  new ItemEntity(
                     var0.getLevel(), var0.getPos().getX() + 0.5, var0.getPos().getY() + 0.5, var0.getPos().getZ() + 0.5, new ItemStack(Items.GOLD_NUGGET)
                  )
               );
         }

         // 矿脉嗅觉：挖石头类方块 5% 额外掉 1 个随机矿石
         if (hasHex(var1, "ore_sense") && ORE_SENSE_BLOCKS.contains(var0.getState().getBlock()) && ThreadLocalRandom.current().nextDouble() < 0.05) {
            ArrayList<Item> var9 = new ArrayList<>(ORE_SENSE_DROPS);
            Item var10 = var9.get(ThreadLocalRandom.current().nextInt(var9.size()));
            var0.getDrops()
               .add(
                  new ItemEntity(
                     var0.getLevel(), var0.getPos().getX() + 0.5, var0.getPos().getY() + 0.5, var0.getPos().getZ() + 0.5, new ItemStack(var10)
                  )
               );
         }

         if (hasHex(var1, "auto_smelt")) {
            autoSmeltDrops(var1, var0.getDrops());
         }

         if (hasHex(var1, "scavenger")) {
            scavengerDrop(var1, var0);
         }
      }
   }

   public static void livingDrops(LivingDropsEvent var0) {
      // 驯龙高手：幼龙击杀的生物，掉落物直接调回给主人
      if (var0.getSource().getEntity() instanceof Phantom var9 && isDragonPet(var9) && var0.getEntity().level() instanceof ServerLevel var10) {
         ServerPlayer var11 = null;

         for (Map.Entry<UUID, Phantom> var12 : DRAGON_PETS.entrySet()) {
            if (var12.getValue() == var9) {
               var11 = var10.getServer() == null ? null : var10.getServer().getPlayerList().getPlayer(var12.getKey());
               break;
            }
         }

         if (var11 != null) {
            for (ItemEntity var13 : new ArrayList<>(var0.getDrops())) {
               if (!var11.getInventory().add(var13.getItem())) {
                  var11.drop(var13.getItem(), false, Prediction.SERVER_ONLY);
               }
            }

            var0.getDrops().clear();
         }
      }

      ServerPlayer var20 = killCredit(var0);

      if (var20 != null && var0.getEntity().level() instanceof ServerLevel var21 && LOUIS_PENDING.contains(var20.getUUID()) && hasHex(var20, "louis_xvi")) {
         louisXviDrop(var20, var0, var21);
      }

      if (var20 != null && var0.getEntity().level() instanceof ServerLevel var2) {
         double var6 = dropMultiplier(var20, ItemStack.EMPTY, false);
         if (var6 > 1.0) {
            multiplyDrops(var2, var0.getDrops(), var6);
         }

         if (var0.getEntity() instanceof Sheep && hasHex(var20, "sheep_wool")) {
            ThreadLocalRandom var7 = ThreadLocalRandom.current();
            // 50% 概率随机掉落 1-3 个物品，随机池与仆从大师一致（不写进描述）
            if (var7.nextDouble() < 0.5) {
               Entity var8 = var0.getEntity();
               int var9 = 1 + var7.nextInt(3);

               for (int var10 = 0; var10 < var9; var10++) {
                  Item var11 = randomPetItem();
                  if (var11 != null) {
                     var0.getDrops().add(new ItemEntity(var2, var8.getX(), var8.getY() + 0.5, var8.getZ(), new ItemStack(var11)));
                  }
               }
            }
         }

         if (var0.getEntity() instanceof Enderman && hasHex(var20, "ender_slayer")) {
            enderSlayerDrop(var20, var0, var2);
         }

         if (hasHex(var20, "loot_hunter") && !(var0.getEntity() instanceof Player)) {
            lootHunterDrop(var20, var0, var2);
         }

         if (LOUIS_PENDING.contains(var20.getUUID()) && hasHex(var20, "louis_xvi")) {
            louisXviDrop(var20, var0, var2);
         }
      }
   }

   // 末影杀手：击杀末影人 3% 掉落附魔书（精准采集 0.6% / 经验修补 1.2% / 无限 1.2%）
   private static void enderSlayerDrop(ServerPlayer var0, LivingDropsEvent var1, ServerLevel var2) {
      ThreadLocalRandom var3 = ThreadLocalRandom.current();
      if (var3.nextDouble() < 0.03) {
         Registry<Enchantment> var4 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         double var5 = var3.nextDouble();
         Holder<Enchantment> var6;
         if (var5 < 0.2) {
            var6 = var4.wrapAsHolder((Enchantment)var4.getValueOrThrow(Enchantments.SILK_TOUCH));
         } else if (var5 < 0.6) {
            var6 = var4.wrapAsHolder((Enchantment)var4.getValueOrThrow(Enchantments.MENDING));
         } else {
            var6 = var4.wrapAsHolder((Enchantment)var4.getValueOrThrow(Enchantments.INFINITY));
         }

         ItemStack var7 = EnchantmentHelper.createBook(new EnchantmentInstance(var6, 1));
         Entity var8 = var1.getEntity();
         var1.getDrops().add(new ItemEntity(var2, var8.getX(), var8.getY() + 0.5, var8.getZ(), var7));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.ender_slayer", new Object[]{var7.getHoverName()}).withStyle(ChatFormatting.GOLD));
      }
   }

   private static ServerPlayer killCredit(LivingDropsEvent var0) {
      Entity var1 = var0.getSource().getEntity();
      if (var1 instanceof ServerPlayer var2) {
         return var2;
      } else {
         return var1 instanceof Projectile var3 && var3.getOwner() instanceof ServerPlayer var4 ? var4 : null;
      }
   }

   private static double dropMultiplier(ServerPlayer var0, ItemStack var1, boolean var2) {
      double var3 = 1.0;

      for (Hex var6 : hexes(var0)) {
         for (HexEffect var8 : var6.effects()) {
            if (var8.type.equals("drop_multiplier")) {
               if (var8.amount > 1.0) {
                  double var9 = var8.amount;
                  if (var2) {
                     Registry var11 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                     Holder var12 = var11.wrapAsHolder((Enchantment)var11.getValueOrThrow(Enchantments.FORTUNE));
                     int var13 = EnchantmentHelper.getItemEnchantmentLevel(var12, var1);
                     int var14 = (int)var0.getAttributeValue(Attributes.LUCK);
                     var9 *= 1.0 + 0.25 * var13 + 0.25 * var14;
                  } else {
                     // 生物掉落没有时运附魔，但仍受幸运属性加成
                     var9 *= 1.0 + 0.25 * (int)var0.getAttributeValue(Attributes.LUCK);
                  }

                  var3 = Math.max(var3, var9);
               } else {
                  double var15 = var8.percent;
                  if (!var2) {
                     Registry var16 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                     Holder var17 = var16.wrapAsHolder((Enchantment)var16.getValueOrThrow(Enchantments.LOOTING));
                     var15 += 0.25 * EnchantmentHelper.getItemEnchantmentLevel(var17, var0.getMainHandItem());
                  }

                  var3 += var15;
               }
            }
         }
      }

      return var3;
   }

   private static void multiplyDrops(ServerLevel var0, Collection<ItemEntity> var1, double var2) {
      ArrayList<ItemEntity> var4 = new ArrayList<>();

      for (ItemEntity var6 : var1) {
         ItemStack var7 = var6.getItem();
         if (!var7.isEmpty()) {
            int var8 = Math.max(1, var7.getMaxStackSize());
            int var9 = (int)Math.round(var7.getCount() * var2);
            if (var9 > var7.getCount()) {
               var7.setCount(Math.min(var8, var9));
               int var10 = var9 - var7.getCount();

               while (var10 > 0) {
                  int var11 = Math.min(var8, var10);
                  ItemEntity var12 = new ItemEntity(var0, var6.getX(), var6.getY(), var6.getZ(), new ItemStack(var7.getItem(), var11));
                  var12.setDeltaMovement(var6.getDeltaMovement());
                  var4.add(var12);
                  var10 -= var11;
               }
            }
         }
      }

      for (ItemEntity var14 : var4) {
         var0.addFreshEntity(var14);
      }
   }

   public static void crafted(ItemCraftedEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         if (hasHex(var1, "archmage")) {
            Container var7 = var0.getInventory();
            ThreadLocalRandom var3 = ThreadLocalRandom.current();

            for (int var4 = 0; var4 < var7.getContainerSize(); var4++) {
               ItemStack var5 = var7.getItem(var4);
               if (!var5.isEmpty() && var3.nextDouble() < 0.1) {
                  ItemStack var6 = var5.copy();
                  var6.setCount(1);
                  var1.addItem(var6);
               }
            }
         }

         if (hasHex(var1, "inventor")) {
            ItemStack var8 = var0.getCrafting();
            if (!var8.isEmpty() && isToolOrArmor(var8)) {
               enchantStack(var1, var8);
            }
         }
      }
   }

   private static boolean isToolOrArmor(ItemStack var0) {
      return var0.is(ItemTags.SWORDS)
         || var0.is(ItemTags.AXES)
         || var0.is(ItemTags.PICKAXES)
         || var0.is(ItemTags.SHOVELS)
         || var0.is(ItemTags.HOES)
         || var0.is(ItemTags.ARMOR_ENCHANTABLE);
   }

   private static void enchantStack(ServerPlayer var0, ItemStack var1) {
      Registry<Enchantment> var2 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      List<Holder<Enchantment>> var3 = var2.entrySet().stream().map(var1x -> var2.wrapAsHolder((Enchantment)var1x.getValue())).toList();
      if (!var3.isEmpty()) {
         ThreadLocalRandom var4 = ThreadLocalRandom.current();
         int var5 = 1 + var4.nextInt(5);

         for (int var6 = 0; var6 < var5; var6++) {
            var1.enchant((Holder)var3.get(var4.nextInt(var3.size())), 1 + var4.nextInt(3));
         }

         var0.containerMenu.broadcastChanges();
      }
   }

   private static void grantRandomHex(ServerPlayer var0, String var1) {
      grantRandomHex(var0, var1, null);
   }

   private static void grantRandomHex(ServerPlayer var0, String var1, String prefix) {
      grantRandomHex(var0, List.of(var1), prefix);
   }

   // 从指定颜色档位合并后的奖池里随机抽取一个未拥有的海克斯
   private static void grantRandomHex(ServerPlayer var0, List<String> var1, String prefix) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null && GRANT_DEPTH.get() < 8) {
         HexGameData var3 = HexGameData.get(var2);
         if (var3.mayhem()) {
            if (var3.hexesLocked()) {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.hex_locked").withStyle(ChatFormatting.DARK_GRAY));
               return;
            }

            UUID var4 = var0.getUUID();
            ArrayList var5 = new ArrayList();

            for (String var14 : var1) {
               for (Hex var7 : HexRegistry.byColor(HexColor.byId(var14))) {
                  if (!var3.hexes(var4).contains(var7.id())
                     && !var7.id().equals(HexRegistry.OFFER_UPGRADE)
                     && !var7.id().equals(HexRegistry.ASCETIC)
                     && !var7.id().equals(HexRegistry.ALL_MINE)
                     && !var7.id().equals("still_water")
                     && !(isEndExiled(var0) && var7.id().equals("star_voyage"))
                     && !var5.contains(var7)) {
                     var5.add(var7);
                  }
               }
            }

            if (!var5.isEmpty()) {
               Hex var12 = (Hex)var5.get(ThreadLocalRandom.current().nextInt(var5.size()));
               GRANT_DEPTH.set(GRANT_DEPTH.get() + 1);

               try {
                  if (var3.addHex(var4, var12.id()) && prefix != null) {
                     var3.markGranted(var4, var12.id(), prefix);
                  }

                  List var13 = var12.effects();

                  for (int var8 = 0; var8 < var13.size(); var8++) {
                     applyImmediate(var0, var12.id(), var8, (HexEffect)var13.get(var8));
                  }

                  var0.sendSystemMessage(
                     Component.translatable(
                           "hexbingo.msg.random_hex",
                           new Object[]{
                              Component.translatable("hexbingo.color." + var12.color().id),
                              Component.translatable("hexbingo.hex." + var12.id() + ".name")
                           }
                        )
                        .withStyle(ChatFormatting.LIGHT_PURPLE)
                  );
               } finally {
                  GRANT_DEPTH.set(GRANT_DEPTH.get() - 1);
               }
            }
         }
      }
   }

   public static int grantRandomHexToAll(MinecraftServer var0) {
      HexGameData var1 = HexGameData.get(var0);
      if (!var1.mayhem() || var1.hexesLocked()) {
         return 0;
      }

      Bingo var2 = Bingo.get(var0.overworld());
      int var3 = 0;

      for (ServerPlayer var5 : var0.getPlayerList().getPlayers()) {
         if (var2.getTeam(var5) != null && grantRandomAnyHex(var5)) {
            var3++;
         }
      }

      return var3;
   }

   private static boolean grantRandomAnyHex(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null && GRANT_DEPTH.get() < 4) {
         HexGameData var2 = HexGameData.get(var1);
         if (!var2.mayhem() || var2.hexesLocked()) {
            return false;
         }

         UUID var3 = var0.getUUID();
         ArrayList var4 = new ArrayList();

         for (HexColor var8 : HexColor.values()) {
            for (Hex var10 : HexRegistry.byColor(var8)) {
               if (!var2.hexes(var3).contains(var10.id())
                  && !var10.id().equals(HexRegistry.OFFER_UPGRADE)
                  && !var10.id().equals(HexRegistry.ASCETIC)
                  && !var10.id().equals(HexRegistry.ALL_MINE)
                  && !(isEndExiled(var0) && var10.id().equals("star_voyage"))) {
                  var4.add(var10);
               }
            }
         }

         if (var4.isEmpty()) {
            return false;
         }

         Hex var14 = (Hex)var4.get(ThreadLocalRandom.current().nextInt(var4.size()));
         GRANT_DEPTH.set(GRANT_DEPTH.get() + 1);

         try {
            var2.addHex(var3, var14.id());
            List var15 = var14.effects();

            for (int var16 = 0; var16 < var15.size(); var16++) {
               applyImmediate(var0, var14.id(), var16, (HexEffect)var15.get(var16));
            }

            var0.sendSystemMessage(
               Component.translatable(
                     "hexbingo.msg.random_hex",
                     new Object[]{
                        Component.translatable("hexbingo.color." + var14.color().id),
                        Component.translatable("hexbingo.hex." + var14.id() + ".name")
                     }
                  )
                  .withStyle(ChatFormatting.LIGHT_PURPLE)
            );
         } finally {
            GRANT_DEPTH.set(GRANT_DEPTH.get() - 1);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void applyAbsorption(ServerPlayer var0, double var1, int var3) {
      int var4 = Math.max(0, (int)Math.round(var1 / 4.0) - 1);
      var0.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, var3, var4, false, false, false));
   }

   private static Team team(ServerPlayer var0) {
      return Bingo.get(var0.level()).getTeam(var0);
   }

   private static List<ServerPlayer> onlineTeamPlayers(MinecraftServer var0, Team var1) {
      ArrayList var2 = new ArrayList();
      if (var0 == null) {
         return var2;
      }

      for (UUID var4 : var1.getPlayers()) {
         ServerPlayer var5 = var0.getPlayerList().getPlayer(var4);
         if (var5 != null) {
            var2.add(var5);
         }
      }

      return var2;
   }

   public static List<Hex> hexes(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return List.of();
      }

      HexGameData var2 = HexGameData.get(var1);
      if (!var2.mayhem()) {
         return List.of();
      }

      List<String> var3 = var2.hexes(var0.getUUID());
      if (var3.isEmpty()) {
         return List.of();
      }

      ArrayList<Hex> var4 = new ArrayList<>(var3.size());

      for (String var6 : var3) {
         Hex var7 = HexRegistry.byId(var6);
         if (var7 != null) {
            var4.add(var7);
         }
      }

      return var4;
   }

   private static Identifier modifierId(String var0, int var1) {
      return Identifier.fromNamespaceAndPath("hexbingo", "hex/" + var0 + "/" + var1);
   }

   private static Operation operation(String var0) {
      return switch (var0) {
         case "add_multiplied_base" -> Operation.ADD_MULTIPLIED_BASE;
         case "add_multiplied_total" -> Operation.ADD_MULTIPLIED_TOTAL;
         default -> Operation.ADD_VALUE;
      };
   }

   private static Holder<Attribute> attribute(String var0) {
      return switch (var0) {
         case "max_health" -> Attributes.MAX_HEALTH;
         case "armor" -> Attributes.ARMOR;
         case "armor_toughness" -> Attributes.ARMOR_TOUGHNESS;
         case "attack_damage" -> Attributes.ATTACK_DAMAGE;
         case "attack_speed" -> Attributes.ATTACK_SPEED;
         case "movement_speed" -> Attributes.MOVEMENT_SPEED;
         case "knockback_resistance" -> Attributes.KNOCKBACK_RESISTANCE;
         case "luck" -> Attributes.LUCK;
         case "block_break_speed" -> Attributes.BLOCK_BREAK_SPEED;
         case "block_interaction_range" -> Attributes.BLOCK_INTERACTION_RANGE;
         case "entity_interaction_range" -> Attributes.ENTITY_INTERACTION_RANGE;
         case "scale" -> Attributes.SCALE;
         default -> null;
      };
   }

   private static Holder<MobEffect> effect(String var0) {
      return switch (var0) {
         case "speed" -> MobEffects.SPEED;
         case "haste" -> MobEffects.HASTE;
         case "strength" -> MobEffects.STRENGTH;
         case "resistance" -> MobEffects.RESISTANCE;
         case "regeneration" -> MobEffects.REGENERATION;
         case "absorption" -> MobEffects.ABSORPTION;
         case "night_vision" -> MobEffects.NIGHT_VISION;
         case "water_breathing" -> MobEffects.WATER_BREATHING;
         case "fire_resistance" -> MobEffects.FIRE_RESISTANCE;
         case "jump_boost" -> MobEffects.JUMP_BOOST;
         case "village_hero" -> MobEffects.HERO_OF_THE_VILLAGE;
         case "slow_falling" -> MobEffects.SLOW_FALLING;
         case "dolphins_grace" -> MobEffects.DOLPHINS_GRACE;
         case "hunger" -> MobEffects.HUNGER;
         default -> null;
      };
   }

   private static Item item(String var0) {
      return switch (var0) {
         case "golden_apple" -> Items.GOLDEN_APPLE;
         case "ender_pearl" -> Items.ENDER_PEARL;
         case "cooked_beef" -> Items.COOKED_BEEF;
         case "oak_planks" -> Items.OAK_PLANKS;
         case "arrow" -> Items.ARROW;
         case "experience_bottle" -> Items.EXPERIENCE_BOTTLE;
         case "soul_sand" -> Items.SOUL_SAND;
         case "wither_skeleton_skull" -> Items.WITHER_SKELETON_SKULL;
         case "flint_and_steel" -> Items.FLINT_AND_STEEL;
         case "blaze_powder" -> Items.BLAZE_POWDER;
         default -> null;
      };
   }

   // 昼夜颠倒：切换时间并暂停世界时钟 10 分钟
   private static void flipDayNight(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         ServerClockManager var2 = var1.clockManager();
         Registry<WorldClock> var3 = var1.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK);
         Holder<WorldClock> var4 = var3.getOrThrow(WorldClocks.OVERWORLD);
         long var5 = var2.getInstance(var4).totalTicks();
         long var6 = var5 - var5 % 24000L;
         long var7 = var5 % 24000L;
         long var8 = var7 < 13000L ? var6 + 18000L : var6 + 1000L;
         var2.setTotalTicks(var4, var8);
         var2.setPaused(var4, true);
         DAY_NIGHT_UNTIL = System.currentTimeMillis() + 600000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.day_night").withStyle(ChatFormatting.GOLD));
      }
   }

   // 混沌智：打乱敌方队伍背包/副手/盔甲槽
   private static int shuffleEnemyInventories(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return 0;
      }

      Team var2 = team(var0);
      int var3 = 0;

      for (ServerPlayer var5 : var1.getPlayerList().getPlayers()) {
         if (var5 != var0 && !var5.isSpectator() && (var2 == null || !var2.hasPlayer(var5)) && !shieldBlocks(var5, "inventory_shuffle")) {
            shuffleInventory(var5);
            var5.sendSystemMessage(Component.translatable("hexbingo.msg.inventory_shuffled").withStyle(ChatFormatting.RED));
            var3++;
         }
      }

      return var3;
   }

   private static void giveChaosMindItem(ServerPlayer var0) {
      // 重复获取海克斯（重抽/棱彩复制）时不要重复发放道具
      if (!hasNamedItem(var0, "混沌智")) {
         var0.addItem(questItem(Items.BARRIER, "混沌智", "hexbingo.item.chaos_mind.lore"));
      }
   }

   public static boolean castChaosMind(ServerPlayer var0) {
      if (!hasHex(var0, "inventory_shuffle")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = CHAOS_MIND_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.chaos_mind_cooldown", new Object[]{Component.literal(Long.toString(var4))})
               .withStyle(ChatFormatting.GRAY)
         );
         return true;
      }

      int var5 = shuffleEnemyInventories(var0);
      if (var5 <= 0) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.chaos_mind_none").withStyle(ChatFormatting.GRAY));
         return true;
      }

      CHAOS_MIND_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, CHAOS_MIND_COOLDOWN_MS));
      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.inventory_shuffle", new Object[]{Component.literal(Integer.toString(var5))})
            .withStyle(ChatFormatting.GOLD)
      );
      return true;
   }

   private static void shuffleInventory(ServerPlayer var0) {
      NonNullList<ItemStack> var1 = var0.getInventory().getNonEquipmentItems();
      // 主背包与装备分开打乱：混在一起按顺序填会先把背包填满、盔甲槽永远空着
      ArrayList<ItemStack> var2 = new ArrayList<>();
      ArrayList<Integer> var3 = new ArrayList<>();

      for (int var4 = 0; var4 < var1.size(); var4++) {
         ItemStack var5 = var1.get(var4);
         if (!var5.isEmpty()) {
            // 绑定技能物品与玻璃大炮锁定槽标记留在原位，不参与打乱
            if (isBoundItem(var5) || isLockMarker(var5)) {
               continue;
            }

            var2.add(var5.copy());
            var1.set(var4, ItemStack.EMPTY);
         }
      }

      for (int var4 = 0; var4 < var1.size(); var4++) {
         if (var1.get(var4).isEmpty()) {
            var3.add(var4);
         }
      }

      Collections.shuffle(var2, ThreadLocalRandom.current());
      Collections.shuffle(var3, ThreadLocalRandom.current());

      for (int var4 = 0; var4 < var3.size(); var4++) {
         var1.set(var3.get(var4), var4 < var2.size() ? var2.get(var4) : ItemStack.EMPTY);
      }

      EquipmentSlot[] var6 = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND};
      ArrayList<ItemStack> var7 = new ArrayList<>();
      ArrayList<EquipmentSlot> var8 = new ArrayList<>();

      for (EquipmentSlot var9 : var6) {
         ItemStack var10 = var0.getItemBySlot(var9);
         if (!var10.isEmpty()) {
            if (isBoundItem(var10) || isLockMarker(var10)) {
               continue;
            }

            var7.add(var10.copy());
            var0.setItemSlot(var9, ItemStack.EMPTY);
         }
      }

      for (EquipmentSlot var9 : var6) {
         if (var0.getItemBySlot(var9).isEmpty()) {
            var8.add(var9);
         }
      }

      Collections.shuffle(var7, ThreadLocalRandom.current());
      Collections.shuffle(var8, ThreadLocalRandom.current());

      for (int var9 = 0; var9 < var8.size(); var9++) {
         var0.setItemSlot(var8.get(var9), var9 < var7.size() ? var7.get(var9) : ItemStack.EMPTY);
      }

      var0.containerMenu.broadcastChanges();
   }

   private static void giveBanishItem(ServerPlayer var0) {
      var0.addItem(questItem(Items.END_CRYSTAL, "维度放逐", "hexbingo.item.banish.lore"));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.banish_item"));
   }

   public static boolean castBanish(ServerPlayer var0) {
      if (!hasHex(var0, "nether_banish")) {
         return false;
      }

      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return false;
      }

      long var2 = System.currentTimeMillis();
      Long var3 = BANISH_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var2 < var3) {
         long var4 = (var3 - var2 + 999L) / 1000L;
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.banish_cooldown", new Object[]{Component.literal(Long.toString(var4))}).withStyle(ChatFormatting.GRAY)
         );
         return true;
      }

      ServerLevel var5 = var1.getLevel(Level.NETHER);
      if (var5 == null) {
         return false;
      }

      Team var6 = team(var0);
      ArrayList<ServerPlayer> var7 = new ArrayList<>();

      for (Team var9 : Bingo.get(var1.overworld()).getTeams()) {
         if (var9 != var6 && !var9.getPlayers().isEmpty()) {
            ArrayList<ServerPlayer> var10 = new ArrayList<>();

            for (UUID var12 : var9.getPlayers()) {
               ServerPlayer var13 = var1.getPlayerList().getPlayer(var12);
               if (var13 != null && !var13.isSpectator()) {
                  var10.add(var13);
               }
            }

            if (!var10.isEmpty()) {
               var7.add(var10.get(ThreadLocalRandom.current().nextInt(var10.size())));
            }
         }
      }

      if (var7.isEmpty()) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.banish_none").withStyle(ChatFormatting.GRAY));
         return true;
      }

      // 免疫护盾：被点名的目标可以免疫这次放逐
      for (ServerPlayer var25 : new ArrayList<>(var7)) {
         if (shieldBlocks(var25, "nether_banish")) {
            var7.remove(var25);
         }
      }

      if (var7.isEmpty()) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.banish_none").withStyle(ChatFormatting.GRAY));
         return true;
      }

      ThreadLocalRandom var16 = ThreadLocalRandom.current();

      for (ServerPlayer var17 : var7) {
         int var19 = var16.nextInt(-500, 501);
         int var20 = var16.nextInt(-500, 501);
         int var21 = safeGroundY(var5, var19, var20, 120);
         BlockPos var18;
         if (var21 < 0) {
            var18 = carveSafeSpot(var5, new BlockPos(var19, 100, var20));
         } else {
            var18 = new BlockPos(var19, var21, var20);
         }

         BANISHED.put(
            var17.getUUID(),
            new HexEffects.BanishState(
               var17.level().dimension(), var17.getX(), var17.getY(), var17.getZ(), var17.getYRot(), var17.getXRot(), var2 + 60000L
            )
         );
         var17.teleportTo(var5, var18.getX() + 0.5, var18.getY(), var18.getZ() + 0.5, Set.of(), var17.getYRot(), var17.getXRot(), false);
         var17.resetFallDistance();
         var17.setRemainingFireTicks(0);
         var17.sendSystemMessage(Component.translatable("hexbingo.msg.banished").withStyle(ChatFormatting.RED));
      }

      BANISH_COOLDOWN.put(var0.getUUID(), var2 + skillCooldown(var0, 480000L));
      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.banish_cast", new Object[]{Component.literal(Integer.toString(var7.size()))})
            .withStyle(ChatFormatting.DARK_PURPLE)
      );
      return true;
   }

   /** 被维度放逐且身处下界时，禁止自己发起传送命令；被别人传送仍然允许。 */
   public static void onCommand(CommandEvent var0) {
      ServerPlayer var1 = var0.getExecutionContext().getPlayer();
      if (var1 == null || !isBanishBlocked(var1)) {
         return;
      }

      String var2 = var0.getParseResults().commandString();
      if (isTeleportCommand(var2)) {
         var0.setCanceled(true);
         var1.sendSystemMessage(Component.translatable("hexbingo.msg.banish_no_tp").withStyle(ChatFormatting.RED));
      }
   }

   public static boolean isBanishBlocked(ServerPlayer var0) {
      return BANISHED.containsKey(var0.getUUID()) && var0.level().dimension().equals(Level.NETHER);
   }

   private static void returnFromBanish(ServerPlayer var0, HexEffects.BanishState var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null) {
         ServerLevel var3 = var2.getLevel(var1.dimension);
         if (var3 != null) {
            var0.teleportTo(var3, var1.x, var1.y, var1.z, Set.of(), var1.yaw, var1.pitch, false);
            var0.resetFallDistance();
            var0.setRemainingFireTicks(0);
         }
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.banish_return").withStyle(ChatFormatting.GREEN));
   }

   private static void returnAllBanished(MinecraftServer var0) {
      for (Map.Entry<UUID, HexEffects.BanishState> var1 : new ArrayList<>(BANISHED.entrySet())) {
         ServerPlayer var2 = var0.getPlayerList().getPlayer(var1.getKey());
         if (var2 != null) {
            returnFromBanish(var2, var1.getValue());
         }
      }

      BANISHED.clear();
   }

   private static boolean isTeleportCommand(String var0) {
      String var1 = var0.trim();
      if (var1.startsWith("/")) {
         var1 = var1.substring(1);
      }

      for (String var2 : var1.split("\\s+")) {
         if (var2.equalsIgnoreCase("tp") || var2.equalsIgnoreCase("teleport")
            || var2.equalsIgnoreCase("spreadplayers") || var2.equalsIgnoreCase("rtp")) {
            return true;
         }
      }

      return false;
   }

   // 万能牌：随机一格换成 UNO 图标并让所有队伍完成
   private static void wildcard(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         Bingo var2 = Bingo.get(var1.overworld());
         Team var3 = var2.getTeam(var0);
         int var4 = var2.tasks().size();
         if (var3 != null && var4 > 0) {
            ArrayList<Integer> var5 = new ArrayList<>();

            for (int var6 = 0; var6 < var4; var6++) {
               Task var7 = var2.task(var6);
               if (var7.getType() != TaskTypeEmpty.INSTANCE && !var7.inverted() && var7.customTexture() == null) {
                  var5.add(var6);
               }
            }

            if (var5.isEmpty()) {
               for (int var8 = 0; var8 < var4; var8++) {
                  if (var2.task(var8).getType() != TaskTypeEmpty.INSTANCE) {
                     var5.add(var8);
                  }
               }
            }

            if (var5.isEmpty()) {
               for (int var9 = 0; var9 < var4; var9++) {
                  var5.add(var9);
               }
            }

            int var10 = var5.get(ThreadLocalRandom.current().nextInt(var5.size()));
            Task var11 = var2.task(var10);
            TaskType<Object> var12 = (TaskType<Object>)var11.getType();
            Object var13 = var11.getElement(var12).orElse(null);
            if (var13 != null) {
               ArrayList<Task> var14 = new ArrayList<>(var2.tasks());
               var14.set(var10, new Task(var12, var13, var11.inverted(), WILDCARD_TEXTURE));
               var2.setTasks(var14);
            }

            for (Team var15 : var2.getTeams()) {
               if (!var15.getPlayers().isEmpty() && !var15.completed(var10)) {
                  var15.complete(var10);
               }
            }

            var2.checkWin();

            Component var16 = var2.task(var10).contentName(var1);
            Component var17 = Component.translatable("hexbingo.msg.wildcard_all", new Object[]{var16}).withStyle(ChatFormatting.GOLD);

            for (ServerPlayer var18 : var1.getPlayerList().getPlayers()) {
               var18.sendSystemMessage(var17);
            }
         }
      }
   }

   // 预支胜利：临时点亮一格，5 分钟内真正完成才保留
   private static void startAdvanceVictory(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      Bingo var3 = Bingo.get(var2.overworld());
      Team var4 = var3.getTeam(var0);
      if (var4 == null) {
         return;
      }

      ArrayList<Integer> var5 = new ArrayList<>();

      for (int var6 = 0; var6 < var3.tasks().size(); var6++) {
         if (!var4.completed(var6) && !var4.locked(var6) && var3.task(var6) != Task.EMPTY && !isSealed(var2, var6)) {
            var5.add(var6);
         }
      }

      if (var5.isEmpty()) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.advance_victory_none").withStyle(ChatFormatting.GRAY));
         return;
      }

      int var9 = var5.get(ThreadLocalRandom.current().nextInt(var5.size()));
      var4.complete(var9);
      ADVANCES.add(new HexEffects.AdvanceState(var4, var9, System.currentTimeMillis() + (long)var1 * 1000L));
      Component var7 = var3.task(var9).contentName(var2);
      messageTeam(var2, var4, Component.translatable("hexbingo.msg.advance_victory", var7).withStyle(ChatFormatting.GOLD));
   }

   private static void markAdvanceGenuine(Team var0, int var1) {
      for (HexEffects.AdvanceState var3 : ADVANCES) {
         if (var3.team == var0 && var3.slot == var1) {
            var3.genuine = true;
         }
      }
   }

   public static void tickAdvances(MinecraftServer var0) {
      if (!ADVANCES.isEmpty()) {
         long var1 = System.currentTimeMillis();
         Bingo var3 = Bingo.get(var0.overworld());
         Iterator<HexEffects.AdvanceState> var4 = ADVANCES.iterator();

         while (var4.hasNext()) {
            HexEffects.AdvanceState var5 = var4.next();
            if (var1 >= var5.until) {
               var4.remove();
               if (!var5.genuine && var3.running()) {
                  uncompleteSlot(var0, var3, var5.team, var5.slot);
                  Component var6 = var3.task(var5.slot).contentName(var0);
                  messageTeam(var0, var5.team, Component.translatable("hexbingo.msg.advance_victory_expire", var6).withStyle(ChatFormatting.GRAY));
               }
            }
         }
      }
   }

   private static void cellSwap(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      Bingo var2 = Bingo.get(var1.overworld());
      Team var3 = var2.getTeam(var0);
      if (var3 == null) {
         return;
      }

      ArrayList<Integer> var4 = new ArrayList<>();

      for (int var5 = 0; var5 < var2.tasks().size(); var5++) {
         if (var3.completed(var5)) {
            var4.add(var5);
         }
      }

      ArrayList<Team> var5 = new ArrayList<>();

      for (Team var7 : var2.getTeams()) {
         if (var7 != var3 && !var7.getPlayers().isEmpty() && randomCompleted(var7) >= 0) {
            var5.add(var7);
         }
      }

      if (var4.isEmpty() || var5.isEmpty()) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.cell_swap_none").withStyle(ChatFormatting.GRAY));
         return;
      }

      ThreadLocalRandom var11 = ThreadLocalRandom.current();
      Team var7 = var5.get(var11.nextInt(var5.size()));
      int var8 = -1;
      int var9 = -1;

      for (int var13 = 0; var13 < 32; var13++) {
         int var14 = var4.get(var11.nextInt(var4.size()));
         int var15 = randomCompleted(var7);
         if (var15 >= 0 && var15 != var14) {
            var8 = var14;
            var9 = var15;
            break;
         }
      }

      if (var8 < 0 || var9 < 0) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.cell_swap_none").withStyle(ChatFormatting.GRAY));
         return;
      }

      setTeamSlot(var3, var8, false);
      setTeamSlot(var3, var9, true);
      setTeamSlot(var7, var9, false);
      setTeamSlot(var7, var8, true);
      var2.markDirty(true);
      var2.checkWin();
      Component var10 = Component.translatable(
         "hexbingo.msg.cell_swap", var2.task(var8).contentName(var1), var2.task(var9).contentName(var1)
      ).withStyle(ChatFormatting.LIGHT_PURPLE);
      broadcast(var1, var10);
   }

   private static void setTeamSlot(Team var0, int var1, boolean var2) {
      if (var2) {
         var0.complete(var1);
      } else {
         // Team 没有公开的单格取消接口：重建完成集合（与 uncompleteSlot 相同的做法）
         ArrayList<Integer> var3 = new ArrayList<>();

         for (int var4 = 0; var4 < 25; var4++) {
            if (var0.completed(var4) && var4 != var1) {
               var3.add(var4);
            }
         }

         var0.resetCompleted();

         for (int var5 : var3) {
            var0.complete(var5);
         }
      }

      var0.setDirty();
   }

   // 地心游记：传送到 Y=-50 附近的洞穴（仅主世界有该地层）
   private static void journeyCore(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         int var2 = var0.getBlockX();
         int var3 = var0.getBlockZ();
         BlockPos var4 = null;
         if (!isNetherOrEnd(var1)) {
            var4 = findCaveNear(var1, var2, var3, 24);

            if (var4 == null) {
               var4 = carveSafeSpot(var1, new BlockPos(var2, Math.max(var1.getMinY() + 2, -50), var3));
            }
         } else {
            // 下界/末地没有 y=-50 的地层：原地向下找可站立的位置，避免卡进基岩或落进虚空
            int var5 = safeGroundY(var1, var2, var3, var0.getBlockY() + 32);
            if (var5 > var1.getMinY() + 1) {
               var4 = new BlockPos(var2, var5, var3);
            }
         }

         if (var4 == null) {
            var0.sendSystemMessage(Component.translatable("hexbingo.rtp.failed").withStyle(ChatFormatting.RED));
            return;
         }

         var0.teleportTo(var1, var4.getX() + 0.5, var4.getY(), var4.getZ() + 0.5, Set.of(), var0.getYRot(), var0.getXRot(), false);
         var0.resetFallDistance();
         var0.setRemainingFireTicks(0);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.journey_core").withStyle(ChatFormatting.GOLD));
      }
   }

   private static BlockPos findCaveNear(ServerLevel var0, int var1, int var2, int var3) {
      for (int var4 = -var3; var4 <= var3; var4 += 4) {
         for (int var5 = -var3; var5 <= var3; var5 += 4) {
            int var6 = var1 + var4;
            int var7 = var2 + var5;
            var0.getChunk(var6 >> 4, var7 >> 4);
            int var8 = safeGroundY(var0, var6, var7, -40);
            if (var8 > var0.getMinY() + 1
               && var8 <= -40
               && var0.getBlockState(new BlockPos(var6, var8, var7)).getFluidState().isEmpty()) {
               return new BlockPos(var6, var8, var7);
            }
         }
      }

      return null;
   }

   // 苦行者：清空本队已完成格，换取随机彩色海克斯
   private static void ascetic(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      Bingo var3 = Bingo.get(var2.overworld());
      Team var4 = var3.getTeam(var0);
      if (var4 != null) {
         var4.resetCompleted();
         var3.markDirty(true);

         for (int var5 = 0; var5 < var1; var5++) {
            grantRandomHex(var0, "prismatic", "ascetic");
         }

         var3.checkWin();
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.ascetic").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   // 命运骰子：先掷（播放动画），动画结束后才结算结果
   private static void destinyDice(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      if (Bingo.get(var1.overworld()).getTeam(var0) == null) {
         return;
      }

      int var4 = ThreadLocalRandom.current().nextInt(4) + 1;
      DICE_PENDING.put(var0.getUUID(), new HexEffects.DicePending(var4, true, 60));
      PacketDistributor.sendToPlayer(var0, new HexDiceRollPayload(60), new CustomPacketPayload[0]);
   }

   private static void destinyDiceApply(ServerPlayer var0, int var4) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      Bingo var2 = Bingo.get(var1.overworld());
      Team var3 = var2.getTeam(var0);
      if (var3 == null) {
         return;
      }

      Team var5 = randomEnemyTeam(var2, var3);
      switch (var4) {
         case 1: {
            int var6 = randomIncomplete(var2, var3);
            if (var6 < 0) {
               broadcast(var1, Component.translatable("hexbingo.msg.destiny_dice_none").withStyle(ChatFormatting.GRAY));
               return;
            }

            completeTask(var1, var2, var3, var6);
            broadcast(var1, Component.translatable("hexbingo.msg.destiny_dice_1").withStyle(ChatFormatting.LIGHT_PURPLE));
            break;
         }
         case 2: {
            int var7 = var5 == null ? -1 : randomCompleted(var5);
            if (var7 < 0) {
               broadcast(var1, Component.translatable("hexbingo.msg.destiny_dice_none").withStyle(ChatFormatting.GRAY));
               return;
            }

            uncompleteSlot(var1, var2, var5, var7);
            broadcast(var1, Component.translatable("hexbingo.msg.destiny_dice_2").withStyle(ChatFormatting.LIGHT_PURPLE));
            break;
         }
         case 3: {
            int var8 = randomIncomplete(var2, var3);
            int var9 = var5 == null ? -1 : randomIncomplete(var2, var5);
            if (var8 < 0 || var9 < 0) {
               broadcast(var1, Component.translatable("hexbingo.msg.destiny_dice_none").withStyle(ChatFormatting.GRAY));
               return;
            }

            completeTask(var1, var2, var3, var8);
            completeTask(var1, var2, var5, var9);
            broadcast(var1, Component.translatable("hexbingo.msg.destiny_dice_3").withStyle(ChatFormatting.LIGHT_PURPLE));
            break;
         }
         default:
            cardShuffle(var0);
            broadcast(var1, Component.translatable("hexbingo.msg.destiny_dice_4").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   private static Team randomEnemyTeam(Bingo var0, Team var1) {
      ArrayList<Team> var2 = new ArrayList<>();

      for (Team var4 : var0.getTeams()) {
         if (var4 != var1 && !var4.getPlayers().isEmpty()) {
            var2.add(var4);
         }
      }

      return var2.isEmpty() ? null : var2.get(ThreadLocalRandom.current().nextInt(var2.size()));
   }

   // 随机大迁徙：所有玩家打散到主世界同一片区域
   private static void greatMigration(ServerPlayer var0, double var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      ServerLevel var3 = gameLevel(var0);
      if (var3 == null) {
         return;
      }

      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      double var5 = var0.getX();
      double var6 = var0.getZ();

      for (ServerPlayer var8 : var2.getPlayerList().getPlayers()) {
         if (!var8.isSpectator()) {
            double var9 = var4.nextDouble() * Math.PI * 2.0;
            double var11 = 32.0 + var4.nextDouble() * Math.max(0.0, var1 - 32.0);
            int var13 = Mth.floor(var5 + Math.cos(var9) * var11);
            int var14 = Mth.floor(var6 + Math.sin(var9) * var11);
            BlockPos var15 = safeSurfaceSpot(var3, new BlockPos(var13, 0, var14));
            if (var15 == null) {
               int var16 = var3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var13, var14);
               var15 = carveSafeSpot(var3, new BlockPos(var13, Math.max(var3.getMinY() + 2, var16), var14));
            }

            var8.teleportTo(var3, var15.getX() + 0.5, var15.getY(), var15.getZ() + 0.5, Set.of(), var8.getYRot(), var8.getXRot(), false);
            var8.resetFallDistance();
         }
      }

      broadcast(var2, Component.translatable("hexbingo.msg.great_migration").withStyle(ChatFormatting.LIGHT_PURPLE));
   }

   public static void startDragonIncubation(ServerPlayer var0, BlockPos var1) {
      if (!hasHex(var0, "dragon_rider")) {
         return;
      }

      if (DRAGON_PETS.containsKey(var0.getUUID())) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_exists").withStyle(ChatFormatting.GRAY));
         return;
      }

      if (!(var0.level() instanceof ServerLevel var2)) {
         return;
      }

      // 同一玩家重新放蛋时，取消旧孵化（同坐标时不要删掉刚放下的新蛋）
      for (Iterator<HexEffects.EggIncubation> var3 = INCUBATIONS.iterator(); var3.hasNext();) {
         HexEffects.EggIncubation var4 = var3.next();
         if (var4.owner.equals(var0.getUUID())) {
            discardIncubationDisplay(var4);
            if (!var4.pos.equals(var1) && var4.level.getBlockState(var4.pos).is(Blocks.DRAGON_EGG)) {
               var4.level.removeBlock(var4.pos, false);
            }
            var3.remove();
         }
      }

      // 用文字展示实体显示倒计时，隐形盔甲架的名字标签在隐形时不会渲染
      Display.TextDisplay var8 = createIncubationDisplay(var2, var1, DRAGON_INCUBATION_MS);
      INCUBATIONS.add(new HexEffects.EggIncubation(var0.getUUID(), var2, var1.immutable(), System.currentTimeMillis() + DRAGON_INCUBATION_MS, var8));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_incubation_start").withStyle(ChatFormatting.GOLD));
   }

   private static Display.TextDisplay createIncubationDisplay(ServerLevel var0, BlockPos var1, long var2) {
      Display.TextDisplay var4 = (Display.TextDisplay)EntityTypes.TEXT_DISPLAY.create(var0, EntitySpawnReason.MOB_SUMMONED);
      if (var4 == null) {
         return null;
      }

      var4.setPos(var1.getX() + 0.5, var1.getY() + 1.15, var1.getZ() + 0.5);
      var4.setNoGravity(true);
      var4.setPermanentlyInvulnerable(true);
      var4.setSilent(true);
      // 用 NBT 初始化朝向/穿透/背景，避免反射设置 billboard 不生效
      CompoundTag var5 = new CompoundTag();
      var5.put("text", (Tag)ComponentSerialization.CODEC.encodeStart(NbtOps.INSTANCE, incubationName(var2)).getOrThrow());
      var5.put("Pos", (Tag)Vec3.CODEC.encodeStart(NbtOps.INSTANCE, var4.position()).getOrThrow());
      var5.putString("billboard", "center");
      var5.putString("alignment", "center");
      var5.putInt("background", 0x66000000);
      var5.putByte("shadow", (byte)1);
      var5.putByte("see_through", (byte)1);
      var5.putFloat("view_range", 2.0F);
      var4.load(TagValueInput.create(ProblemReporter.DISCARDING, var0.registryAccess(), var5));
      var0.addFreshEntity(var4);
      return var4;
   }

   private static void applyIncubationText(Display.TextDisplay var0, long var1) {
      try {
         if (TEXT_DISPLAY_SET_TEXT == null) {
            TEXT_DISPLAY_SET_TEXT = Display.TextDisplay.class.getDeclaredMethod("setText", Component.class);
            TEXT_DISPLAY_SET_TEXT.setAccessible(true);
         }

         TEXT_DISPLAY_SET_TEXT.invoke(var0, incubationName(var1));
      } catch (ReflectiveOperationException var3) {
         HexBingo.LOGGER.warn("Failed to update dragon incubation text display", var3);
      }
   }

   private static Component incubationName(long var0) {
      long var2 = Math.max(0L, (var0 + 999L) / 1000L);
      long var4 = var2 / 60L;
      long var6 = var2 % 60L;
      String var8 = (var4 < 10L ? "0" : "") + var4 + ":" + (var6 < 10L ? "0" : "") + var6;
      return Component.translatable("hexbingo.msg.dragon_incubating", Component.literal(var8));
   }

   private static void discardIncubationDisplay(HexEffects.EggIncubation var0) {
      if (var0.display != null && !var0.display.isRemoved()) {
         var0.display.discard();
      }
   }

   public static void tickIncubations(MinecraftServer var0) {
      if (!INCUBATIONS.isEmpty()) {
         long var1 = System.currentTimeMillis();
         Iterator<HexEffects.EggIncubation> var3 = INCUBATIONS.iterator();

         while (var3.hasNext()) {
            HexEffects.EggIncubation var4 = var3.next();
            ServerPlayer var5 = var0.getPlayerList().getPlayer(var4.owner);
            if (!var4.level.isLoaded(var4.pos)) {
               continue;
            }

            if (!var4.level.getBlockState(var4.pos).is(Blocks.DRAGON_EGG)) {
               if (hasFallingDragonEggNear(var4.level, var4.pos)) {
                  // 龙蛋正在自然下落（重力方块尚未落地）：保持计时，等它落地后再重新定位
                  continue;
               }

               BlockPos var9 = var4.missingTicks % 20 == 0 ? findMovedEgg(var4) : null;
               if (var9 != null) {
                  // 龙蛋被活塞推动、原版瞬移或自然掉落：保留剩余计时，在新位置继续孵化
                  long var10 = Math.max(0L, var4.readyAt - var1);
                  discardIncubationDisplay(var4);
                  var4.pos = var9;
                  var4.readyAt = var1 + var10;
                  var4.lastSecond = -1;
                  var4.missingTicks = 0;
                  var4.display = createIncubationDisplay(var4.level, var4.pos, var10);
               } else if (++var4.missingTicks >= 200) {
                  // 10 秒宽限期内仍未找到龙蛋（可能被破坏或落入未加载区块）：判定孵化取消
                  discardIncubationDisplay(var4);
                  var3.remove();
                  if (var5 != null) {
                     var5.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_incubation_broken").withStyle(ChatFormatting.GRAY));
                  }
               }
               continue;
            }

            var4.missingTicks = 0;

            if (var5 == null) {
               continue;
            }

            long var6 = var4.readyAt - var1;
            if (var6 <= 0L) {
               discardIncubationDisplay(var4);
               hatchDragon(var5, var4.level, var4.pos);
               var3.remove();
            } else {
               // 区块重载后实体引用会失效，重新生成倒计时文字
               if (var4.display == null || var4.display.isRemoved()) {
                  var4.display = createIncubationDisplay(var4.level, var4.pos, var6);
               }

               int var8 = (int)((var6 + 999L) / 1000L);
               if (var8 != var4.lastSecond) {
                  var4.lastSecond = var8;
                  if (var4.display != null && !var4.display.isRemoved()) {
                     applyIncubationText(var4.display, var6);
                  }
               }
            }
         }
      }
   }

   /** 旧位置附近是否有一颗正在自然下落的龙蛋（重力方块下落中，尚未落地成方块）。 */
   private static boolean hasFallingDragonEggNear(ServerLevel var0, BlockPos var1) {
      AABB var2 = new AABB(var1.getX() - 16.0, var1.getY() - 96.0, var1.getZ() - 16.0, var1.getX() + 17.0, var1.getY() + 16.0, var1.getZ() + 17.0);

      for (FallingBlockEntity var4 : var0.getEntitiesOfClass(FallingBlockEntity.class, var2, var3 -> var3.getBlockState().is(Blocks.DRAGON_EGG))) {
         if (!var4.isRemoved()) {
            return true;
         }
      }

      return false;
   }

   /** 在旧位置附近寻找被活塞、原版瞬移或自然掉落带走的龙蛋；先扫正下方（掉落），再扫周边（瞬移）。 */
   private static BlockPos findMovedEgg(HexEffects.EggIncubation var0) {
      for (int var1 = var0.pos.getY() - 1; var1 >= var0.level.getMinY(); var1--) {
         BlockPos var2 = new BlockPos(var0.pos.getX(), var1, var0.pos.getZ());
         if (var0.level.getBlockState(var2).is(Blocks.DRAGON_EGG) && !isIncubatingAt(var0.level, var2)) {
            return var2.immutable();
         }
      }

      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (BlockPos var6 : BlockPos.betweenClosed(var0.pos.offset(-32, -32, -32), var0.pos.offset(32, 16, 32))) {
         if (var0.level.getBlockState(var6).is(Blocks.DRAGON_EGG) && !var6.equals(var0.pos) && !isIncubatingAt(var0.level, var6)) {
            double var7 = var6.distSqr(var0.pos);
            if (var7 < var4) {
               var4 = var7;
               var3 = var6.immutable();
            }
         }
      }

      return var3;
   }

   private static boolean isIncubatingAt(ServerLevel var0, BlockPos var1) {
      for (HexEffects.EggIncubation var3 : INCUBATIONS) {
         if (var3.level == var0 && var3.pos.equals(var1)) {
            return true;
         }
      }

      return false;
   }

   private static void cancelIncubation(UUID var0, boolean var1) {
      Iterator<HexEffects.EggIncubation> var2 = INCUBATIONS.iterator();

      while (var2.hasNext()) {
         HexEffects.EggIncubation var3 = var2.next();
         if (var3.owner.equals(var0)) {
            discardIncubationDisplay(var3);
            if (var1 && var3.level.getBlockState(var3.pos).is(Blocks.DRAGON_EGG)) {
               var3.level.removeBlock(var3.pos, false);
            }

            var2.remove();
         }
      }
   }

   private static void giveDragonEgg(ServerPlayer var0) {
      if (DRAGON_PETS.containsKey(var0.getUUID())) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_exists").withStyle(ChatFormatting.GRAY));
         return;
      }

      if (!hasNamedItem(var0, "龙蛋")) {
         var0.addItem(questItem(Items.DRAGON_EGG, "龙蛋", "hexbingo.item.dragon_egg.lore"));
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_egg").withStyle(ChatFormatting.GOLD));
   }

   /** 生成一只幼龙幻翼；返回 null 表示创建失败。 */
   private static Phantom spawnBabyDragon(ServerLevel var0, Vec3 var1) {
      Phantom var2 = (Phantom)EntityTypes.PHANTOM.create(var0, EntitySpawnReason.MOB_SUMMONED);
      if (var2 == null) {
         return null;
      }

      var2.setPos(var1.x, var1.y, var1.z);
      var2.setPhantomSize(0);
      // 开启幻翼 AI 以获得原版的飞行、转向和俯仰控制；同时清空全部 AI 目标，禁止它攻击玩家
      var2.setNoAi(false);
      var2.getGoalSelector().removeAllGoals(goal -> true);
      stripPhantomTargetGoals(var2);
      var2.setSilent(true);
      var2.setPermanentlyInvulnerable(true);
      var2.setPersistenceRequired();
      var2.setNoGravity(true);
      var2.noPhysics = true;
      var2.setCustomName(Component.literal("幼龙"));
      var2.setCustomNameVisible(true);
      var2.addTag(DRAGON_TAG);
      // 幻翼支持缩放；末影龙会被原版强制保持 1.0 大小
      AttributeInstance var3 = var2.getAttribute(Attributes.SCALE);
      if (var3 != null) {
         var3.setBaseValue(0.5);
      }

      setPhantomMoveTarget(var2, var1);
      var0.addFreshEntity(var2);
      return var2;
   }

   public static boolean hatchDragon(ServerPlayer var0, ServerLevel var2, BlockPos var1) {
      if (!hasHex(var0, "dragon_rider")) {
         return false;
      }

      if (DRAGON_PETS.containsKey(var0.getUUID())) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_exists").withStyle(ChatFormatting.GRAY));
         return false;
      }

      Phantom var3 = spawnBabyDragon(var2, new Vec3(var1.getX() + 0.5, var1.getY() + 1.0, var1.getZ() + 0.5));
      if (var3 == null) {
         return false;
      }

      setPhantomMoveTarget(var3, new Vec3(var1.getX() + 0.5, var1.getY() + 1.5, var1.getZ() + 0.5));
      var2.removeBlock(var1, false);
      DRAGON_PETS.put(var0.getUUID(), var3);
      DRAGON_ANGLES.put(var0.getUUID(), 0.0);
      DRAGON_SOUND_TIMER.put(var0.getUUID(), 40);
      DRAGON_GROWTH.put(var0.getUUID(), 0);
      DRAGON_VELOCITY.put(var0.getUUID(), Vec3.ZERO);
      DRAGON_INPUT.put(var0.getUUID(), new boolean[]{false, false});
      applyDragonScale(var3, 0);
      syncDragonGrowth(var0, 0);
      var2.playSound(null, var1, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 0.5F, 1.4F);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_hatched").withStyle(ChatFormatting.GOLD));
      MinecraftServer var5 = var2.getServer();
      Team var6 = team(var0);

      if (var5 != null && var6 != null) {
         Component var7 = Component.translatable("hexbingo.msg.dragon_hatched_team", var0.getDisplayName()).withStyle(ChatFormatting.GOLD);

         for (ServerPlayer var9 : onlineTeamPlayers(var5, var6)) {
            if (var9 != var0) {
               var9.sendSystemMessage(var7);
            }
         }
      }

      return true;
   }

   /** 每 tick 从服务端驱动幼龙跟随主人；跨维度、远距离传送与区块卸载都能恢复跟随。 */
   public static void tickDragons(MinecraftServer var0) {
      if (DRAGON_PETS.isEmpty()) {
         return;
      }

      Iterator<Map.Entry<UUID, Phantom>> var1 = DRAGON_PETS.entrySet().iterator();

      while (var1.hasNext()) {
         Map.Entry<UUID, Phantom> var2 = var1.next();
         Phantom var3 = var2.getValue();
         ServerPlayer var4 = var0.getPlayerList().getPlayer(var2.getKey());
         if (var4 == null) {
            // 主人不在线：直接丢弃幼龙，避免它随区块卸载被保存、区块重载后复活成无敌孤儿
            if (var3 != null && !var3.isRemoved()) {
               var3.discard();
            }

            continue;
         }

         ServerLevel var5 = (ServerLevel)var4.level();
         if (var3 == null || !var3.isAlive() || var3.isRemoved()) {
            // 幼龙因区块卸载等原因被移除：在主人身边重新生成，保证持续跟随
            Phantom var6 = spawnBabyDragon(var5, new Vec3(var4.getX(), var4.getY() + 1.5, var4.getZ()));
            if (var6 == null) {
               continue;
            }

            var2.setValue(var6);
            var3 = var6;
            restoreDragonState(var2.getKey(), var3, var4);
         } else if (var3.level() != var5) {
            // 26.2 的跨维度传送会创建新实体实例（NBT 往返），旧实例会被移除，必须换掉地图里的引用
            Entity var6 = var3.teleport(new TeleportTransition(var5, new Vec3(var4.getX(), var4.getY() + 1.5, var4.getZ()), Vec3.ZERO, var3.getYRot(), var3.getXRot(), Set.of(), TeleportTransition.DO_NOTHING));
            if (var6 instanceof Phantom var7) {
               var7.noPhysics = true;
               var7.addTag(DRAGON_TAG);
               var2.setValue(var7);
               var3 = var7;
            } else {
               continue;
            }
         }

         var3.setRemainingFireTicks(0);
         var3.setTarget(null);

         // 驯龙高手：内置成长条，满 18000 tick（15 分钟）长成成年龙；喂食可加速
         int var27 = DRAGON_GROWTH.getOrDefault(var2.getKey(), 0);
         if (var27 < DRAGON_GROWTH_TICKS) {
            var27 = Math.min(DRAGON_GROWTH_TICKS, var27 + 1);
            DRAGON_GROWTH.put(var2.getKey(), var27);
            if ((var27 & 3) == 0) {
               applyDragonScale(var3, var27);
            }

            if (var27 % 10 == 0) {
               syncDragonGrowth(var4, var27);
            }

            if (var27 >= DRAGON_GROWTH_TICKS) {
               makeDragonAdult(var4, var3);
            }
         }

         if (var4.getVehicle() == var3) {
            // 主人正骑在龙背上：飞行由 preTickDragon 在实体 tick 前推进，这里只保留成长逻辑
            continue;
         } else if (var3.isNoAi()) {
            var3.setNoAi(false);
            // 骑乘时开启的碰撞在脱龙（传送/死亡等非 shift 途径）后要恢复
            var3.noPhysics = true;
            DRAGON_VELOCITY.put(var2.getKey(), Vec3.ZERO);
         }

         double var7 = DRAGON_ANGLES.getOrDefault(var2.getKey(), 0.0) + 0.07;
         DRAGON_ANGLES.put(var2.getKey(), var7);
         double var9 = var4.getX() + Math.cos(var7) * 4.0;
         double var11 = var4.getZ() + Math.sin(var7) * 4.0;
         double var13 = var4.getY() + 1.6 + Math.sin(var7 * 2.0) * 0.35;
         if (var3.distanceToSqr(var4) > 1024.0) {
            var3.teleportTo(var5, var9, var13, var11, Set.of(), var3.getYRot(), var3.getXRot(), false);
         }

         // 只更新目标点，位置和朝向交给幻翼自己的 AI 平滑推进
         setPhantomMoveTarget(var3, new Vec3(var9, var13, var11));

         int var16 = DRAGON_SOUND_TIMER.getOrDefault(var2.getKey(), 40);
         if (--var16 <= 0) {
            var5.playSound(null, var3.getX(), var3.getY(), var3.getZ(), BABY_DRAGON_SOUND, SoundSource.NEUTRAL, 0.35F, 0.9F + ThreadLocalRandom.current().nextFloat() * 0.2F);
            var16 = 80 + ThreadLocalRandom.current().nextInt(80);
         }

         DRAGON_SOUND_TIMER.put(var2.getKey(), var16);

         // 破坏方块与击退非玩家生物只在幼龙所在区块已加载时执行，避免强制加载区块
         if (var5.hasChunkAt(var3.getBlockX(), var3.getBlockZ())) {
            if ((var4.tickCount & 1) == 0) {
               int var17 = 0;

               for (BlockPos var19 : BlockPos.betweenClosed(
                  Mth.floor(var3.getX()) - 1, Mth.floor(var3.getY()) - 1, Mth.floor(var3.getZ()) - 1, Mth.floor(var3.getX()) + 1, Mth.floor(var3.getY()) + 1, Mth.floor(var3.getZ()) + 1
               )) {
                  BlockState var20 = var5.getBlockState(var19);
                  if (!isDragonProtectedBlock(var20) && !var20.isAir() && var20.getDestroySpeed(var5, var19) >= 0.0F) {
                     var5.destroyBlock(var19.immutable(), true, var4);
                     if (++var17 >= 6) {
                        break;
                     }
                  }
               }
            }

            AABB var23 = new AABB(var3.getX() - 2.0, var3.getY() - 1.5, var3.getZ() - 2.0, var3.getX() + 2.0, var3.getY() + 1.5, var3.getZ() + 2.0);

            for (LivingEntity var24 : var5.getEntitiesOfClass(
               LivingEntity.class,
               var23,
               var21 -> var21.isAlive()
                  && !(var21 instanceof Phantom)
                  && var21 != var4
                  && (!(var21 instanceof ServerPlayer var28) || !hasHex(var28, "dragon_rider"))
            )) {
               DamageSource var25 = var5.damageSources().mobAttack(var3);
               var24.hurtServer(var5, var25, 4.0F);
               var24.knockback(0.8, var3.getX() - var24.getX(), var3.getZ() - var24.getZ(), var25, 4.0F);
            }
         }
      }
   }

   /** 按成长进度调整幼龙体型（0.5 → 2.0）与飞行速度上限。 */
   private static void applyDragonScale(Phantom var0, int var1) {
      float var2 = Math.max(0.0F, Math.min(1.0F, (float)var1 / (float)DRAGON_GROWTH_TICKS));
      AttributeInstance var3 = var0.getAttribute(Attributes.SCALE);
      if (var3 != null) {
         var3.setBaseValue(0.5F + var2 * 1.5F);
      }

      clampPhantomSpeed(var0, 0.8F + var2 * 1.0F);
   }

   /** 幻翼的速度写死在内部 MoveControl 的私有字段里，只能反射压低上限；成长越多上限越高。 */
   private static void clampPhantomSpeed(Phantom var0, float var1) {
      try {
         Object var2 = var0.getMoveControl();
         if (PHANTOM_MOVE_SPEED == null || !PHANTOM_MOVE_SPEED.getDeclaringClass().isInstance(var2)) {
            Field var3 = var2.getClass().getDeclaredField("speed");
            var3.setAccessible(true);
            PHANTOM_MOVE_SPEED = var3;
         }

         if (PHANTOM_MOVE_SPEED.getFloat(var2) > var1) {
            PHANTOM_MOVE_SPEED.setFloat(var2, var1);
         }
      } catch (Exception var4) {
      }
   }

   /** 成长条走满：改名为成年龙，播放龙吼并下发满进度（客户端据此隐藏成长条）。 */
   private static void makeDragonAdult(ServerPlayer var0, Phantom var1) {
      DRAGON_GROWTH.put(var0.getUUID(), DRAGON_GROWTH_TICKS);
      applyDragonScale(var1, DRAGON_GROWTH_TICKS);
      var1.setCustomName(Component.literal("成年龙"));
      var1.setCustomNameVisible(true);
      syncDragonGrowth(var0, DRAGON_GROWTH_TICKS);
      ServerLevel var2 = (ServerLevel)var1.level();
      var2.playSound(null, var1.getX(), var1.getY(), var1.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 0.9F, 0.7F);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_grown").withStyle(ChatFormatting.GOLD));
   }

   /** 幼龙被区块卸载后重建：恢复体型、成年名字与成长条。 */
   private static void restoreDragonState(UUID var0, Phantom var1, ServerPlayer var2) {
      int var3 = DRAGON_GROWTH.getOrDefault(var0, 0);
      applyDragonScale(var1, var3);
      if (var3 >= DRAGON_GROWTH_TICKS) {
         var1.setCustomName(Component.literal("成年龙"));
         var1.setCustomNameVisible(true);
      }

      syncDragonGrowth(var2, var3);
   }

   /** 把成长进度同步给客户端 HUD；长成后 adult=true，客户端隐藏成长条。 */
   private static void syncDragonGrowth(ServerPlayer var0, int var1) {
      float var2 = Math.max(0.0F, Math.min(1.0F, (float)var1 / (float)DRAGON_GROWTH_TICKS));
      PacketDistributor.sendToPlayer(var0, new HexDragonGrowthPayload(var2, var1 >= DRAGON_GROWTH_TICKS), new CustomPacketPayload[0]);
   }

   /** 海克斯被移除时清掉客户端残留的成长条。 */
   private static void clearDragonGrowth(ServerPlayer var0) {
      PacketDistributor.sendToPlayer(var0, new HexDragonGrowthPayload(-1.0F, false), new CustomPacketPayload[0]);
   }

   /** 成长条是否已走满（成年龙）。 */
   public static boolean dragonAdult(UUID var0) {
      return DRAGON_GROWTH.getOrDefault(var0, 0) >= DRAGON_GROWTH_TICKS;
   }

   /** 这只幻翼是否属于该玩家（区别对待队伍里别人的龙）。 */
   public static boolean isMyDragon(ServerPlayer var0, Phantom var1) {
      return DRAGON_PETS.get(var0.getUUID()) == var1;
   }

   /** 投喂食物加速成长；返回 true 表示成功吃掉一件食物。 */
   public static boolean feedDragon(ServerPlayer var0, Phantom var1, ItemStack var2) {
      if (var2.isEmpty() || !var2.has(DataComponents.FOOD) || dragonAdult(var0.getUUID())) {
         return false;
      }

      int var3 = Math.min(DRAGON_GROWTH_TICKS, DRAGON_GROWTH.getOrDefault(var0.getUUID(), 0) + DRAGON_FEED_GROWTH);
      DRAGON_GROWTH.put(var0.getUUID(), var3);
      applyDragonScale(var1, var3);
      ServerLevel var4 = (ServerLevel)var0.level();
      var4.playSound(null, var1.getX(), var1.getY(), var1.getZ(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.8F, 1.0F);
      for (int var5 = 0; var5 < 4; var5++) {
         var4.sendParticles(ParticleTypes.HAPPY_VILLAGER, var1.getX(), var1.getY() + 0.4, var1.getZ(), 1, 0.3, 0.3, 0.3, 0.0);
      }

      if (!var0.getAbilities().instabuild) {
         var2.shrink(1);
      }

      if (var3 >= DRAGON_GROWTH_TICKS) {
         makeDragonAdult(var0, var1);
      } else {
         syncDragonGrowth(var0, var3);
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.dragon_fed", (int)((float)var3 / (float)DRAGON_GROWTH_TICKS * 100.0F)).withStyle(ChatFormatting.GREEN)
         );
      }

      return true;
   }

   /** 记录鞍槽内容（鞍具界面关闭时由菜单回写）。 */
   public static void setDragonSaddle(UUID var0, ItemStack var1) {
      if (var1.isEmpty()) {
         DRAGON_SADDLE.remove(var0);
      } else {
         DRAGON_SADDLE.put(var0, var1.copy());
      }
   }

   public static ItemStack dragonSaddle(UUID var0) {
      ItemStack var1 = DRAGON_SADDLE.get(var0);
      return var1 == null ? ItemStack.EMPTY : var1;
   }

   /** 打开成年龙的鞍具界面（界面由注册的 MenuScreens 构造器自动打开，无需额外封包）。 */
   public static void openDragonSaddle(ServerPlayer var0) {
      var0.openMenu(new HexDragonMenu.Provider(var0.getUUID(), dragonSaddle(var0.getUUID())));
   }

   /** 骑上成年龙：有鞍才允许，骑乘期间关闭幻翼 AI，飞行完全由按键与视角驱动。 */
   public static void rideDragon(ServerPlayer var0, Phantom var1) {
      if (dragonSaddle(var0.getUUID()).isEmpty()) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_need_saddle").withStyle(ChatFormatting.GRAY));
         return;
      }

      var1.setNoAi(true);
      var1.setDeltaMovement(Vec3.ZERO);
      DRAGON_VELOCITY.put(var0.getUUID(), Vec3.ZERO);
      DRAGON_INPUT.put(var0.getUUID(), new boolean[]{false, false});
      if (!var0.startRiding(var1)) {
         var1.setNoAi(false);
         return;
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dragon_riding").withStyle(ChatFormatting.GOLD));
   }

   /** 客户端上报的骑行按键：forward = W，up = 空格。 */
   public static void setDragonInput(ServerPlayer var0, boolean var1, boolean var2) {
      boolean[] var3 = DRAGON_INPUT.get(var0.getUUID());
      if (var3 == null) {
         var3 = new boolean[]{false, false};
         DRAGON_INPUT.put(var0.getUUID(), var3);
      }

      var3[0] = var1;
      var3[1] = var2;
   }

   /** 在幻翼 tick 之前推进骑行位置，这样同 tick 内乘客会被摆到龙背上，不会拖影。 */
   public static void preTickDragon(Entity var0) {
      if (!(var0 instanceof Phantom var1) || var1.level().isClientSide()) {
         return;
      }

      UUID var2 = null;

      for (Entry<UUID, Phantom> var3 : DRAGON_PETS.entrySet()) {
         if (var3.getValue() == var1) {
            var2 = var3.getKey();
            break;
         }
      }

      if (var2 == null || !(var1.getFirstPassenger() instanceof ServerPlayer var6)) {
         return;
      }

      if (var6.isShiftKeyDown()) {
         var6.stopRiding();
         var1.setNoAi(false);
         // 下龙后恢复无碰撞，交给原版幻翼 AI 环绕飞行
         var1.noPhysics = true;
         DRAGON_VELOCITY.put(var2, Vec3.ZERO);
         DRAGON_INPUT.put(var2, new boolean[]{false, false});
         return;
      }

      tickRiddenDragon(var2, var1, var6);
   }

   /** 视角方向 + W 前进、空格上升；无输入时缓慢减速悬停，不会掉落。 */
   private static void tickRiddenDragon(UUID var0, Phantom var1, ServerPlayer var2) {
      boolean[] var3 = DRAGON_INPUT.getOrDefault(var0, new boolean[]{false, false});
      boolean var4 = DRAGON_GROWTH.getOrDefault(var0, 0) >= DRAGON_GROWTH_TICKS;
      // 成年龙骑乘速度在原有 0.85 基础上降低 5%
      double var5 = var4 ? 0.85 * 0.95 : 0.5;
      Vec3 var7 = DRAGON_VELOCITY.getOrDefault(var0, Vec3.ZERO);
      if (var3[0]) {
         var7 = var7.add(var2.getLookAngle().scale(0.09));
      }

      if (var3[1]) {
         var7 = var7.add(0.0, 0.07, 0.0);
      }

      var7 = var7.scale(0.9);
      if (var7.length() > var5) {
         var7 = var7.normalize().scale(var5);
      }

      DRAGON_VELOCITY.put(var0, var7);
      var1.setDeltaMovement(var7);
      if (var7.horizontalDistanceSqr() > 0.001) {
         var1.setYRot((float)(Mth.atan2(var7.z, var7.x) * 180.0F / (float)Math.PI) - 90.0F);
         var1.setXRot((float)(-(Mth.atan2(var7.y, var7.horizontalDistance()) * 180.0F / (float)Math.PI)));
      }

      moveRiddenDragon(var1, var2, var7);
   }

   /** 骑乘期间开启实体碰撞，让龙的移动受方块阻挡：撞碎挡路方块后继续前进，不再直接穿过方块。 */
   private static void moveRiddenDragon(Phantom var0, ServerPlayer var1, Vec3 var2) {
      var0.noPhysics = false;
      breakRiddenDragonPath(var0, var1, var2);
      var0.move(MoverType.SELF, var2);
   }

   /**
    * 撞碎骑乘中的成年龙前方的方块：矿物方块保留掉落物，其它方块只被破坏、不掉落物品。
    * 仅在龙实际移动时执行，悬停时不会把脚下的地面挖掉。
    */
   private static void breakRiddenDragonPath(Phantom var0, ServerPlayer var1, Vec3 var2) {
      if (var2.lengthSqr() < 0.0025) {
         return;
      }

      ServerLevel var3 = (ServerLevel)var0.level();
      AABB var4 = var0.getBoundingBox().expandTowards(var2.x, var2.y, var2.z).inflate(0.05);
      int var5 = 0;

      for (BlockPos var7 : BlockPos.betweenClosed(
         Mth.floor(var4.minX), Mth.floor(var4.minY), Mth.floor(var4.minZ), Mth.floor(var4.maxX), Mth.floor(var4.maxY), Mth.floor(var4.maxZ)
      )) {
         BlockState var8 = var3.getBlockState(var7);
         if (!var8.isAir()
            && var8.getFluidState().isEmpty()
            && !isDragonProtectedBlock(var8)
            && var8.getDestroySpeed(var3, var7) >= 0.0F) {
            var3.destroyBlock(var7.immutable(), isDragonOre(var8), var1);
            if (++var5 >= 6) {
               break;
            }
         }
      }
   }

   /** 26.2 的 BlockItemTags 同时提供方块标签与物品标签，这里用方块标签判断是否为矿物。 */
   private static boolean isDragonOre(BlockState var0) {
      return var0.is(BlockItemTags.COAL_ORES.block())
         || var0.is(BlockItemTags.IRON_ORES.block())
         || var0.is(BlockItemTags.COPPER_ORES.block())
         || var0.is(BlockItemTags.GOLD_ORES.block())
         || var0.is(BlockItemTags.REDSTONE_ORES.block())
         || var0.is(BlockItemTags.LAPIS_ORES.block())
         || var0.is(BlockItemTags.DIAMOND_ORES.block())
         || var0.is(BlockItemTags.EMERALD_ORES.block())
         || var0.is(Blocks.NETHER_QUARTZ_ORE)
         || var0.is(Blocks.NETHER_GOLD_ORE)
         || var0.is(Blocks.ANCIENT_DEBRIS);
   }

   /** 幼龙不破坏可交互容器/工作站、黑曜石、基岩与传送门等方块（参考末影龙的免疫标签）。 */
   private static boolean isDragonProtectedBlock(BlockState var0) {
      return var0.is(BlockTags.DRAGON_IMMUNE)
         || var0.is(BlockTags.PORTALS)
         || var0.hasBlockEntity()
         || var0.is(BlockTags.ANVIL)
         || var0.is(Blocks.CRAFTING_TABLE)
         || var0.is(Blocks.SMITHING_TABLE)
         || var0.is(Blocks.STONECUTTER)
         || var0.is(Blocks.GRINDSTONE)
         || var0.is(Blocks.LOOM)
         || var0.is(Blocks.CARTOGRAPHY_TABLE)
         || var0.is(Blocks.FLETCHING_TABLE)
         || var0.is(Blocks.ENCHANTING_TABLE)
         || var0.is(Blocks.COMPOSTER)
         || var0.is(Blocks.CAULDRON)
         || var0.is(Blocks.WATER_CAULDRON)
         || var0.is(Blocks.LAVA_CAULDRON)
         || var0.is(Blocks.POWDER_SNOW_CAULDRON);
   }

   /** 服务器重启/区块重载后残留的旧龙不在宠物表里：关闭 AI 并直接移除，避免它恢复成敌对幻翼或变成无敌孤儿。 */
   public static void tickDragonPet(Entity var0) {
      if (var0 instanceof Phantom var1 && !var1.level().isClientSide()) {
         if (!DRAGON_PETS.containsValue(var1) && var1.getCustomName() != null && isDragonName(var1.getCustomName().getString())) {
            var1.setTarget(null);
            var1.setNoAi(true);
            var1.getGoalSelector().removeAllGoals(goal -> true);
            stripPhantomTargetGoals(var1);
            var1.discard();
         }
      }
   }

   /** 幼龙是否属于本模组的宠物（按实体标签判定，普通幻翼改名冒充不了）。 */
   public static boolean isDragonPet(Phantom var0) {
      return DRAGON_PETS.containsValue(var0) || var0.entityTags().contains(DRAGON_TAG);
   }

   /** 幼龙改名为成年龙后名字会变，两种名字都要认。 */
   private static boolean isDragonName(String var0) {
      return "幼龙".equals(var0) || "成年龙".equals(var0);
   }

   /** 幼龙完全无敌：取消一切来源的伤害（含创造模式攻击、虚空等穿透性伤害）。 */
   public static void dragonPetDamage(LivingIncomingDamageEvent var0) {
      if (var0.getEntity() instanceof Phantom var1 && isDragonPet(var1)) {
         var0.setCanceled(true);
      }
   }

   /** 幻翼的 targetSelector 是 protected，清空目标才能保证它不会主动锁定玩家。 */
   private static void stripPhantomTargetGoals(Phantom var0) {
      try {
         Field var1 = Mob.class.getDeclaredField("targetSelector");
         var1.setAccessible(true);
         ((GoalSelector)var1.get(var0)).removeAllGoals(var2 -> true);
      } catch (Exception var2) {
      }
   }

   /** 写入幻翼的环绕目标点；实际飞行由原版 PhantomMoveControl 完成。 */
   private static void setPhantomMoveTarget(Phantom var0, Vec3 var1) {
      try {
         if (PHANTOM_MOVE_TARGET == null) {
            PHANTOM_MOVE_TARGET = Phantom.class.getDeclaredField("moveTargetPoint");
            PHANTOM_MOVE_TARGET.setAccessible(true);
         }

         PHANTOM_MOVE_TARGET.set(var0, var1);
      } catch (Exception var2) {
         var0.setPos(var1.x, var1.y, var1.z);
         var0.setDeltaMovement(Vec3.ZERO);
      }
   }

   private static void giveBlankCellItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "空白格")) {
         var0.addItem(questItem(Items.PAPER, "空白格", "hexbingo.item.blank_cell.lore"));
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.blank_item").withStyle(ChatFormatting.LIGHT_PURPLE));
   }

   public static boolean canUseBlankCell(ServerPlayer var0) {
      return hasHex(var0, "blank_cell") && !BLANK_USED.contains(var0.getUUID()) && hasNamedItem(var0, "空白格");
   }

   public static void applyBlankCell(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      Bingo var3 = Bingo.get(var2.overworld());
      Team var4 = var3.getTeam(var0);
      if (!hasHex(var0, "blank_cell") || BLANK_USED.contains(var0.getUUID()) || var4 == null || var1 < 0 || var1 >= var3.tasks().size()) {
         return;
      }

      Task var5 = var3.task(var1);
      if (var5 == Task.EMPTY || var4.completed(var1) || var4.locked(var1) || isSealed(var2, var1)) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.blank_invalid").withStyle(ChatFormatting.GRAY));
         return;
      }

      // 只为本队点亮该格，保留原任务图标，不替换成万能牌
      var4.complete(var1);
      var3.markDirty(true);
      var3.checkWin();
      BLANK_USED.add(var0.getUUID());
      consumeNamedItem(var0, "空白格");
      Component var6 = var5.contentName(var2);
      messageTeam(var2, var4, Component.translatable("hexbingo.msg.blank_done", var6).withStyle(ChatFormatting.LIGHT_PURPLE));
   }

   private static void consumeNamedItem(ServerPlayer var0, String var1) {
      for (int var2 = 0; var2 < var0.getInventory().getContainerSize(); var2++) {
         ItemStack var3 = var0.getInventory().getItem(var2);
         if (!var3.isEmpty() && var3.getHoverName().getString().equals(var1)) {
            var3.shrink(1);
            if (var3.isEmpty()) {
               var0.getInventory().setItem(var2, ItemStack.EMPTY);
            }
            return;
         }
      }
   }

   private static void messageTeam(MinecraftServer var0, Team var1, Component var2) {
      for (ServerPlayer var3 : onlineTeamPlayers(var0, var1)) {
         var3.sendSystemMessage(var2);
      }
   }

   private static void broadcast(MinecraftServer var0, Component var1) {
      for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
         var2.sendSystemMessage(var1);
      }
   }

   private static void giveWorldItem(ServerPlayer var0) {
      var0.addItem(questItem(Items.CLOCK, "The World", "hexbingo.item.world.lore"));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.world_item"));
   }

   public static boolean castTheWorld(ServerPlayer var0) {
      if (!hasHex(var0, "the_world")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = THE_WORLD_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var21 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.world_cooldown", new Object[]{Component.literal(Long.toString(var21))}).withStyle(ChatFormatting.GRAY)
         );
         return true;
      }

      theWorld(var0);
      THE_WORLD_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, THE_WORLD_COOLDOWN_MS));
      return true;
   }

   // The World！：冻结其他玩家与生物 8 秒
   private static void theWorld(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         THE_WORLD_MOBS.clear();

         for (ServerLevel var3 : var1.getAllLevels()) {
            for (Entity var4 : var3.getAllEntities()) {
               if (var4 instanceof Mob var5 && !var4.isRemoved()) {
                  THE_WORLD_MOBS.put(var5, var5.position());
                  var5.setDeltaMovement(Vec3.ZERO);
                  var5.getNavigation().stop();
               }
            }
         }

         Holder<Attribute>[] var6 = new Holder[]{Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED};
         double[] var7 = new double[]{-1.0, -1.0};

         for (ServerPlayer var8 : var1.getPlayerList().getPlayers()) {
            if (var8 != var0 && !var8.isSpectator()) {
               if (shieldBlocks(var8, "the_world")) {
                  continue;
               }

               for (int var9 = 0; var9 < var6.length; var9++) {
                  AttributeInstance var10 = var8.getAttribute(var6[var9]);
                  if (var10 != null) {
                     var10.addTransientModifier(new AttributeModifier(modifierId("the_world", var9), var7[var9], Operation.ADD_MULTIPLIED_BASE));
                  }
               }

               var8.sendSystemMessage(Component.translatable("hexbingo.msg.the_world_target").withStyle(ChatFormatting.AQUA));
            }
         }

         THE_WORLD_UNTIL = System.currentTimeMillis() + 8000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.the_world").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   // The World！的每 tick 维护与恢复（由 ServerTickEvent 逐 tick 调用）
   public static void tickTheWorld(MinecraftServer var0) {
      if (THE_WORLD_UNTIL > 0L) {
         if (System.currentTimeMillis() >= THE_WORLD_UNTIL) {
            THE_WORLD_UNTIL = 0L;
            THE_WORLD_MOBS.clear();
            Holder<Attribute>[] var1 = new Holder[]{Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED};

            for (ServerPlayer var3 : var0.getPlayerList().getPlayers()) {
               for (int var4 = 0; var4 < var1.length; var4++) {
                  AttributeInstance var5 = var3.getAttribute(var1[var4]);
                  if (var5 != null) {
                     var5.removeModifier(modifierId("the_world", var4));
                  }
               }
            }
         } else {
            for (Map.Entry<Mob, Vec3> var7 : THE_WORLD_MOBS.entrySet()) {
               Mob var8 = var7.getKey();
               if (!var8.isRemoved()) {
                  Vec3 var9 = var7.getValue();
                  var8.setPos(var9.x, var9.y, var9.z);
                  var8.setDeltaMovement(Vec3.ZERO);
                  var8.getNavigation().stop();
               }
            }
         }
      }
   }

   // 腐蚀背包：右键技能，每队随机一人 5-10 件物品变腐肉，冷却 8 分钟
   private static void giveCorruptItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "腐蚀背包")) {
         var0.addItem(questItem(Items.ROTTEN_FLESH, "腐蚀背包", "hexbingo.item.corrupt_inventory.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.corrupt_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   // 梭哈：按 I 键消耗 6 个金块，赌一个随机金色或彩色海克斯，或失去 1 个已有海克斯
   public static boolean castAllIn(ServerPlayer var0) {
      if (!hasHex(var0, "all_in")) {
         return false;
      }

      ArrayList<String> var1 = lossableHexes(var0);
      NonNullList<ItemStack> var2 = var0.getInventory().getNonEquipmentItems();
      int var3 = countItems(var2, Items.GOLD_BLOCK);

      if (var3 < 6) {
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.all_in_gold", new Object[]{Component.literal(Integer.toString(var3))})
               .withStyle(ChatFormatting.GRAY)
         );
         return true;
      }

      consumeItems(var2, Items.GOLD_BLOCK, 6);
      var0.containerMenu.broadcastChanges();
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.all_in_use").withStyle(ChatFormatting.GOLD));
      // 已拥有海克斯越多，失去概率越高（上限 90%），具体数值不写进描述
      double var6 = Math.min(0.9, 0.5 + 0.05 * hexes(var0).size());
      if (ThreadLocalRandom.current().nextDouble() < var6) {
         if (var1.isEmpty()) {
            // 只剩「梭哈」自身（或没有其它可失去的海克斯）：梭哈不能把自己取消掉，否则玩家将无法再梭哈
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.all_in_self_keep").withStyle(ChatFormatting.DARK_RED));
         } else {
            loseRandomHex(var0, var1);
         }
      } else {
         // 梭哈奖池：金色 + 彩色海克斯合并随机（随机到质变类等海克斯时可能把梭哈换掉，属于正常设计）
         grantRandomHex(var0, List.of("gold", "prismatic"), "all_in");
      }

      return true;
   }

   private static ArrayList<String> lossableHexes(ServerPlayer var0) {
      ArrayList<String> var1 = new ArrayList<>();
      for (Hex var3 : hexes(var0)) {
         // 「梭哈」自身永远不参与失去，避免把自己取消掉后玩家无法再梭哈
         if (!var3.id().equals(HexRegistry.ALL_MINE) && !var3.id().equals(HexRegistry.ASCETIC) && !var3.id().equals(HexRegistry.OFFER_UPGRADE)
            && !var3.id().equals("all_in")) {
            var1.add(var3.id());
         }
      }

      return var1;
   }

   private static int countItems(NonNullList<ItemStack> var0, Item var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.size(); var3++) {
         ItemStack var4 = var0.get(var3);
         if (!var4.isEmpty() && var4.is(var1)) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   private static void consumeItems(NonNullList<ItemStack> var0, Item var1, int var2) {
      int var3 = var2;

      for (int var4 = 0; var4 < var0.size() && var3 > 0; var4++) {
         ItemStack var5 = var0.get(var4);
         if (!var5.isEmpty() && var5.is(var1)) {
            int var6 = Math.min(var3, var5.getCount());
            var5.shrink(var6);
            var3 -= var6;
            if (var5.isEmpty()) {
               var0.set(var4, ItemStack.EMPTY);
            }
         }
      }
   }

   // 失去 1 个随机海克斯：重建剩余海克斯，确保技能物品与状态同步
   private static void loseRandomHex(ServerPlayer var0, ArrayList<String> var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null || GRANT_DEPTH.get() >= 4) {
         return;
      }

      HexGameData var3 = HexGameData.get(var2);
      UUID var4 = var0.getUUID();
      String var5 = var1.get(ThreadLocalRandom.current().nextInt(var1.size()));
      ArrayList<String> var6 = new ArrayList<>(var3.hexes(var4));
      Map<String, String> var7 = var3.grantedPrefixes(var4);
      var6.remove(var5);

      // 重建前快照：这些状态会被 clearAll 清掉或需要特殊处理，保住剩余海克斯的既有状态
      boolean varKeepFrog = false;
      List<Entity> varPets = SUMMONED_PETS.get(var4);
      if (varPets != null && var6.contains("travel_frog")) {
         for (Entity varPet : varPets) {
            if (varPet instanceof Frog && !varPet.isRemoved()) {
               varKeepFrog = true;
               break;
            }
         }
      }

      boolean varHadDragon = DRAGON_PETS.containsKey(var4);
      boolean varHadDragonEgg = var6.contains("dragon_rider") && hasNamedItem(var0, "龙蛋");
      // 理想国：保留已随机到的 5 个永久药水效果，避免赌输重建时重新随机（还能反复刷掉负面效果）
      List<MobEffectInstance> varUtopiaEffects = new ArrayList<>();
      if (var6.contains("utopia")) {
         Hex varLostHex = HexRegistry.byId(var5);
         HashSet<Holder<MobEffect>> varLostEffects = new HashSet<>();
         if (varLostHex != null) {
            for (HexEffect varLostEffect : varLostHex.effects()) {
               if (varLostEffect.type.equals("effect")) {
                  Holder<MobEffect> varHolder = effect(varLostEffect.key);
                  if (varHolder != null) {
                     varLostEffects.add(varHolder);
                  }
               }
            }
         }

         for (MobEffectInstance varInstance : var0.getActiveEffects()) {
            if (varInstance.isInfiniteDuration() && !varLostEffects.contains(varInstance.getEffect())) {
               varUtopiaEffects.add(varInstance);
            }
         }
      }

      GRANT_DEPTH.set(GRANT_DEPTH.get() + 1);

      try {
         clearAll(var0, var6);
         var3.hexes(var4).clear();
         var3.clearGranted(var4);

         for (String var8 : var6) {
            Hex var9 = HexRegistry.byId(var8);
            if (var9 != null) {
               var3.addHex(var4, var8);
               // 保留剩余海克斯原有的来源前缀，避免输掉后全部被误标成「梭哈」
               var3.markGranted(var4, var8, var7.get(var8));

               for (int var10 = 0; var10 < var9.effects().size(); var10++) {
                  HexEffect var11 = (HexEffect)var9.effects().get(var10);
                  // 恶魔契约只按已献祭部位补回对应惩罚，不重复给献祭奖励/任务
                  if (var11.type.equals("demon_pact")) {
                     applyDemonPactState(var0, var8, var10);
                     continue;
                  }

                  // 乌鸦嘴只补回鹦鹉，不重新随机完成/退回任务
                  if (var11.type.equals("raven_mouth")) {
                     spawnRavenParrot(var0);
                     continue;
                  }

                  // 旅行青蛙只在原本还活着时补回，避免交易掉青蛙后靠赌输反复刷藏宝图
                  if (var11.type.equals("travel_frog")) {
                     if (varKeepFrog) {
                        spawnTravelFrog(var0, false);
                     }
                     continue;
                  }

                  // 「获得即结算」的奖励型效果不重放，避免赌输反而白拿箱子/海克斯/任务
                  if (ALL_IN_SKIP_REPLAY.contains(var11.type)) {
                     continue;
                  }

                  applyImmediate(var0, var8, var10, var11);
               }
            }
         }

         // 补回理想国已经随机好的永久药水效果（存在其它海克斯的同名效果重复添加也无副作用）
         for (MobEffectInstance varInstance : varUtopiaEffects) {
            var0.addEffect(new MobEffectInstance(varInstance.getEffect(), -1, varInstance.getAmplifier(), true, false, false));
         }

         // 驯龙高手：龙还在时由 clearAll(keepHexes) 保留；只有龙蛋还在背包里才补回龙蛋
         if (var6.contains("dragon_rider") && !varHadDragon && varHadDragonEgg) {
            var0.addItem(questItem(Items.DRAGON_EGG, "龙蛋", "hexbingo.item.dragon_egg.lore"));
         }
      } finally {
         GRANT_DEPTH.set(GRANT_DEPTH.get() - 1);
      }

      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.all_in_lose", new Object[]{Component.translatable("hexbingo.hex." + var5 + ".name")})
            .withStyle(ChatFormatting.DARK_RED)
      );
   }

   public static boolean castCorruptInventory(ServerPlayer var0) {
      if (!hasHex(var0, "corrupt_inventory")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = CORRUPT_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.corrupt_cooldown", var4).withStyle(ChatFormatting.GRAY));
         return true;
      }

      MinecraftServer var5 = var0.level().getServer();
      if (var5 == null) {
         return false;
      }

      Team var6 = team(var0);
      ThreadLocalRandom var7 = ThreadLocalRandom.current();
      int var8 = 0;

      for (Team var10 : Bingo.get(var5.overworld()).getTeams()) {
         if (var10 != var6 && !var10.getPlayers().isEmpty()) {
            ArrayList<ServerPlayer> var11 = new ArrayList<>();

            for (UUID var12 : var10.getPlayers()) {
               ServerPlayer var13 = var5.getPlayerList().getPlayer(var12);
               if (var13 != null && !var13.isSpectator()) {
                  var11.add(var13);
               }
            }

            if (var11.isEmpty()) {
               continue;
            }

            ServerPlayer var14 = var11.get(var7.nextInt(var11.size()));
            // 每队随机腐蚀 5-10 件
            if (corruptItems(var14, 5 + var7.nextInt(6)) > 0) {
               var8++;
            }
         }
      }

      if (var8 == 0) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.corrupt_none").withStyle(ChatFormatting.GRAY));
         return true;
      }

      CORRUPT_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 480000L));
      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.corrupt_inventory", new Object[]{Component.literal(Integer.toString(var8))})
            .withStyle(ChatFormatting.DARK_PURPLE)
      );
      return true;
   }

   private static int corruptItems(ServerPlayer var0, int var1) {
      NonNullList<ItemStack> var2 = var0.getInventory().getNonEquipmentItems();
      ArrayList<Integer> var3 = new ArrayList<>();

      for (int var4 = 0; var4 < var2.size(); var4++) {
         ItemStack var5 = var2.get(var4);
         if (!var5.isEmpty() && !isBoundItem(var5) && !isLockMarker(var5)) {
            var3.add(var4);
         }
      }

      Collections.shuffle(var3, ThreadLocalRandom.current());
      int var6 = Math.min(var1, var3.size());

      for (int var7 = 0; var7 < var6; var7++) {
         int var8 = var3.get(var7);
         ItemStack var9 = var2.get(var8);
         var2.set(var8, new ItemStack(Items.ROTTEN_FLESH, var9.getCount()));
      }

      if (var6 > 0) {
         var0.containerMenu.broadcastChanges();
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.corrupted", var6).withStyle(ChatFormatting.RED));
      }

      return var6;
   }

   // 行窃预兆：同一玩家 4 秒内对同一生物连续 2 次造成 6 点以上伤害，触发一次偷窃奖励；每个生物 30 秒冷却
   private static void tryStealOmen(ServerPlayer var0, LivingEntity var1) {
      long var2 = System.currentTimeMillis();
      Long var4 = STEAL_OMEN_COOLDOWN.get(var1.getUUID());
      if (var4 != null && var2 < var4) {
         return;
      }

      String var5 = var0.getUUID() + ":" + var1.getUUID();
      Long var6 = STEAL_OMEN_LAST_HIT.get(var5);
      if (var6 == null || var2 - var6 > STEAL_OMEN_WINDOW_MS) {
         STEAL_OMEN_LAST_HIT.put(var5, var2);
         return;
      }

      STEAL_OMEN_LAST_HIT.remove(var5);
      STEAL_OMEN_COOLDOWN.put(var1.getUUID(), var2 + STEAL_OMEN_COOLDOWN_MS);
      stealOmenReward(var0);
   }

   private static void stealOmenReward(ServerPlayer var0) {
      ThreadLocalRandom var1 = ThreadLocalRandom.current();
      double var2 = var1.nextDouble();

      // 15%：随机效果的喷溅药水（等级与时长均 2-999 随机）+ 1-64 个金块
      if (var2 < 0.15) {
         Holder<MobEffect> var3 = randomStealOmenEffect();
         int var4 = 1 + var1.nextInt(998);
         int var5 = 2 + var1.nextInt(998);
         ItemStack var6 = new ItemStack(Items.SPLASH_POTION);
         var6.set(
            DataComponents.POTION_CONTENTS,
            new PotionContents(Optional.empty(), Optional.empty(), List.of(new MobEffectInstance(var3, var5 * 20, var4)), Optional.empty())
         );
         var0.addItem(var6);
         int var7 = 1 + var1.nextInt(64);
         var0.addItem(new ItemStack(Items.GOLD_BLOCK, var7));
         var0.sendSystemMessage(
            Component.translatable(
                  "hexbingo.msg.steal_omen_potion",
                  new Object[]{PotionContents.getPotionDescription(var3, var4 + 1), Component.literal(Integer.toString(var5)), Component.literal(Integer.toString(var7))}
               )
               .withStyle(ChatFormatting.GOLD)
         );
         return;
      }

      // 15%：从其他队伍随机一名玩家身上偷 1 件物品
      if (var2 < 0.3 && stealOmenFromEnemy(var0)) {
         return;
      }

      // 70%（以及偷不到时的兜底）：与仆从大师同一物品池，随机 2-5 件
      int var8 = 2 + var1.nextInt(4);
      int var9 = 0;

      for (int var10 = 0; var10 < var8; var10++) {
         Item var11 = randomPetItem();
         if (var11 != null) {
            var0.addItem(new ItemStack(var11));
            var9++;
         }
      }

      if (var9 > 0) {
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.steal_omen_item", new Object[]{Component.literal(Integer.toString(var9))})
               .withStyle(ChatFormatting.LIGHT_PURPLE)
         );
      }
   }

   private static Holder<MobEffect> randomStealOmenEffect() {
      Holder<MobEffect>[] var0 = new Holder[]{
         MobEffects.SPEED,
         MobEffects.HASTE,
         MobEffects.JUMP_BOOST,
         MobEffects.FIRE_RESISTANCE,
         MobEffects.STRENGTH,
         MobEffects.REGENERATION,
         MobEffects.NIGHT_VISION,
         MobEffects.WATER_BREATHING,
         MobEffects.SLOW_FALLING,
         MobEffects.LUCK,
         MobEffects.INVISIBILITY,
         MobEffects.RESISTANCE,
         MobEffects.ABSORPTION,
         MobEffects.POISON,
         MobEffects.WEAKNESS,
         MobEffects.SLOWNESS,
         MobEffects.MINING_FATIGUE,
         MobEffects.BLINDNESS
      };
      return var0[ThreadLocalRandom.current().nextInt(var0.length)];
   }

   private static boolean stealOmenFromEnemy(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return false;
      }

      Team var2 = team(var0);
      ArrayList<ServerPlayer> var3 = new ArrayList<>();

      for (Team var5 : Bingo.get(var1.overworld()).getTeams()) {
         if (var5 == var2) {
            continue;
         }

         for (UUID var6 : var5.getPlayers()) {
            ServerPlayer var7 = var1.getPlayerList().getPlayer(var6);
            if (var7 != null && var7 != var0 && !var7.isSpectator()) {
               var3.add(var7);
            }
         }
      }

      Collections.shuffle(var3, ThreadLocalRandom.current());

      for (ServerPlayer var8 : var3) {
         if (shieldBlocks(var8, "steal_omen")) {
            continue;
         }

         NonNullList<ItemStack> var9 = var8.getInventory().getNonEquipmentItems();
         ArrayList<Integer> var10 = new ArrayList<>();

         for (int var11 = 0; var11 < var9.size(); var11++) {
            ItemStack var12 = var9.get(var11);
            if (!var12.isEmpty() && !isBoundItem(var12) && !isLockMarker(var12)) {
               var10.add(var11);
            }
         }

         if (var10.isEmpty()) {
            continue;
         }

         int var13 = var10.get(ThreadLocalRandom.current().nextInt(var10.size()));
         ItemStack var14 = var9.get(var13).copy();
         var9.set(var13, ItemStack.EMPTY);
         if (!var0.addItem(var14)) {
            // 自己背包满了：把物品还回去
            var9.set(var13, var14);
            continue;
         }

         var8.containerMenu.broadcastChanges();
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.steal_omen_steal", new Object[]{var8.getDisplayName(), var14.getHoverName()})
               .withStyle(ChatFormatting.LIGHT_PURPLE)
         );
         var8.sendSystemMessage(
            Component.translatable("hexbingo.msg.steal_omen_stolen", new Object[]{var0.getDisplayName(), var14.getHoverName()})
               .withStyle(ChatFormatting.DARK_PURPLE)
         );
         return true;
      }

      return false;
   }

   private static void grantBlackMarket(ServerPlayer var0) {
      var0.removeTag(BLACK_MARKET_USED_TAG);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.black_market").withStyle(ChatFormatting.GOLD));
   }

   // 黑市开张：村民升到最高级并给永久村庄英雄 II
   public static boolean useBlackMarket(ServerPlayer var0, Villager var1) {
      if (!hasHex(var0, "black_market")) {
         return false;
      }

      if (var0.entityTags().contains(BLACK_MARKET_USED_TAG)) {
         return false;
      }

      try {
         Method var2 = Villager.class.getDeclaredMethod("increaseMerchantCareer", ServerLevel.class);
         var2.setAccessible(true);
         ServerLevel var3 = (ServerLevel)var0.level();

         while (var1.getVillagerData().level() < VillagerData.MAX_VILLAGER_LEVEL) {
            var2.invoke(var1, var3);
         }
      } catch (Exception var4) {
         // 反射失败时不要动村民原有交易，避免清空后无法恢复
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.black_market_failed").withStyle(ChatFormatting.RED));
         return false;
      }

      var0.addTag(BLACK_MARKET_USED_TAG);
      var0.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, -1, 1, true, false, false));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.black_market_used").withStyle(ChatFormatting.GOLD));
      return true;
   }

   private static final String[] DEMON_PACT_PART_IDS = new String[]{"eye", "legs", "hands", "heart"};

   // 恶魔契约：获得时不再立刻扣血/发铁套/完成任务，而是提示按 U 打开献祭界面
   private static void applyDemonPact(ServerPlayer var0, String var1, int var2) {
      MinecraftServer var3 = var0.level().getServer();
      if (var3 != null) {
         HexGameData.get(var3).clearDemonPact(var0.getUUID());
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.demon_pact").withStyle(ChatFormatting.RED));
   }

   // 按 U：有恶魔契约时请求服务端同步已献祭状态并打开献祭界面
   public static void openDemonPact(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      if (!hasHex(var0, "demon_pact")) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.demon_pact_required").withStyle(ChatFormatting.GRAY));
         return;
      }

      PacketDistributor.sendToPlayer(
         var0, new HexDemonPactStatePayload(HexGameData.get(var1).demonPactParts(var0.getUUID())), new CustomPacketPayload[0]
      );
   }

   // 献祭一个部位：施加对应惩罚 + 从彩色池随机获得一个海克斯；四个部位全部献祭后 75% 概率解锁一个随机 Bingo 任务
   public static void sacrificeDemonPactPart(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null || var1 < 0 || var1 >= DEMON_PACT_PART_IDS.length || !hasHex(var0, "demon_pact")) {
         return;
      }

      HexGameData var3 = HexGameData.get(var2);
      if (var3.hexesLocked()) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.hex_locked").withStyle(ChatFormatting.DARK_GRAY));
         return;
      }

      int var4 = 1 << var1;
      UUID var5 = var0.getUUID();
      if (!var3.addDemonPactPart(var5, var4)) {
         return;
      }

      if (var4 == HexDemonPactStatePayload.PART_EYE) {
         long var6 = System.currentTimeMillis();
         var3.setDemonPactEyeTimers(var5, var6 + 60000L, var6 + 180000L);
      }

      applyDemonPactState(var0, "demon_pact", 0);
      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.demon_pact_sacrificed", new Object[]{Component.translatable("hexbingo.demon.part." + DEMON_PACT_PART_IDS[var1])})
            .withStyle(ChatFormatting.RED)
      );
      grantRandomHex(var0, List.of("prismatic"), "demon_pact");
      PacketDistributor.sendToPlayer(var0, new HexDemonPactStatePayload(var3.demonPactParts(var5)), new CustomPacketPayload[0]);
      if (var3.demonPactParts(var5) == HexDemonPactStatePayload.ALL_PARTS) {
         if (ThreadLocalRandom.current().nextDouble() < 0.75) {
            unlockRandomDemonPactTask(var0, var2);
         } else {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.demon_pact_all_fail").withStyle(ChatFormatting.GRAY));
         }
      }
   }

   // 按已献祭部位恢复对应惩罚（加入/重生/跨维度/梭哈赌输重建时调用）
   private static void applyDemonPactState(ServerPlayer var0, String var1, int var2) {
      MinecraftServer var3 = var0.level().getServer();
      if (var3 == null) {
         return;
      }

      HexGameData var4 = HexGameData.get(var3);
      int var5 = var4.demonPactParts(var0.getUUID());
      if (var5 == 0) {
         return;
      }

      if ((var5 & HexDemonPactStatePayload.PART_HEART) != 0) {
         applyDemonPactAttribute(var0, var1, var2);
         if (var0.getHealth() > var0.getMaxHealth()) {
            var0.setHealth(var0.getMaxHealth());
         }
      }

      if ((var5 & HexDemonPactStatePayload.PART_LEGS) != 0) {
         // 腿：重力翻倍 + 跳跃归零 + 永久缓慢 III
         AttributeInstance var6 = var0.getAttribute(Attributes.GRAVITY);
         if (var6 != null) {
            var6.addOrUpdateTransientModifier(new AttributeModifier(modifierId("demon_pact_legs", 0), 1.0, Operation.ADD_MULTIPLIED_BASE));
         }

         AttributeInstance var7 = var0.getAttribute(Attributes.JUMP_STRENGTH);
         if (var7 != null) {
            var7.addOrUpdateTransientModifier(new AttributeModifier(modifierId("demon_pact_legs", 1), -1.0, Operation.ADD_MULTIPLIED_TOTAL));
         }

         ensureDemonPactEffect(var0, MobEffects.SLOWNESS, 2);
      }

      if ((var5 & HexDemonPactStatePayload.PART_HANDS) != 0) {
         // 手：方块与实体交互距离减半 + 永久挖掘疲劳 I
         AttributeInstance var8 = var0.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
         if (var8 != null) {
            var8.addOrUpdateTransientModifier(new AttributeModifier(modifierId("demon_pact_hands", 0), -0.5, Operation.ADD_MULTIPLIED_BASE));
         }

         AttributeInstance var9 = var0.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
         if (var9 != null) {
            var9.addOrUpdateTransientModifier(new AttributeModifier(modifierId("demon_pact_hands", 1), -0.5, Operation.ADD_MULTIPLIED_BASE));
         }

         ensureDemonPactEffect(var0, MobEffects.MINING_FATIGUE, 0);
      }

      if ((var5 & HexDemonPactStatePayload.PART_EYE) != 0) {
         ensureDemonPactEye(var0, var4);
      }
   }

   // 永久效果：缺失或被牛奶清掉后由 tickDemonPact 每 tick 补回
   private static void ensureDemonPactEffect(ServerPlayer var0, Holder<MobEffect> var1, int var2) {
      MobEffectInstance var3 = var0.getEffect(var1);
      if (var3 == null || !var3.isInfiniteDuration() || var3.getAmplifier() < var2) {
         var0.addEffect(new MobEffectInstance(var1, -1, var2, true, false, false));
      }
   }

   // 眼睛：1 分钟反胃 + 3 分钟失明 + 无限黑暗；按截止时间补回，牛奶无法解除
   private static void ensureDemonPactEye(ServerPlayer var0, HexGameData var1) {
      UUID var2 = var0.getUUID();
      long var3 = System.currentTimeMillis();
      ensureDemonPactTimedEffect(var0, MobEffects.NAUSEA, 0, var1.demonPactEyeNauseaUntil(var2), var3);
      ensureDemonPactTimedEffect(var0, MobEffects.BLINDNESS, 0, var1.demonPactEyeBlindUntil(var2), var3);
      ensureDemonPactEffect(var0, MobEffects.DARKNESS, 0);
   }

   private static void ensureDemonPactTimedEffect(ServerPlayer var0, Holder<MobEffect> var1, int var2, long var3, long var4) {
      if (var3 <= var4) {
         return;
      }

      int var5 = (int)Math.max(1L, (var3 - var4 + 49L) / 50L);
      MobEffectInstance var6 = var0.getEffect(var1);
      if (var6 == null || var6.getAmplifier() < var2 || !var6.isInfiniteDuration() && var6.getDuration() < var5 - 5) {
         var0.addEffect(new MobEffectInstance(var1, var5, var2, false, true, true));
      }
   }

   // 每 tick 维持恶魔契约的永久效果，防止喝牛奶或其它移除效果绕过限制
   public static void tickDemonPact(ServerPlayer var0) {
      if (!hasHex(var0, "demon_pact")) {
         return;
      }

      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      HexGameData var2 = HexGameData.get(var1);
      int var3 = var2.demonPactParts(var0.getUUID());
      if (var3 == 0) {
         return;
      }

      if ((var3 & HexDemonPactStatePayload.PART_LEGS) != 0) {
         ensureDemonPactEffect(var0, MobEffects.SLOWNESS, 2);
      }

      if ((var3 & HexDemonPactStatePayload.PART_HANDS) != 0) {
         ensureDemonPactEffect(var0, MobEffects.MINING_FATIGUE, 0);
      }

      if ((var3 & HexDemonPactStatePayload.PART_EYE) != 0) {
         ensureDemonPactEye(var0, var2);
      }
   }

   private static void unlockRandomDemonPactTask(ServerPlayer var0, MinecraftServer var1) {
      Bingo var2 = Bingo.get(var1.overworld());
      Team var3 = var2.getTeam(var0);
      int var4 = var2.tasks().size();
      if (var3 != null && var4 > 0) {
         ArrayList<Integer> var5 = new ArrayList<>();

         for (int var6 = 0; var6 < var4; var6++) {
            if (!var3.completed(var6)
               && !var3.locked(var6)
               && !isSealed(var1, var6)
               && var2.task(var6).getType() != TaskTypeEmpty.INSTANCE) {
               var5.add(var6);
            }
         }

         if (!var5.isEmpty()) {
            int var7 = var5.get(ThreadLocalRandom.current().nextInt(var5.size()));
            completeTask(var1, var2, var3, var7);
            var0.sendSystemMessage(
               Component.translatable("hexbingo.msg.demon_pact_task", new Object[]{var2.task(var7).contentName(var1)}).withStyle(ChatFormatting.GOLD)
            );
            return;
         }
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.demon_pact_none").withStyle(ChatFormatting.GRAY));
   }

   private static void applyDemonPactAttribute(ServerPlayer var0, String var1, int var2) {
      AttributeInstance var3 = var0.getAttribute(Attributes.MAX_HEALTH);
      if (var3 != null) {
         Identifier var4 = modifierId(var1, var2);
         double var5 = 0.0;

         for (AttributeModifier var6 : var3.getModifiers()) {
            if (var6.id().equals(var4)) {
               var5 = var6.amount();
               break;
            }
         }

         // 现有总值去掉本修饰符 = 不含恶魔契约的上限；扣减后至少保留 2 点，
         // 避免与蝙蝠形态等减上限效果叠加成负值导致直接死亡
         double var7 = var3.getValue() - var5;
         double var8 = Math.max(0.0, Math.min(10.0, var7 - 2.0));
         var3.addOrUpdateTransientModifier(new AttributeModifier(var4, -var8, Operation.ADD_VALUE));
      }
   }

   private static ItemStack randomlyEnchantedArmor(ServerPlayer var0, Item var1) {
      ItemStack var2 = new ItemStack(var1);
      Registry<Enchantment> var3 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      ArrayList<Holder<Enchantment>> var4 = new ArrayList<>();

      for (Holder<Enchantment> var6 : var3.listElements().toList()) {
         if (var6.value().canEnchant(var2)) {
            var4.add(var6);
         }
      }

      Collections.shuffle(var4, ThreadLocalRandom.current());
      ArrayList<Holder<Enchantment>> var15 = new ArrayList<>();

      for (Holder<Enchantment> var7 : var4) {
         boolean var8 = true;

         for (Holder<Enchantment> var10 : var15) {
            if (!Enchantment.areCompatible(var10, var7)) {
               var8 = false;
               break;
            }
         }

         if (var8) {
            var15.add(var7);
         }

         if (var15.size() >= 2) {
            break;
         }
      }

      ItemEnchantments.Mutable var16 = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);

      for (Holder<Enchantment> var18 : var15) {
         var16.set(var18, 1 + ThreadLocalRandom.current().nextInt(Math.max(1, Math.min(3, var18.value().getMaxLevel()))));
      }

      EnchantmentHelper.setEnchantments(var2, var16.toImmutable());
      return var2;
   }

   public static boolean isDemonPact(ServerPlayer var0) {
      return hasHex(var0, "demon_pact");
   }

   // 心已献祭：允许受到伤害并扣血
   public static boolean hasDemonPactHeart(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      return var1 != null
         && hasHex(var0, "demon_pact")
         && (HexGameData.get(var1).demonPactParts(var0.getUUID()) & HexDemonPactStatePayload.PART_HEART) != 0;
   }

   // 腿已献祭：不能跳跃（与 JUMP_STRENGTH 归零双保险，避免跳跃提升等效果绕过）
   public static boolean hasDemonPactLegs(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      return var1 != null
         && hasHex(var0, "demon_pact")
         && (HexGameData.get(var1).demonPactParts(var0.getUUID()) & HexDemonPactStatePayload.PART_LEGS) != 0;
   }

   // 终极刷新：记录一次可用的刷新次数，并给 2 个原版战利品箱
   private static void grantUltimateRefresh(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         HexGameData.get(var1).addRefreshCharge(var0.getUUID());
      }

      for (int var2 = 0; var2 < 2; var2++) {
         spawnVanillaLootChest(var0);
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.ultimate_refresh").withStyle(ChatFormatting.GOLD));
   }

   private static void spawnVanillaLootChest(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         ThreadLocalRandom var2 = ThreadLocalRandom.current();
         BlockPos var3 = var0.blockPosition();

         for (int var4 = 0; var4 < 16; var4++) {
            BlockPos var5 = var3.offset(var2.nextInt(5) - 2, var2.nextInt(3), var2.nextInt(5) - 2);
            // 不要生成在玩家脚下所在的格子，否则箱子会把玩家卡在身上
            if (!var5.equals(var3) && canPlaceChest(var1, var5)) {
               var1.setBlockAndUpdate(var5, Blocks.CHEST.defaultBlockState());
               if (var1.getBlockEntity(var5) instanceof ChestBlockEntity var6) {
                  var6.setLootTable(randomVanillaLootTable(var2));
                  var6.setLootTableSeed(var2.nextLong());
                  var6.setChanged();
                  return;
               }
            }
         }
      }
   }

   // 工具箱：随机发工作台/熔炉/铁砧/砂轮/切石机
   private static void giveToolbox(ServerPlayer var0) {
      Item[] var1 = new Item[]{Items.CRAFTING_TABLE, Items.FURNACE, Items.ANVIL, Items.GRINDSTONE, Items.STONECUTTER};
      Item var2 = var1[ThreadLocalRandom.current().nextInt(var1.length)];
      var0.addItem(new ItemStack(var2));
      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.toolbox", new Object[]{Component.translatable(var2.getDescriptionId())})
            .withStyle(ChatFormatting.GOLD)
      );
   }

   // DJ：获得音符盒×1 与随机唱片×3（唱片从 CREEPER_DROP_MUSIC_DISCS 标签动态取，避免版本差异）
   private static final List<Item> MUSIC_DISCS = BuiltInRegistries.ITEM.stream()
      .filter(var0 -> new ItemStack(var0).is(ItemTags.CREEPER_DROP_MUSIC_DISCS))
      .toList();

   private static void giveDj(ServerPlayer var0) {
      var0.addItem(new ItemStack(Items.NOTE_BLOCK));
      if (!MUSIC_DISCS.isEmpty()) {
         int var1 = ThreadLocalRandom.current().nextInt(MUSIC_DISCS.size());
         for (int var2 = 0; var2 < 3; var2++) {
            var0.addItem(new ItemStack(MUSIC_DISCS.get((var1 + var2) % MUSIC_DISCS.size())));
         }
      }
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.dj").withStyle(ChatFormatting.GOLD));
   }

   // Spider Man：与原版蜘蛛一致的爬墙判定——身体贴到任何墙（horizontalCollision）即吸附，
   // 按住前进向上爬，松开前进贴在墙上不下落，潜行可取消
   public static void tickSpiderMan(ServerPlayer var0) {
      if (!hasHex(var0, "spider_man")
         || SPIDER_CLIMB_OFF.contains(var0.getUUID())
         || var0.isSpectator()
         || var0.getAbilities().flying
         || var0.isFallFlying()
         || var0.isInWater()
         || var0.isInLava()
         || var0.onClimbable()
         || var0.isPassenger()) {
         return;
      }

      if (!var0.horizontalCollision) {
         return;
      }

      Input var2 = var0.getLastClientInput();
      // 潜行时不吸附，允许正常下坠脱离墙面（否则会被 y=0 卡在半空）
      if (var2 != null && var2.shift()) {
         return;
      }

      Vec3 var3 = var0.getDeltaMovement();
      if (var2 != null && var2.forward()) {
         var0.setDeltaMovement(var3.x, Math.max(var3.y, 0.2), var3.z);
         var0.syncVelocity = true;
      } else if (var3.y < 0.0) {
         var0.setDeltaMovement(var3.x, 0.0, var3.z);
         var0.syncVelocity = true;
      }

      var0.resetFallDistance();
   }

   public static void toggleSpiderClimb(ServerPlayer var0) {
      if (!hasHex(var0, "spider_man")) {
         return;
      }

      boolean var1;
      if (SPIDER_CLIMB_OFF.contains(var0.getUUID())) {
         SPIDER_CLIMB_OFF.remove(var0.getUUID());
         var1 = true;
      } else {
         SPIDER_CLIMB_OFF.add(var0.getUUID());
         var1 = false;
      }

      var0.sendOverlayMessage(Component.translatable(var1 ? "hexbingo.msg.spider_climb_on" : "hexbingo.msg.spider_climb_off"));
   }

   // 吸铁石：每 tick 把 16 格内掉落物拉向玩家（T 键开关）
   public static void tickMagnet(ServerPlayer var0) {
      if (hasHex(var0, "magnet") && !MAGNET_OFF.contains(var0.getUUID()) && var0.level() instanceof ServerLevel var1) {
         for (ItemEntity var3 : var1.getEntitiesOfClass(ItemEntity.class, var0.getBoundingBox().inflate(16.0))) {
            if (!var3.isRemoved()) {
               Vec3 var4 = var0.position().add(0.0, 0.8, 0.0).subtract(var3.position());
               double var5 = var4.length();
               if (var5 < 1.2) {
                  var3.setNoPickUpDelay();
               } else {
                  var3.setDeltaMovement(var4.normalize().scale(Math.min(0.35, 0.1 + var5 * 0.015)));
                  var3.syncVelocity = true;
                  var3.setNoPickUpDelay();
               }
            }
         }
      }
   }

   public static void toggleMagnet(ServerPlayer var0) {
      if (!hasHex(var0, "magnet")) {
         return;
      }

      boolean var1;
      if (MAGNET_OFF.contains(var0.getUUID())) {
         MAGNET_OFF.remove(var0.getUUID());
         var1 = true;
      } else {
         MAGNET_OFF.add(var0.getUUID());
         var1 = false;
      }

      var0.sendOverlayMessage(Component.translatable(var1 ? "hexbingo.msg.magnet_on" : "hexbingo.msg.magnet_off"));
   }

   // ============ 踏剑飞行 ============
   // 消耗剑的耐久获得创造式飞行（R 键开关）：
   // 消耗顺序：主手→副手→自己物品栏→团队背包，始终优先消耗档位最低的剑（保好剑）；
   // 剑耐久按"满耐久飞行时长"匀速消耗，剑碎自动换下一把；没有剑时停止飞行并给 5 秒缓降。
   // 水平速度上限与鞘翅最大水平速度一致（1.8 格/tick），木剑最慢，随剑档位渐变提升。

   // 剑档位：满耐久可飞秒数
   private static float swordFlySeconds(Item var0) {
      if (var0 == Items.WOODEN_SWORD) {
         return 10.0F;
      } else if (var0 == Items.GOLDEN_SWORD) {
         return 15.0F;
      } else if (var0 == Items.STONE_SWORD) {
         return 20.0F;
      } else if (var0 == Items.IRON_SWORD) {
         return 30.0F;
      } else if (var0 == Items.DIAMOND_SWORD) {
         return 45.0F;
      } else {
         return var0 == Items.NETHERITE_SWORD ? 60.0F : 20.0F;
      }
   }

   // 剑档位：水平速度上限（格/tick），下界合金剑与鞘翅最高速度一致
   private static float swordFlyCap(Item var0) {
      if (var0 == Items.WOODEN_SWORD) {
         return 0.4F;
      } else if (var0 == Items.GOLDEN_SWORD) {
         return 0.6F;
      } else if (var0 == Items.STONE_SWORD) {
         return 0.8F;
      } else if (var0 == Items.IRON_SWORD) {
         return 1.1F;
      } else if (var0 == Items.DIAMOND_SWORD) {
         return 1.45F;
      } else {
         return var0 == Items.NETHERITE_SWORD ? 1.8F : 0.8F;
      }
   }

   // 剑档位排序：木 0 < 金 1 < 石 2 < 铁 3 < 钻 4 < 下界合金 5，未知剑按石剑算
   private static int swordFlyTier(Item var0) {
      if (var0 == Items.WOODEN_SWORD) {
         return 0;
      } else if (var0 == Items.GOLDEN_SWORD) {
         return 1;
      } else if (var0 == Items.STONE_SWORD) {
         return 2;
      } else if (var0 == Items.IRON_SWORD) {
         return 3;
      } else if (var0 == Items.DIAMOND_SWORD) {
         return 4;
      } else {
         return var0 == Items.NETHERITE_SWORD ? 5 : 2;
      }
   }

   private static boolean swordFlyCandidate(ItemStack var0) {
      return !var0.isEmpty() && var0.isDamageableItem() && var0.is(ItemTags.SWORDS);
   }

   // 当前消耗的剑（每一 tick 重新挑选）
   private static final class SwordFlyPick {
      ItemStack stack = ItemStack.EMPTY;
      Item item = Items.AIR;
      Runnable onBreak = () -> {};
      float cap = 0.4F;
      double rate = 0.0;
   }

   private static HexEffects.SwordFlyPick pickSwordFlySword(ServerPlayer var0, Team var1) {
      HexEffects.SwordFlyPick var2 = new HexEffects.SwordFlyPick();
      int var3 = Integer.MAX_VALUE;
      ItemStack var4 = var0.getMainHandItem();
      if (swordFlyCandidate(var4)) {
         var3 = swordFlyTier(var4.getItem());
         var2.stack = var4;
         var2.item = var4.getItem();
         var2.onBreak = () -> var0.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      }

      ItemStack var5 = var0.getOffhandItem();
      if (swordFlyCandidate(var5) && swordFlyTier(var5.getItem()) < var3) {
         var3 = swordFlyTier(var5.getItem());
         var2.stack = var5;
         var2.item = var5.getItem();
         var2.onBreak = () -> var0.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
      }

      // 自己物品栏（36 格）
      NonNullList<ItemStack> var10 = var0.getInventory().getNonEquipmentItems();
      for (int var11 = 0; var11 < var10.size(); var11++) {
         ItemStack var12 = var10.get(var11);
         if (swordFlyCandidate(var12) && swordFlyTier(var12.getItem()) < var3) {
            var3 = swordFlyTier(var12.getItem());
            var2.stack = var12;
            var2.item = var12.getItem();
            int var13 = var11;
            var2.onBreak = () -> var0.getInventory().setItem(var13, ItemStack.EMPTY);
         }
      }

      if (var1 != null) {
         TeamBackpack var6 = var1.getBackPack();
         for (int var7 = 0; var7 < var6.getSlots(); var7++) {
            ItemStack var8 = var6.getStackInSlot(var7);
            if (swordFlyCandidate(var8) && swordFlyTier(var8.getItem()) < var3) {
               var3 = swordFlyTier(var8.getItem());
               var2.stack = var8;
               var2.item = var8.getItem();
               int var9 = var7;
               var2.onBreak = () -> {
                  var6.setStackInSlot(var9, ItemStack.EMPTY);
                  var1.setDirty();
               };
            }
         }
      }

      if (!var2.stack.isEmpty()) {
         var2.cap = swordFlyCap(var2.item);
         // 每 tick 消耗的耐久点数 = 满耐久 ÷（可飞秒数 × 20）；在原有 +15% 基础上再提高 5%
         var2.rate = (double)var2.stack.getMaxDamage() / (double)(swordFlySeconds(var2.item) * 20.0F) * 1.2075;
      }

      return var2;
   }

   public static void toggleSwordFly(ServerPlayer var0) {
      if (!hasHex(var0, "sword_fly")) {
         return;
      }

      if (SWORD_FLY_ON.contains(var0.getUUID())) {
         endSwordFly(var0, true);
         var0.sendOverlayMessage(Component.translatable("hexbingo.msg.sword_fly_off"));
      } else {
         SWORD_FLY_ON.add(var0.getUUID());
         if (!SWORD_FLY_SAVED_SPEED.containsKey(var0.getUUID())) {
            SWORD_FLY_SAVED_SPEED.put(var0.getUUID(), var0.getAbilities().getFlyingSpeed());
         }
         var0.sendOverlayMessage(Component.translatable("hexbingo.msg.sword_fly_on"));
      }
   }

   public static void tickSwordFly(ServerPlayer var0) {
      UUID var2 = var0.getUUID();
      if (!hasHex(var0, "sword_fly")) {
         if (SWORD_FLY_ON.contains(var2)) {
            endSwordFly(var0, true);
         }
         return;
      }

      if (!SWORD_FLY_ON.contains(var2)) {
         return;
      }

      if (var0.isSpectator()) {
         endSwordFly(var0, true);
         return;
      }

      Team var3 = Bingo.get(var0.level()).getTeam(var0);
      HexEffects.SwordFlyPick var4 = pickSwordFlySword(var0, var3);
      if (var4.stack.isEmpty()) {
         var0.sendOverlayMessage(Component.translatable("hexbingo.msg.sword_fly_no_sword"));
         endSwordFly(var0, true);
         return;
      }

      // 开启创造式飞行
      Abilities var5 = var0.getAbilities();
      if (!var5.mayfly) {
         if (!SWORD_FLY_SAVED_SPEED.containsKey(var2)) {
            SWORD_FLY_SAVED_SPEED.put(var2, var5.getFlyingSpeed());
         }
         var5.mayfly = true;
         var5.flying = true;
         var0.onUpdateAbilities();
      }

      // 飞行速度随当前剑档位调整：flyingSpeed ≈ 速度上限 ÷ 10.1（每 tick 0.91 摩擦的稳态）
      float var6 = var4.cap * 0.0989F;
      if (Math.abs(var5.getFlyingSpeed() - var6) > 1.0E-4F) {
         var5.setFlyingSpeed(var6);
         var0.onUpdateAbilities();
      }

      // 只在真正处于飞行状态时消耗耐久（普通跳跃、坠落、游泳都不扣）
      if (var5.flying && !var0.onGround()) {
         double var7 = SWORD_FLY_CONSUME.getOrDefault(var2, 0.0) + var4.rate;
         int var9 = (int)var7;
         if (var9 > 0) {
            SWORD_FLY_CONSUME.put(var2, var7 - (double)var9);
            var4.stack.setDamageValue(Math.min(var4.stack.getMaxDamage(), var4.stack.getDamageValue() + var9));
            if (var4.stack.getDamageValue() >= var4.stack.getMaxDamage()) {
               // 剑碎：清空对应槽位，下一 tick 自动换下一把
               var4.onBreak.run();
               var0.level().playSound(
                  null, var0.getX(), var0.getY(), var0.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F + var0.getRandom().nextFloat() * 0.4F
               );
            }
         } else {
            SWORD_FLY_CONSUME.put(var2, var7);
         }
      }

      // 水平速度钳制在鞘翅上限内（防止冲刺把飞行速度翻倍）
      Vec3 var10 = var0.getDeltaMovement();
      double var11 = var10.horizontalDistance();
      if (var11 > (double)var4.cap) {
         double var12 = (double)var4.cap / var11;
         var0.setDeltaMovement(var10.x * var12, var10.y, var10.z * var12);
      }

      // 脚下展示正在消耗的剑
      ensureSwordFlyDisplay(var0, var4.item);
   }

   private static void endSwordFly(ServerPlayer var0, boolean var1) {
      UUID var2 = var0.getUUID();
      discardSwordFlyDisplay(var2);
      SWORD_FLY_CONSUME.remove(var2);
      if (!SWORD_FLY_ON.remove(var2)) {
         return;
      }

      Float var3 = SWORD_FLY_SAVED_SPEED.remove(var2);
      if (var3 != null) {
         var0.getAbilities().setFlyingSpeed(var3);
      }

      // 蝙蝠形态仍生效时保留 mayfly，避免关闭踏剑飞行把蝙蝠形态的飞行一起关掉
      if (!BAT_UNTIL.containsKey(var2) && !var0.isCreative() && !var0.isSpectator()) {
         var0.getAbilities().mayfly = false;
         var0.getAbilities().flying = false;
      }

      var0.onUpdateAbilities();
      if (var1) {
         // 结束给 5 秒缓降，避免从飞行状态直接摔死
         var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false, true));
      }
   }

   private static void discardSwordFlyDisplay(UUID var0) {
      Display.ItemDisplay var1 = SWORD_FLY_DISPLAYS.remove(var0);
      if (var1 != null && !var1.isRemoved()) {
         var1.discard();
      }

      SWORD_FLY_DISPLAY_ITEM.remove(var0);
   }

   // 脚下生成正在消耗的剑的展示实体并跟随玩家
   private static void ensureSwordFlyDisplay(ServerPlayer var0, Item var1) {
      UUID var2 = var0.getUUID();
      Display.ItemDisplay var3 = SWORD_FLY_DISPLAYS.get(var2);
      Item var4 = SWORD_FLY_DISPLAY_ITEM.get(var2);
      if (var3 != null && (var3.isRemoved() || var4 != var1 || var3.level() != var0.level())) {
         var3.discard();
         var3 = null;
      }

      if (var3 == null && var0.level() instanceof ServerLevel var5) {
         Display.ItemDisplay var6 = EntityTypes.ITEM_DISPLAY.create(var5, EntitySpawnReason.MOB_SUMMONED);
         if (var6 != null) {
            var6.setPos(var0.getX(), var0.getY() + 0.08, var0.getZ());
            var6.setNoGravity(true);
            var6.setPermanentlyInvulnerable(true);
            var6.setSilent(true);
            // 剑要横躺在脚下：Display 的 FIXED 朝向取实体 yaw/pitch，俯仰 90° 让剑身放平并指向玩家正面
            var6.setXRot(90.0F);
            var6.setYRot(var0.getYRot());
            var6.getSlot(0).set(new ItemStack(var1));
            var5.addFreshEntity(var6);
            SWORD_FLY_DISPLAYS.put(var2, var6);
            SWORD_FLY_DISPLAY_ITEM.put(var2, var1);
            var3 = var6;
         }
      }

      if (var3 != null && !var3.isRemoved() && var3.level() == var0.level()) {
         var3.teleportTo(var0.getX(), var0.getY() + 0.08, var0.getZ());
         var3.setYRot(var0.getYRot());
      }
   }

   // 3面骰：每 5 分钟投 d6，按点数给速度/缓慢/禁锢；先播放掷骰动画，动画结束后才结算
   public static void tickDice(ServerPlayer var0) {
      UUID var1 = var0.getUUID();

      // 动画播放中：倒计时结束后再结算
      HexEffects.DicePending var9 = DICE_PENDING.get(var1);
      if (var9 != null) {
         if (--var9.ticksLeft > 0) {
            return;
         }

         DICE_PENDING.remove(var1);
         if (var9.destiny) {
            destinyDiceApply(var0, var9.outcome);
         } else {
            applyDiceOutcome(var0, var9.outcome);
         }

         return;
      }

      if (!hasHex(var0, "dice_roll")) {
         DICE_NEXT.remove(var1);
         return;
      }

      long var2 = System.currentTimeMillis();
      Long var4 = DICE_NEXT.get(var1);
      if (var4 == null) {
         DICE_NEXT.put(var1, var2 + DICE_INTERVAL_MS);
         return;
      }

      if (var2 < var4) {
         return;
      }

      // 用当前时间重排下一次骰子，避免暂停/离线过久后连续补投
      DICE_NEXT.put(var1, var2 + DICE_INTERVAL_MS);
      int var5 = ThreadLocalRandom.current().nextInt(1, 7);
      DICE_PENDING.put(var1, new HexEffects.DicePending(var5, false, 60));
      PacketDistributor.sendToPlayer(var0, new HexDiceRollPayload(60), new CustomPacketPayload[0]);
   }

   private static void applyDiceOutcome(ServerPlayer var0, int var5) {
      if (var5 > 3) {
         var0.addEffect(new MobEffectInstance(MobEffects.SPEED, 4800, 1, false, true, true));
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.dice_speed", new Object[]{Component.literal(Integer.toString(var5))})
               .withStyle(ChatFormatting.AQUA)
         );
      } else if (var5 < 3) {
         var0.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 4800, 0, false, true, true));
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.dice_slow", new Object[]{Component.literal(Integer.toString(var5))})
               .withStyle(ChatFormatting.GRAY)
         );
      } else {
         var0.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 120, 255, false, true, true));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.dice_lock").withStyle(ChatFormatting.RED));
      }
   }

   // 路易十六：首次击杀掉对应头颅
   private static void louisXviDrop(ServerPlayer var0, LivingDropsEvent var1, ServerLevel var2) {
      LOUIS_PENDING.remove(var0.getUUID());
      Item var3 = headFor(var1.getEntity().getType());
      if (var3 == null) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.louis_xvi_none").withStyle(ChatFormatting.GRAY));
      } else {
         Entity var4 = var1.getEntity();
         var1.getDrops().add(new ItemEntity(var2, var4.getX(), var4.getY() + 0.5, var4.getZ(), new ItemStack(var3)));
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.louis_xvi", new Object[]{var4.getDisplayName()}).withStyle(ChatFormatting.GOLD)
         );
      }
   }

   // 生物类型 → 头颅物品映射
   private static Item headFor(EntityType<?> var0) {
      if (var0 == EntityTypes.ZOMBIE) {
         return Items.ZOMBIE_HEAD;
      } else if (var0 == EntityTypes.HUSK) {
         return Items.ZOMBIE_HEAD;
      } else if (var0 == EntityTypes.SKELETON) {
         return Items.SKELETON_SKULL;
      } else if (var0 == EntityTypes.STRAY) {
         return Items.SKELETON_SKULL;
      } else if (var0 == EntityTypes.WITHER_SKELETON) {
         return Items.WITHER_SKELETON_SKULL;
      } else if (var0 == EntityTypes.CREEPER) {
         return Items.CREEPER_HEAD;
      } else if (var0 == EntityTypes.ENDER_DRAGON) {
         return Items.DRAGON_HEAD;
      } else if (var0 == EntityTypes.PIGLIN) {
         return Items.PIGLIN_HEAD;
      } else {
         return var0 == EntityTypes.PLAYER ? Items.PLAYER_HEAD : null;
      }
   }

   private static final String[] VANILLA_LOOT_TABLES = new String[]{
      "chests/simple_dungeon",
      "chests/abandoned_mineshaft",
      "chests/desert_pyramid",
      "chests/jungle_temple",
      "chests/nether_bridge",
      "chests/stronghold_corridor",
      "chests/stronghold_crossing",
      "chests/stronghold_library",
      "chests/village/village_armorer",
      "chests/village/village_toolsmith",
      "chests/village/village_weaponsmith",
      "chests/end_city_treasure",
      "chests/bastion_treasure",
      "chests/ancient_city",
      "chests/pillager_outpost",
      "chests/shipwreck_supply",
      "chests/buried_treasure",
      "chests/woodland_mansion"
   };

   private static ResourceKey<LootTable> randomVanillaLootTable(ThreadLocalRandom var0) {
      return ResourceKey.create(
         Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("minecraft", VANILLA_LOOT_TABLES[var0.nextInt(VANILLA_LOOT_TABLES.length)])
      );
   }

   // 快递到了：头顶空投 5-9 个装有随机原版战利品箱的箱子
   private static void airdrop(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         ThreadLocalRandom var3 = ThreadLocalRandom.current();
         int var7 = 5 + var3.nextInt(5);
         int var8 = 0;

         for (int var9 = 0; var9 < var7; var9++) {
            BlockPos var5 = null;

            // 优先落在头顶周围 7×7、上方 4-9 格的空气处，避免覆盖已有方块
            for (int var10 = 0; var10 < 8; var10++) {
               BlockPos var11 = var0.blockPosition().offset(var3.nextInt(7) - 3, 4 + var3.nextInt(6), var3.nextInt(7) - 3);
               if (var1.getBlockState(var11).isAir()) {
                  var5 = var11;
                  break;
               }
            }

            if (var5 == null) {
               var5 = var0.blockPosition().above(4 + var9);
            }

            var1.setBlockAndUpdate(var5, Blocks.CHEST.defaultBlockState());
            if (var1.getBlockEntity(var5) instanceof ChestBlockEntity var6) {
               var6.setLootTable(randomVanillaLootTable(var3));
               var6.setLootTableSeed(var3.nextLong());
               var6.setChanged();
            }

            var8++;
         }

         var0.sendSystemMessage(Component.translatable("hexbingo.msg.airdrop", var8).withStyle(ChatFormatting.GOLD));
      }
   }

   // 海神：附魔三叉戟（忠诚/引雷/经验修补）。不带激流，保证陆地可正常掷出
   private static void giveSeaGod(ServerPlayer var0) {
      Registry<Enchantment> var1 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      ItemStack var2 = questItem(Items.TRIDENT, "海神", "hexbingo.item.sea_god.lore");
      var2.enchant(var1.wrapAsHolder((Enchantment)var1.getValueOrThrow(Enchantments.LOYALTY)), 3);
      var2.enchant(var1.wrapAsHolder((Enchantment)var1.getValueOrThrow(Enchantments.CHANNELING)), 1);
      var2.enchant(var1.wrapAsHolder((Enchantment)var1.getValueOrThrow(Enchantments.MENDING)), 1);
      var0.addItem(var2);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.sea_god").withStyle(ChatFormatting.AQUA));
   }

   // 图腾批发：3 个不死图腾
   private static void giveTotems(ServerPlayer var0) {
      for (int var1 = 0; var1 < 3; var1++) {
         var0.addItem(new ItemStack(Items.TOTEM_OF_UNDYING));
      }

      var0.sendSystemMessage(Component.translatable("hexbingo.msg.totem_bulk").withStyle(ChatFormatting.GOLD));
   }

   // 图腾批发：手持不死图腾时解除无敌，允许受到伤害/触发图腾（完成不死图腾成就）
   public static boolean isHoldingTotemBulk(ServerPlayer var0) {
      return hasHex(var0, "totem_bulk") && (var0.getMainHandItem().is(Items.TOTEM_OF_UNDYING) || var0.getOffhandItem().is(Items.TOTEM_OF_UNDYING));
   }

   // ===== 26.2-1.35.0 新增海克斯 =====

   private static final Set<Item> VALUABLE_ITEMS = Set.of(
      Items.DIAMOND,
      Items.DIAMOND_BLOCK,
      Items.EMERALD,
      Items.EMERALD_BLOCK,
      Items.NETHERITE_INGOT,
      Items.NETHERITE_SCRAP,
      Items.NETHERITE_BLOCK,
      Items.ANCIENT_DEBRIS,
      Items.ENCHANTED_GOLDEN_APPLE,
      Items.GOLDEN_APPLE,
      Items.TOTEM_OF_UNDYING,
      Items.ELYTRA,
      Items.TRIDENT,
      Items.NETHER_STAR,
      Items.DRAGON_EGG,
      Items.HEART_OF_THE_SEA
   );

   // 陨石：以施放玩家为中心生成 5-10 颗大小不一的紫水晶陨石
   private static void castMeteor(ServerPlayer var0, HexEffect var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null && var0.level() instanceof ServerLevel var3) {
         List<ServerPlayer> var4 = var2.getPlayerList().getPlayers();
         // 以施放玩家的位置为中心（最远不超过 500 格），而不是全服平均位置
         double var5 = var0.getX();
         double var7 = var0.getZ();
         int var10 = Math.max(1, var1.min > 0 ? var1.min : 5);
         int var11 = Math.max(var10, var1.max > 0 ? var1.max : 10);
         ThreadLocalRandom var12 = ThreadLocalRandom.current();
         int var13 = var10 + var12.nextInt(var11 - var10 + 1);
         ItemStack var14 = MapItem.create(var3, Mth.floor(var5), Mth.floor(var7), (byte)1, true, true);
         var14.set(DataComponents.CUSTOM_NAME, Component.translatable("hexbingo.item.meteor_map"));

         for (int var15 = 0; var15 < var13; var15++) {
            double var16 = var12.nextDouble() * Math.PI * 2.0;
            double var18 = 24.0 + var12.nextDouble() * 64.0;
            int var20 = Mth.floor(var5 + Math.cos(var16) * var18);
            int var21 = Mth.floor(var7 + Math.sin(var16) * var18);
            int var22 = meteorSurfaceY(var3, var20, var21);
            int var23 = 2 + var12.nextInt(4);
            METEORS.add(new HexEffects.MeteorState(var3, var20 + 0.5, var22 + 72.0, var21 + 0.5, var22, var23, var0.getUUID()));
            MapItemSavedData.addTargetDecoration(var14, new BlockPos(var20, var22, var21), "meteor" + var15, MapDecorationTypes.RED_X);
         }

         var0.addItem(var14);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.meteor", var13).withStyle(ChatFormatting.DARK_PURPLE));
         meteorQuake(var0, var4);
      }
   }

   // 目标点的地表高度：先前未加载的区块上 getHeight 会返回世界最低点，导致陨石砸进基岩层
   private static int meteorSurfaceY(ServerLevel var0, int var1, int var2) {
      var0.getChunk(var1 >> 4, var2 >> 4);
      int var3 = var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1, var2);
      if (var3 > var0.getMinY() + 1) {
         return var3;
      }

      for (int var4 = var0.getMaxY() - 1; var4 > var0.getMinY(); var4--) {
         if (!var0.getBlockState(new BlockPos(var1, var4, var2)).isAir()) {
            return var4 + 1;
         }
      }

      return var3;
   }

   private static void meteorQuake(ServerPlayer var0, List<ServerPlayer> var1) {
      Team var2 = team(var0);

      for (ServerPlayer var3 : var1) {
         if (!var3.isSpectator() && var3 != var0 && (var2 == null || !var2.hasPlayer(var3))) {
            var3.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 2, false, true, true));
            quakeBreak(var3);
            if (var3.level() instanceof ServerLevel var4) {
               var4.sendParticles(ParticleTypes.EXPLOSION, var3.getX(), var3.getY(), var3.getZ(), 8, 3.0, 1.0, 3.0, 0.0);
               var4.playSound(null, var3.getX(), var3.getY(), var3.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.6F, 0.6F);
               var3.sendSystemMessage(Component.translatable("hexbingo.msg.meteor_quake").withStyle(ChatFormatting.DARK_PURPLE));
            }
         }
      }
   }

   private static void quakeBreak(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         BlockPos var2 = var0.blockPosition();
         List<BlockPos> var3 = new ArrayList<>();

         for (int var4 = -5; var4 < 5; var4++) {
            for (int var5 = -5; var5 < 5; var5++) {
               for (int var6 = 0; var6 >= -2; var6--) {
                  BlockPos var7 = var2.offset(var4, var6, var5);
                  BlockState var8 = var1.getBlockState(var7);
                  if (!var8.isAir() && var8.getDestroySpeed(var1, var7) >= 0.0F) {
                     var3.add(var7);
                  }
               }
            }
         }

         if (!var3.isEmpty()) {
            // 打乱顺序后逐 tick 崩塌，模拟真实地震
            Collections.shuffle(var3, ThreadLocalRandom.current());
            QUAKES.add(new HexEffects.QuakeState(var1, var3));
         }
      }
   }

   public static void tickQuakes(MinecraftServer var0) {
      if (!QUAKES.isEmpty()) {
         Iterator<HexEffects.QuakeState> var1 = QUAKES.iterator();

         while (var1.hasNext()) {
            HexEffects.QuakeState var2 = var1.next();
            if (var2.index >= var2.blocks.size()) {
               var1.remove();
               continue;
            }

            BlockPos var3 = var2.blocks.get(var2.index++);
            BlockState var4 = var2.level.getBlockState(var3);
            if (!var4.isAir() && var4.getDestroySpeed(var2.level, var3) >= 0.0F) {
               var2.level.setBlockAndUpdate(var3, Blocks.AIR.defaultBlockState());
               if (var2.index % 8 == 0) {
                  var2.level.sendParticles(
                     ParticleTypes.POOF, var3.getX() + 0.5, var3.getY() + 0.5, var3.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0.0
                  );
                  SoundEvents.GRAVEL.breakSound().ifPresent(var5 -> var2.level.playSound(
                     null, var3.getX(), var3.getY(), var3.getZ(), var5, SoundSource.BLOCKS, 0.5F, 0.6F
                  ));
               }
            }
         }
      }
   }

   public static void tickMeteors(MinecraftServer var0) {
      if (!METEORS.isEmpty()) {
         Iterator<HexEffects.MeteorState> var1 = METEORS.iterator();

         while (var1.hasNext()) {
            HexEffects.MeteorState var2 = var1.next();
            var2.y -= 4.5;
            if (var2.y > var2.targetY + 1.0) {
               var2.level.sendParticles(ParticleTypes.FLAME, var2.x, var2.y, var2.z, 6, 0.5, 0.8, 0.5, 0.02);
               var2.level.sendParticles(ParticleTypes.LARGE_SMOKE, var2.x, var2.y + 1.5, var2.z, 4, 0.5, 1.0, 0.5, 0.01);
            } else {
               var1.remove();
               meteorImpact(var0, var2);
            }
         }
      }
   }

   private static void meteorImpact(MinecraftServer var0, HexEffects.MeteorState var1) {
      ServerLevel var2 = var1.level;
      ThreadLocalRandom var3 = ThreadLocalRandom.current();
      int var4 = var1.radius;
      BlockPos var5 = BlockPos.containing(var1.x, var1.targetY, var1.z);

      for (int var6 = -var4; var6 <= var4; var6++) {
         for (int var7 = -var4; var7 <= var4; var7++) {
            for (int var8 = -var4; var8 <= 1; var8++) {
               if (var6 * var6 + var8 * var8 + var7 * var7 <= var4 * var4) {
                  BlockPos var9 = var5.offset(var6, var8, var7);
                  BlockState var10 = var2.getBlockState(var9);
                  if (!var10.isAir() && var10.getDestroySpeed(var2, var9) >= 0.0F) {
                     var2.setBlockAndUpdate(var9, Blocks.AIR.defaultBlockState());
                  }
               }
            }
         }
      }

      var2.setBlockAndUpdate(var5, Blocks.AMETHYST_BLOCK.defaultBlockState());
      var2.setBlockAndUpdate(var5.above(), Blocks.AMETHYST_BLOCK.defaultBlockState());
      var2.setBlockAndUpdate(var5.above(2), Blocks.BUDDING_AMETHYST.defaultBlockState());

      for (int var11 = 0; var11 < 4; var11++) {
         BlockPos var12 = var5.offset(var3.nextInt(7) - 3, 0, var3.nextInt(7) - 3);
         if (var2.getBlockState(var12).isAir()) {
            var2.setBlockAndUpdate(var12, Blocks.CALCITE.defaultBlockState());
         }
      }

      spawnMeteorChest(var1, var5);
      ServerPlayer var16 = var0.getPlayerList().getPlayer(var1.owner);
      int var17 = 1 + var3.nextInt(3);

      for (int var18 = 0; var18 < var17; var18++) {
         Skeleton var19 = (Skeleton)EntityTypes.SKELETON.create(var2, EntitySpawnReason.MOB_SUMMONED);
         if (var19 != null) {
            var19.setPos(var5.getX() + var3.nextDouble() * 8.0 - 4.0 + 0.5, var5.getY() + 1.0, var5.getZ() + var3.nextDouble() * 8.0 - 4.0 + 0.5);
            Item[] var20 = new Item[]{Items.IRON_HELMET, Items.CHAINMAIL_HELMET, Items.GOLDEN_HELMET, Items.DIAMOND_HELMET};
            Item[] var21 = new Item[]{Items.IRON_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE, Items.GOLDEN_CHESTPLATE, Items.DIAMOND_CHESTPLATE};
            Item[] var22 = new Item[]{Items.IRON_LEGGINGS, Items.CHAINMAIL_LEGGINGS, Items.GOLDEN_LEGGINGS, Items.DIAMOND_LEGGINGS};
            Item[] var23 = new Item[]{Items.IRON_BOOTS, Items.CHAINMAIL_BOOTS, Items.GOLDEN_BOOTS, Items.DIAMOND_BOOTS};
            Item[] var24 = new Item[]{Items.IRON_SWORD, Items.BOW, Items.DIAMOND_SWORD, Items.STONE_SWORD};
            var19.setItemSlot(EquipmentSlot.HEAD, meteorArmor(var16, var20[var3.nextInt(var20.length)]));
            var19.setItemSlot(EquipmentSlot.CHEST, meteorArmor(var16, var21[var3.nextInt(var21.length)]));
            var19.setItemSlot(EquipmentSlot.LEGS, meteorArmor(var16, var22[var3.nextInt(var22.length)]));
            var19.setItemSlot(EquipmentSlot.FEET, meteorArmor(var16, var23[var3.nextInt(var23.length)]));
            var19.setItemSlot(EquipmentSlot.MAINHAND, meteorArmor(var16, var24[var3.nextInt(var24.length)]));
            var19.setPersistenceRequired();
            var19.addTag(METEOR_SKELETON_TAG);
            var2.addFreshEntity(var19);
         }
      }

      var2.sendParticles(ParticleTypes.EXPLOSION_EMITTER, var1.x, var1.targetY + 0.5, var1.z, 2, 1.0, 1.0, 1.0, 0.0);
      var2.playSound(null, var1.x, var1.targetY, var1.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.WEATHER, 1.2F, 0.7F);
   }

   private static ItemStack meteorArmor(ServerPlayer var0, Item var1) {
      return var0 == null ? new ItemStack(var1) : randomlyEnchantedArmor(var0, var1);
   }

   private static void spawnMeteorChest(HexEffects.MeteorState var0, BlockPos var1) {
      ThreadLocalRandom var2 = ThreadLocalRandom.current();

      for (int var3 = 0; var3 < 12; var3++) {
         BlockPos var4 = var1.offset(var2.nextInt(9) - 4, 1, var2.nextInt(9) - 4);
         if (canPlaceChest(var0.level, var4)) {
            var0.level.setBlockAndUpdate(var4, Blocks.CHEST.defaultBlockState());
            if (var0.level.getBlockEntity(var4) instanceof ChestBlockEntity var5) {
               int var6 = 9 + var2.nextInt(10);

               for (int var7 = 0; var7 < var6; var7++) {
                  var5.setItem(var7, new ItemStack(lootItem(var2, 3), 1 + var2.nextInt(2)));
               }

               var5.setChanged();
               return;
            }
         }
      }
   }

   // 致盲：右键使所有敌人失明 8 秒，冷却 3 分钟
   private static void giveBlindItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "致盲")) {
         var0.addItem(questItem(Items.INK_SAC, "致盲", "hexbingo.item.blind.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.blind_item").withStyle(ChatFormatting.GRAY));
      }
   }

   public static boolean castBlind(ServerPlayer var0) {
      if (!hasHex(var0, "blind")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = BLIND_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.blind_cooldown", var4).withStyle(ChatFormatting.GRAY));
         return true;
      }

      if (!(var0.level() instanceof ServerLevel var10)) {
         return false;
      }

      MinecraftServer var12 = var0.level().getServer();
      if (var12 == null) {
         return false;
      }

      Team var11 = team(var0);
      int var5 = 0;

      // 致盲目标是“所有敌人”：跨维度同样生效，不能只看施法者所在维度的玩家
      for (ServerPlayer var7 : var12.getPlayerList().getPlayers()) {
         if (var7 != var0 && !var7.isSpectator() && (var11 == null || !var11.hasPlayer(var7)) && !shieldBlocks(var7, "blind")) {
            var7.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160, 0, false, true, true));
            var7.sendSystemMessage(Component.translatable("hexbingo.msg.blinded").withStyle(ChatFormatting.DARK_GRAY));
            var5++;
         }
      }

      if (var5 == 0) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.blind_no_target").withStyle(ChatFormatting.GRAY));
         return true;
      }

      BLIND_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 180000L));
      var10.playSound(null, var0.getX(), var0.getY(), var0.getZ(), SoundEvents.SQUID_SQUIRT, SoundSource.PLAYERS, 1.0F, 0.9F);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.blind_cast", var5).withStyle(ChatFormatting.DARK_GRAY));
      return true;
   }

   // 结束了？：传送到末地外岛 10 分钟，期间无法被传送
   private static final ThreadLocal<Boolean> EXILE_BYPASS = ThreadLocal.withInitial(() -> Boolean.FALSE);

   private static void exileTeleport(ServerPlayer var0, ServerLevel var1, double var2, double var4, double var6, float var8, float var9) {
      EXILE_BYPASS.set(Boolean.TRUE);

      try {
         var0.teleportTo(var1, var2, var4, var6, Set.of(), var8, var9, false);
      } finally {
         EXILE_BYPASS.set(Boolean.FALSE);
      }
   }

   public static boolean isExileBypassing() {
      return EXILE_BYPASS.get();
   }

   public static void onSpecialDeath(ServerPlayer var0) {
      endBatForm(var0, false);
      // 结束了？的放逐不能因死亡提前解除：否则死亡重生会把玩家送回主世界，后续 tickEndExile 会再拉回末地
      endMindControlFor(var0);
   }

   private static void endMindControlFor(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      HexEffects.MindState var2 = MIND_CONTROL.remove(var0.getUUID());
      if (var2 != null && var1 != null) {
         ServerPlayer var3 = var1.getPlayerList().getPlayer(var2.target);
         if (var3 != null) {
            var3.sendSystemMessage(Component.translatable("hexbingo.msg.mind_end").withStyle(ChatFormatting.GRAY));
         }
      }

      for (Map.Entry<UUID, HexEffects.MindState> var4 : new ArrayList<>(MIND_CONTROL.entrySet())) {
         if (var4.getValue().target.equals(var0.getUUID())) {
            MIND_CONTROL.remove(var4.getKey());
            if (var1 != null) {
               ServerPlayer var5 = var1.getPlayerList().getPlayer(var4.getKey());
               if (var5 != null) {
                  var5.sendSystemMessage(Component.translatable("hexbingo.msg.mind_end").withStyle(ChatFormatting.GRAY));
               }
            }
         }
      }
   }

   private static void startEndExile(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return;
      }

      ServerLevel var3 = var2.getLevel(Level.END);
      if (var3 == null) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.end_exile_fail").withStyle(ChatFormatting.GRAY));
         return;
      }

      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      int var9 = 0;
      int var10 = 0;
      int var11 = -1;

      for (int var12 = 0; var12 < 12; var12++) {
         double var5 = var4.nextDouble() * Math.PI * 2.0;
         double var7 = 1200.0 + var4.nextDouble() * 600.0;
         var9 = Mth.floor(Math.cos(var5) * var7);
         var10 = Mth.floor(Math.sin(var5) * var7);
         // 末地外岛区块默认未加载，getHeight 对未加载区块会返回最低点，必须先加载区块
         var3.getChunk(var9 >> 4, var10 >> 4);
         var11 = var3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var9, var10);
         if (var11 > var3.getMinY()) {
            break;
         }
      }

      if (var11 <= var3.getMinY()) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.end_exile_no_spot").withStyle(ChatFormatting.GRAY));
         return;
      }
      END_EXILE.put(
         var0.getUUID(),
         new HexEffects.ExileState(
            var0.level().dimension(),
            var0.getX(),
            var0.getY(),
            var0.getZ(),
            var0.getYRot(),
            var0.getXRot(),
            System.currentTimeMillis() + var1 * 1000L,
            var9 + 0.5,
            var11 + 1.0,
            var10 + 0.5
         )
      );
      exileTeleport(var0, var3, var9 + 0.5, var11 + 1.0, var10 + 0.5, var0.getYRot(), var0.getXRot());
      var0.resetFallDistance();
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.end_exile_start", var1 / 60).withStyle(ChatFormatting.DARK_PURPLE));
   }

   public static boolean isEndExiled(ServerPlayer var0) {
      return END_EXILE.containsKey(var0.getUUID());
   }

   // 返回目标坐标附近处于放逐状态的玩家（别人不能传送到其身边）
   public static ServerPlayer findEndExiledNear(ServerLevel var0, double var1, double var3, double var5, double var7) {
      MinecraftServer var9 = var0.getServer();
      if (var9 == null) {
         return null;
      }

      for (UUID var11 : END_EXILE.keySet()) {
         ServerPlayer var12 = var9.getPlayerList().getPlayer(var11);
         if (var12 != null && var12.level() == var0 && var12.distanceToSqr(var1, var3, var5) < var7) {
            return var12;
         }
      }

      return null;
   }

   public static void tickEndExile(MinecraftServer var0) {
      long var1 = System.currentTimeMillis();
      Iterator<Map.Entry<UUID, HexEffects.ExileState>> var3 = END_EXILE.entrySet().iterator();

      while (var3.hasNext()) {
         Map.Entry<UUID, HexEffects.ExileState> var4 = var3.next();
         ServerPlayer var5 = var0.getPlayerList().getPlayer(var4.getKey());
         if (var5 == null) {
            var3.remove();
         } else {
            HexEffects.ExileState var6 = var4.getValue();
            if (var1 >= var6.until) {
               ServerLevel var7 = var0.getLevel(var6.dimension);
               if (var7 != null) {
                  exileTeleport(var5, var7, var6.x, var6.y, var6.z, var6.yaw, var6.pitch);
               }

               var3.remove();
               var5.sendSystemMessage(Component.translatable("hexbingo.msg.end_exile_end").withStyle(ChatFormatting.GREEN));
            } else if (!var5.level().dimension().equals(Level.END)) {
               ServerLevel var8 = var0.getLevel(Level.END);
               if (var8 != null) {
                  exileTeleport(var5, var8, var6.endX, var6.endY, var6.endZ, var5.getYRot(), var5.getXRot());
               }

               var5.sendSystemMessage(Component.translatable("hexbingo.msg.end_exile_blocked").withStyle(ChatFormatting.DARK_PURPLE));
            }
         }
      }
   }

   private static void endEndExile(ServerPlayer var0, boolean var1) {
      HexEffects.ExileState var2 = END_EXILE.remove(var0.getUUID());
      if (var2 != null && var0.level().getServer() != null) {
         ServerLevel var3 = var0.level().getServer().getLevel(var2.dimension);
         if (var3 != null) {
            exileTeleport(var0, var3, var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
         }

         if (var1) {
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.end_exile_end").withStyle(ChatFormatting.GREEN));
         }
      }
   }

   // 自动熔炼：原矿掉落直接变成成品并额外给经验
   private static Item autoSmeltResult(Item var0) {
      if (var0 == Items.RAW_IRON) {
         return Items.IRON_INGOT;
      } else if (var0 == Items.RAW_GOLD) {
         return Items.GOLD_INGOT;
      } else if (var0 == Items.RAW_COPPER) {
         return Items.COPPER_INGOT;
      } else {
         return var0 == Items.ANCIENT_DEBRIS ? Items.NETHERITE_SCRAP : null;
      }
   }

   private static void autoSmeltDrops(ServerPlayer var0, Collection<ItemEntity> var1) {
      int var2 = 0;

      for (ItemEntity var4 : var1) {
         ItemStack var5 = var4.getItem();
         Item var6 = autoSmeltResult(var5.getItem());
         if (var6 != null) {
            var4.setItem(new ItemStack(var6, var5.getCount()));
            var2 += var5.getCount();
         }
      }

      if (var2 > 0) {
         var0.giveExperiencePoints(Math.max(1, var2 + ThreadLocalRandom.current().nextInt(var2 + 1)));
      }
   }

   // 任务护盾：锁定权重最高的 3 个任务，其他海克斯无法将其退回
   private static void applyTaskShield(ServerPlayer var0, int var1) {
      Bingo var2 = Bingo.get(var0.level());
      Team var3 = var2.getTeam(var0);
      if (var3 != null) {
         ArrayList<Integer> var4 = new ArrayList<>();

         for (int var5 = 0; var5 < var2.tasks().size(); var5++) {
            if (var2.task(var5) != Task.EMPTY) {
               var4.add(var5);
            }
         }

         var4.sort((var5x, var6x) -> Integer.compare(var2.task(var6x).weight(), var2.task(var5x).weight()));
         Set<Task> var7 = TASK_SHIELDS.computeIfAbsent(var3.color.getName(), var0x -> new HashSet<>());
         MutableComponent var8 = Component.empty();
         int var9 = 0;

         for (int var10 : var4) {
            if (var9 >= var1) {
               break;
            }

            Task var11 = var2.task(var10);
            if (var7.add(var11)) {
               if (var9 > 0) {
                  var8.append(Component.literal("、"));
               }

               var8.append(var11.contentName(var0.level().getServer()));
               var9++;
            }
         }

         var0.sendSystemMessage(Component.translatable("hexbingo.msg.task_shield", var9, var8).withStyle(ChatFormatting.GOLD));
      }
   }

   public static boolean isTaskShielded(Team var0, Bingo var1, int var2) {
      Set<Task> var3 = TASK_SHIELDS.get(var0.color.getName());
      return var3 != null && var3.contains(var1.task(var2));
   }

   public static void clearTaskShields() {
      TASK_SHIELDS.clear();
   }

   // 任务护盾：该卡牌是否被任意队伍保护（全局任务类海克斯据此跳过受保护任务）
   public static boolean taskShieldedByAnyTeam(Bingo var0, Task var1) {
      if (var1 == null || var1 == Task.EMPTY) {
         return false;
      }

      for (Set<Task> var3 : TASK_SHIELDS.values()) {
         if (var3.contains(var1)) {
            return true;
         }
      }

      return false;
   }

   // 点石成金：按 G 把副手物品变成等量金锭
   public static void castMidas(ServerPlayer var0) {
      if (hasHex(var0, "midas_touch")) {
         long var1 = System.currentTimeMillis();
         Long var3 = MIDAS_COOLDOWN.get(var0.getUUID());
         if (var3 != null && var1 < var3) {
            long var4 = (var3 - var1 + 999L) / 1000L;
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.midas_cooldown", var4).withStyle(ChatFormatting.GRAY));
         } else {
            ItemStack var6 = var0.getOffhandItem();
            if (var6.isEmpty()) {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.midas_empty").withStyle(ChatFormatting.GRAY));
            } else if (!var6.has(DataComponents.CUSTOM_NAME) && !VALUABLE_ITEMS.contains(var6.getItem()) && !var6.isEnchanted()) {
               int var7 = var6.getCount();
               var0.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.GOLD_INGOT, var7));
               MIDAS_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 60000L));
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.midas_done", var7).withStyle(ChatFormatting.GOLD));
               var0.level().playSound(null, var0.getX(), var0.getY(), var0.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 2.0F);
            } else {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.midas_valuable").withStyle(ChatFormatting.GRAY));
            }
         }
      }
   }

   // 蝙蝠形态：右键变成蝙蝠 60 秒，可飞行、无法攻击、血量与体型变小
   private static void giveBatItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "蝙蝠形态")) {
         var0.addItem(questItem(Items.PHANTOM_MEMBRANE, "蝙蝠形态", "hexbingo.item.bat.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.bat_item").withStyle(ChatFormatting.GOLD));
      }
   }

   public static boolean castBatForm(ServerPlayer var0) {
      if (!hasHex(var0, "bat_form")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      if (BAT_UNTIL.containsKey(var0.getUUID())) {
         return true;
      }

      Long var3 = BAT_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.bat_cooldown", var4).withStyle(ChatFormatting.GRAY));
         return true;
      }

      BAT_UNTIL.put(var0.getUUID(), var1 + 60000L);
      BAT_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 420000L));
      AttributeInstance var6 = var0.getAttribute(Attributes.SCALE);
      if (var6 != null) {
         // 约为 0.5 格高（玩家默认 1.8 格）
         var6.addOrUpdateTransientModifier(new AttributeModifier(modifierId("bat_form", 0), -0.7222, Operation.ADD_MULTIPLIED_BASE));
      }

      AttributeInstance var7 = var0.getAttribute(Attributes.MAX_HEALTH);
      if (var7 != null) {
         var7.addOrUpdateTransientModifier(new AttributeModifier(modifierId("bat_form", 1), -14.0, Operation.ADD_VALUE));
      }

      // 玩家飞行速度来自 Abilities，不能用 Attributes.FLYING_SPEED
      BAT_FLYING_SPEED.put(var0.getUUID(), var0.getAbilities().getFlyingSpeed());
      var0.getAbilities().setFlyingSpeed(var0.getAbilities().getFlyingSpeed() * 0.65F);

      var0.setHealth(Math.min(var0.getHealth(), 6.0F));
      var0.getAbilities().mayfly = true;
      var0.getAbilities().flying = false;
      var0.onUpdateAbilities();
      var0.setInvisible(true);
      ensureBatDisguise(var0);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.bat_start").withStyle(ChatFormatting.GOLD));
      return true;
   }

   // 蝙蝠形态：本体隐形 + 一只无 AI 的真蝙蝠跟随，参照精怪魔法的伪装实现
   private static void ensureBatDisguise(ServerPlayer var0) {
      if (var0.level() instanceof ServerLevel var1) {
         Bat var2 = BAT_DISGUISES.get(var0.getUUID());
         if (var2 != null && var2.isAlive()) {
            if (var2.level() != var1) {
               var2.teleportTo(var1, var0.getX(), batFootY(var0), var0.getZ(), Set.of(), var0.getYRot(), 0.0F, false);
            }

            return;
         }

         if (var2 != null) {
            var2.discard();
         }

         Bat var3 = EntityTypes.BAT.create(var1, EntitySpawnReason.MOB_SUMMONED);
         if (var3 != null) {
            var3.setPos(var0.getX(), batFootY(var0), var0.getZ());
            var3.setYRot(var0.getYRot());
            var3.setYHeadRot(var0.getYHeadRot());
            var3.setResting(false);
            var3.setNoGravity(true);
            var3.setPermanentlyInvulnerable(true);
            var3.setPersistenceRequired();
            var3.noPhysics = true;
            // 缩到约 0.4 格，贴在玩家脚边，避免第一人称时糊在镜头上
            AttributeInstance var4 = var3.getAttribute(Attributes.SCALE);
            if (var4 != null) {
               var4.addOrUpdateTransientModifier(new AttributeModifier(modifierId("bat_form", 0), -0.55, Operation.ADD_MULTIPLIED_BASE));
            }
            var3.setCustomName(Component.literal("蝙蝠形态"));
            var3.setCustomNameVisible(false);
            var1.addFreshEntity(var3);
            BAT_DISGUISES.put(var0.getUUID(), var3);
         }
      }
   }

   /** 蝙蝠贴地位置：玩家脚部（略微抬高避免卡进地面）。 */
   private static double batFootY(ServerPlayer var0) {
      return var0.getY() + 0.02;
   }

   public static boolean isBatForm(ServerPlayer var0) {
      return BAT_UNTIL.containsKey(var0.getUUID());
   }

   public static void tickBatForms(MinecraftServer var0) {
      if (!BAT_UNTIL.isEmpty()) {
         long var1 = System.currentTimeMillis();

         for (UUID var4 : new ArrayList<>(BAT_UNTIL.keySet())) {
            ServerPlayer var5 = var0.getPlayerList().getPlayer(var4);
            Long var6 = BAT_UNTIL.get(var4);
            if (var5 == null) {
               Bat var7x = BAT_DISGUISES.remove(var4);
               if (var7x != null) {
                  var7x.discard();
               }
            } else if (var6 != null && var1 < var6) {
               ensureBatDisguise(var5);
               Bat var7 = BAT_DISGUISES.get(var4);
               if (var7 != null && var7.isAlive()) {
                  double var8 = batFootY(var5);
                  if (var7.level() != var5.level()) {
                     // 26.2 跨维度传送会重建实例：更新引用并重设 noPhysics（不在 NBT 里）
                     Entity var9 = var7.teleport(new TeleportTransition((ServerLevel)var5.level(), new Vec3(var5.getX(), var8, var5.getZ()), Vec3.ZERO, var5.getYRot(), 0.0F, Set.of(), TeleportTransition.DO_NOTHING));
                     if (var9 instanceof Bat var10) {
                        var10.noPhysics = true;
                        BAT_DISGUISES.put(var4, var10);
                        var7 = var10;
                     } else {
                        continue;
                     }
                  }

                  var7.setPos(var5.getX(), var8, var5.getZ());
                  var7.setYRot(var5.getYRot());
                  var7.setYHeadRot(var5.getYHeadRot());
                  var7.setXRot(0.0F);
                  var7.setResting(false);
                  var7.setDeltaMovement(Vec3.ZERO);
               }
            } else {
               endBatForm(var5, true);
            }
         }
      }
   }

   public static void onBatLogout(ServerPlayer var0) {
      endBatForm(var0, false);
   }

   private static void endBatForm(ServerPlayer var0, boolean var1) {
      if (BAT_UNTIL.remove(var0.getUUID()) != null) {
         Bat var4 = BAT_DISGUISES.remove(var0.getUUID());
         if (var4 != null) {
            var4.discard();
         }

         var0.setInvisible(false);
         AttributeInstance var2 = var0.getAttribute(Attributes.SCALE);
         if (var2 != null) {
            var2.removeModifier(modifierId("bat_form", 0));
         }

         AttributeInstance var3 = var0.getAttribute(Attributes.MAX_HEALTH);
         if (var3 != null) {
            var3.removeModifier(modifierId("bat_form", 1));
         }

         Float var8 = BAT_FLYING_SPEED.remove(var0.getUUID());
         if (var8 != null) {
            var0.getAbilities().setFlyingSpeed(var8);
            var0.onUpdateAbilities();
         }

         // 踏剑飞行仍开启时不要关闭 mayfly，否则两种飞行会互相打断
         if (!SWORD_FLY_ON.contains(var0.getUUID()) && !var0.isCreative() && !var0.isSpectator()) {
            var0.getAbilities().mayfly = false;
            var0.getAbilities().flying = false;
            var0.onUpdateAbilities();
         }

         var0.setHealth(Math.min(var0.getHealth(), var0.getMaxHealth()));
         if (var1) {
            // 形态结束给 1 分钟缓降，避免从飞行状态直接摔死
            var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 1200, 0, true, false, true));
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.bat_end").withStyle(ChatFormatting.GRAY));
         }
      }
   }

   // 精神控制：右键控制一名敌人 15 秒——施放者定身站在原地，按 WASD 操控目标的移动
   private static void giveMindItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "精神控制")) {
         var0.addItem(questItem(Items.PRISMARINE_CRYSTALS, "精神控制", "hexbingo.item.mind.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.mind_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   public static boolean castMindControl(ServerPlayer var0) {
      if (!hasHex(var0, "mind_control")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = MIND_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.mind_cooldown", var4).withStyle(ChatFormatting.GRAY));
         return true;
      }

      ServerPlayer var6 = nearestEnemy(var0, -1.0);
      if (var6 == null || var6.level() != var0.level()) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.mind_no_target").withStyle(ChatFormatting.GRAY));
         return true;
      }

      if (shieldBlocks(var6, "mind_control")) {
         return true;
      }

      MIND_CONTROL.put(var0.getUUID(), new HexEffects.MindState(var6.getUUID(), var1 + 15000L, var0.getX(), var0.getY(), var0.getZ()));
      MIND_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 300000L));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.mind_cast", var6.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
      var6.sendSystemMessage(Component.translatable("hexbingo.msg.mind_controlled").withStyle(ChatFormatting.DARK_PURPLE));
      return true;
   }

   /** 寻找敌方玩家：优先同维度最近的；maxDist <= 0 表示无视范围，同维度无人时跨维度也能选中。 */
   private static ServerPlayer nearestEnemy(ServerPlayer var0, double var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return null;
      }

      Team var3 = team(var0);
      boolean var4 = var1 <= 0.0;
      double var5 = var1 * var1;
      ServerPlayer var6 = null;
      double var7 = Double.MAX_VALUE;
      ServerPlayer var8 = null;

      for (ServerPlayer var9 : var2.getPlayerList().getPlayers()) {
         if (var9 == var0 || var9.isSpectator() || var3 != null && var3.hasPlayer(var9)) {
            continue;
         }

         if (var9.level() == var0.level()) {
            double var10 = var0.distanceToSqr(var9);
            if ((var4 || var10 <= var5) && var10 < var7) {
               var7 = var10;
               var6 = var9;
            }
         } else if (var8 == null) {
            var8 = var9;
         }
      }

      return var6 != null ? var6 : var8;
   }

   /** 每 tick 由施放者与目标的 PlayerTickEvent 调用。 */
   public static void tickMindControl(ServerPlayer var0) {
      if (MIND_CONTROL.isEmpty()) {
         return;
      }

      UUID var2 = var0.getUUID();
      long var1 = System.currentTimeMillis();
      MinecraftServer var3 = var0.level().getServer();

      for (Map.Entry<UUID, HexEffects.MindState> var4 : new ArrayList<>(MIND_CONTROL.entrySet())) {
         HexEffects.MindState var5 = var4.getValue();
         boolean var6 = var4.getKey().equals(var2);
         boolean var7 = var5.target.equals(var2);
         if (!var6 && !var7) {
            continue;
         }

         ServerPlayer var8 = var6 ? var0 : var3 == null ? null : var3.getPlayerList().getPlayer(var4.getKey());
         ServerPlayer var9 = var7 ? var0 : var3 == null ? null : var3.getPlayerList().getPlayer(var5.target);
         // 任一方掉线/跨维度/超时 → 结束控制
         if (var8 == null || var9 == null || var8.level() != var9.level() || var1 >= var5.until) {
            MIND_CONTROL.remove(var4.getKey());
            if (var8 != null) {
               var8.sendSystemMessage(Component.translatable("hexbingo.msg.mind_end").withStyle(ChatFormatting.GRAY));
            }

            if (var9 != null && var9 != var8) {
               var9.sendSystemMessage(Component.translatable("hexbingo.msg.mind_end").withStyle(ChatFormatting.GRAY));
            }
            continue;
         }

         if (var6) {
            // 施放者：定身站在原地（清速度 + 拉回锚点），免疫击退与水流
            var0.setDeltaMovement(Vec3.ZERO);
            if (var0.distanceToSqr(var5.x, var5.y, var5.z) > 0.04) {
               var0.teleportTo(var5.x, var5.y, var5.z);
            }

            var0.syncVelocity = true;
         } else {
            // 目标：按施放者的 WASD 输入与朝向移动
            Input var10 = var8.getLastClientInput();
            Vec3 var11 = var8.getLookAngle();
            double var12 = var11.x;
            double var13 = var11.z;
            double var14 = Math.sqrt(var12 * var12 + var13 * var13);
            if (var14 > 1.0E-4) {
               var12 /= var14;
               var13 /= var14;
            } else {
               var12 = 0.0;
               var13 = 1.0;
            }

            double var15 = (var10 != null && var10.forward() ? 1.0 : 0.0) - (var10 != null && var10.backward() ? 1.0 : 0.0);
            double var16 = (var10 != null && var10.right() ? 1.0 : 0.0) - (var10 != null && var10.left() ? 1.0 : 0.0);
            // 右向量 = up × forward = (fz, 0, -fx)
            double var17 = var12 * var15 + var13 * var16;
            double var18 = var13 * var15 - var12 * var16;
            double var19 = Math.sqrt(var17 * var17 + var18 * var18);
            if (var19 > 1.0E-4) {
               var0.setDeltaMovement(var17 / var19 * 0.35, var0.getDeltaMovement().y, var18 / var19 * 0.35);
            } else {
               // 无输入：水平速度清零站住
               var0.setDeltaMovement(0.0, var0.getDeltaMovement().y, 0.0);
            }

            var0.syncVelocity = true;
         }
      }
   }

   // 目标封锁：指定一个任务，30 秒内所有队伍无法完成
   private static void giveDenyItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "目标封锁")) {
         var0.addItem(questItem(Items.BARRIER, "目标封锁", "hexbingo.item.deny.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.deny_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   public static boolean denyReady(ServerPlayer var0) {
      if (!hasHex(var0, "objective_deny")) {
         return false;
      }

      Long var1 = DENY_COOLDOWN.get(var0.getUUID());
      if (var1 != null && System.currentTimeMillis() < var1) {
         long var2 = (var1 - System.currentTimeMillis() + 999L) / 1000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.deny_cooldown", var2).withStyle(ChatFormatting.GRAY));
         return false;
      }

      return true;
   }

   public static void applyObjectiveDeny(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null && hasHex(var0, "objective_deny") && denyReady(var0)) {
         Bingo var3 = Bingo.get(var2.overworld());
         if (var1 >= 0 && var1 < var3.tasks().size()) {
            if (taskShieldedByAnyTeam(var3, var3.task(var1))) {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.task_shield_block").withStyle(ChatFormatting.RED));
               return;
            }

            // 新的封锁覆盖旧封锁：先释放旧封锁给各队上的临时锁
            releaseDeniedLocks(var3);
            OBJECTIVE_DENY = new HexEffects.DenyState(var1, System.currentTimeMillis() + 30000L);
            DENY_COOLDOWN.put(var0.getUUID(), System.currentTimeMillis() + skillCooldown(var0, 360000L));
            Component var4 = var3.task(var1).contentName(var2);
            Component var5 = Component.translatable("hexbingo.msg.deny_cast", var0.getDisplayName(), var4).withStyle(ChatFormatting.RED);

            for (ServerPlayer var7 : var2.getPlayerList().getPlayers()) {
               var7.sendSystemMessage(var5);
            }
         }
      }
   }

   /** 由 BingoTaskEvent 调用；命中被封锁任务时立即退回并返回 true。 */
   public static boolean handleObjectiveDeny(BingoTaskEvent var0) {
      if (OBJECTIVE_DENY == null) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      if (var1 >= OBJECTIVE_DENY.until) {
         releaseDeniedLocks(var0.getBingo());
         OBJECTIVE_DENY = null;
         return false;
      }

      Bingo var3 = var0.getBingo();
      int var4 = -1;

      for (int var5 = 0; var5 < var3.tasks().size(); var5++) {
         if (var3.task(var5) == var0.getTask()) {
            var4 = var5;
            break;
         }
      }

      if (var4 != OBJECTIVE_DENY.taskIndex) {
         return false;
      }

      Team var10 = var3.getTeam(var0.getPlayer());
      MinecraftServer var6 = var0.getLevel().getServer();
      if (var10 != null && var6 != null) {
         uncompleteSlot(var6, var3, var10, var4);
         // 封锁期间给触发过的队伍上锁，避免药水效果刷新反复触发“完成→退回”死循环；封锁到期/被新封锁替换时解锁
         if (!var10.locked(var4)) {
            var10.lock(var4);
            DENY_LOCKED.put(var10.color, var4);
         }
         Component var7 = Component.translatable("hexbingo.msg.deny_blocked", var0.getTask().contentName(var6)).withStyle(ChatFormatting.RED);

         for (ServerPlayer var9 : var6.getPlayerList().getPlayers()) {
            var9.sendSystemMessage(var7);
         }
      }

      return true;
   }

   // 海克斯发放的道具（鞘翅、龙蛋等）触发的成就不计入 Bingo 成就任务，但成就本身照常显示
   public static boolean handleHexItemAdvancement(BingoTaskEvent var0) {
      if (var0.getTask().getType() != TaskTypeAdvancement.INSTANCE) {
         return false;
      }

      MinecraftServer var1 = var0.getLevel().getServer();
      if (var1 == null) {
         return false;
      }

      Object var2 = taskElement(var0.getTask());
      if (!(var2 instanceof Identifier var3)) {
         return false;
      }

      AdvancementHolder var4 = var1.getAdvancements().get(var3);
      if (var4 == null) {
         return false;
      }

      Optional<DisplayInfo> var5 = var4.value().display();
      if (var5.isEmpty()) {
         return false;
      }

      ItemStack var6 = var5.get().icon().create();
      ServerPlayer var7 = var0.getPlayer();
      if (var6.isEmpty() || !hasHexGrantedItem(var7, var6.getItem())) {
         return false;
      }

      Bingo var8 = var0.getBingo();
      Team var9 = var8.getTeam(var7);
      int var10 = var8.tasks().indexOf(var0.getTask());
      if (var9 == null || var10 < 0 || !var9.completed(var10) || isTaskShielded(var9, var8, var10)) {
         return false;
      }

      uncompleteSlot(var1, var8, var9, var10);
      releaseSlotLocks(var8, var10);
      Component var11 = Component.translatable("hexbingo.msg.hex_item_advancement", var0.getTask().contentName(var1)).withStyle(ChatFormatting.GRAY);

      for (ServerPlayer var13 : var1.getPlayerList().getPlayers()) {
         var13.sendSystemMessage(var11);
      }

      return true;
   }

   /** 退回完成时同时解除其它队伍因占点/锁王模式被连带锁定的该格。 */
   private static void releaseSlotLocks(Bingo var0, int var1) {
      for (DyeColor var2 : DyeColor.values()) {
         Team var3 = var0.getTeam(var2);
         if (var3 == null || var3.isEmpty() || !var3.locked(var1)) {
            continue;
         }

         ArrayList<Integer> var4 = new ArrayList<>();

         for (int var5 = 0; var5 < 25; var5++) {
            if (var3.locked(var5)) {
               var4.add(var5);
            }
         }

         var3.resetLocked();

         for (int var6 : var4) {
            if (var6 != var1) {
               var3.lock(var6);
            }
         }
      }
   }

   private static boolean hasHexGrantedItem(ServerPlayer var0, Item var1) {
      for (int var2 = 0; var2 < var0.getInventory().getContainerSize(); var2++) {
         ItemStack var3 = var0.getInventory().getItem(var2);
         if (!var3.isEmpty() && var3.is(var1) && isHexGranted(var3)) {
            return true;
         }
      }

      return false;
   }

   // 透视：右键 1 分钟矿物透视（用发光物品实体标出附近矿石）
   private static void giveXrayItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "矿物透视")) {
         var0.addItem(questItem(Items.SPYGLASS, "矿物透视", "hexbingo.item.xray.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.xray_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   public static boolean castXray(ServerPlayer var0) {
      if (!hasHex(var0, "xray")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = XRAY_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.xray_cooldown", var4).withStyle(ChatFormatting.GRAY));
         return true;
      }

      XRAY_UNTIL.put(var0.getUUID(), var1 + 60000L);
      XRAY_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 300000L));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.xray_start").withStyle(ChatFormatting.AQUA));
      tickXray(var0);
      return true;
   }

   public static void tickXray(ServerPlayer var0) {
      if (!hasHex(var0, "xray")) {
         if (XRAY_UNTIL.remove(var0.getUUID()) != null) {
            clearXrayMarkers(var0);
         }
         return;
      }

      Long var1 = XRAY_UNTIL.get(var0.getUUID());
      if (var1 != null) {
         long var2 = System.currentTimeMillis();
         if (var2 >= var1) {
            XRAY_UNTIL.remove(var0.getUUID());
            clearXrayMarkers(var0);
            var0.sendSystemMessage(Component.translatable("hexbingo.msg.xray_end").withStyle(ChatFormatting.GRAY));
         } else if (var0.level() instanceof ServerLevel var4) {
            clearXrayMarkers(var0);
            ArrayList<Shulker> var5 = new ArrayList<>();
            BlockPos var6 = var0.blockPosition();

            for (int var7 = -16; var7 <= 16 && var5.size() < 96; var7++) {
               for (int var8 = -16; var8 <= 16 && var5.size() < 96; var8++) {
                  for (int var9 = -12; var9 <= 12 && var5.size() < 96; var9++) {
                     BlockPos var10 = var6.offset(var7, var9, var8);
                     BlockState var11 = var4.getBlockState(var10);
                     if (isOreBlock(var11)) {
                        // 不会开口的发光隐身潜影贝：矿石位置只显示发光轮廓，不再用漂浮掉落物
                        // 缩小到 0.5 倍，让碰撞箱藏进方块内部，玩家可以正常挖掘矿石
                        Shulker var13 = (Shulker)EntityTypes.SHULKER.create(var4, EntitySpawnReason.MOB_SUMMONED);
                        if (var13 != null) {
                           var13.setPos(var10.getX() + 0.5, var10.getY() + 0.5, var10.getZ() + 0.5);
                           var13.setNoAi(true);
                           var13.setSilent(true);
                           var13.setPermanentlyInvulnerable(true);
                           var13.setInvisible(true);
                           var13.setGlowingTag(true);
                           var13.noPhysics = true;
                           var13.setCustomNameVisible(false);
                           var13.addTag(XRAY_TAG);
                           var13.getAttribute(Attributes.SCALE).setBaseValue(0.5);
                           // 按矿石类型给发光轮廓上色（红石红、青金石蓝、钻石青…），用计分板队伍实现
                           TeamColor var14 = oreGlowColor(var11.getBlock());
                           if (var14 != null) {
                              String var15 = "hexbingo_xray_" + var14.name();
                              var13.addTag(var15);
                              Scoreboard var16 = var4.getScoreboard();
                              PlayerTeam var17 = var16.getPlayerTeam(var15);
                              if (var17 == null) {
                                 var17 = var16.addPlayerTeam(var15);
                                 var17.setColor(Optional.of(var14));
                              }

                              var16.addPlayerToTeam(var13.getStringUUID(), var17);
                           }

                           var4.addFreshEntity(var13);
                           var5.add(var13);
                        }
                     }
                  }
               }
            }

            XRAY_MARKERS.put(var0.getUUID(), var5);
         }
      }
   }

   private static boolean isOreBlock(BlockState var0) {
      String var1 = BuiltInRegistries.BLOCK.getKey(var0.getBlock()).getPath();
      return var1.endsWith("_ore") || var1.equals("ancient_debris") || var1.equals("gilded_blackstone");
   }

   /** 矿石类型对应的发光轮廓颜色（返回 null 表示用默认白色）。 */
   private static TeamColor oreGlowColor(Block var0) {
      String var1 = BuiltInRegistries.BLOCK.getKey(var0).getPath();
      if (var1.startsWith("deepslate_")) {
         var1 = var1.substring("deepslate_".length());
      }

      switch (var1) {
         case "redstone_ore":
            return TeamColor.RED;
         case "coal_ore":
            return TeamColor.DARK_GRAY;
         case "iron_ore":
            return TeamColor.WHITE;
         case "gold_ore":
         case "nether_gold_ore":
         case "gilded_blackstone":
            return TeamColor.YELLOW;
         case "diamond_ore":
            return TeamColor.AQUA;
         case "emerald_ore":
            return TeamColor.GREEN;
         case "lapis_ore":
            return TeamColor.BLUE;
         case "copper_ore":
            return TeamColor.GOLD;
         case "ancient_debris":
            return TeamColor.DARK_RED;
         case "nether_quartz_ore":
            return TeamColor.WHITE;
         default:
            return null;
      }
   }

   public static void clearXrayMarkers(ServerPlayer var0) {
      List<Shulker> var1 = XRAY_MARKERS.remove(var0.getUUID());
      if (var1 != null) {
         Scoreboard var2 = var0.level().getScoreboard();

         for (Shulker var3 : var1) {
            // 离队清理：从着色队伍移除后丢弃，避免计分板队伍残留
            for (String var5 : var3.entityTags()) {
               if (var5.startsWith("hexbingo_xray_")) {
                  PlayerTeam var6 = var2.getPlayerTeam(var5);
                  if (var6 != null) {
                     var2.removePlayerFromTeam(var3.getStringUUID(), var6);
                  }
               }
            }

            var3.discard();
         }
      }
   }

   /** 对局重置时清理所有残留标记，包括已离线玩家的实体。 */
   private static void discardAllXrayMarkers() {
      for (List<Shulker> var1 : XRAY_MARKERS.values()) {
         for (Shulker var2 : var1) {
            Scoreboard var3 = var2.level().getScoreboard();

            for (String var5 : var2.entityTags()) {
               if (var5.startsWith("hexbingo_xray_")) {
                  PlayerTeam var6 = var3.getPlayerTeam(var5);
                  if (var6 != null) {
                     var3.removePlayerFromTeam(var2.getStringUUID(), var6);
                  }
               }
            }

            var2.discard();
         }
      }

      XRAY_MARKERS.clear();
   }

   // 黑石行者：像冰霜行者一样在岩浆上行走——脚下岩浆结成临时黑石，几秒后还原回岩浆
   private static void tickBlackstoneWalker(ServerPlayer var0) {
      if (var0.isSpectator() || var0.isPassenger() || var0.getAbilities().flying || var0.isFallFlying() || !var0.onGround()) {
         return;
      }

      if (var0.level() instanceof ServerLevel var1) {
         boolean var2 = false;
         BlockPos var3 = var0.blockPosition();

         // 与冰霜行者一致：脚下 5x5 范围
         for (int var4 = -2; var4 <= 2; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
               BlockPos var6 = var3.offset(var4, -1, var5);
               BlockState var7 = var1.getBlockState(var6);
               if (var7.is(Blocks.LAVA)) {
                  var1.setBlockAndUpdate(var6, Blocks.BLACKSTONE.defaultBlockState());
                  BLACKSTONE_PENDING.add(new HexEffects.BlackstoneEntry(var1, var6.immutable(), System.currentTimeMillis() + 4000L));
                  var2 = true;
               }
            }
         }

         // 正在岩浆上结路时给短时抗火，防止贴边岩浆引燃
         if (var2) {
            var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false, true));
         }
      }
   }

   // 黑石行者：每 tick 驱动，避免 20 tick 采样导致奔跑时铺路跟不上而掉进岩浆
   public static void tickBlackstoneWalkers(MinecraftServer var0) {
      for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
         if (hasHex(var2, "blackstone_walker")) {
            tickBlackstoneWalker(var2);
         }
      }
   }

   // 黑石行者：到期把临时黑石还原回岩浆（只有还是黑石才还原，避免覆盖玩家放置的方块）
   public static void tickBlackstone(MinecraftServer var0) {
      if (BLACKSTONE_PENDING.isEmpty()) {
         return;
      }

      long var1 = System.currentTimeMillis();
      Iterator<HexEffects.BlackstoneEntry> var2 = BLACKSTONE_PENDING.iterator();

      while (var2.hasNext()) {
         HexEffects.BlackstoneEntry var3 = var2.next();
         if (var1 >= var3.revertMs) {
            if (var3.level.isLoaded(var3.pos)) {
               BlockState var4 = var3.level.getBlockState(var3.pos);
               if (var4.is(Blocks.BLACKSTONE) || var4.is(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS)) {
                  var3.level.setBlockAndUpdate(var3.pos, Blocks.LAVA.defaultBlockState());
               }
            }

            var2.remove();
         } else if (var1 >= var3.revertMs - 2000L) {
            // 消失前 2 秒变成开裂的黑石，提前预警
            if (var3.level.isLoaded(var3.pos) && var3.level.getBlockState(var3.pos).is(Blocks.BLACKSTONE)) {
               var3.level.setBlockAndUpdate(var3.pos, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            }
         }
      }

      // 保险：列表异常增长时丢弃最老的记录
      while (BLACKSTONE_PENDING.size() > 1024) {
         BLACKSTONE_PENDING.remove(0);
      }
   }

   // 缩小术：右键把最近敌人缩小到 25%（体型、跳跃与交互范围同步缩小），持续 60 秒
   private static void giveShrinkItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "缩小术")) {
         var0.addItem(questItem(Items.SLIME_BALL, "缩小术", "hexbingo.item.shrink.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.shrink_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   public static boolean castShrink(ServerPlayer var0) {
      if (!hasHex(var0, "shrink")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = SHRINK_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.shrink_cooldown", var4).withStyle(ChatFormatting.GRAY));
         return true;
      }

      ServerPlayer var6 = nearestEnemy(var0, -1.0);
      if (var6 == null) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.shrink_none").withStyle(ChatFormatting.GRAY));
         return true;
      }

      if (shieldBlocks(var6, "shrink")) {
         return true;
      }

      SHRINK_UNTIL.put(var6.getUUID(), var1 + 60000L);
      SHRINK_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 480000L));
      applyShrinkModifiers(var6, true);
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.shrink_cast", var6.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
      var6.sendSystemMessage(Component.translatable("hexbingo.msg.shrunk").withStyle(ChatFormatting.DARK_PURPLE));
      return true;
   }

   private static void applyShrinkModifiers(ServerPlayer var0, boolean var1) {
      AttributeInstance var2 = var0.getAttribute(Attributes.SCALE);
      if (var2 != null) {
         if (var1) {
            var2.addOrUpdateTransientModifier(new AttributeModifier(modifierId("shrink", 0), -0.75, Operation.ADD_MULTIPLIED_BASE));
         } else {
            var2.removeModifier(modifierId("shrink", 0));
         }
      }

      AttributeInstance var3 = var0.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
      if (var3 != null) {
         if (var1) {
            var3.addOrUpdateTransientModifier(new AttributeModifier(modifierId("shrink", 1), -0.75, Operation.ADD_MULTIPLIED_BASE));
         } else {
            var3.removeModifier(modifierId("shrink", 1));
         }
      }

      AttributeInstance var4 = var0.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
      if (var4 != null) {
         if (var1) {
            var4.addOrUpdateTransientModifier(new AttributeModifier(modifierId("shrink", 2), -0.75, Operation.ADD_MULTIPLIED_BASE));
         } else {
            var4.removeModifier(modifierId("shrink", 2));
         }
      }

      // 描述要求跳跃高度同步缩小，否则只有体型变小、跳跃依旧
      AttributeInstance var5 = var0.getAttribute(Attributes.JUMP_STRENGTH);
      if (var5 != null) {
         if (var1) {
            var5.addOrUpdateTransientModifier(new AttributeModifier(modifierId("shrink", 3), -0.75, Operation.ADD_MULTIPLIED_BASE));
         } else {
            var5.removeModifier(modifierId("shrink", 3));
         }
      }
   }

   public static boolean isShrunk(ServerPlayer var0) {
      return SHRINK_UNTIL.containsKey(var0.getUUID());
   }

   /** 重生/跨维度后 transient 属性会丢失：缩小术仍在计时内时重新贴上缩小属性。 */
   public static void reapplyShrink(ServerPlayer var0) {
      Long var1 = SHRINK_UNTIL.get(var0.getUUID());
      if (var1 == null) {
         return;
      }

      if (System.currentTimeMillis() >= var1) {
         SHRINK_UNTIL.remove(var0.getUUID());
         applyShrinkModifiers(var0, false);
      } else {
         applyShrinkModifiers(var0, true);
      }
   }

   public static void tickShrinks(MinecraftServer var0) {
      if (SHRINK_UNTIL.isEmpty()) {
         return;
      }

      long var1 = System.currentTimeMillis();

      for (UUID var4 : new ArrayList<>(SHRINK_UNTIL.keySet())) {
         Long var5 = SHRINK_UNTIL.get(var4);
         if (var5 == null || var1 >= var5) {
            SHRINK_UNTIL.remove(var4);
            ServerPlayer var6 = var0.getPlayerList().getPlayer(var4);
            if (var6 != null) {
               applyShrinkModifiers(var6, false);
               var6.sendSystemMessage(Component.translatable("hexbingo.msg.shrink_end").withStyle(ChatFormatting.GREEN));
            }
         }
      }
   }

   public static void onShrinkLogout(ServerPlayer var0) {
      if (SHRINK_UNTIL.remove(var0.getUUID()) != null) {
         applyShrinkModifiers(var0, false);
      }
   }

   // 兼容灾厄：每 30 秒不祥之兆 +1 级，最高 III
   private static void tickBadOmen(ServerPlayer var0) {
      MobEffectInstance var1 = var0.getEffect(MobEffects.BAD_OMEN);
      int var2 = var1 == null ? 0 : var1.getAmplifier() + 1;
      if (var2 < 3) {
         var0.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, -1, var2, false, false, true));
      }
   }

   // 背包小偷：右键随机偷取最近敌人背包里 3 件物品（绑定技能物品与锁定槽除外）
   private static void giveThiefItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "背包小偷")) {
         var0.addItem(questItem(Items.BUNDLE, "背包小偷", "hexbingo.item.thief.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.thief_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   public static boolean castBackpackThief(ServerPlayer var0) {
      if (!hasHex(var0, "backpack_thief")) {
         return false;
      }

      long var1 = System.currentTimeMillis();
      Long var3 = THIEF_COOLDOWN.get(var0.getUUID());
      if (var3 != null && var1 < var3) {
         long var4 = (var3 - var1 + 999L) / 1000L;
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.thief_cooldown", var4).withStyle(ChatFormatting.GRAY));
         return true;
      }

      ServerPlayer var6 = nearestEnemy(var0, -1.0);
      if (var6 == null) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.thief_none").withStyle(ChatFormatting.GRAY));
         return true;
      }

      if (shieldBlocks(var6, "backpack_thief")) {
         return true;
      }

      ArrayList<Integer> var7 = new ArrayList<>();
      NonNullList<ItemStack> var8 = var6.getInventory().getNonEquipmentItems();

      for (int var9 = 0; var9 < var8.size(); var9++) {
         ItemStack var10 = var8.get(var9);
         if (!var10.isEmpty() && !isBoundItem(var10) && !isLockMarker(var10)) {
            var7.add(var9);
         }
      }

      Collections.shuffle(var7, ThreadLocalRandom.current());
      int var11 = 0;

      for (int var12 = 0; var12 < var7.size() && var11 < 3; var12++) {
         ItemStack var13 = var8.get(var7.get(var12));
         if (var13.isEmpty()) {
            continue;
         }

         ItemStack var14 = var13.copy();
         var8.set(var7.get(var12), ItemStack.EMPTY);
         if (var0.addItem(var14)) {
            var11++;
         } else {
            // 小偷背包满了：把没偷走的还回去
            var8.set(var7.get(var12), var14);
         }
      }

      var6.containerMenu.broadcastChanges();
      THIEF_COOLDOWN.put(var0.getUUID(), var1 + skillCooldown(var0, 180000L));
      var0.sendSystemMessage(
         Component.translatable("hexbingo.msg.thief_cast", new Object[]{var6.getDisplayName(), Component.literal(Integer.toString(var11))})
            .withStyle(ChatFormatting.LIGHT_PURPLE)
      );
      var6.sendSystemMessage(
         Component.translatable("hexbingo.msg.thief_stolen", new Object[]{Component.literal(Integer.toString(var11))})
            .withStyle(ChatFormatting.DARK_PURPLE)
      );
      return true;
   }

   // 潘是对的：一次性重掷全队所有海克斯
   private static void givePanItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "潘是对的")) {
         var0.addItem(questItem(Items.NETHER_STAR, "潘是对的", "hexbingo.item.pan.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.pan_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   public static boolean castPanIsRight(ServerPlayer var0, ItemStack var1) {
      if (!hasHex(var0, "pan_is_right") || PAN_USED.contains(var0.getUUID())) {
         return false;
      }

      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return false;
      }

      Team var3 = team(var0);
      if (var3 == null) {
         rerollHexes(var0);
      } else {
         for (ServerPlayer var4 : onlineTeamPlayers(var2, var3)) {
            rerollHexes(var4);
         }
      }

      // 一次性道具：使用后消耗且不再补发
      var1.shrink(1);
      PAN_USED.add(var0.getUUID());
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.pan_cast").withStyle(ChatFormatting.LIGHT_PURPLE));
      return true;
   }

   // 战利品猎人：击杀生物 25% 概率在死亡位置生成原版战利品箱
   private static void lootHunterDrop(ServerPlayer var0, LivingDropsEvent var1, ServerLevel var2) {
      if (ThreadLocalRandom.current().nextDouble() >= 0.25) {
         return;
      }

      ThreadLocalRandom var3 = ThreadLocalRandom.current();
      BlockPos var4 = var1.getEntity().blockPosition();
      boolean var5 = false;

      for (int var6 = 0; var6 < 16 && !var5; var6++) {
         BlockPos var7 = var4.offset(var3.nextInt(5) - 2, var3.nextInt(3), var3.nextInt(5) - 2);
         if (canPlaceChest(var2, var7)
            && !var2.getBlockState(var7.below()).isAir()) {
            var2.setBlockAndUpdate(var7, Blocks.CHEST.defaultBlockState());
            if (var2.getBlockEntity(var7) instanceof ChestBlockEntity var8) {
               var8.setLootTable(randomVanillaLootTable(var3));
               var8.setLootTableSeed(var3.nextLong());
               var8.setChanged();
               var5 = true;
            }
         }
      }

      if (var5) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.loot_hunter").withStyle(ChatFormatting.GOLD));
      }
   }

   // ============ 服务器娘 ============
   // 每 3 分钟清扫所有在线玩家 32 格内的掉落物与敌对生物，塞进 27 格垃圾桶；
   // 敌对生物以刷怪蛋形式存入；未被清扫填满的格子用仆从大师物品池随机补满（1-32 个）。
   private static void tickServerGirl(MinecraftServer var0) {
      boolean var1 = false;

      for (ServerPlayer var3 : var0.getPlayerList().getPlayers()) {
         if (hasHex(var3, "server_girl")) {
            var1 = true;
            break;
         }
      }

      if (!var1 || !Bingo.get(var0.overworld()).running()) {
         SERVER_GIRL_NEXT_SWEEP = 0L;
         return;
      }

      long var2 = System.currentTimeMillis();
      if (SERVER_GIRL_NEXT_SWEEP == 0L) {
         SERVER_GIRL_NEXT_SWEEP = var2 + SERVER_GIRL_INTERVAL_MS;
         return;
      }

      if (var2 < SERVER_GIRL_NEXT_SWEEP) {
         return;
      }

      SERVER_GIRL_NEXT_SWEEP = var2 + SERVER_GIRL_INTERVAL_MS;
      sweepServerGirl(var0);
   }

   private static void sweepServerGirl(MinecraftServer var0) {
      // 垃圾桶满了先把旧垃圾清空，再装本轮清扫物
      boolean var1 = true;

      for (int var2 = 0; var2 < SERVER_GIRL_TRASH.getContainerSize(); var2++) {
         if (SERVER_GIRL_TRASH.getItem(var2).isEmpty()) {
            var1 = false;
            break;
         }
      }

      if (var1) {
         SERVER_GIRL_TRASH.clearContent();
      }

      ThreadLocalRandom var3 = ThreadLocalRandom.current();
      Set<Integer> var4 = new HashSet<>();

      for (ServerPlayer var6 : var0.getPlayerList().getPlayers()) {
         if (var6.level() instanceof ServerLevel var7) {
            AABB var8 = var6.getBoundingBox().inflate(SERVER_GIRL_RADIUS);

            for (ItemEntity var10 : var7.getEntitiesOfClass(ItemEntity.class, var8, var11 -> var11.isAlive() && !var11.getItem().isEmpty())) {
               if (var4.add(var10.getId()) && addServerGirlItem(var10.getItem().copy())) {
                  var10.discard();
               }
            }

            for (Monster var13 : var7.getEntitiesOfClass(Monster.class, var8, var14 -> var14.isAlive() && !isServerGirlProtected(var14))) {
               if (var4.add(var13.getId())) {
                  Optional<Holder<Item>> var15 = SpawnEggItem.byId(var13.getType());
                  if (var15.isPresent() && addServerGirlItem(new ItemStack(var15.get().value()))) {
                     var13.discard();
                  }
               }
            }
         }
      }

      // 没装满的格子用仆从大师全物品池补满，数量 1-32
      for (int var16 = 0; var16 < SERVER_GIRL_TRASH.getContainerSize(); var16++) {
         if (SERVER_GIRL_TRASH.getItem(var16).isEmpty()) {
            Item var18 = randomPetItem();
            if (var18 != null) {
               ItemStack var19 = new ItemStack(var18);
               int var20 = Math.min(32, Math.max(1, var19.getMaxStackSize()));
               var19.setCount(1 + var3.nextInt(var20));
               SERVER_GIRL_TRASH.setItem(var16, var19);
            }
         }
      }

      SERVER_GIRL_TRASH.setChanged();
      Component var17 = Component.translatable("hexbingo.msg.server_girl_full").withStyle(ChatFormatting.AQUA);

      for (ServerPlayer var21 : var0.getPlayerList().getPlayers()) {
         var21.sendSystemMessage(var17);
      }
   }

   private static boolean addServerGirlItem(ItemStack var0) {
      for (int var1 = 0; var1 < SERVER_GIRL_TRASH.getContainerSize(); var1++) {
         if (SERVER_GIRL_TRASH.getItem(var1).isEmpty()) {
            SERVER_GIRL_TRASH.setItem(var1, var0);
            return true;
         }
      }

      return false;
   }

   // 幼龙/成年龙的幻翼、精怪魔法小动物、蝙蝠形态、仆从大师宠物等带标记实体不清扫
   private static boolean isServerGirlProtected(Entity var0) {
      if (var0.entityTags().contains(DRAGON_TAG) || DRAGON_PETS.containsValue(var0)) {
         return true;
      }

      if (FAE_DISGUISES.containsValue(var0) || BAT_DISGUISES.containsValue(var0) || PETS.containsValue(var0)) {
         return true;
      }

      for (List<Entity> var2 : SUMMONED_PETS.values()) {
         if (var2.contains(var0)) {
            return true;
         }
      }

      return false;
   }

   private static void announceServerGirlPick(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         Component var2 = Component.translatable("hexbingo.msg.server_girl_pick").withStyle(ChatFormatting.AQUA);

         for (ServerPlayer var3 : var1.getPlayerList().getPlayers()) {
            var3.sendSystemMessage(var2);
         }
      }
   }

   private static boolean serverGirlActive(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null || !Bingo.get(var1.overworld()).running()) {
         return false;
      }

      for (ServerPlayer var3 : var1.getPlayerList().getPlayers()) {
         if (hasHex(var3, "server_girl")) {
            return true;
         }
      }

      return false;
   }

   public static boolean openServerGirlTrash(ServerPlayer var0) {
      if (!serverGirlActive(var0)) {
         return false;
      }

      var0.openMenu(
         new SimpleMenuProvider(
            (var1, var2, var3) -> ChestMenu.threeRows(var1, var2, SERVER_GIRL_TRASH),
            Component.translatable("hexbingo.trash.title")
         )
      );
      return true;
   }

   // 兄弟你好香：给予一个嗅探兽可孵化的蛋
   private static void giveSnifferEgg(ServerPlayer var0) {
      var0.addItem(markHexGranted(new ItemStack(Items.SNIFFER_EGG)));
      var0.sendSystemMessage(Component.translatable("hexbingo.msg.sniffer_egg").withStyle(ChatFormatting.GOLD));
   }

   // 临门一脚：判断队伍是否只差 1 格就能成线
   private static boolean isNearLine(Team var0, int var1) {
      int var2 = (int)Math.sqrt(var1);
      if (var2 * var2 != var1 || var2 < 2) {
         return false;
      }

      for (int var3 = 0; var3 < var2; var3++) {
         int var4 = 0;
         int var5 = 0;

         for (int var6 = 0; var6 < var2; var6++) {
            if (var0.completed(var3 * var2 + var6)) {
               var4++;
            }
            if (var0.completed(var6 * var2 + var3)) {
               var5++;
            }
         }

         if (var4 == var2 - 1 || var5 == var2 - 1) {
            return true;
         }
      }

      int var7 = 0;
      int var8 = 0;

      for (int var9 = 0; var9 < var2; var9++) {
         if (var0.completed(var9 * var2 + var9)) {
            var7++;
         }
         if (var0.completed(var9 * var2 + (var2 - 1 - var9))) {
            var8++;
         }
      }

      return var7 == var2 - 1 || var8 == var2 - 1;
   }

   // 卡牌重铸：把本队已完成任务的内容重新随机（换成卡池里未出现的新任务），保持已完成状态
   private static void recastCard(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      Bingo var2 = Bingo.get(var1.overworld());
      Team var3 = var2.getTeam(var0);
      if (var3 == null || !var2.running()) {
         return;
      }

      ArrayList<Task> var4 = new ArrayList<>(var2.tasks());
      int var5 = var4.size();
      if (var5 == 0) {
         return;
      }

      ArrayList<Task> var6 = new ArrayList<>();

      for (GameTasks var8 : GameTasks.gameTasks().values()) {
         var8.getBingoTasks().ifLeft(var6::addAll);
      }

      LinkedHashMap<String, Task> var9 = new LinkedHashMap<>();

      for (Task var10 : var6) {
         if (var10 != null && var10 != Task.EMPTY) {
            var9.putIfAbsent(var10.contentName(var1).getString(), var10);
         }
      }

      for (Task var20 : var4) {
         var9.remove(var20.contentName(var1).getString());
      }

      if (var9.isEmpty()) {
         return;
      }

      ArrayList<Task> var11 = new ArrayList<>(var9.values());
      ThreadLocalRandom var12 = ThreadLocalRandom.current();
      int var13 = 0;

      for (int var14 = 0; var14 < var5 && !var11.isEmpty(); var14++) {
         if (var3.completed(var14) && !taskShieldedByAnyTeam(var2, (Task)var4.get(var14))) {
            Task var15 = (Task)var4.get(var14);
            Task var16 = (Task)var11.remove(var12.nextInt(var11.size()));
            var4.set(var14, var16);
            var13++;
         }
      }

      if (var13 > 0) {
         var2.setTasks(var4);
         var2.markDirty(true);
         var2.checkWin();
         var0.sendSystemMessage(
            Component.translatable("hexbingo.msg.card_recast", new Object[]{Component.literal(Integer.toString(var13))})
               .withStyle(ChatFormatting.LIGHT_PURPLE)
         );
      }
   }

   // 封印：一次性技能道具。右键打开卡面选择一个任务，全服玩家都无法完成它（卡面不变，格子上画屏障图标）
   private static void giveSealItem(ServerPlayer var0) {
      if (!SEAL_USED.contains(var0.getUUID()) && !hasNamedItem(var0, "封印")) {
         var0.addItem(questItem(Items.BARRIER, "封印", "hexbingo.item.seal.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.seal_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   public static boolean sealReady(ServerPlayer var0) {
      return hasHex(var0, "seal") && !SEAL_USED.contains(var0.getUUID()) && hasNamedItem(var0, "封印");
   }

   public static boolean isSealed(MinecraftServer var0, int var1) {
      return HexGameData.get(var0).sealedSlots().contains(var1);
   }

   public static void applySeal(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 != null && hasHex(var0, "seal") && sealReady(var0)) {
         Bingo var3 = Bingo.get(var2.overworld());
         HexGameData var6 = HexGameData.get(var2);
         if (var1 >= 0 && var1 < var3.tasks().size() && !var6.sealedSlots().contains(var1)) {
            if (taskShieldedByAnyTeam(var3, var3.task(var1))) {
               var0.sendSystemMessage(Component.translatable("hexbingo.msg.task_shield_block").withStyle(ChatFormatting.RED));
               return;
            }

            var6.sealSlot(var1);
            SEAL_USED.add(var0.getUUID());
            consumeNamedItem(var0, "封印");
            sendSealSync(var2);
            Component var4 = var3.task(var1).contentName(var2);
            Component var5 = Component.translatable("hexbingo.msg.seal_cast", var0.getDisplayName(), var4).withStyle(ChatFormatting.RED);

            for (ServerPlayer var7 : var2.getPlayerList().getPlayers()) {
               var7.sendSystemMessage(var5);
            }
         }
      }
   }

   private static void sendSealSync(MinecraftServer var0) {
      Set<Integer> var5 = HexGameData.get(var0).sealedSlots();
      int[] var1 = new int[var5.size()];
      int var2 = 0;

      for (int var3 : var5) {
         var1[var2++] = var3;
      }

      PacketDistributor.sendToAllPlayers(new HexSealPayload(var1), new CustomPacketPayload[0]);
   }

   public static void syncSealsTo(MinecraftServer var0, ServerPlayer var1) {
      Set<Integer> var5 = HexGameData.get(var0).sealedSlots();
      int[] var2 = new int[var5.size()];
      int var3 = 0;

      for (int var4 : var5) {
         var2[var3++] = var4;
      }

      PacketDistributor.sendToPlayer(var1, new HexSealPayload(var2), new CustomPacketPayload[0]);
   }

   /** 由 BingoTaskEvent 调用；命中被封印任务时立即退回并返回 true。 */
   public static boolean handleSeal(BingoTaskEvent var0) {
      MinecraftServer var5 = var0.getLevel().getServer();
      if (var5 == null) {
         return false;
      }

      Set<Integer> var7 = HexGameData.get(var5).sealedSlots();
      if (var7.isEmpty()) {
         return false;
      }

      Bingo var1 = var0.getBingo();
      int var2 = -1;

      for (int var3 = 0; var3 < var1.tasks().size(); var3++) {
         if (var1.task(var3) == var0.getTask()) {
            var2 = var3;
            break;
         }
      }

      if (var2 < 0 || !var7.contains(var2)) {
         return false;
      }

      Team var4 = var1.getTeam(var0.getPlayer());
      if (var4 != null) {
         uncompleteSlot(var5, var1, var4, var2);
         // 封印期间该格对本队上锁：否则持续生效的药水效果（每次刷新都会触发 MobEffectEvent.Added）
         // 会每 tick/每秒重新完成任务并再次被退回，形成无限消息风暴把服务器卡死
         lockBlockedSlot(var4, var2);
         Component var6 = Component.translatable("hexbingo.msg.seal_blocked", var0.getTask().contentName(var5)).withStyle(ChatFormatting.RED);

         for (ServerPlayer var8 : var5.getPlayerList().getPlayers()) {
            var8.sendSystemMessage(var6);
         }
      }

      return true;
   }

   // 隐藏夹层：开战利品箱有 15% 概率在身边生成一个随机战利品箱（HexEvents 右键战利品箱时调用）
   public static void tryHiddenPocket(ServerPlayer var0) {
      if (ThreadLocalRandom.current().nextDouble() < 0.15) {
         spawnVanillaLootChest(var0);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.hidden_pocket").withStyle(ChatFormatting.GOLD));
      }
   }

   // 全是我的：一次性技能。右键道具打开任务选择，选中后锁定其他所有队伍的这一格（自己队伍不受影响）。
   private static void giveAllMineItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "全是我的") && hasFreeSlot(var0)) {
         var0.addItem(questItem(Items.BARRIER, "全是我的", "hexbingo.item.all_mine.lore"));
         HexManager.openTaskPick(var0, "mine");
      }
   }

   private static boolean allMineUsedFor(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      return var1 != null && HexGameData.get(var1).allMineUsed().contains(var0.getUUID());
   }

   public static boolean allMineReady(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      return var1 != null && hasHex(var0, "all_mine") && !HexGameData.get(var1).allMineUsed().contains(var0.getUUID());
   }

   public static void applyAllMine(ServerPlayer var0, int var1) {
      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null || !allMineReady(var0)) {
         return;
      }

      Bingo var3 = Bingo.get(var2.overworld());
      Team var4 = var3.getTeam(var0);
      if (var4 == null || var1 < 0 || var1 >= var3.tasks().size() || var3.task(var1) == Task.EMPTY) {
         return;
      }

      // 任务护盾：受保护的任务无法被锁定
      if (taskShieldedByAnyTeam(var3, var3.task(var1))) {
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.task_shield_block").withStyle(ChatFormatting.RED));
         return;
      }

      HexGameData var5x = HexGameData.get(var2);
      var5x.addAllMineUsed(var0.getUUID());

      // 记录被锁定的格子并同步客户端（卡面右下角画小锁）
      var5x.addAllMineLock(var1);
      sendAllMineLockSync(var2);

      // 消耗掉「全是我的」道具
      for (int var5 = 0; var5 < var0.getInventory().getContainerSize(); var5++) {
         ItemStack var6 = var0.getInventory().getItem(var5);
         if (!var6.isEmpty() && var6.getHoverName().getString().equals("全是我的")) {
            var0.getInventory().setItem(var5, ItemStack.EMPTY);
            break;
         }
      }

      // 锁定其他所有队伍的这一格
      for (Team var7 : var3.getTeams()) {
         if (var7 != var4 && !var7.locked(var1)) {
            var7.lock(var1);
            var7.setDirty();
         }
      }

      var3.setDirty();
      Component var8 = var3.task(var1).contentName(var2);
      Component var9 = Component.translatable("hexbingo.msg.all_mine_cast", var0.getDisplayName(), var8).withStyle(ChatFormatting.LIGHT_PURPLE);

      for (ServerPlayer var11 : var2.getPlayerList().getPlayers()) {
         var11.sendSystemMessage(var9);
      }
   }

   private static void sendAllMineLockSync(MinecraftServer var0) {
      Set<Integer> var5 = HexGameData.get(var0).allMineLocks();
      int[] var1 = new int[var5.size()];
      int var2 = 0;

      for (int var3 : var5) {
         var1[var2++] = var3;
      }

      PacketDistributor.sendToAllPlayers(new HexAllMineLockPayload(var1), new CustomPacketPayload[0]);
   }

   public static void syncAllMineLocksTo(MinecraftServer var0, ServerPlayer var1) {
      Set<Integer> var5 = HexGameData.get(var0).allMineLocks();
      int[] var2 = new int[var5.size()];
      int var3 = 0;

      for (int var4 : var5) {
         var2[var3++] = var4;
      }

      PacketDistributor.sendToPlayer(var1, new HexAllMineLockPayload(var2), new CustomPacketPayload[0]);
   }

   // 钓鱼佬：发放海之眷顾 X 且不可破坏的鱼竿；钓鱼掉落改为随机物品（仆从大师同款池，除鱼外）
   private static void giveFishermanRod(ServerPlayer var0) {
      if (!hasNamedItem(var0, "钓鱼佬")) {
         ItemStack var1 = questItem(Items.FISHING_ROD, "钓鱼佬", "hexbingo.item.fisherman.lore");
         Registry<Enchantment> var2 = var0.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         var1.enchant(var2.wrapAsHolder(var2.getValueOrThrow(Enchantments.LUCK_OF_THE_SEA)), 10);
         var1.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
         var0.addItem(var1);
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.fisherman").withStyle(ChatFormatting.GOLD));
      }
   }

   public static void fishermanLoot(ItemFishedEvent var0) {
      // NeoForge 的 ItemFishedEvent 只保存原版掉落列表的副本，原版 retrieve 仍遍历原始列表，
      // 改 getDrops() 不会影响实际掉落——必须取消原版掉落（鱼），再按原版手感自己生成物品。
      FishingHook var1 = var0.getHookEntity();
      Player var2 = var0.getEntity();
      Level var3 = var1.level();
      if (var3.isClientSide()) {
         return;
      }

      var0.setCanceled(true);
      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      int var5 = 1 + var4.nextInt(2);

      for (int var6 = 0; var6 < var5; var6++) {
         Item var7 = randomFishingItem();
         if (var7 != null) {
            ItemEntity var8 = new ItemEntity(var3, var1.getX(), var1.getY(), var1.getZ(), new ItemStack(var7));
            double var9 = var2.getX() - var1.getX();
            double var10 = var2.getY() - var1.getY();
            double var11 = var2.getZ() - var1.getZ();
            var8.setDeltaMovement(
               var9 * 0.1,
               var10 * 0.1 + Math.sqrt(Math.sqrt(var9 * var9 + var10 * var10 + var11 * var11)) * 0.08,
               var11 * 0.1
            );
            var3.addFreshEntity(var8);
            var3.addFreshEntity(new ExperienceOrb(var3, var2.getX(), var2.getY() + 0.5, var2.getZ() + 0.5, var4.nextInt(6) + 1));
         }
      }

      // 注意：不额外调用 damageRodBy——取消后原版会按事件初始耐久消耗（1 点）扣鱼竿耐久，重复调用会双倍掉耐久
   }

   // 从仆从大师全物品池随机取一个物品，排除鱼（重试几次）
   private static Item randomFishingItem() {
      for (int var0 = 0; var0 < 8; var0++) {
         Item var1 = randomPetItem();
         if (var1 != null && var1 != Items.COD && var1 != Items.SALMON && var1 != Items.TROPICAL_FISH && var1 != Items.PUFFERFISH) {
            return var1;
         }
      }

      return null;
   }

   // 结束了！：该队伍是否有成员拥有此海克斯
   private static boolean teamOwnsEnded(ServerPlayer var0, Team var1) {
      if (var1 == null) {
         return false;
      }

      MinecraftServer var2 = var0.level().getServer();
      if (var2 == null) {
         return false;
      }

      for (UUID var3 : var1.getPlayers()) {
         ServerPlayer var4 = var2.getPlayerList().getPlayer(var3);
         if (var4 != null && hasHex(var4, "ended")) {
            return true;
         }
      }

      return false;
   }

   // 结束了！：拥有者的队伍在末地失去无敌保护，末影人/末影龙/摔落等伤害正常生效
   public static boolean endedTeamInEnd(ServerPlayer var0) {
      return var0.level().dimension() == Level.END && teamOwnsEnded(var0, team(var0));
   }

   // 结束了！：击杀末影龙直接结束当前比赛，击杀者的队伍获胜
   private static void endGameWithWin(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 == null) {
         return;
      }

      Bingo var2 = Bingo.get(var1.overworld());
      if (!var2.running()) {
         return;
      }

      Team var3 = team(var0);
      if (var3 == null) {
         return;
      }

      try {
         Method var4 = Bingo.class.getDeclaredMethod("setWin", Team.class);
         var4.setAccessible(true);
         var4.invoke(var2, var3);
      } catch (Exception var5) {
         // 反射失败兜底：直接停赛
         var2.stop();
      }

      for (ServerPlayer var7 : var1.getPlayerList().getPlayers()) {
         var7.sendSystemMessage(Component.translatable("hexbingo.msg.ended_win", var3.getName()).withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   // 拾荒者：破坏方块有 3% 概率额外掉落自身（在 blockDrops 中调用）
   private static void scavengerDrop(ServerPlayer var0, BlockDropsEvent var1) {
      if (ThreadLocalRandom.current().nextDouble() < 0.03) {
         Item var2 = var1.getState().getBlock().asItem();
         if (var2 != Items.AIR) {
            var1.getDrops()
               .add(
                  new ItemEntity(
                     var1.getLevel(),
                     var1.getPos().getX() + 0.5,
                     var1.getPos().getY() + 0.5,
                     var1.getPos().getZ() + 0.5,
                     new ItemStack(var2)
                  )
               );
         }
      }
   }

   // 洗牌：所有队伍卡面位置随机重排，完成/锁定状态跟随任务
   private static void cardShuffle(ServerPlayer var0) {
      MinecraftServer var1 = var0.level().getServer();
      if (var1 != null) {
         Bingo var2 = Bingo.get(var1.overworld());
         int var3 = var2.tasks().size();
         if (var3 > 1) {
            ArrayList<Task> var4 = new ArrayList<>(var2.tasks());
            int[] var5 = new int[var3];
            // 任务护盾：受保护的任务不参与洗牌，保留在原位
            ArrayList<Integer> var22 = new ArrayList<>();

            for (int var6 = 0; var6 < var3; var6++) {
               var5[var6] = var6;
               if (!taskShieldedByAnyTeam(var2, (Task)var4.get(var6))) {
                  var22.add(var6);
               }
            }

            ThreadLocalRandom var15 = ThreadLocalRandom.current();

            for (int var7 = var22.size() - 1; var7 > 0; var7--) {
               int var8 = var15.nextInt(var7 + 1);
               int var9 = (Integer)var22.get(var7);
               var22.set(var7, (Integer)var22.get(var8));
               var22.set(var8, var9);
            }

            int var23 = 0;

            for (int var24 = 0; var24 < var3; var24++) {
               if (!taskShieldedByAnyTeam(var2, (Task)var4.get(var24))) {
                  var5[var24] = (Integer)var22.get(var23++);
               }
            }

            ArrayList<Task> var16 = new ArrayList<>(var3);

            for (int var10 = 0; var10 < var3; var10++) {
               var16.add(var4.get(var5[var10]));
            }

            var2.setTasks(var16);

            for (Team var17 : var2.getTeams()) {
               boolean[] var18 = new boolean[var3];
               boolean[] var19 = new boolean[var3];

               for (int var11 = 0; var11 < var3; var11++) {
                  var18[var11] = var17.completed(var11);
                  var19[var11] = var17.locked(var11);
               }

               var17.resetCompleted();
               var17.resetLocked();

               for (int var12 = 0; var12 < var3; var12++) {
                  if (var18[var5[var12]]) {
                     var17.complete(var12);
                  }

                  if (var19[var5[var12]]) {
                     var17.lock(var12);
                  }
               }
            }

            // 洗牌后同步迁移按“格子下标”记录的状态，避免封印/小锁/预支胜利/目标封锁指向错误任务
            int[] var25 = new int[var3];

            for (int var26 = 0; var26 < var3; var26++) {
               var25[var5[var26]] = var26;
            }

            Set<Integer> var27 = new HashSet<>();

            for (int var28 : HexGameData.get(var1).sealedSlots()) {
               if (var28 >= 0 && var28 < var3) {
                  var27.add(var25[var28]);
               }
            }

            HexGameData.get(var1).setSealed(var27);
            Set<Integer> var29 = new HashSet<>();

            for (int var30 : HexGameData.get(var1).allMineLocks()) {
               if (var30 >= 0 && var30 < var3) {
                  var29.add(var25[var30]);
               }
            }

            HexGameData.get(var1).setAllMineLocks(var29);

            for (HexEffects.AdvanceState var31 : ADVANCES) {
               if (var31.slot >= 0 && var31.slot < var3) {
                  var31.slot = var25[var31.slot];
               }
            }

            if (OBJECTIVE_DENY != null && OBJECTIVE_DENY.taskIndex() >= 0 && OBJECTIVE_DENY.taskIndex() < var3) {
               OBJECTIVE_DENY = new HexEffects.DenyState(var25[OBJECTIVE_DENY.taskIndex()], OBJECTIVE_DENY.until());
            }

            if (!DENY_LOCKED.isEmpty()) {
               Map<DyeColor, Integer> var32 = new HashMap<>();

               for (Map.Entry<DyeColor, Integer> var33 : DENY_LOCKED.entrySet()) {
                  int var34 = var33.getValue();
                  if (var34 >= 0 && var34 < var3) {
                     var32.put(var33.getKey(), var25[var34]);
                  }
               }

               DENY_LOCKED.clear();
               DENY_LOCKED.putAll(var32);
            }

            sendSealSync(var1);
            sendAllMineLockSync(var1);
            var2.markDirty(true);
            var2.checkWin();
            Component var20 = Component.translatable("hexbingo.msg.card_shuffle").withStyle(ChatFormatting.LIGHT_PURPLE);

            for (ServerPlayer var21 : var1.getPlayerList().getPlayers()) {
               var21.sendSystemMessage(var20);
            }
         }
      }
   }

   // 镜像复制：打开最近队伍的海克斯列表（UI 在 HexManager 中发送）
   private static void giveMirrorItem(ServerPlayer var0) {
      if (!hasNamedItem(var0, "镜像复制")) {
         var0.addItem(questItem(Items.ECHO_SHARD, "镜像复制", "hexbingo.item.mirror.lore"));
         var0.sendSystemMessage(Component.translatable("hexbingo.msg.mirror_item").withStyle(ChatFormatting.LIGHT_PURPLE));
      }
   }

   public static boolean castMirror(ServerPlayer var0, ItemStack var1) {
      if (!hasHex(var0, "mirror_hex") || MIRROR_USED.contains(var0.getUUID())) {
         return true;
      }

      if (!HexManager.openMirror(var0)) {
         return false;
      }

      // 一次性道具：选中列表弹出即消耗，之后不再补发
      var1.shrink(1);
      MIRROR_USED.add(var0.getUUID());
      return true;
   }

   public static int killStacks(UUID var0) {
      return KILL_STACKS.getOrDefault(var0, 0);
   }

   public static void clearNewStates(MinecraftServer var0) {
      SERVER_GIRL_TRASH.clearContent();
      SERVER_GIRL_NEXT_SWEEP = 0L;
      METEORS.clear();
      discardMeteorSkeletons(var0);
      BLIND_COOLDOWN.clear();
      MIDAS_COOLDOWN.clear();
      BAT_UNTIL.clear();
      BAT_COOLDOWN.clear();
      BAT_DISGUISES.clear();
      MIND_CONTROL.clear();
      MIND_COOLDOWN.clear();
      OBJECTIVE_DENY = null;
      DENY_LOCKED.clear();
      DENY_COOLDOWN.clear();
      XRAY_UNTIL.clear();
      XRAY_COOLDOWN.clear();
      SHRINK_UNTIL.clear();
      SHRINK_COOLDOWN.clear();
      THIEF_COOLDOWN.clear();
      CORRUPT_COOLDOWN.clear();
      STEAL_OMEN_COOLDOWN.clear();
      STEAL_OMEN_LAST_HIT.clear();
      PAN_USED.clear();
      HexGameData.get(var0).clearSealed();
      SEAL_USED.clear();

      for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
         removeGrantedItems(var2);
         endEndExile(var2, false);
         endSwordFly(var2, false);
         clearXrayMarkers(var2);
         applyShrinkModifiers(var2, false);
      }

      HexGameData.get(var0).clearAllMineLocks();
      HexGameData.get(var0).clearAllMineUsed();
      sendSealSync(var0);
      sendAllMineLockSync(var0);
      FEAST_SCALE.clear();

      END_EXILE.clear();
      discardAllXrayMarkers();
      restoreAllBeacons();
      TASK_SHIELDS.clear();
      // 踏剑飞行：在线玩家已在上方循环中还原，这里清掉离线玩家的残留状态
      SWORD_FLY_ON.clear();
      SWORD_FLY_SAVED_SPEED.clear();
      SWORD_FLY_CONSUME.clear();
      SWORD_FLY_DISPLAYS.values().forEach(Entity::discard);
      SWORD_FLY_DISPLAYS.clear();
      SWORD_FLY_DISPLAY_ITEM.clear();

      // 黑石行者：对局结束把未还原的临时黑石（含开裂预警状态）还原回岩浆
      for (HexEffects.BlackstoneEntry var7 : BLACKSTONE_PENDING) {
         if (var7.level.isLoaded(var7.pos)) {
            BlockState var8 = var7.level.getBlockState(var7.pos);
            if (var8.is(Blocks.BLACKSTONE) || var8.is(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS)) {
               var7.level.setBlockAndUpdate(var7.pos, Blocks.LAVA.defaultBlockState());
            }
         }
      }

      BLACKSTONE_PENDING.clear();

      for (TamableAnimal var3 : PETS.values()) {
         var3.discard();
      }

      PETS.clear();
      PET_TIMER.clear();
      PET_DISMISSED.clear();
      discardAllStrayPets(var0);
      QUAKES.clear();
      BLANK_USED.clear();
      ADVANCES.clear();

      for (Phantom var5 : DRAGON_PETS.values()) {
         var5.discard();
      }

      DRAGON_PETS.clear();
      DRAGON_ANGLES.clear();
      DRAGON_SOUND_TIMER.clear();
      // 全局一次性标记与临时状态随对局重置清空
      // 夺金：已移除
      // GOLD_RUSH.clear();
      BEE_TARGETS.clear();
      HEX_BEES.clear();
      returnAllBanished(var0);

      for (HexEffects.EggIncubation var6 : new ArrayList<>(INCUBATIONS)) {
         cancelIncubation(var6.owner, true);
      }

      INCUBATIONS.clear();

      // 清理历史上遗留在世界里的精怪魔法伪装
      for (ServerLevel var2 : var0.getAllLevels()) {
         for (Entity var4 : var2.getAllEntities()) {
            if (var4.getCustomName() != null
               && (var4.getCustomName().getString().equals("精怪魔法")
                  || var4.getCustomName().getString().equals("蝙蝠形态")
                  || var4.getCustomName().getString().equals("幼龙"))) {
               var4.discard();
            }
         }
      }
   }

   private HexEffects() {
   }

   private static final class MeteorState {
      private final ServerLevel level;
      private final double x;
      private double y;
      private final double z;
      private final int targetY;
      private final int radius;
      private final UUID owner;

      private MeteorState(ServerLevel var0, double var1, double var2, double var3, int var4, int var5, UUID var6) {
         this.level = var0;
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.targetY = var4;
         this.radius = var5;
         this.owner = var6;
      }
   }

   private static final class QuakeState {
      private final ServerLevel level;
      private final List<BlockPos> blocks;
      private int index;

      private QuakeState(ServerLevel var0, List<BlockPos> var1) {
         this.level = var0;
         this.blocks = var1;
      }
   }

   private static final class AdvanceState {
      private final Team team;
      private int slot;
      private final long until;
      private boolean genuine;

      private AdvanceState(Team var0, int var1, long var2) {
         this.team = var0;
         this.slot = var1;
         this.until = var2;
      }
   }

   private static final class EggIncubation {
      private final UUID owner;
      private final ServerLevel level;
      private BlockPos pos;
      private long readyAt;
      private Display.TextDisplay display;
      private int lastSecond = -1;
      private int missingTicks;

      private EggIncubation(UUID var0, ServerLevel var1, BlockPos var2, long var3, Display.TextDisplay var5) {
         this.owner = var0;
         this.level = var1;
         this.pos = var2;
         this.readyAt = var3;
         this.display = var5;
      }
   }

   private record TeleportOrigin(
      ResourceKey<Level> dimension,
      double x,
      double y,
      double z
   ) {
   }

   private record ExileState(
      ResourceKey<Level> dimension,
      double x,
      double y,
      double z,
      float yaw,
      float pitch,
      long until,
      double endX,
      double endY,
      double endZ
   ) {
   }

   private record MindState(UUID target, long until, double x, double y, double z) {
   }

   private record DenyState(int taskIndex, long until) {
   }

   private static final class BeaconState {
      private final ServerLevel level;
      private final BlockPos pos;
      private final Map<BlockPos, BlockState> backup;

      private BeaconState(ServerLevel var0, BlockPos var1, Map<BlockPos, BlockState> var2) {
         this.level = var0;
         this.pos = var1;
         this.backup = var2;
      }
   }

   private static final class BanishState {
      private final ResourceKey<Level> dimension;
      private final double x;
      private final double y;
      private final double z;
      private final float yaw;
      private final float pitch;
      private final long until;

      private BanishState(ResourceKey<Level> var0, double var1, double var2, double var3, float var4, float var5, long var6) {
         this.dimension = var0;
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.yaw = var4;
         this.pitch = var5;
         this.until = var6;
      }
   }

   private static final class BoomerangState {
      private final ItemEntity entity;
      private final Vec3 direction;
      private int ticks;

      private BoomerangState(ItemEntity var1, Vec3 var2, int var3) {
         this.entity = var1;
         this.direction = var2;
         this.ticks = var3;
      }
   }

   private static final class DashState {
      private final long endsAt;
      private final double y;
      private double dirX;
      private double dirZ;
      private double moved;
      private int blocks;
      private int mobs;
      private final Set<UUID> hit = new HashSet<>();

      private DashState(long var1, double var3, double var5, double var7) {
         this.endsAt = var1;
         this.y = var3;
         this.dirX = var5;
         this.dirZ = var7;
      }
   }

   private static final class HomeguardState {
      private int runTicks;
      private int idleTicks;
      private int amplifier;
      private double lastX;
      private double lastZ;
      private boolean initialized;
   }

   private record Temp(float value, long until) {
      private boolean active() {
         return System.currentTimeMillis() < this.until;
      }
   }

   private static final class TransformState {
      private final List<ItemStack> snapshot;
      private final long until;

      private TransformState(List<ItemStack> var1, long var2) {
         this.snapshot = var1;
         this.until = var2;
      }
   }

   private static final class SoulState {
      private final ServerLevel level;
      private final double x;
      private final double y;
      private final double z;
      private final float yaw;
      private final float pitch;
      private final GameType mode;
      private final long until;

      private SoulState(ServerLevel var1, double var2, double var4, double var6, float var8, float var9, GameType var10, long var11) {
         this.level = var1;
         this.x = var2;
         this.y = var4;
         this.z = var6;
         this.yaw = var8;
         this.pitch = var9;
         this.mode = var10;
         this.until = var11;
      }
   }

   private static final class TrapRoom {
      private final UUID firstId;
      private final UUID secondId;
      private final ServerLevel firstLevel;
      private final ServerLevel secondLevel;
      private final Vec3 firstHome;
      private final Vec3 secondHome;
      private final float firstYaw;
      private final float firstPitch;
      private final float secondYaw;
      private final float secondPitch;
      private final ServerLevel roomLevel;
      private final Map<BlockPos, BlockState> backup = new HashMap<>();
      private final int centerX;
      private final int centerZ;
      private final int floorY;
      private int ticks;
      private boolean pvpOccurred;
      private boolean pvpWasAllowed = true;
      private boolean pvpRestored;
      private UUID loserId;
      private UUID releasedId;
      private int penaltyTicks;
      private boolean penaltyStarted;

      private TrapRoom(ServerPlayer var1, ServerPlayer var2, ServerLevel var3, int var4, int var5, int var6) {
         this.firstId = var1.getUUID();
         this.secondId = var2.getUUID();
         this.firstLevel = var1.level();
         this.secondLevel = var2.level();
         this.firstHome = var1.position();
         this.secondHome = var2.position();
         this.firstYaw = var1.getYRot();
         this.firstPitch = var1.getXRot();
         this.secondYaw = var2.getYRot();
         this.secondPitch = var2.getXRot();
         this.roomLevel = var3;
         this.centerX = var4;
         this.centerZ = var5;
         this.floorY = var6;
      }

      private boolean involves(UUID var1) {
         return this.firstId.equals(var1) || this.secondId.equals(var1);
      }
   }
}
