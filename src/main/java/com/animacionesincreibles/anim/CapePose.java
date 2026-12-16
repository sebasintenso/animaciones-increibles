package com.animacionesincreibles.anim;

/**
 * Cálculo (Java puro) de dónde debe ir la capa para quedar pegada al torso inclinado.
 * La capa es hija del cuerpo: se toma su posición de reposo (colgando de la espalda) y se le aplica
 * la misma transformación que al cuerpo (mover + inclinar alrededor del eje X).
 * Resultado en ejes de Java (Y hacia abajo), ángulos en radianes con el orden ZYX de ModelPart.
 */
public final class CapePose {
    private CapePose() {}

    /**
     * @param rest      posición de reposo de la capa {x, y, z} (píxeles)
     * @param restRot   rotación de reposo de la capa {xRot, yRot, zRot} (radianes)
     * @param bodyY     posición Y del cuerpo animado (px)
     * @param bodyZ     posición Z del cuerpo animado (px)
     * @param leanRad   inclinación del cuerpo hacia adelante (radianes)
     * @param flareRad  separación extra del borde inferior de la capa respecto a la espalda (radianes)
     * @param extraBack píxeles extra hacia atrás
     * @return {x, y, z, xRot, yRot, zRot}
     */
    public static double[] solve(double[] rest, double[] restRot, double bodyY, double bodyZ,
                                 double leanRad, double flareRad, double extraBack) {
        double cs = Math.cos(leanRad), sn = Math.sin(leanRad);
        double x = rest[0];
        double y = bodyY + rest[1] * cs - rest[2] * sn;
        double z = bodyZ + rest[1] * sn + rest[2] * cs + extraBack;

        double[][] rInit = mul(rz(restRot[2]), mul(ry(restRot[1]), rx(restRot[0])));
        double[][] r = mul(rx(leanRad + flareRad), rInit);

        double b = Math.asin(Math.max(-1, Math.min(1, -r[2][0])));
        double a = Math.atan2(r[2][1], r[2][2]);
        double c = Math.atan2(r[1][0], r[0][0]);
        return new double[] {x, y, z, a, b, c};
    }

    private static double[][] rx(double t) {
        double c = Math.cos(t), s = Math.sin(t);
        return new double[][] {{1, 0, 0}, {0, c, -s}, {0, s, c}};
    }

    private static double[][] ry(double t) {
        double c = Math.cos(t), s = Math.sin(t);
        return new double[][] {{c, 0, s}, {0, 1, 0}, {-s, 0, c}};
    }

    private static double[][] rz(double t) {
        double c = Math.cos(t), s = Math.sin(t);
        return new double[][] {{c, -s, 0}, {s, c, 0}, {0, 0, 1}};
    }

    private static double[][] mul(double[][] a, double[][] b) {
        double[][] o = new double[3][3];
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                for (int k = 0; k < 3; k++) o[i][j] += a[i][k] * b[k][j];
        return o;
    }
}
