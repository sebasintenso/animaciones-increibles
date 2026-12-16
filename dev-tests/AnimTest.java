import com.animacionesincreibles.anim.*;
import java.nio.file.*;
import java.util.*;

public class AnimTest {
    static void show(String label, Pose p) {
        System.out.println("== " + label);
        for (Bone b : Bone.values()) {
            int i = b.ordinal();
            if (!p.rotTouched[i]) continue;
            System.out.printf("  %-10s %s [%.2f, %.2f, %.2f]%n", b, p.rotAbsolute[i] ? "abs" : "add",
                p.rot[i][0], p.rot[i][1], p.rot[i][2]);
        }
    }

    public static void main(String[] args) throws Exception {
        String json = Files.readString(Path.of(args[0]));
        Map<String, BedrockAnimation> lib = BedrockAnimation.parse(json);
        System.out.println("animaciones cargadas: " + lib.size());

        PlayerState s = new PlayerState();
        s.animTime = 0; s.pitch = 10; s.yaw = -20;
        show("idle quieto t=0 (arm z debe ser +-5, head 10/-20)", AnimationSolver.solve(lib, s));

        s.animTime = 1.0; s.groundSpeed = 4.3;
        show("caminando t=1s (brazos x = +-sin(500)*80 = +-51.4)", AnimationSolver.solve(lib, s));

        s.groundSpeed = 0; s.crouching = true;
        show("sneaking quieto (body 25.5)", AnimationSolver.solve(lib, s));

        s.crouching = false; s.passenger = true;
        show("sit (piernas -90, +-15)", AnimationSolver.solve(lib, s));

        s.passenger = false; s.rightHand = HandPose.BOW;
        show("arco en mano derecha (x = -75+pitch = -65)", AnimationSolver.solve(lib, s));

        s.rightHand = HandPose.ITEM; s.attackProgress = 0.375; s.attackRight = true; // 0.125s
        show("item + golpe a 0.125s (brazo derecho: idle + (-22.5) + swing -91.5)", AnimationSolver.solve(lib, s));

        s.rightHand = HandPose.NONE; s.attackProgress = 0;
        s.swimming = true; s.groundSpeed = 2;
        show("nadando", AnimationSolver.solve(lib, s));
        s.swimming = false; s.sleeping = true;
        show("durmiendo", AnimationSolver.solve(lib, s));

        // Molang suelto
        PlayerState e = new PlayerState(); e.animTime = 0.5; e.pitch = 30;
        String[] tests = {"-75+query.pitch", "math.sin(90)", "math.clamp(5*170,0,80)", "q.pitch > 20 ? 1 : 2", "-(3 + (math.cos(0) * 2))"};
        for (String t : tests) System.out.println(t + " = " + Molang.compile(t).eval(e));
    }
}
