package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 诱惑生物：船专属，最高 III 级。
 * 1.21.1 起附魔改为数据驱动，等级、代价、可附着物品等由
 * data/deepseeksenchant/enchantment/lure_mob.json 描述，这里只保留船的吸附逻辑。
 */
public final class LureMobEnchantment {

    public static final Map<Integer, Integer> ENCHANTED_BOATS = new ConcurrentHashMap<>();

    private static final Map<UUID, ItemStack> RECENT_BOAT_ITEMS = new ConcurrentHashMap<>();

    private static final int MAX_BOAT_PASSENGERS = 2;

    private LureMobEnchantment() {
    }

    public static void addEnchantedBoat(Boat boat, int level) {
        if (!EnchantmentToggleConfig.LURE_MOD_ENABLED.get()) {
            return;
        }
        if (boat != null && boat.isAlive()) {
            ENCHANTED_BOATS.put(boat.getId(), level);
            CompoundTag nbt = boat.getPersistentData();
            nbt.putInt("LureMobLevel", level);
            nbt.putInt("LureMobEntityId", boat.getId());
        }
    }

    public static void removeEnchantedBoat(int boatId) {
        ENCHANTED_BOATS.remove(boatId);
    }

    private static Optional<Boat> getValidBoat(Level level, int boatId) {
        if (level == null) return Optional.empty();

        Entity entity = level.getEntity(boatId);

        if (entity instanceof Boat boat) {
            if (boat.isAlive() && !boat.isRemoved()) {
                return Optional.of(boat);
            }
        }
        return Optional.empty();
    }

    private static boolean hasEmptySeat(Boat boat) {
        return boat.getPassengers().size() < MAX_BOAT_PASSENGERS;
    }

    private static int getEmptySeatCount(Boat boat) {
        return MAX_BOAT_PASSENGERS - boat.getPassengers().size();
    }

    private static boolean checkItemForEnchantment(ItemStack stack) {
        if (!EnchantmentToggleConfig.LURE_MOD_ENABLED.get()) {
            return false;
        }
        return stack.getItem() instanceof net.minecraft.world.item.BoatItem &&
                ModEnchantments.level(stack, ModEnchantments.LURE_MOB) > 0;
    }

    @EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
    public static class LureMobEnchantmentEventHandler {

        private static long lastCleanupTime = 0;

        @SubscribeEvent
        public static void onPlayerUseItem(PlayerInteractEvent.RightClickItem event) {
            if (!EnchantmentToggleConfig.LURE_MOD_ENABLED.get()) {
                return;
            }
            if (event.getLevel().isClientSide()) return;

            ItemStack stack = event.getItemStack();
            if (stack.getItem() instanceof net.minecraft.world.item.BoatItem) {
                RECENT_BOAT_ITEMS.put(event.getEntity().getUUID(), stack.copy());
            }
        }

        @SubscribeEvent
        public static void onBoatPlaced(EntityJoinLevelEvent event) {
            if (!EnchantmentToggleConfig.LURE_MOD_ENABLED.get()) {
                return;
            }
            if (event.getLevel().isClientSide()) return;

            if (event.getEntity() instanceof Boat boat) {

                CompoundTag nbt = boat.getPersistentData();
                if (nbt.contains("LureMobLevel") && nbt.contains("LureMobEntityId")) {
                    int savedLevel = nbt.getInt("LureMobLevel");
                    int savedEntityId = nbt.getInt("LureMobEntityId");
                    if (savedLevel > 0 && boat.getId() == savedEntityId) {
                        addEnchantedBoat(boat, savedLevel);
                        return;
                    }
                }

                AABB searchArea = new AABB(boat.blockPosition()).inflate(10);
                List<Player> nearbyPlayers = event.getLevel().getEntitiesOfClass(Player.class, searchArea);

                boolean foundEnchantment = false;

                for (Player player : nearbyPlayers) {
                    ItemStack recentBoatItem = RECENT_BOAT_ITEMS.get(player.getUUID());
                    if (recentBoatItem != null && recentBoatItem.getItem() instanceof net.minecraft.world.item.BoatItem) {
                        int enchantLevel = ModEnchantments.level(recentBoatItem, ModEnchantments.LURE_MOB);
                        if (enchantLevel > 0) {
                            addEnchantedBoat(boat, enchantLevel);
                            RECENT_BOAT_ITEMS.remove(player.getUUID());
                            foundEnchantment = true;
                            break;
                        }
                    }

                    ItemStack mainHand = player.getMainHandItem();
                    ItemStack offHand = player.getOffhandItem();

                    if (checkItemForEnchantment(mainHand)) {
                        int enchantLevel = ModEnchantments.level(mainHand, ModEnchantments.LURE_MOB);
                        if (enchantLevel > 0) {
                            addEnchantedBoat(boat, enchantLevel);
                            foundEnchantment = true;
                            break;
                        }
                    }

                    if (checkItemForEnchantment(offHand)) {
                        int enchantLevel = ModEnchantments.level(offHand, ModEnchantments.LURE_MOB);
                        if (enchantLevel > 0) {
                            addEnchantedBoat(boat, enchantLevel);
                            foundEnchantment = true;
                            break;
                        }
                    }
                }
            }
        }
        @SubscribeEvent
        public static void onEntityRemoved(EntityLeaveLevelEvent event) {
            if (event.getEntity() instanceof Boat boat) {
                removeEnchantedBoat(boat.getId());
            }
        }

