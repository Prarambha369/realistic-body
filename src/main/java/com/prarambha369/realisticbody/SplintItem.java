package com.prarambha369.realisticbody;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class SplintItem extends Item {
    public SplintItem(Properties properties) { super(properties.stacksTo(8)); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            BodyState state = RealisticBody.stateFor(serverPlayer);
            if (state.useSplint()) {
                player.getItemInHand(hand).shrink(1);
                RealisticBody.sync(serverPlayer, state);
                BodyPersistence.save(serverPlayer, state);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
