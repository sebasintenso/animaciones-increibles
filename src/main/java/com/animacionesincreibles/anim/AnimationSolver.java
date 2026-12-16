package com.animacionesincreibles.anim;

import com.animacionesincreibles.AnimConfig;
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
        BedrockAnimation baseAnim = library.get(base);
        apply(baseAnim, Mode.SET, st.animTime, st, pose, tmp);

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
        if (AnimConfig.EMULATE_BODY_HIERARCHY) applyBodyRig(baseAnim, st, pose, tmp);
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

    // ------------------------------------------------------------------ jerarquía de Bedrock
    private static double[] vec(BedrockAnimation anim, String bone, boolean rotation, PlayerState env, double[] tmp) {
        double[] out = new double[3];
        BedrockAnimation.BoneAnim ba = anim.bones.get(bone);
        if (ba == null) return out;
        BedrockAnimation.Track t = rotation ? ba.rotation : ba.position;
        if (t != null) t.sample(env.animTime, env, out);
        return out;
    }

    /** Bedrock (Y arriba) -> Java (Y abajo). */
    private static double[] toJava(double[] p) {
        return new double[] {p[0], -p[1], p[2]};
    }

    /**
     * Rig de Bedrock: root -> piernas y cuerpo; cuerpo -> cabeza (vía head_scale) y brazos.
     * Si la animación inclina "body", el cuerpo gira alrededor de la cadera y arrastra a cabeza y brazos;
     * root/body/head_scale desplazan las piezas. Resultado: posiciones absolutas y rotaciones heredadas.
     */
    private static void applyBodyRig(BedrockAnimation anim, PlayerState env, Pose pose, double[] tmp) {
        if (anim == null) return;
        BedrockAnimation.BoneAnim body = anim.bones.get("body");
        if (body == null || body.rotation == null) return;

        double[] root = toJava(vec(anim, "root", false, env, tmp));
        double[] bodyPos = toJava(vec(anim, "body", false, env, tmp));
        double[] hsPos = toJava(vec(anim, "head_scale", false, env, tmp));
        double[] hsRot = vec(anim, "head_scale", true, env, tmp);
        double[] bodyRot = pose.rot[Bone.BODY.ordinal()].clone();

        double th = Math.toRadians(bodyRot[0]);
        double sin = Math.sin(th), cos = Math.cos(th);
        double hip = AnimConfig.HIP_PIVOT_Y;

        // piernas: solo dependen de root (y de su propia posición)
        for (Bone leg : new Bone[] {Bone.RIGHT_LEG, Bone.LEFT_LEG}) {
            int i = leg.ordinal();
            double[] own = pose.posTouched[i] ? toJava(pose.pos[i]) : new double[3];
            for (int k = 0; k < 3; k++) pose.pos[i][k] = root[k] + own[k];
            pose.posTouched[i] = true;
            pose.posAbsolute[i] = true;
        }

        // cuerpo, cabeza y brazos: giran alrededor de la cadera
        for (Bone b : new Bone[] {Bone.BODY, Bone.HEAD, Bone.RIGHT_ARM, Bone.LEFT_ARM}) {
            int i = b.ordinal();
            double dy = b.restY - hip;          // distancia vertical a la cadera (negativa = por encima)
            double orbitY = hip + dy * cos - b.restY;
            double orbitZ = dy * sin;
            double[] off = {root[0] + bodyPos[0], root[1] + bodyPos[1] + orbitY, root[2] + bodyPos[2] + orbitZ};
            if (b == Bone.HEAD) {
                off[0] += hsPos[0]; off[1] += hsPos[1]; off[2] += hsPos[2];
                off[1] += AnimConfig.SNEAK_HEAD_DOWN_PX;       // más abajo (Y de Java: positivo = abajo)
                off[2] -= AnimConfig.SNEAK_HEAD_FORWARD_PX;    // más adelante (Z de Java: negativo = adelante)
            }
            for (int k = 0; k < 3; k++) pose.pos[i][k] = off[k];
            pose.posTouched[i] = true;
            pose.posAbsolute[i] = true;

            // rotaciones heredadas del cuerpo (y de head_scale para la cabeza)
            if (b != Bone.BODY) {
                for (int k = 0; k < 3; k++) {
                    pose.rot[i][k] += bodyRot[k] + (b == Bone.HEAD ? hsRot[k] : 0);
                }
                if (b == Bone.HEAD) pose.rot[i][0] += AnimConfig.SNEAK_HEAD_TILT_DEG;
                pose.rotTouched[i] = true;
            }
        }
    }
}
