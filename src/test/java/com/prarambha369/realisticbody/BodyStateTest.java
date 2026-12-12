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
}
