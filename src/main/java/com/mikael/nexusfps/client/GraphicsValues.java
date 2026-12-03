package com.mikael.nexusfps.client;

/** Valores gráficos vanilla, sem depender de classes do Minecraft. */
public final class GraphicsValues {
    private static final int BALANCED_DISTANCE = 6;
    private static final int PERFORMANCE_DISTANCE = 4;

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
        return optimized(strong ? 1 : 0);
    }

    /** 0: equilibrado, 1: desempenho, 2: memória mínima, 3: Galaxy A12/FPS. */
    public GraphicsValues optimized(int profile) {
        if (profile < 0 || profile > 3) throw new IllegalArgumentException("Perfil desconhecido");
        if (profile == 3) {
            // Valores vanilla de 1.12.2: distância, partículas, nuvens, AO, gráficos e sombras.
            return new GraphicsValues(Math.min(distance, 3), Math.max(particles, 2), 0,
                    0, false, false);
        }
        boolean strong = profile != 0;
        int maxDistance = profile == 2 ? 2 : (strong ? PERFORMANCE_DISTANCE : BALANCED_DISTANCE);
        return new GraphicsValues(Math.min(distance, maxDistance),
                Math.max(particles, strong ? 2 : 1),
                strong ? 0 : Math.min(clouds, 1), Math.min(lighting, strong ? 0 : 1),
                false, false);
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
