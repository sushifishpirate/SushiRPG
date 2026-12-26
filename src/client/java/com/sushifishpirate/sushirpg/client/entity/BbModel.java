package com.sushifishpirate.sushirpg.client.entity;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Direct Blockbench (.bbmodel) loader and renderer for free/generic models with per-face UVs.
 * Preserves exact Blockbench geometry, UV coordinates, bone hierarchy, and keyframe animations
 * without any coordinate conversion or texture re-baking.
 */
public final class BbModel {

    public record Face(float u1, float v1, float u2, float v2, int rotation) {}

    public static final class Cube {
        public final float x0, y0, z0, x1, y1, z1;
        public final float ox, oy, oz;
        public final float rx, ry, rz;
        public final Map<String, Face> faces;

        public Cube(float x0, float y0, float z0, float x1, float y1, float z1,
                    float ox, float oy, float oz, float rx, float ry, float rz,
                    Map<String, Face> faces) {
            this.x0 = x0; this.y0 = y0; this.z0 = z0;
            this.x1 = x1; this.y1 = y1; this.z1 = z1;
            this.ox = ox; this.oy = oy; this.oz = oz;
            this.rx = rx; this.ry = ry; this.rz = rz;
            this.faces = faces;
        }
    }

    public static final class Group {
        public final String uuid;
        public final String name;
        public final float ox, oy, oz;
        public final float rx, ry, rz;
        public final List<Cube> cubes = new ArrayList<>();
        public final List<Group> children = new ArrayList<>();

        public Group(String uuid, String name, float ox, float oy, float oz, float rx, float ry, float rz) {
            this.uuid = uuid;
            this.name = name;
            this.ox = ox; this.oy = oy; this.oz = oz;
            this.rx = rx; this.ry = ry; this.rz = rz;
        }
    }

    public record Keyframe(float time, float x, float y, float z) {}

    public static final class AnimBone {
        public final List<Keyframe> rot = new ArrayList<>();
        public final List<Keyframe> pos = new ArrayList<>();
    }

    public static final class Animation {
        public final String name;
        public final float length;
        public final Map<String, AnimBone> bones = new HashMap<>();

        public Animation(String name, float length) {
            this.name = name;
            this.length = length;
        }
    }

    public final float texWidth;
    public final float texHeight;
    public final List<Group> roots = new ArrayList<>();
    public final Map<String, Animation> animations = new LinkedHashMap<>();

    private BbModel(float texWidth, float texHeight) {
        this.texWidth = texWidth;
        this.texHeight = texHeight;
    }

