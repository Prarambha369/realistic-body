package com.prarambha369.realisticbody;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class BandageItem extends Item {
    public BandageItem(Properties properties) { super(properties.stacksTo(16)); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            BodyState state = RealisticBody.stateFor(serverPlayer);
            BodyState.Part worst = null;
            float worstHealth = 100.0f;
            for (BodyState.Part part : BodyState.Part.values()) {
                float health = state.partHealth(part);
                if (health < worstHealth) {
                    worstHealth = health;
                    worst = part;
                }
            }
            if (worst != null && worstHealth < 100.0f) {
                state.heal(worst, 25.0f);
                player.getItemInHand(hand).shrink(1);
                RealisticBody.sync(serverPlayer, state);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
