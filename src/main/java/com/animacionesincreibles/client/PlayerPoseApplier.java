package com.animacionesincreibles.client;

import static com.animacionesincreibles.AnimacionesIncreibles.LOGGER;

import com.animacionesincreibles.AnimConfig;
import com.animacionesincreibles.anim.AnimationSolver;
import com.animacionesincreibles.anim.BedrockAnimation;
import com.animacionesincreibles.anim.Bone;
import com.animacionesincreibles.anim.CapePose;
import com.animacionesincreibles.anim.CrouchBlend;
import com.animacionesincreibles.anim.HandPose;
import com.animacionesincreibles.anim.PlayerState;
import com.animacionesincreibles.anim.Pose;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Aplica la pose calculada sobre el PlayerModel de Minecraft.
 * Solo se tocan rotaciones de ModelPart: la textura (skin custom, capas, mangas, pantalones, sombrero)
 * no se toca, así que cualquier skin o resource pack sigue funcionando igual.
 */
public final class PlayerPoseApplier {
    private static boolean failed = false;

    private PlayerPoseApplier() {}

    // Capa de la skin y el hueso del que depende (índices de Bone): hat->head, jacket->body, mangas->brazos, pantalones->piernas.
    private static final String[] LAYER_NAMES = {"hat", "jacket", "right_sleeve", "left_sleeve", "right_pants", "left_pants"};
    private static final int[] LAYER_OWNER = {0, 1, 2, 3, 4, 5};

    /** Sirve para el modelo del jugador y para los modelos de armadura (todos son HumanoidModel). */
    public static void apply(HumanoidModel<?> model, AvatarRenderState state) {
        if (failed) return;
        try {
            Map<String, BedrockAnimation> lib = AnimationLibrary.get();
            if (lib.isEmpty()) return;

            PlayerState st = buildState(state);

            Pose pose = AnimationSolver.solve(lib, st);
            double ease = crouchEase(state, st);
            if (pose.headFollowsBody && ease < 1.0) pose.blendCrouch(ease);

            HumanoidModel<?> m = model;
            // Mirada de vanilla (pitch/yaw) antes de tocar nada: se compone con la rotación del cuerpo más abajo.
            float lookX = m.head.xRot, lookY = m.head.yRot, lookZ = m.head.zRot;
            ModelPart[] parts = {m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg};
            for (Bone b : Bone.values()) {
                int i = b.ordinal();
                ModelPart part = parts[i];
                if (pose.rotTouched[i]) {
                    float x = (float) Math.toRadians(pose.rot[i][0]);
                    float y = (float) Math.toRadians(pose.rot[i][1]);
                    float z = (float) Math.toRadians(pose.rot[i][2]);
                    if (pose.rotAbsolute[i]) {
                        part.xRot = x; part.yRot = y; part.zRot = z;
                    } else {
                        part.xRot += x; part.yRot += y; part.zRot += z;
                    }
                }
                if (pose.posTouched[i]) {
                    if (pose.posAbsolute[i]) {
                        // Ya en ejes de Java: reposo + desplazamiento (sustituye la posición de vanilla).
                        part.x = (float) (b.restX + pose.pos[i][0]);
                        part.y = (float) (b.restY + pose.pos[i][1]);
                        part.z = (float) (b.restZ + pose.pos[i][2]);
                    } else if (AnimConfig.APPLY_POSITIONS) {
                        // Bedrock: Y hacia arriba. Modelo de Java: Y hacia abajo.
                        part.x += (float) pose.pos[i][0];
                        part.y -= (float) pose.pos[i][1];
                        part.z += (float) pose.pos[i][2];
                    }
                }
            }

            // Cabeza al agacharse: rotación final = rotación del cuerpo * mirada de vanilla (composición de cuaterniones).
            if (pose.headFollowsBody) {
                Quaternionf torso = new Quaternionf().rotationZYX(m.body.zRot, m.body.yRot, m.body.xRot);
                Quaternionf look = new Quaternionf().rotationZYX(lookZ, lookY, lookX);
                Vector3f euler = torso.mul(look).getEulerAnglesZYX(new Vector3f());
                m.head.xRot = euler.x + (float) Math.toRadians(AnimConfig.SNEAK_HEAD_EXTRA_TILT_DEG * ease);
                m.head.yRot = euler.y;
                m.head.zRot = euler.z;
            }

            // Capas de la skin (jacket, mangas, pantalones, hat): si son hijas del hueso ya siguen solas.
            // Si en esta versión son partes sueltas de la raíz, se copia la transformación del hueso.
            ModelPart root = m.root();
            for (int k = 0; k < LAYER_NAMES.length; k++) {
                if (root.hasChild(LAYER_NAMES[k])) {
                    ModelPart layer = root.getChild(LAYER_NAMES[k]);
                    ModelPart owner = parts[LAYER_OWNER[k]];
                    layer.x = owner.x;
                    layer.y = owner.y;
                    layer.z = owner.z;
                    layer.xRot = owner.xRot;
                    layer.yRot = owner.yRot;
                    layer.zRot = owner.zRot;
                }
            }
        } catch (RuntimeException ex) {
            failed = true;
            LOGGER.error("animaciones increibles: error aplicando animaciones, se desactivan hasta reiniciar", ex);
        }
    }

