package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.util.InterpLUT;
@Configurable
public class Flywheel {
    private final DcMotorEx fly;
    private final InterpLUT lut = new InterpLUT();
    public Flywheel(HardwareMap hardwareMap){
        fly = hardwareMap.get(DcMotorEx.class, "fly");
        fly.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        fly.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        //fly.setDirection(DcMotorEx.Direction.REVERSE);
        lut.add(0, r1);
        lut.add(d1, r1);
        lut.add(d2, r2);
        lut.add(d3, r3);
        lut.add(d4, r4);
        lut.add(d5, r5);
        lut.add(d6, r6);
        lut.add(1000, r6);
        lut.createLUT();
    }
    //bangbang controller (not in use)
    private void bangbang(double target, DcMotorEx m){
        if(Math.abs(target - fly.getVelocity()) < 40){
            m.setPower(0);
        }
        else if(target > fly.getVelocity()){
            m.setPower(1);
        }
    }
    //pid for flywheel
    private void pid(double target, DcMotorEx m){
        double vel = fly.getVelocity();
        double error = target - vel;
        double feedForward = Ks + (target * Kv);
        double output = error* Kp + feedForward;

        m.setPower(output);
    }
    double target = 0;
    //sets target either by passing in pose and calculating distance or direct rpm
    public void setTarget(Pose goal, Pose current){
        target = lut.get(current.distance(goal));
    }
    public void setTarget(double t){
        target = t;
    }
    public double getTarget(){
        return target;
    }
    //runs the actual flywheel
    public void run(double target){
        if(!nearTarget(target)){
            fly.setPower(1);
        } else{
            pid(target, fly);
        }
    }
    public void stop(){
        fly.setPower(0);
    }
    public double telemetry(){
        return fly.getVelocity();
    }
    public boolean nearTarget(double target){
        return (target - fly.getVelocity()) < 100;
    }
    public static double shootTolerance = 40; // ticks/s, both directions
    //used to gate feeding: only shoot when the flywheel is actually at speed
    public boolean atSpeed(){
        return target > 0 && Math.abs(target - fly.getVelocity()) < shootTolerance;
    }
    public static double Kp = 0.02;
    public static double Kd = 0;
    public static double Kv = 0.00028;
    public static double Ks = 0.2;
    public static double minActiveTps = 900;
    public static double maxError = 3;
    //really ugly interpLUT system
    static double d1 = 36; static double r1 = 850;//tuned
    static double d2 = 53.6; static double r2 = 1000;
    static double d3 = 73.5; static double r3 = 1075;
    static double d4 = 100; static double r4 = 1125;
    static double d5 = 135.5; static double r5 = 1350;
    static double d6 = 150; static double r6 = 1360;
    public static double brake = -0.3;
}