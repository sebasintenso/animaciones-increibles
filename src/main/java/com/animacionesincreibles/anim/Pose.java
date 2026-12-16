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
}
