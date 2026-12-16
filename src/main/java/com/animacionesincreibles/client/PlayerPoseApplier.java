package com.animacionesincreibles.client;

import static com.animacionesincreibles.AnimacionesIncreibles.LOGGER;

import com.animacionesincreibles.AnimConfig;
import com.animacionesincreibles.anim.AnimationSolver;
import com.animacionesincreibles.anim.BedrockAnimation;
import com.animacionesincreibles.anim.Bone;
import com.animacionesincreibles.anim.HandPose;
import com.animacionesincreibles.anim.PlayerState;
import com.animacionesincreibles.anim.Pose;
import java.util.Map;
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

            HumanoidModel<?> m = model;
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
     * Aquí se le suman esas diferencias (respecto al agachado normal de vanilla) para que siga la espalda.
     */
    @SuppressWarnings("rawtypes")
    public static void applyCape(Model capeModel, AvatarRenderState state) {
        if (failed) return;
        try {
            Map<String, BedrockAnimation> lib = AnimationLibrary.get();
            if (lib.isEmpty()) return;
            Pose pose = AnimationSolver.solve(lib, buildState(state));
            int b = Bone.BODY.ordinal();
            if (!pose.posAbsolute[b]) return; // la animación no mueve el cuerpo con el rig: no hay nada que corregir
            ModelPart root = capeModel.root();
            if (!root.hasChild("cape")) return;
            ModelPart cape = root.getChild("cape");
            // Estado del cuerpo en vanilla (el modelo de la capa también es un HumanoidModel y ya trae el agachado de vanilla).
            double vanillaY = AnimConfig.VANILLA_CROUCH_DROP_PX;
            double vanillaZ = 0;
            double vanillaRotDeg = AnimConfig.VANILLA_CROUCH_LEAN_DEG;
            if (capeModel instanceof HumanoidModel<?> hm) {
                vanillaY = hm.body.y;
                vanillaZ = hm.body.z;
                vanillaRotDeg = Math.toDegrees(hm.body.xRot);
            }
            // Dónde queda el cuerpo con la animación del JSON.
            double newY = Bone.BODY.restY + pose.pos[b][1];
            double newZ = Bone.BODY.restZ + pose.pos[b][2];
            double newRotDeg = pose.rot[b][0];
            // La capa sigue la diferencia entre el cuerpo animado y el cuerpo de vanilla.
            cape.y += (float) (newY - vanillaY);
            cape.z += (float) (newZ - vanillaZ + AnimConfig.CAPE_EXTRA_BACK_PX);
            cape.xRot += (float) Math.toRadians((newRotDeg - vanillaRotDeg) * AnimConfig.CAPE_ROT_SIGN);
        } catch (RuntimeException ex) {
            failed = true;
            LOGGER.error("animaciones increibles: error ajustando la capa, se desactivan hasta reiniciar", ex);
        }
    }
}
