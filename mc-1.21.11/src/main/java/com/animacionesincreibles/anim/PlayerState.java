package com.animacionesincreibles.anim;

/** Foto del estado del jugador que necesita el solver (independiente de Minecraft). */
public final class PlayerState implements Molang.Env {
    public double animTime;      // segundos
    public double pitch;         // grados
    public double yaw;           // grados (cabeza relativa al cuerpo)
    public double groundSpeed;   // bloques/segundo
    public boolean sleeping, fallFlying, swimming, passenger, crouching, usingItem;
    public HandPose rightHand = HandPose.NONE;
    public HandPose leftHand = HandPose.NONE;
    public double attackProgress; // 0..1 (0 = sin golpear)
    public boolean attackRight = true;

    @Override
    public double query(String name) {
        return switch (name) {
            case "query.anim_time", "query.life_time" -> animTime;
            case "query.pitch", "query.head_x_rotation" -> pitch;
            case "query.yaw", "query.head_y_rotation" -> yaw;
            case "query.ground_speed" -> groundSpeed;
            default -> 0;
        };
    }
}
