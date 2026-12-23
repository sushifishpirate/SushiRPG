package com.sushifishpirate.sushirpg.intro;

/**
 * Background appearance at a moment in time.
 *
 * @param brightness ambient lighting level (0..1)
 * @param glow       central radiance/bloom intensity (0..1)
 * @param red        primary atmospheric red component (0..255)
 * @param green      primary atmospheric green component (0..255)
 * @param blue       primary atmospheric blue component (0..255)
 */
public record Backdrop(float brightness, float glow, int red, int green, int blue) {

    public Backdrop(float brightness, float glow) {
        this(brightness, glow, 15, 25, 45);
    }

    public static Backdrop lerp(Backdrop a, Backdrop b, float t) {
        return new Backdrop(
                a.brightness + (b.brightness - a.brightness) * t,
                a.glow + (b.glow - a.glow) * t,
                Math.round(a.red + (b.red - a.red) * t),
                Math.round(a.green + (b.green - a.green) * t),
                Math.round(a.blue + (b.blue - a.blue) * t)
        );
    }
}
