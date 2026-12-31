package com.prarambha369.realisticbody;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BodyStateTest {
    @Test
    void fatAndMuscleChangesClampAndPersist() {
        BodyState state = new BodyState();
        state.changeFat(150.0f);
        state.changeMuscle(-150.0f);
        assertEquals(100.0f, state.fat());
        assertEquals(-100.0f, state.muscle());

        BodyState copy = BodyState.decode(state.encode());
        assertEquals(state.fat(), copy.fat());
        assertEquals(state.muscle(), copy.muscle());
    }

    @Test
    void bellyGrowsSmoothlyFromNothing() {
        assertEquals(0.0f, BodyState.bellySize(0.0f));
        assertEquals(0.001f, BodyState.bellySize(0.1f), 0.0001f);
        assertEquals(0.5f, BodyState.bellySize(50.0f));
        assertEquals(0.525f, BodyState.bellyDepth(50.0f), 0.0001f);
        assertEquals(1.0f, BodyState.bellySize(100.0f));
        assertEquals(1.1f, BodyState.bellyDepth(100.0f), 0.0001f);
        for (float fat : new float[] {-0.04f, 0.03f, -0.01f, 0.02f}) {
            assertTrue(BodyState.bellyDepth(fat) < 0.001f);
        }
    }

    @Test
    void fallMapsToLegAndExplosionMapsToTorso() {
        assertEquals(BodyState.Part.LEFT_LEG,
                BodyState.damagePart(false, true, new Vec3(0, 1, 0), 0, 2));
        assertEquals(BodyState.Part.TORSO,
                BodyState.damagePart(true, false, new Vec3(0, 1, 0), 0, 2));
    }

    @Test
    void hitHeightMapsToHeadAndHealingClamps() {
        assertEquals(BodyState.Part.HEAD,
                BodyState.damagePart(false, false, new Vec3(0, 1.8, 0), 0, 2));
        BodyState state = new BodyState();
        state.damage(BodyState.Part.HEAD, 30.0f);
        state.heal(BodyState.Part.HEAD, 50.0f);
        assertEquals(100.0f, state.partHealth(BodyState.Part.HEAD));
    }

    @Test
    void eatingAndTrainingRaiseBodyStatsAndStarvationBurnsFatBeforeMuscle() {
        BodyState state = new BodyState();
        state.eat(8);
        state.train(2.0f);
        assertEquals(0.12f, state.fat(), 0.0001f);
        assertEquals(2.0f, state.muscle());

        state.changeFat(-100.11f);
        state.starve(0.05f);
        assertEquals(-100.0f, state.fat());
        assertEquals(1.96f, state.muscle(), 0.0001f);
    }

    @Test
    void fallsDamageBothLegsAndHitsDamageTheirMappedPart() {
        BodyState state = new BodyState();
        state.applyImpact(false, true, null, 0, 2, 2.0f);
        assertEquals(82.0f, state.partHealth(BodyState.Part.LEFT_LEG));
        assertEquals(82.0f, state.partHealth(BodyState.Part.RIGHT_LEG));

        state.applyImpact(false, false, new Vec3(0, 1.1, 0), 0, 2, 2.0f);
        assertEquals(64.0f, state.partHealth(BodyState.Part.TORSO));
    }

    @Test
    void bandageAndSplintHealOnlyTheirIntendedParts() {
        BodyState state = new BodyState();
        state.damage(BodyState.Part.HEAD, 40.0f);
        state.damage(BodyState.Part.LEFT_LEG, 50.0f);
        assertTrue(state.useBandage());
        assertEquals(75.0f, state.partHealth(BodyState.Part.LEFT_LEG));
        assertEquals(60.0f, state.partHealth(BodyState.Part.HEAD));

        assertTrue(state.useSplint());
        assertEquals(100.0f, state.partHealth(BodyState.Part.LEFT_LEG));
        assertEquals(100.0f, state.partHealth(BodyState.Part.RIGHT_LEG));
        assertFalse(state.useSplint());
    }
}
