package com.veryrareanimations.client;

import static com.veryrareanimations.VeryRareAnimations.LOGGER;

import com.veryrareanimations.AnimConfig;
import com.veryrareanimations.anim.AnimationSolver;
import com.veryrareanimations.anim.BedrockAnimation;
import com.veryrareanimations.anim.Bone;
import com.veryrareanimations.anim.CrouchBlend;
import com.veryrareanimations.anim.HandPose;
import com.veryrareanimations.anim.PlayerState;
import com.veryrareanimations.anim.Pose;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Aplica la pose calculada sobre el PlayerModel de Minecraft 1.21.1.
 * Solo se tocan rotaciones/posiciones de ModelPart: la textura (skin custom, capas, mangas, pantalones, sombrero)
 * no se toca, así que cualquier skin o resource pack sigue funcionando igual.
 * La armadura copia la pose del modelo del jugador (el propio juego lo hace), así que la sigue sola.
 */
public final class PlayerPoseApplier {
    private static boolean failed = false;

    private PlayerPoseApplier() {}

    public static void apply(PlayerModel<?> model, LivingEntity entity, ModelPart cloak,
                             float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (failed) return;
        try {
            Map<String, BedrockAnimation> lib = AnimationLibrary.get();
            if (lib.isEmpty()) return;

            HumanoidModel<?> m = model;
            PlayerState st = new PlayerState();
            st.animTime = ageInTicks / 20.0;
            st.pitch = headPitch;
            st.yaw = netHeadYaw;
            st.groundSpeed = limbSwingAmount * AnimConfig.GROUND_SPEED_FACTOR;
            st.sleeping = entity.getPose() == net.minecraft.world.entity.Pose.SLEEPING;
            st.fallFlying = entity.isFallFlying();
            st.swimming = entity.isVisuallySwimming();
            st.passenger = entity.isPassenger();
            st.crouching = entity.isCrouching();
            st.usingItem = entity.isUsingItem();
            st.rightHand = HandPose.fromVanilla(m.rightArmPose.name());
            st.leftHand = HandPose.fromVanilla(m.leftArmPose.name());
            st.attackProgress = m.attackTime;
            HumanoidArm main = entity.getMainArm();
            HumanoidArm attackArm = entity.swingingArm == InteractionHand.MAIN_HAND ? main : main.getOpposite();
            st.attackRight = attackArm == HumanoidArm.RIGHT;

            Pose pose = AnimationSolver.solve(lib, st);
            double ease = crouchEase(entity, st);
            if (pose.headFollowsBody && ease < 1.0) pose.blendCrouch(ease);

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
                        part.x = (float) (b.restX + pose.pos[i][0]);
                        part.y = (float) (b.restY + pose.pos[i][1]);
                        part.z = (float) (b.restZ + pose.pos[i][2]);
                    } else if (AnimConfig.APPLY_POSITIONS) {
                        part.x += (float) pose.pos[i][0];
                        part.y -= (float) pose.pos[i][1];
                        part.z += (float) pose.pos[i][2];
                    }
                }
            }

            // Cabeza al agacharse: rotación final = rotación del cuerpo * mirada de vanilla.
            if (pose.headFollowsBody) {
                Quaternionf torso = new Quaternionf().rotationZYX(m.body.zRot, m.body.yRot, m.body.xRot);
                Quaternionf look = new Quaternionf().rotationZYX(lookZ, lookY, lookX);
                Vector3f euler = torso.mul(look).getEulerAnglesZYX(new Vector3f());
                m.head.xRot = euler.x + (float) Math.toRadians(AnimConfig.SNEAK_HEAD_EXTRA_TILT_DEG * ease);
                m.head.yRot = euler.y;
                m.head.zRot = euler.z;
            }

            // Capas de la skin: en 1.21.1 son piezas sueltas, se les copia la transformación del hueso.
            copy(m.hat, m.head);
            copy(model.jacket, m.body);
            copy(model.rightSleeve, m.rightArm);
            copy(model.leftSleeve, m.leftArm);
            copy(model.rightPants, m.rightLeg);
            copy(model.leftPants, m.leftLeg);

            // Capa: pegada a la espalda del cuerpo animado (solo al agacharse con el cuerpo inclinado).
            int bi = Bone.BODY.ordinal();
            if (cloak != null && st.crouching && pose.posAbsolute[bi]) {
                moveCloak(cloak, pose, entity);
            }
        } catch (RuntimeException ex) {
            failed = true;
            LOGGER.error("VeryRareAnimations: error aplicando animaciones, se desactivan hasta reiniciar", ex);
        }
    }

    private static void copy(ModelPart layer, ModelPart owner) {
        layer.x = owner.x;
        layer.y = owner.y;
        layer.z = owner.z;
        layer.xRot = owner.xRot;
        layer.yRot = owner.yRot;
        layer.zRot = owner.zRot;
    }

    /**
     * En 1.21.1 la capa se dibuja girada (6 + 25 grados al agacharse) alrededor del cuello, y su pieza "cloak"
     * se desplaza dentro de ese sistema girado y volteado 180 grados. Aquí se calcula el desplazamiento y el giro
     * extra para que el borde de arriba de la capa quede sobre la espalda del cuerpo ya inclinado.
     * (Con los valores normales de vanilla esta cuenta da y = 1.85, z = 1.4: los mismos números que usa Mojang.)
     */
    private static void moveCloak(ModelPart cloak, Pose pose, LivingEntity entity) {
        int b = Bone.BODY.ordinal();
        double theta = Math.toRadians(pose.rot[b][0]);
        double neckY = pose.pos[b][1];
        double neckZ = pose.pos[b][2];
        double phi = Math.toRadians(AnimConfig.CLOAK_LAYER_TILT_DEG);

        // punto de arriba de la espalda del cuerpo animado (la espalda está 2 px detrás del centro)
        double backY = neckY - 2.0 * Math.sin(theta);
        double backZ = neckZ + 2.0 * Math.cos(theta);
        // el juego pivota la capa en (0, 0, 2)
        double dy = backY;
        double dz = backZ - 2.0;

        double cy = dy * Math.cos(phi) + dz * Math.sin(phi);
        double cz = dy * Math.sin(phi) - dz * Math.cos(phi);
        // con peto puesto vanilla separa la capa de la espalda
        if (!entity.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            cy -= 1.0;
            cz -= 1.1;
        }
        cloak.x = 0;
        cloak.y = (float) cy;
        cloak.z = (float) cz;
        cloak.xRot = (float) (phi - theta - Math.toRadians(AnimConfig.CAPE_FLARE_DEG));
    }

    /** 0..1: cuánto de la pose de agachado se aplica (transición opcional). 1 si no está agachado. */
    private static double crouchEase(LivingEntity entity, PlayerState st) {
        if (!AnimConfig.SNEAK_ENTER_TRANSITION) return 1.0;
        int key = entity.getId();
        if (!st.crouching) {
            CrouchBlend.reset(key);
            return 1.0;
        }
        return CrouchBlend.progress(key, System.nanoTime());
    }
}
