package com.animacionesincreibles.anim;

import java.util.Map;

/**
 * Elige y combina las animaciones del JSON según el estado del jugador.
 *  1) Capa base (absoluta): sleep > elytras > swimming > sit > sneaking > idle
 *  2) Capa de manos: poses de apuntar/bloquear sustituyen; item/eat/brush se suman
 *  3) Golpe (swing.main_hand / swing.off_hand): se suma al brazo que golpea
 */
public final class AnimationSolver {
    private AnimationSolver() {}

    private enum Mode { SET, ADD }

    public static Pose solve(Map<String, BedrockAnimation> library, PlayerState st) {
        Pose pose = new Pose();
        double[] tmp = new double[3];

        String base = st.sleeping ? "sleep"
                : st.fallFlying ? "elytras"
                : st.swimming ? "swimming"
                : st.passenger ? "sit"
                : st.crouching ? "sneaking"
                : "idle";
        apply(library.get(base), Mode.SET, st.animTime, st, pose, tmp);

        boolean rightOverride = handLayer(library, st.rightHand, "rightArm", st, pose, tmp);
        boolean leftOverride = handLayer(library, st.leftHand, "leftArm", st, pose, tmp);

        if (st.attackProgress > 0) {
            boolean right = st.attackRight;
            if (!(right ? rightOverride : leftOverride)) {
                BedrockAnimation swing = library.get(right ? "swing.main_hand" : "swing.off_hand");
                if (swing != null) {
                    double len = swing.length > 0 ? swing.length : 0.3333;
                    apply(swing, Mode.ADD, Math.min(st.attackProgress, 1.0) * len, st, pose, tmp);
                }
            }
        }
        return pose;
    }

    /** @return true si esta mano usa una pose que sustituye el movimiento normal del brazo. */
    private static boolean handLayer(Map<String, BedrockAnimation> lib, HandPose hand, String side,
                                     PlayerState st, Pose pose, double[] tmp) {
        String prefix;
        Mode mode = Mode.SET;
        switch (hand) {
            case BLOCK -> prefix = "shield_";
            case BOW -> prefix = "bow_";
            case TRIDENT -> prefix = "trident_";
            case CROSSBOW_CHARGE -> prefix = "crossbow_charge_";
            case CROSSBOW_HOLD -> prefix = "crossbow_";
            case SPYGLASS -> prefix = "spyglass_";
            case HORN -> prefix = "goat_horn_";
            case BRUSH -> { prefix = "brush_"; mode = Mode.ADD; }
            case ITEM -> { prefix = st.usingItem ? "eat_" : "item_"; mode = Mode.ADD; }
            default -> { return false; }
        }
        apply(lib.get(prefix + side), mode, st.animTime, st, pose, tmp);
        return mode == Mode.SET;
    }

    private static void apply(BedrockAnimation anim, Mode mode, double keyTime, PlayerState env, Pose pose, double[] tmp) {
        if (anim == null) return;
        double t = keyTime;
        if (anim.length > 0 && anim.loop == BedrockAnimation.Loop.LOOP) t = keyTime % anim.length;
        for (Map.Entry<String, BedrockAnimation.BoneAnim> e : anim.bones.entrySet()) {
            Bone b = Bone.fromBedrock(e.getKey());
            if (b == null) continue;
            int i = b.ordinal();
            BedrockAnimation.BoneAnim ba = e.getValue();
            if (ba.rotation != null) {
                ba.rotation.sample(t, env, tmp);
                for (int k = 0; k < 3; k++) {
                    if (mode == Mode.SET) pose.rot[i][k] = tmp[k]; else pose.rot[i][k] += tmp[k];
                }
                if (mode == Mode.SET) pose.rotAbsolute[i] = true;
                pose.rotTouched[i] = true;
            }
            if (ba.position != null) {
                ba.position.sample(t, env, tmp);
                for (int k = 0; k < 3; k++) {
                    if (mode == Mode.SET) pose.pos[i][k] = tmp[k]; else pose.pos[i][k] += tmp[k];
                }
                pose.posTouched[i] = true;
            }
        }
    }
}
