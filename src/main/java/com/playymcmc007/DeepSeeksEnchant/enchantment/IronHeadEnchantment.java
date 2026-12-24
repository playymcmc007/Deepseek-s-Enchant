package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 铁头功：头盔专属，最高 V 级。
 * 1.21.1 起附魔改为数据驱动，等级、代价、稀有度等由
 * data/deepseeksenchant/enchantment/iron_head.json 描述，这里只保留撞方块的事件逻辑。
 */
public final class IronHeadEnchantment {
    private static final AABB HEAD_AABB_TEMPLATE = new AABB(-0.3, -0.2, -0.3, 0.3, 0.2, 0.3);

    private IronHeadEnchantment() {
    }

    @EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
    public static class IronHeadHandler {
        private static final int COOLDOWN_TICKS = 5; // 撞击冷却时间

        @SubscribeEvent
        public static void onPlayerTick(PlayerTickEvent.Post event) {
            if (!EnchantmentToggleConfig.IRON_HEAD_ENABLED.get()) {
                return;
            }
            Player player = event.getEntity();
            Level world = player.level();

            BlockPos headPos = BlockPos.containing(
                    player.getX(),
                    player.getY() + player.getEyeHeight(),
                    player.getZ()
            );
            BlockPos targetPos = headPos.above();
            BlockState targetState = world.getBlockState(targetPos);

            if (targetState.isAir() ||
                    ModEnchantments.level(player.getItemBySlot(EquipmentSlot.HEAD), ModEnchantments.IRON_HEAD) <= 0) {
                return;
            }

            AABB headAABB = HEAD_AABB_TEMPLATE.move(player.getX(), player.getY() + player.getEyeHeight(), player.getZ());

            boolean isColliding = !targetState.getCollisionShape(world, targetPos).isEmpty() &&
                    headAABB.intersects(new AABB(targetPos));

            if (isColliding) {
                int level = ModEnchantments.level(player.getItemBySlot(EquipmentSlot.HEAD), ModEnchantments.IRON_HEAD);

                if (canBreakBlock(targetState, world, targetPos, level)) {

                    world.playSound(
                            null,
                            targetPos,
                            targetState.getSoundType().getBreakSound(),
                            SoundSource.BLOCKS,
                            1.0F,
                            0.8F + world.random.nextFloat() * 0.4F
                    );
                    world.destroyBlock(targetPos, false);

                    player.setDeltaMovement(player.getDeltaMovement().add(0, -0.1, 0));
                } else {
                    world.playSound(
                            null,
                            targetPos,
                            SoundEvents.ANVIL_LAND,
                            SoundSource.PLAYERS,
                            0.7F,
                            0.5F + world.random.nextFloat() * 0.5F
                    );

                    if (world.isClientSide) {
                        for (int i = 0; i < 5; i++) {
                            world.addParticle(
                                    ParticleTypes.LAVA,
                                    targetPos.getX() + 0.5,
                                    targetPos.getY() + 0.5,
                                    targetPos.getZ() + 0.5,
                                    world.random.nextGaussian() * 0.02,
                                    world.random.nextGaussian() * 0.02,
                                    world.random.nextGaussian() * 0.02
                            );
                        }
                    }

                    player.setDeltaMovement(player.getDeltaMovement().add(0, -0.2, 0));
                    player.hurtMarked = true;
                }

                player.getCooldowns().addCooldown(player.getItemBySlot(EquipmentSlot.HEAD).getItem(), COOLDOWN_TICKS);
            }
        }

        private static boolean canBreakBlock(BlockState state, Level world, BlockPos pos, int enchantLevel) {
            float hardness = state.getDestroySpeed(world, pos);

            if (hardness < 0) return false;

            float maxHardness = 12.0f * enchantLevel - 10.0f;
            return hardness <= maxHardness;
        }
    }
}
