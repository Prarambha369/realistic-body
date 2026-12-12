package com.prarambha369.realisticbody;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public final class BodyState {
    public enum Part {
        HEAD, TORSO, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG
    }

    private float fat;
    private float muscle;
    private final EnumMap<Part, Float> health = new EnumMap<>(Part.class);

    public BodyState() {
        fat = 0.0f;
        muscle = 0.0f;
        for (Part part : Part.values()) health.put(part, 100.0f);
    }

    public static float clamp(float value) {
        return Math.max(-100.0f, Math.min(100.0f, value));
    }

    public static float clampPart(float value) {
        return Math.max(0.0f, Math.min(100.0f, value));
    }

    public void changeFat(float amount) { fat = clamp(fat + amount); }
    public void changeMuscle(float amount) { muscle = clamp(muscle + amount); }
    public float fat() { return fat; }
    public float muscle() { return muscle; }

    public float partHealth(Part part) { return health.getOrDefault(part, 100.0f); }
    public void setPartHealth(Part part, float value) { health.put(part, clampPart(value)); }
    public void damage(Part part, float amount) { setPartHealth(part, partHealth(part) - amount); }
    public void heal(Part part, float amount) { setPartHealth(part, partHealth(part) + amount); }

    public static Part damagePart(boolean explosion, boolean fall, net.minecraft.world.phys.Vec3 hitPoint,
                                  double entityY, double entityHeight) {
        if (explosion) return Part.TORSO;
        if (fall) return hitHeight(entityY, entityHeight) < 0.35 ? Part.LEFT_LEG : Part.RIGHT_LEG;
        double relative = clampPart((float)((hitPoint.y - entityY) / Math.max(entityHeight, 0.1)));
        if (relative > 0.82) return Part.HEAD;
        if (relative < 0.48) return Part.LEFT_LEG;
        if (relative < 0.68) return Part.TORSO;
        return Part.RIGHT_ARM;
    }

    private static float hitHeight(double y, double height) {
        return (float)Math.max(0.0, Math.min(1.0, y / Math.max(height, 0.1)));
    }

    public String encode() {
        StringBuilder b = new StringBuilder();
        b.append("fat=").append(fat).append(";muscle=").append(muscle);
        for (Part p : Part.values()) b.append(';').append(p.name()).append('=').append(partHealth(p));
        return b.toString();
    }

    public static BodyState decode(String text) {
        BodyState state = new BodyState();
        if (text == null) return state;
        for (String field : text.split(";")) {
            String[] pair = field.split("=", 2);
            if (pair.length != 2) continue;
            try {
                if (pair[0].equals("fat")) state.fat = clamp(Float.parseFloat(pair[1]));
                else if (pair[0].equals("muscle")) state.muscle = clamp(Float.parseFloat(pair[1]));
                else state.setPartHealth(Part.valueOf(pair[0].toUpperCase(Locale.ROOT)), Float.parseFloat(pair[1]));
            } catch (RuntimeException ignored) {
            }
        }
        return state;
    }

    public Map<Part, Float> partsSnapshot() { return new EnumMap<>(health); }
}