    public static BbModel load(String resourcePath) {
        try (InputStream in = BbModel.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Missing bbmodel resource: " + resourcePath);
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject res = root.getAsJsonObject("resolution");
            float tw = res != null ? res.get("width").getAsFloat() : 64.0F;
            float th = res != null ? res.get("height").getAsFloat() : 64.0F;
            BbModel model = new BbModel(tw, th);

            Map<String, Cube> elemMap = new HashMap<>();
            for (JsonElement el : root.getAsJsonArray("elements")) {
                JsonObject obj = el.getAsJsonObject();
                if (obj.has("type") && !"cube".equals(obj.get("type").getAsString())) {
                    continue;
                }
                if (obj.has("visibility") && !obj.get("visibility").getAsBoolean()) {
                    continue;
                }
                if (obj.has("name")) {
                    String ename = obj.get("name").getAsString().toLowerCase();
                    if (ename.contains("hitbox") || ename.contains("bounding")) {
                        continue;
                    }
                }
                float[] from = vec3(obj.getAsJsonArray("from"));
                float[] to = vec3(obj.getAsJsonArray("to"));
                float[] origin = obj.has("origin") ? vec3(obj.getAsJsonArray("origin")) : new float[]{0, 0, 0};
                float[] rot = obj.has("rotation") ? vec3(obj.getAsJsonArray("rotation")) : new float[]{0, 0, 0};
                float inflate = obj.has("inflate") ? obj.get("inflate").getAsFloat() : 0.0F;

                float x0 = Math.min(from[0], to[0]) - inflate;
                float y0 = Math.min(from[1], to[1]) - inflate;
                float z0 = Math.min(from[2], to[2]) - inflate;
                float x1 = Math.max(from[0], to[0]) + inflate;
                float y1 = Math.max(from[1], to[1]) + inflate;
                float z1 = Math.max(from[2], to[2]) + inflate;

                Map<String, Face> faces = new HashMap<>();
                if (obj.has("faces")) {
                    JsonObject fobj = obj.getAsJsonObject("faces");
                    for (String dir : List.of("north", "south", "east", "west", "up", "down")) {
                        if (fobj.has(dir)) {
                            JsonObject fd = fobj.getAsJsonObject(dir);
                            if (fd.has("texture") && !fd.get("texture").isJsonNull() && fd.has("uv")) {
                                JsonArray uv = fd.getAsJsonArray("uv");
                                int uvRot = fd.has("rotation") ? fd.get("rotation").getAsInt() : 0;
                                faces.put(dir, new Face(
                                    uv.get(0).getAsFloat() / tw,
                                    uv.get(1).getAsFloat() / th,
                                    uv.get(2).getAsFloat() / tw,
                                    uv.get(3).getAsFloat() / th,
                                    uvRot
                                ));
                            }
                        }
                    }
                }
                elemMap.put(obj.get("uuid").getAsString(), new Cube(
                    x0, y0, z0, x1, y1, z1,
                    origin[0], origin[1], origin[2],
                    rot[0], rot[1], rot[2],
                    faces
                ));
            }

            for (JsonElement node : root.getAsJsonArray("outliner")) {
                if (node.isJsonObject()) {
                    Group g = parseGroup(node.getAsJsonObject(), elemMap);
                    if (g != null) {
                        model.roots.add(g);
                    }
                }
            }

            if (root.has("animations")) {
                for (JsonElement ael : root.getAsJsonArray("animations")) {
                    JsonObject aobj = ael.getAsJsonObject();
                    String aname = aobj.get("name").getAsString();
                    float alen = aobj.has("length") ? aobj.get("length").getAsFloat() : 1.0F;
                    Animation anim = new Animation(aname, alen);
                    if (aobj.has("animators")) {
                        JsonObject animators = aobj.getAsJsonObject("animators");
                        for (Map.Entry<String, JsonElement> entry : animators.entrySet()) {
                            JsonObject bobj = entry.getValue().getAsJsonObject();
                            if (!bobj.has("keyframes")) continue;
                            AnimBone ab = new AnimBone();
                            for (JsonElement kel : bobj.getAsJsonArray("keyframes")) {
                                JsonObject kobj = kel.getAsJsonObject();
                                String ch = kobj.get("channel").getAsString();
                                float time = kobj.get("time").getAsFloat();
                                JsonObject dp = kobj.getAsJsonArray("data_points").get(0).getAsJsonObject();
                                float x = parseFloat(dp.get("x"));
                                float y = parseFloat(dp.get("y"));
                                float z = parseFloat(dp.get("z"));
                                if ("rotation".equals(ch)) {
                                    ab.rot.add(new Keyframe(time, x, y, z));
                                } else if ("position".equals(ch)) {
                                    ab.pos.add(new Keyframe(time, x, y, z));
                                }
                            }
                            ab.rot.sort((a, b) -> Float.compare(a.time(), b.time()));
                            ab.pos.sort((a, b) -> Float.compare(a.time(), b.time()));
                            anim.bones.put(entry.getKey(), ab);
                        }
                    }
                    model.animations.put(aname, anim);
                }
            }
            return model;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load bbmodel: " + resourcePath, e);
        }
    }

