package com.animacionesincreibles.anim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Animación en formato Bedrock (.animation.json): huesos con rotación/posición constantes, con Molang o con keyframes. */
public final class BedrockAnimation {
    public enum Loop { ONCE, LOOP, HOLD }

    public final String name;
    public final Loop loop;
    public final double length;
    public final Map<String, BoneAnim> bones;

    private BedrockAnimation(String name, Loop loop, double length, Map<String, BoneAnim> bones) {
        this.name = name;
        this.loop = loop;
        this.length = length;
        this.bones = bones;
    }

    public static final class BoneAnim {
        public final Track rotation;
        public final Track position;

        BoneAnim(Track rotation, Track position) {
            this.rotation = rotation;
            this.position = position;
        }
    }

    /** Valor de 3 ejes: constante/Molang, o interpolado entre keyframes. */
    public static final class Track {
        private final Molang.Expr[] constant;
        private final double[] times;
        private final Molang.Expr[][] values;

        Track(Molang.Expr[] constant) {
            this.constant = constant;
            this.times = null;
            this.values = null;
        }

        Track(double[] times, Molang.Expr[][] values) {
            this.constant = null;
            this.times = times;
            this.values = values;
        }

        /** Escribe el valor en out[0..2]. {@code t} es el tiempo de keyframes (segundos). */
        public void sample(double t, Molang.Env env, double[] out) {
            if (constant != null) {
                for (int i = 0; i < 3; i++) out[i] = constant[i].eval(env);
                return;
            }
            int n = times.length;
            if (t <= times[0]) { evalAt(0, env, out); return; }
            if (t >= times[n - 1]) { evalAt(n - 1, env, out); return; }
            int i = 1;
            while (times[i] < t) i++;
            double k = (t - times[i - 1]) / (times[i] - times[i - 1]);
            for (int a = 0; a < 3; a++) {
                double v0 = values[i - 1][a].eval(env);
                double v1 = values[i][a].eval(env);
                out[a] = v0 + (v1 - v0) * k;
            }
        }

        private void evalAt(int idx, Molang.Env env, double[] out) {
            for (int a = 0; a < 3; a++) out[a] = values[idx][a].eval(env);
        }
    }

    // ------------------------------------------------------------------ parsing

    public static Map<String, BedrockAnimation> parse(String json) {
        Map<String, Object> root = map(MiniJson.parse(json));
        Map<String, Object> anims = map(root.get("animations"));
        Map<String, BedrockAnimation> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : anims.entrySet()) {
            result.put(e.getKey(), parseAnimation(e.getKey(), map(e.getValue())));
        }
        return result;
    }

    private static BedrockAnimation parseAnimation(String name, Map<String, Object> a) {
        Loop loop = Loop.ONCE;
        Object l = a.get("loop");
        if (Boolean.TRUE.equals(l)) loop = Loop.LOOP;
        else if ("hold_on_last_frame".equals(l)) loop = Loop.HOLD;
        double length = a.get("animation_length") instanceof Double d ? d : 0;
        Map<String, BoneAnim> bones = new LinkedHashMap<>();
        if (a.get("bones") != null) {
            for (Map.Entry<String, Object> b : map(a.get("bones")).entrySet()) {
                Map<String, Object> bm = map(b.getValue());
                bones.put(b.getKey(), new BoneAnim(parseTrack(bm.get("rotation")), parseTrack(bm.get("position"))));
            }
        }
        return new BedrockAnimation(name, loop, length, bones);
    }

    private static Track parseTrack(Object v) {
        if (v == null) return null;
        if (v instanceof Map<?, ?> m) {
            Map<String, Object> mm = map(m);
            if (mm.containsKey("vector")) return new Track(vec3(mm.get("vector")));
            List<double[]> ts = new ArrayList<>();
            List<Molang.Expr[]> vs = new ArrayList<>();
            List<Map.Entry<Double, Molang.Expr[]>> frames = new ArrayList<>();
            for (Map.Entry<String, Object> e : mm.entrySet()) {
                Object val = e.getValue();
                if (val instanceof Map<?, ?> km) {
                    Map<String, Object> kmm = map(km);
                    val = kmm.containsKey("post") ? kmm.get("post") : kmm.containsKey("pre") ? kmm.get("pre") : kmm.get("vector");
                }
                frames.add(Map.entry(Double.parseDouble(e.getKey()), vec3(val)));
            }
            frames.sort(Map.Entry.comparingByKey());
            if (frames.isEmpty()) return null;
            double[] times = new double[frames.size()];
            Molang.Expr[][] values = new Molang.Expr[frames.size()][];
            for (int i = 0; i < frames.size(); i++) {
                times[i] = frames.get(i).getKey();
                values[i] = frames.get(i).getValue();
            }
            return new Track(times, values);
        }
        return new Track(vec3(v));
    }

    private static Molang.Expr[] vec3(Object v) {
        Molang.Expr[] r = new Molang.Expr[3];
        if (v instanceof List<?> l) {
            for (int i = 0; i < 3; i++) r[i] = i < l.size() ? expr(l.get(i)) : Molang.constant(0);
        } else {
            Molang.Expr e = expr(v);
            r[0] = r[1] = r[2] = e;
        }
        return r;
    }

    private static Molang.Expr expr(Object o) {
        if (o instanceof Double d) return Molang.constant(d);
        if (o instanceof String s) return Molang.compile(s);
        if (o instanceof Boolean b) return Molang.constant(b ? 1 : 0);
        return Molang.constant(0);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object o) {
        if (o instanceof Map<?, ?> m) return (Map<String, Object>) m;
        throw new IllegalArgumentException("Se esperaba un objeto JSON");
    }
}
