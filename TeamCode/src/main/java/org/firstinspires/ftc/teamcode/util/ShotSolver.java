package org.firstinspires.ftc.teamcode.util;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.seattlesolvers.solverslib.util.InterpLUT;

/**
 * Shoot on the move: instead of aiming at the real hive, aim at a "virtual hive"
 * shifted opposite to the robot's velocity by (velocity * time of flight).
 * Turret angle and flywheel speed are then computed from the virtual hive
 * with the normal stationary LUTs.
 */
@Configurable
public class ShotSolver {
    public static boolean enabled = false;      // false = plain stationary aiming (for comparing)
    public static double latency = 0.08;       // s from "decide to shoot" to ball leaving; tune
    public static int iterations = 4;
    public static double velAlpha = 0.5;       // low-pass on velocity (1 = no filtering)

    // filtered field-relative velocity (in/s, rad/s)
    public double vx = 0, vy = 0, omega = 0;

    public Pose futurePose = new Pose(72, 72, 0);  // where the robot will be when the ball leaves
    public Pose virtualGoal = new Pose(72, 72);
    public double distance = 0;
    public double tof = 0;

    // time of flight (s) vs distance to hive (in). Same distances as the Flywheel LUT.
    // MEASURE THESE: slow-mo video, frames from leaving the shooter to reaching the hive.
    static double d1 = 36;    static double t1 = 0.35;
    static double d2 = 53.6;  static double t2 = 0.42;
    static double d3 = 73.5;  static double t3 = 0.50;
    static double d4 = 100;   static double t4 = 0.60;
    static double d5 = 135.5; static double t5 = 0.72;
    static double d6 = 150;   static double t6 = 0.78;
    private final InterpLUT tofLut = new InterpLUT();

    public ShotSolver() {
        tofLut.add(0, t1);
        tofLut.add(d1, t1);
        tofLut.add(d2, t2);
        tofLut.add(d3, t3);
        tofLut.add(d4, t4);
        tofLut.add(d5, t5);
        tofLut.add(d6, t6);
        tofLut.add(1000, t6);
        tofLut.createLUT();
    }

    private double timeOfFlight(double d) {
        // InterpLUT throws outside its range, so keep the input inside it
        return tofLut.get(Math.max(1, Math.min(999, d)));
    }

    /**
     * @param pose   current robot pose (field frame)
     * @param rawVx  robot x velocity, field frame (in/s)
     * @param rawVy  robot y velocity, field frame (in/s)
     * @param rawOmega robot angular velocity (rad/s)
     * @param goal   the real hive we're aiming at
     */
    public void update(Pose pose, double rawVx, double rawVy, double rawOmega, Pose goal) {
        vx += velAlpha * (rawVx - vx);
        vy += velAlpha * (rawVy - vy);
        omega += velAlpha * (rawOmega - omega);

        double useVx = enabled ? vx : 0;
        double useVy = enabled ? vy : 0;
        double useW = enabled ? omega : 0;

        // 1. predict where the robot will be when the ball actually leaves
        double x = pose.x() + useVx * latency;
        double y = pose.y() + useVy * latency;
        double h = pose.heading() + useW * latency;
        futurePose = new Pose(x, y, h);

        // 2. iterate: tof depends on distance, distance depends on the virtual goal
        double gx = goal.x(), gy = goal.y();
        double d = Math.hypot(gx - x, gy - y);
        for (int i = 0; i < iterations; i++) {
            tof = timeOfFlight(d);
            gx = goal.x() - useVx * tof;
            gy = goal.y() - useVy * tof;
            d = Math.hypot(gx - x, gy - y);
        }
        virtualGoal = new Pose(gx, gy);
        distance = d;
    }
}