    private static Group parseGroup(JsonObject obj, Map<String, Cube> elemMap) {
        String name = obj.has("name") ? obj.get("name").getAsString() : "group";
        if ("hitbox".equalsIgnoreCase(name)) {
            return null;
        }
        String uuid = obj.get("uuid").getAsString();
        float[] origin = obj.has("origin") ? vec3(obj.getAsJsonArray("origin")) : new float[]{0, 0, 0};
        float[] rot = obj.has("rotation") ? vec3(obj.getAsJsonArray("rotation")) : new float[]{0, 0, 0};
        Group g = new Group(uuid, name, origin[0], origin[1], origin[2], rot[0], rot[1], rot[2]);
        if (obj.has("children")) {
            for (JsonElement ch : obj.getAsJsonArray("children")) {
                if (ch.isJsonObject()) {
                    Group cg = parseGroup(ch.getAsJsonObject(), elemMap);
                    if (cg != null) g.children.add(cg);
                } else if (ch.isJsonPrimitive()) {
                    Cube c = elemMap.get(ch.getAsString());
                    if (c != null) g.cubes.add(c);
                }
            }
        }
        return g;
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, String animName, float timeSec) {
        render(poseStack, consumer, packedLight, animName, timeSec, -1);
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, String animName, float timeSec, int color) {
        Animation anim = animName != null ? animations.get(animName) : null;
        float t = (anim != null && anim.length > 0) ? (timeSec % anim.length) : 0.0F;
        poseStack.pushPose();
        poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        for (Group g : roots) {
            renderGroup(g, poseStack, consumer, packedLight, anim, t, color, true);
        }
        poseStack.popPose();
    }

    private void renderGroup(Group g, PoseStack ps, VertexConsumer vc, int light, Animation anim, float t, int color, boolean isRoot) {
        ps.pushPose();
        float ax = 0, ay = 0, az = 0;
        float arx = 0, ary = 0, arz = 0;
        if (anim != null) {
            AnimBone ab = anim.bones.get(g.uuid);
            if (ab != null) {
                if (!ab.pos.isEmpty()) {
                    float[] p = sample(ab.pos, t);
                    ax = p[0]; ay = p[1]; az = p[2];
                }
                if (!ab.rot.isEmpty()) {
                    float[] r = sample(ab.rot, t);
                    arx = r[0]; ary = r[1]; arz = r[2];
                }
            }
        }

        // Keep child bones locked to their exact rest pivot so arms/hands/capes never detach;
        // preserve vertical Y bob/height offset on root bones so models don't sink into the ground.
        ps.translate(g.ox, g.oy + (isRoot ? ay : 0.0F), g.oz);
        applyRotZYX(ps, g.rz + arz, g.ry + ary, g.rx + arx);
        ps.translate(-g.ox, -g.oy, -g.oz);

        for (Cube c : g.cubes) {
            renderCube(c, ps, vc, light, color);
        }
        for (Group cg : g.children) {
            renderGroup(cg, ps, vc, light, anim, t, color, false);
        }
        ps.popPose();
    }