        @SubscribeEvent
        public static void onWorldTick(LevelTickEvent.Post event) {
            if (!EnchantmentToggleConfig.LURE_MOD_ENABLED.get()) {
                // 如果附魔被禁用，清空所有数据
                if (!ENCHANTED_BOATS.isEmpty()) {
                    ENCHANTED_BOATS.clear();
                }
                return;
            }

            Level level = event.getLevel();
            if (level.isClientSide()) return;

            if (level.getGameTime() % 60 != 0) return;

            Map<Integer, Integer> boatsToProcess = new HashMap<>(ENCHANTED_BOATS);

            for (Map.Entry<Integer, Integer> entry : boatsToProcess.entrySet()) {
                int boatId = entry.getKey();
                int enchantLevel = entry.getValue();

                Optional<Boat> boatOpt = getValidBoat(level, boatId);
                if (boatOpt.isEmpty()) {
                    removeEnchantedBoat(boatId);
                    continue;
                }

                Boat boat = boatOpt.get();

                int emptySeats = getEmptySeatCount(boat);
                if (emptySeats == 0) {
                    continue;
                }

                double range = 8 + enchantLevel * 3;
                AABB area = new AABB(boat.blockPosition()).inflate(range);

                List<LivingEntity> nearbyMobs = level.getEntitiesOfClass(LivingEntity.class, area)
                        .stream()
                        .filter(e -> !(e instanceof Player) && e.isAlive() && !e.isPassenger())
                        .collect(Collectors.toList());

                if (nearbyMobs.isEmpty()) continue;

                int mobsToAttract = Math.min(emptySeats, nearbyMobs.size());

                Collections.shuffle(nearbyMobs);
                List<LivingEntity> targets = nearbyMobs.subList(0, mobsToAttract);

                for (LivingEntity target : targets) {

                    Vec3 boatPos = boat.position();
                    target.teleportTo(boatPos.x, boatPos.y + 0.5, boatPos.z);

                    target.startRiding(boat, true);

                    emptySeats--;
                    if (emptySeats == 0) {
                        break;
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Post event) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastCleanupTime > 30000) {
                RECENT_BOAT_ITEMS.entrySet().removeIf(entry -> entry.getValue().isEmpty());
                lastCleanupTime = currentTime;
            }
        }

        @SubscribeEvent
        public static void onServerStarting(ServerStartingEvent event) {
            ENCHANTED_BOATS.clear();
            RECENT_BOAT_ITEMS.clear();
        }
        @SubscribeEvent
        public static void onConfigReload(ModConfigEvent.Reloading event) {
            if (event.getConfig().getModId().equals("deepseeksenchant")) {
                if (!EnchantmentToggleConfig.LURE_MOD_ENABLED.get()) {
                    ENCHANTED_BOATS.clear();
                    RECENT_BOAT_ITEMS.clear();
                }
            }
        }
    }
}
