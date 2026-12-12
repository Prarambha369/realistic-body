package com.prarambha369.realisticbody;

import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;

public final class BodyGameTests {
    @GameTest
    public void eatingRaisesFat(GameTestHelper helper) {
        BodyState state = new BodyState();
        state.eat(8);
        helper.assertTrue(state.fat() > 0.0f, "Eating should increase fat");
        helper.succeed();
    }

    @GameTest
    public void activityRaisesMuscle(GameTestHelper helper) {
        BodyState state = new BodyState();
        state.train(0.15f);
        helper.assertTrue(state.muscle() > 0.0f, "Training should increase muscle");
        helper.succeed();
    }

    @GameTest
    public void starvationBurnsFatThenMuscle(GameTestHelper helper) {
        BodyState state = new BodyState();
        state.changeFat(-99.99f);
        state.starve(0.05f);
        helper.assertValueEqual(state.fat(), -100.0f, "Fat should be depleted first");
        helper.assertTrue(state.muscle() < 0.0f, "Muscle should burn after fat is depleted");
        helper.succeed();
    }

    @GameTest
    public void fallsAndHitsInjureTheirMappedParts(GameTestHelper helper) {
        BodyState state = new BodyState();
        state.applyImpact(false, true, null, 0.0, 2.0, 2.0f);
        helper.assertValueEqual(state.partHealth(BodyState.Part.LEFT_LEG), 82.0f, "Fall should injure left leg");
        helper.assertValueEqual(state.partHealth(BodyState.Part.RIGHT_LEG), 82.0f, "Fall should injure right leg");

        state.applyImpact(false, false, new Vec3(0, 1.1, 0), 0.0, 2.0, 2.0f);
        helper.assertValueEqual(state.partHealth(BodyState.Part.TORSO), 64.0f, "Body hit should injure torso");
        helper.succeed();
    }

    @GameTest
    public void bandageAndSplintHealInjuries(GameTestHelper helper) {
        BodyState state = new BodyState();
        state.damage(BodyState.Part.HEAD, 40.0f);
        state.damage(BodyState.Part.LEFT_LEG, 50.0f);
        helper.assertTrue(state.useBandage(), "Bandage should heal an injury");
        helper.assertValueEqual(state.partHealth(BodyState.Part.LEFT_LEG), 75.0f, "Bandage should heal the worst part");
        helper.assertTrue(state.useSplint(), "Splint should heal injured legs");
        helper.assertValueEqual(state.partHealth(BodyState.Part.LEFT_LEG), 100.0f, "Splint should heal the leg");
        helper.assertFalse(state.useSplint(), "Splint should not be consumed without a leg injury");
        helper.succeed();
    }

    @GameTest
    public void bodyStateSurvivesPersistence(GameTestHelper helper) {
        UUID playerId = UUID.randomUUID();
        BodyState state = new BodyState();
        state.changeFat(44.0f);
        state.changeMuscle(28.0f);
        state.damage(BodyState.Part.RIGHT_ARM, 19.0f);

        BodyPersistence.save(helper.getLevel().getServer(), playerId, state);
        BodyState restored = BodyPersistence.load(helper.getLevel().getServer(), playerId);
        helper.assertValueEqual(restored.fat(), state.fat(), "Fat should persist");
        helper.assertValueEqual(restored.muscle(), state.muscle(), "Muscle should persist");
        helper.assertValueEqual(restored.partHealth(BodyState.Part.RIGHT_ARM),
                state.partHealth(BodyState.Part.RIGHT_ARM), "Injuries should persist");
        helper.succeed();
    }
}
