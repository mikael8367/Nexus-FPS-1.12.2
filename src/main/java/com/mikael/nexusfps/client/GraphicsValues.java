package com.mikael.nexusfps.client;

/** Valores gráficos vanilla, sem depender de classes do Minecraft. */
public final class GraphicsValues {
    public final int distance, particles, clouds, lighting;
    public final boolean fancy, shadows;

    public GraphicsValues(int distance, int particles, int clouds, int lighting, boolean fancy, boolean shadows) {
        this.distance = distance;
        this.particles = particles;
        this.clouds = clouds;
        this.lighting = lighting;
        this.fancy = fancy;
        this.shadows = shadows;
    }

    public GraphicsValues optimized(boolean strong) {
        return new GraphicsValues(Math.min(distance, strong ? 5 : 8), Math.max(particles, strong ? 2 : 1),
                strong ? 0 : Math.min(clouds, 1), Math.min(lighting, strong ? 0 : 1),
                strong ? false : fancy, false);
    }

    /** Restaura apenas valores ainda iguais aos aplicados pelo Nexus FPS. */
    public GraphicsValues restoreUnchanged(GraphicsValues original, GraphicsValues applied) {
        return new GraphicsValues(distance == applied.distance ? original.distance : distance,
                particles == applied.particles ? original.particles : particles,
                clouds == applied.clouds ? original.clouds : clouds,
                lighting == applied.lighting ? original.lighting : lighting,
                fancy == applied.fancy ? original.fancy : fancy,
                shadows == applied.shadows ? original.shadows : shadows);
    }
}
