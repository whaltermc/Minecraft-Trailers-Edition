package com.trailersedition.camera;

import com.trailersedition.TrailersEdition;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ShotTemplates {
    private ShotTemplates() {}

    public static Map<String, String> names() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("cliff_edge_reveal", "Crane up and pull back from the edge");
        m.put("underwater_drift", "Slow lateral drift below the surface");
        m.put("cave_descent", "Descending push-in into the dark");
        m.put("village_pull_back", "Rising pull-back over rooftops");
        m.put("nether_fly_through", "Fast fly-through at chest height");
        m.put("orbit", "Full 360 degree orbit");
        m.put("dolly", "Straight lateral dolly");
        m.put("crane", "Vertical crane rise");
        m.put("push_in", "Slow push-in toward the subject");
        return m;
    }

    public static CameraPath build(String name, Minecraft client) {
        if (client.player == null) return null;
        Vec3 origin = client.player.position();
        float yaw = client.player.getYRot();
        float yawRad = -yaw * ((float) Math.PI / 180F);
        Vec3 forward = new Vec3(-Math.sin(yawRad), 0, Math.cos(yawRad));
        Vec3 right = new Vec3(Math.cos(yawRad), 0, Math.sin(yawRad));
        double eye = client.player.getEyeHeight();
        Keyframe base = new Keyframe(origin.x, origin.y + eye, origin.z, yaw, 0f, 0f, 1f);

        CameraPath path = new CameraPath();
        switch (name) {
            case "cliff_edge_reveal" -> {
                path.add(offset(base, right, -6, 0, forward, -4, -2f));
                path.add(offset(base, right, -3, 1, forward, -2, 6f));
                path.add(offset(base, right, 2, 4, forward, 1, 14f));
                path.add(offset(base, right, 6, 8, forward, 3, 16f));
            }
            case "underwater_drift" -> {
                path.add(offset(base, right, -5, -1.5, forward, 0, 3f));
                path.add(offset(base, right, -1.5, -1.5, forward, 0, 2f));
                path.add(offset(base, right, 1.5, -1.5, forward, 0, 2f));
                path.add(offset(base, right, 5, -1.5, forward, 0, 3f));
            }
            case "cave_descent" -> {
                path.add(offset(base, right, 0, 6, forward, -5, 4f));
                path.add(offset(base, right, 0, 3, forward, -2, -8f));
                path.add(offset(base, right, 0, 0, forward, 0, -16f));
                path.add(offset(base, right, 0, -2, forward, 1, -24f));
            }
            case "village_pull_back" -> {
                path.add(offset(base, right, 0, 2, forward, 2, 10f));
                path.add(offset(base, right, 0, 4, forward, -4, 14f));
                path.add(offset(base, right, 0, 7, forward, -10, 18f));
                path.add(offset(base, right, 0, 11, forward, -16, 20f));
            }
            case "nether_fly_through" -> {
                path.add(offset(base, right, 0, 0, forward, -8, -4f));
                path.add(offset(base, right, 0, 0.5, forward, 2, -6f));
                path.add(offset(base, right, 0, -0.5, forward, 12, -6f));
                path.add(offset(base, right, 0, 0, forward, 22, -4f));
            }
            case "orbit" -> {
                for (int i = 0; i <= 4; i++) {
                    double angle = (i / 4.0) * 2 * Math.PI;
                    double r = 6;
                    path.add(new Keyframe(
                            base.x + Math.sin(angle) * r,
                            base.y + 0.5,
                            base.z + Math.cos(angle) * r,
                            (float) (yaw + Math.toDegrees(angle)),
                            2f, 0f, 1f));
                }
            }
            case "dolly" -> {
                path.add(offset(base, right, -6, 0, forward, 0, 1f));
                path.add(offset(base, right, -2, 0, forward, 0, 1f));
                path.add(offset(base, right, 2, 0, forward, 0, 1f));
                path.add(offset(base, right, 6, 0, forward, 0, 1f));
            }
            case "crane" -> {
                path.add(offset(base, right, 0, -3, forward, 0, 1f));
                path.add(offset(base, right, 0, 0, forward, 0, 1f));
                path.add(offset(base, right, 0, 4, forward, -6, 1f));
                path.add(offset(base, right, 0, 8, forward, -12, 1f));
            }
            case "push_in" -> {
                path.add(offset(base, right, 0, 0, forward, -5, 1.1f));
                path.add(offset(base, right, 0, 0, forward, -3, 1.05f));
                path.add(offset(base, right, 0, 0, forward, -1.5, 1.0f));
                path.add(offset(base, right, 0, 0, forward, 0, 0.95f));
            }
            default -> {
                TrailersEdition.LOGGER.info("Unknown shot template: {}", name);
                return null;
            }
        }
        return path;
    }

    private static Keyframe offset(Keyframe base, Vec3 right, double r, double up, Vec3 forward, double f, float pitch) {
        Vec3 p = new Vec3(base.x, base.y, base.z).add(right.scale(r)).add(0, up, 0).add(forward.scale(f));
        return new Keyframe(p.x, p.y, p.z, base.yaw, pitch, 0f, base.fovMultiplier);
    }
}