    // ------------------------------------------------------------------ entrada suave al agacharse
    private static java.lang.reflect.Field idField;
    private static boolean idLookedUp;

    /** Identificador del jugador en el render state (campo "id", si existe); 0 si no se encuentra. */
    private static int playerKey(Object state) {
        if (!idLookedUp) {
            idLookedUp = true;
            for (Class<?> c = state.getClass(); c != null && idField == null; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField("id");
                    if (f.getType() == int.class) {
                        f.setAccessible(true);
                        idField = f;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // sin campo "id" en esta clase: se sigue buscando en la superclase
                }
            }
        }
        if (idField != null) {
            try {
                return idField.getInt(state);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // se usa la clave por defecto
            }
        }
        return 0;
    }

    /** 0..1: cuánto de la pose de agachado se aplica (0.5 s con curva de frenado desde que se agacha). 1 si no está agachado. */
    private static double crouchEase(AvatarRenderState state, PlayerState st) {
        if (!AnimConfig.SNEAK_ENTER_TRANSITION) return 1.0;
        int key = playerKey(state);
        if (!st.crouching) {
            CrouchBlend.reset(key);
            return 1.0;
        }
        return CrouchBlend.progress(key, System.nanoTime());
    }

    private static PlayerState buildState(AvatarRenderState state) {
            PlayerState st = new PlayerState();
            st.animTime = state.ageInTicks / 20.0;
            st.pitch = state.xRot;
            st.yaw = state.yRot;
            st.groundSpeed = state.walkAnimationSpeed * AnimConfig.GROUND_SPEED_FACTOR;
            st.sleeping = state.pose == net.minecraft.world.entity.Pose.SLEEPING;
            st.fallFlying = state.isFallFlying;
            st.swimming = state.isVisuallySwimming;
            st.passenger = state.isPassenger;
            st.crouching = state.isCrouching;
            st.usingItem = state.isUsingItem;
            st.rightHand = HandPose.fromVanilla(state.rightArmPose.name());
            st.leftHand = HandPose.fromVanilla(state.leftArmPose.name());
            st.attackProgress = state.attackTime;
            st.attackRight = state.attackArm == HumanoidArm.RIGHT;
        return st;
    }

    /**
     * La capa se dibuja con su propio modelo, que no sabe que el cuerpo se inclinó y se adelantó.
     * Aquí se coloca pegada a la espalda del cuerpo animado.
     */
    @SuppressWarnings("rawtypes")
    public static void applyCape(Model capeModel, AvatarRenderState state) {
        if (failed) return;
        try {
            Map<String, BedrockAnimation> lib = AnimationLibrary.get();
            if (lib.isEmpty()) return;
            PlayerState st = buildState(state);
            Pose pose = AnimationSolver.solve(lib, st);
            double ease = crouchEase(state, st);
            if (pose.headFollowsBody && ease < 1.0) pose.blendCrouch(ease);
            int b = Bone.BODY.ordinal();
            if (!pose.posAbsolute[b]) return; // la animación no mueve el cuerpo con el rig: no hay nada que corregir
            ModelPart root = capeModel.root();
            if (!root.hasChild("cape")) return;
            ModelPart cape = root.getChild("cape");
            // Se descarta el agachado de vanilla de la capa y se pega al cuerpo animado (la capa cuelga de la espalda).
            cape.resetPose();
            double[] r = CapePose.solve(
                    new double[] {cape.x, cape.y + AnimConfig.CAPE_PIVOT_Y_PX, cape.z},
                    new double[] {cape.xRot, cape.yRot, cape.zRot},
                    Bone.BODY.restY + pose.pos[b][1],
                    Bone.BODY.restZ + pose.pos[b][2],
                    Math.toRadians(pose.rot[b][0]),
                    Math.toRadians(AnimConfig.CAPE_FLARE_DEG),
                    AnimConfig.CAPE_EXTRA_BACK_PX);
            cape.x = (float) r[0];
            cape.y = (float) r[1];
            cape.z = (float) r[2];
            cape.xRot = (float) r[3];
            cape.yRot = (float) r[4];
            cape.zRot = (float) r[5];
        } catch (RuntimeException ex) {
            failed = true;
            LOGGER.error("animaciones increibles: error ajustando la capa, se desactivan hasta reiniciar", ex);
        }
    }
}