    private static void applyRotZYX(PoseStack ps, float rz, float ry, float rx) {
        if (rz != 0.0F) ps.mulPose(new org.joml.Matrix4f().rotate(Axis.ZP.rotationDegrees(rz)));
        if (ry != 0.0F) ps.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(ry)));
        if (rx != 0.0F) ps.mulPose(new org.joml.Matrix4f().rotate(Axis.XP.rotationDegrees(rx)));
    }

    private static void renderCube(Cube c, PoseStack ps, VertexConsumer vc, int light, int color) {
        boolean hasRot = c.rx != 0.0F || c.ry != 0.0F || c.rz != 0.0F;
        if (hasRot) {
            ps.pushPose();
            ps.translate(c.ox, c.oy, c.oz);
            applyRotZYX(ps, c.rz, c.ry, c.rx);
            ps.translate(-c.ox, -c.oy, -c.oz);
        }

        PoseStack.Pose pose = ps.last();
        float x0 = c.x0, y0 = c.y0, z0 = c.z0;
        float x1 = c.x1, y1 = c.y1, z1 = c.z1;
        boolean flatZ = Math.abs(z1 - z0) < 1e-4F;

        Face north = c.faces.get("north");
        if (north != null) {
            quadFace(pose, vc, light, color, north,
                x1, y1, z0,
                x0, y1, z0,
                x0, y0, z0,
                x1, y0, z0,
                0, 0, -1);
        }
        Face south = c.faces.get("south");
        if (south != null) {
            quadFace(pose, vc, light, color, south,
                x0, y1, z1,
                x1, y1, z1,
                x1, y0, z1,
                x0, y0, z1,
                0, 0, 1);
        }
        Face east = c.faces.get("east");
        if (east != null && !flatZ) {
            quadFace(pose, vc, light, color, east,
                x1, y1, z1,
                x1, y1, z0,
                x1, y0, z0,
                x1, y0, z1,
                1, 0, 0);
        }
        Face west = c.faces.get("west");
        if (west != null && !flatZ) {
            quadFace(pose, vc, light, color, west,
                x0, y1, z0,
                x0, y1, z1,
                x0, y0, z1,
                x0, y0, z0,
                -1, 0, 0);
        }
        Face up = c.faces.get("up");
        if (up != null && !flatZ) {
            quadFace(pose, vc, light, color, up,
                x0, y1, z0,
                x1, y1, z0,
                x1, y1, z1,
                x0, y1, z1,
                0, 1, 0);
        }
        Face down = c.faces.get("down");
        if (down != null && !flatZ) {
            quadFace(pose, vc, light, color, down,
                x0, y0, z1,
                x1, y0, z1,
                x1, y0, z0,
                x0, y0, z0,
                0, -1, 0);
        }

        if (hasRot) {
            ps.popPose();
        }
    }

    private static void quadFace(PoseStack.Pose pose, VertexConsumer vc, int light, int color, Face f,
                                 float x0, float y0, float z0,
                                 float x1, float y1, float z1,
                                 float x2, float y2, float z2,
                                 float x3, float y3, float z3,
                                 float nx, float ny, float nz) {
        // Base corners: 0=(u1,v1), 1=(u2,v1), 2=(u2,v2), 3=(u1,v2)
        float[] us = {f.u1, f.u2, f.u2, f.u1};
        float[] vs = {f.v1, f.v1, f.v2, f.v2};
        int shift = ((f.rotation / 90) % 4 + 4) % 4;
        int i0 = (4 - shift) % 4;
        int i1 = (5 - shift) % 4;
        int i2 = (6 - shift) % 4;
        int i3 = (7 - shift) % 4;
        quad(pose, vc, light, color,
            x0, y0, z0, us[i0], vs[i0],
            x1, y1, z1, us[i1], vs[i1],
            x2, y2, z2, us[i2], vs[i2],
            x3, y3, z3, us[i3], vs[i3],
            nx, ny, nz);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer vc, int light, int color,
                             float x0, float y0, float z0, float u0, float v0,
                             float x1, float y1, float z1, float u1, float v1,
                             float x2, float y2, float z2, float u2, float v2,
                             float x3, float y3, float z3, float u3, float v3,
                             float nx, float ny, float nz) {
        vc.addVertex(pose, x0, y0, z0).setColor(color).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(color).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(color).setUv(u2, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(color).setUv(u3, v3).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }

    private static float[] sample(List<Keyframe> keys, float t) {
        if (keys.size() == 1 || t <= keys.get(0).time()) {
            Keyframe k = keys.get(0);
            return new float[]{k.x(), k.y(), k.z()};
        }
        for (int i = 0; i < keys.size() - 1; i++) {
            Keyframe a = keys.get(i);
            Keyframe b = keys.get(i + 1);
            if (t >= a.time() && t <= b.time()) {
                float dt = b.time() - a.time();
                float alpha = dt > 1e-5F ? (t - a.time()) / dt : 0.0F;
                return new float[]{
                    a.x() + (b.x() - a.x()) * alpha,
                    a.y() + (b.y() - a.y()) * alpha,
                    a.z() + (b.z() - a.z()) * alpha
                };
            }
        }
        Keyframe last = keys.get(keys.size() - 1);
        return new float[]{last.x(), last.y(), last.z()};
    }

    private static float[] vec3(JsonArray arr) {
        return new float[]{arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat()};
    }

    private static float parseFloat(JsonElement el) {
        if (el == null || el.isJsonNull()) return 0.0F;
        if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()) return el.getAsFloat();
        try {
            return Float.parseFloat(el.getAsString());
        } catch (NumberFormatException e) {
            return 0.0F;
        }
    }
}
