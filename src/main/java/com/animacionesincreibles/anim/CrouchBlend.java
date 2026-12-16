package com.animacionesincreibles.anim;

import java.util.HashMap;
import java.util.Map;

/**
 * Entrada suave al agacharse: durante {@link #DURATION_S} segundos la pose pasa de "de pie" a "agachado"
 * con una curva de frenado (rápido al principio, suave al final): eased = 1 - (1 - t)^2.
 * El temporizador arranca la primera vez que se ve al jugador agachado y se reinicia en cuanto deja de estarlo.
 */
public final class CrouchBlend {
    public static final double DURATION_S = 0.5;

    private static final Map<Integer, Long> START = new HashMap<>();

    private CrouchBlend() {}

    /** Curva de frenado. t en 0..1. */
    public static double ease(double t) {
        double c = Math.max(0.0, Math.min(1.0, t));
        return 1.0 - (1.0 - c) * (1.0 - c);
    }

    /** Progreso suavizado 0..1 del jugador {@code key}, que está agachado ahora mismo. Arranca el reloj si hace falta. */
    public static synchronized double progress(int key, long nowNanos) {
        long start = START.computeIfAbsent(key, k -> nowNanos);
        double t = (nowNanos - start) / (DURATION_S * 1.0e9);
        return ease(t);
    }

    /** El jugador ya no está agachado: la próxima vez que se agache vuelve a empezar desde cero. */
    public static synchronized void reset(int key) {
        START.remove(key);
    }
}
