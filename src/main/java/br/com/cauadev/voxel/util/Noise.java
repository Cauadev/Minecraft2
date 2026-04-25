package br.com.cauadev.voxel.util;

public final class Noise {
    private final long seed;

    public Noise(long seed) {
        this.seed = seed;
    }

    public float fractal(float x, float z, int octaves, float frequency, float persistence) {
        float value = 0f;
        float amplitude = 1f;
        float max = 0f;
        float currentFrequency = frequency;

        for (int i = 0; i < octaves; i++) {
            value += smooth(x * currentFrequency, z * currentFrequency) * amplitude;
            max += amplitude;
            amplitude *= persistence;
            currentFrequency *= 2f;
        }
        return value / max;
    }

    public float smooth(float x, float z) {
        int x0 = fastFloor(x);
        int z0 = fastFloor(z);
        int x1 = x0 + 1;
        int z1 = z0 + 1;
        float sx = fade(x - x0);
        float sz = fade(z - z0);

        float n0 = random2d(x0, z0);
        float n1 = random2d(x1, z0);
        float ix0 = lerp(n0, n1, sx);

        n0 = random2d(x0, z1);
        n1 = random2d(x1, z1);
        float ix1 = lerp(n0, n1, sx);
        return lerp(ix0, ix1, sz);
    }

    public float randomUnit(int x, int z, int salt) {
        long n = x * 341873128712L + z * 132897987541L + salt * 42317861L + seed;
        n = (n ^ (n >> 13)) * 1274126177L;
        n ^= (n >> 16);
        return (n & 0xFFFFFF) / (float) 0xFFFFFF;
    }

    private float random2d(int x, int z) {
        return randomUnit(x, z, 0) * 2f - 1f;
    }

    private static int fastFloor(float value) {
        int i = (int) value;
        return value < i ? i - 1 : i;
    }

    private static float fade(float t) {
        return t * t * t * (t * (t * 6f - 15f) + 10f);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
