package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight Wavefront .obj quad/tri model loader and renderer.
 * Uses pre-baked vertex positions, UVs (V flipped for Minecraft), and normals
 * so Blockbench exports render identically in-game with zero rotation issues.
 */
public final class ObjModel {

    private record Vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {}

    private final List<Vertex[]> quads;

    private ObjModel(List<Vertex[]> quads) {
        this.quads = quads;
    }

    public static ObjModel load(String resourcePath) {
        try (InputStream in = ObjModel.class.getResourceAsStream(resourcePath)) {
            if (in == null) return null;
            List<float[]> positions = new ArrayList<>();
            List<float[]> uvs = new ArrayList<>();
            List<float[]> normals = new ArrayList<>();
            List<Vertex[]> quads = new ArrayList<>();

            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    String[] parts = line.split("\\s+");
                    switch (parts[0]) {
                        case "v" -> {
                            if (parts.length >= 4) {
                                positions.add(new float[]{
                                        Float.parseFloat(parts[1]),
                                        Float.parseFloat(parts[2]),
                                        Float.parseFloat(parts[3])
                                });
                            }
                        }
                        case "vt" -> {
                            if (parts.length >= 3) {
                                uvs.add(new float[]{
                                        Float.parseFloat(parts[1]),
                                        1.0F - Float.parseFloat(parts[2])
                                });
                            }
                        }
                        case "vn" -> {
                            if (parts.length >= 4) {
                                normals.add(new float[]{
                                        Float.parseFloat(parts[1]),
                                        Float.parseFloat(parts[2]),
                                        Float.parseFloat(parts[3])
                                });
                            }
                        }
                        case "f" -> {
                            int count = parts.length - 1;
                            if (count < 3) break;
                            Vertex[] verts = new Vertex[4];
                            for (int i = 0; i < 4; i++) {
                                String tok = parts[1 + Math.min(i, count - 1)];
                                String[] idx = tok.split("/");
                                int vi = Integer.parseInt(idx[0]) - 1;
                                int ti = (idx.length > 1 && !idx[1].isEmpty()) ? Integer.parseInt(idx[1]) - 1 : -1;
                                int ni = (idx.length > 2 && !idx[2].isEmpty()) ? Integer.parseInt(idx[2]) - 1 : -1;
                                float[] p = positions.get(vi);
                                float[] uv = (ti >= 0 && ti < uvs.size()) ? uvs.get(ti) : new float[]{0, 0};
                                float[] n = (ni >= 0 && ni < normals.size()) ? normals.get(ni) : new float[]{0, 1, 0};
                                verts[i] = new Vertex(p[0], p[1], p[2], uv[0], uv[1], n[0], n[1], n[2]);
                            }
                            quads.add(verts);
                        }
                        default -> {}
                    }
                }
            }
            return new ObjModel(quads);
        } catch (Exception e) {
            return null;
        }
    }

    public void render(PoseStack ps, VertexConsumer vc, int packedLight) {
        PoseStack.Pose pose = ps.last();
        int overlay = OverlayTexture.NO_OVERLAY;
        for (Vertex[] q : quads) {
            for (int i = 0; i < 4; i++) {
                Vertex v = q[i];
                vc.addVertex(pose, v.x, v.y, v.z)
                        .setColor(0xFFFFFFFF)
                        .setUv(v.u, v.v)
                        .setOverlay(overlay)
                        .setLight(packedLight)
                        .setNormal(pose, v.nx, v.ny, v.nz);
            }
        }
    }
}
