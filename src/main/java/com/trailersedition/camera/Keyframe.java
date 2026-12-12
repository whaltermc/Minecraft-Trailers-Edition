package com.trailersedition.camera;

import com.google.gson.JsonObject;
import net.minecraft.util.Mth;

public final class Keyframe {
    public double x;
    public double y;
    public double z;
    public float yaw;
    public float pitch;
    public float roll;
    public float fovMultiplier;

    public Keyframe() {}

    public Keyframe(double x, double y, double z, float yaw, float pitch, float roll, float fovMultiplier) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.roll = roll;
        this.fovMultiplier = fovMultiplier;
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("x", x);
        o.addProperty("y", y);
        o.addProperty("z", z);
        o.addProperty("yaw", yaw);
        o.addProperty("pitch", pitch);
        o.addProperty("roll", roll);
        o.addProperty("fov", fovMultiplier);
        return o;
    }

    public static Keyframe fromJson(JsonObject o) {
        return new Keyframe(
                o.get("x").getAsDouble(),
                o.get("y").getAsDouble(),
                o.get("z").getAsDouble(),
                o.get("yaw").getAsFloat(),
                o.get("pitch").getAsFloat(),
                o.has("roll") ? o.get("roll").getAsFloat() : 0f,
                o.has("fov") ? o.get("fov").getAsFloat() : 1f);
    }

    public static Keyframe lerp(Keyframe a, Keyframe b, double t) {
        return new Keyframe(
                Mth.lerp(t, a.x, b.x),
                Mth.lerp(t, a.y, b.y),
                Mth.lerp(t, a.z, b.z),
                Mth.rotLerp((float) t, a.yaw, b.yaw),
                Mth.lerp((float) t, a.pitch, b.pitch),
                Mth.lerp((float) t, a.roll, b.roll),
                (float) Mth.lerp(t, a.fovMultiplier, b.fovMultiplier));
    }

    public static Keyframe catmullRom(Keyframe p0, Keyframe p1, Keyframe p2, Keyframe p3, double t) {
        return new Keyframe(
                catmull(p0.x, p1.x, p2.x, p3.x, t),
                catmull(p0.y, p1.y, p2.y, p3.y, t),
                catmull(p0.z, p1.z, p2.z, p3.z, t),
                (float) catmull(p0.yaw, p1.yaw, p2.yaw, p3.yaw, t),
                (float) catmull(p0.pitch, p1.pitch, p2.pitch, p3.pitch, t),
                (float) catmull(p0.roll, p1.roll, p2.roll, p3.roll, t),
                (float) catmull(p0.fovMultiplier, p1.fovMultiplier, p2.fovMultiplier, p3.fovMultiplier, t));
    }

    private static double catmull(double p0, double p1, double p2, double p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        return 0.5 * ((2 * p1) + (-p0 + p2) * t
                + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2
                + (-p0 + 3 * p1 - 3 * p2 + p3) * t3);
    }
}
