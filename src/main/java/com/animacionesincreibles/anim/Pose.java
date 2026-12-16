package com.animacionesincreibles.anim;

/**
 * Resultado del solver. Rotación en GRADOS.
 * Si absolute[bone] es true, la rotación sustituye a la de vanilla; si no, es un delta que se suma.
 */
public final class Pose {
    public final double[][] rot = new double[Bone.COUNT][3];
    public final double[][] pos = new double[Bone.COUNT][3];
    public final boolean[] rotTouched = new boolean[Bone.COUNT];
    public final boolean[] rotAbsolute = new boolean[Bone.COUNT];
    public final boolean[] posTouched = new boolean[Bone.COUNT];
    /** Si es true, pos[] ya está en ejes de Java y se aplica como reposo + pos (sustituye a vanilla). */
    public final boolean[] posAbsolute = new boolean[Bone.COUNT];

    /** El solver movió el cuerpo con el rig de Bedrock (agacharse): la cabeza debe heredar la rotación del cuerpo. */
    public boolean headFollowsBody;

    /** Entrada suave al agacharse: reduce las rotaciones absolutas y los desplazamientos hacia la pose de pie (e = 0) o los deja enteros (e = 1). */
    public void blendCrouch(double e) {
        for (int i = 0; i < Bone.COUNT; i++) {
            if (rotTouched[i] && rotAbsolute[i]) {
                for (int k = 0; k < 3; k++) rot[i][k] *= e;
            }
            if (posTouched[i] && posAbsolute[i]) {
                for (int k = 0; k < 3; k++) pos[i][k] *= e;
            }
        }
    }
}
