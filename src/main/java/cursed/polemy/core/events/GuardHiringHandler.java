package cursed.polemy.core.events;

import cursed.polemy.core.entity.AbstractVillagerExtra;
import cursed.polemy.registry.items.ItemsPolemy; // Adjust to your item registry
import cursed.polemy.registry.entities.MobsPolemy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = cursed.polemy.Polemy.MODID)
public class GuardHiringHandler {

    @SubscribeEvent
    public static void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getTarget() instanceof Villager villager)) {
            return;
        }

        Player player = event.getEntity();
        ItemStack heldItem = player.getItemInHand(event.getHand());

        // Check if player is holding the Hire Scroll
        if (heldItem.is(ItemsPolemy.HIRE_SCROLL.get())) {
            BlockPos pos = villager.blockPosition();

            // 1. Evaluate POI / Profession requirements
            EntityType<? extends AbstractVillagerExtra> guardType = determineGuardType(level, villager);
            if (guardType == null) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("This villager has no suitable training setup nearby!"), true);
                return;
            }

            // 2. Check personal hire via Off-hand Emeralds (e.g., 5 Emeralds)
            ItemStack offhandItem = player.getOffhandItem();
            boolean isPersonalHire = false;
            
            if (offhandItem.is(Items.EMERALD) && offhandItem.getCount() >= 5) {
                if (!player.isCreative()) {
                    offhandItem.shrink(5);
                }
                isPersonalHire = true;
            }

            // 3. Convert Villager to Guard
            AbstractVillagerExtra guard = guardType.create(level);
            if (guard != null) {
                guard.moveTo(villager.getX(), villager.getY(), villager.getZ(), villager.getYRot(), villager.getXRot());
                guard.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.CONVERSION, null, null);

                if (isPersonalHire) {
                    // Set owner UUID and configure default state to Follow
                    guard.getPersistentData().putUUID("HiredOwner", player.getUUID());
                    guard.getPersistentData().putString("GuardCommand", "FOLLOW");
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal("You have hired a guard!"), true);
                } else {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal("Guard enlisted for the village!"), true);
                }

                level.addFreshEntity(guard);
                level.playSound(null, pos, SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0F, 1.0F);
                
                if (!player.isCreative()) {
                    heldItem.shrink(1);
                }
                
                villager.discard();
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }
    }

    private static EntityType<? extends AbstractVillagerExtra> determineGuardType(ServerLevel level, Villager villager) {
        BlockPos center = villager.blockPosition();

        // Scan a 6-block radius around the villager for required blocks
        boolean hasFletching = false, hasTargetBlock = false;
        boolean hasEnchantTable = false;
        boolean hasWeaponsmithPoi = false, hasArmorerPoi = false;
        boolean isCleric = villager.getVillagerData().getProfession() == VillagerProfession.CLERIC;

        for (BlockPos bp : BlockPos.betweenClosed(center.offset(-6, -2, -6), center.offset(6, 2, 6))) {
            var state = level.getBlockState(bp);
            if (state.is(net.minecraft.world.level.block.Blocks.FLETCHING_TABLE)) hasFletching = true;
            if (state.is(net.minecraft.world.level.block.Blocks.TARGET)) hasTargetBlock = true;
            if (state.is(net.minecraft.world.level.block.Blocks.ENCHANTING_TABLE)) hasEnchantTable = true;
            if (state.is(net.minecraft.world.level.block.Blocks.GRINDSTONE)) hasWeaponsmithPoi = true;
            if (state.is(net.minecraft.world.level.block.Blocks.BLAST_FURNACE)) hasArmorerPoi = true;
        }

        if (hasFletching && hasTargetBlock) {
            return MobsPolemy.SENTRY.get();
        }
        if (isCleric && hasEnchantTable) {
            return MobsPolemy.INVOKER.get();
        }
        if (hasWeaponsmithPoi && hasArmorerPoi) {
            return MobsPolemy.BAILIFF.get();
        }

        return null;
    }
}