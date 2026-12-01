package org.firstinspires.ftc.teamcode.robot.subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.utils.Angle.normalizeSigned;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.util.InterpLUT;

import org.firstinspires.ftc.teamcode.util.RobotConstants;

@Configurable
public class Turret {
    private final DcMotorEx t;
    private double encoderPositionOffsetTicks;
    private double manualAngleOffsetRadians;
    public Turret(HardwareMap hardwareMap){
        t = hardwareMap.get(DcMotorEx.class, "turret");
        t.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        t.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        t.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
       // t.setDirection(DcMotorEx.Direction.REVERSE);
        //f = follower;
        encoderPositionOffsetTicks = 0;
        manualAngleOffsetRadians = 0;
        create();
    }
    private static final double TICKS_PER_REV = 145.1; //I think this is still right, revolutions per tick
    private static final double TURRET_GEAR_RATIO = ((double) 97 /30); //have to change later
    private static final double TICKS_PER_RADIAN = (TICKS_PER_REV * TURRET_GEAR_RATIO) / (Math.PI * 2);
    private static final double ENCODER_RESET_THRESHOLD_TICKS = 5;
    public static double multiplier = 0;
    public double tAngle = 0;
    public double hAngle = 0;
    public void aim(Pose goal, Pose current, Follower f){
        double hiveAngle = Math.atan2(goal.y() - current.y(), goal.x() - current.x()); //angle of hive from robot
        hAngle = hiveAngle;
        double robotHeading = current.heading();
        // Use the shortest signed angle so mirrored blue headings near the +/-pi wrap
        // don't send the turret to the opposite hard stop.
        double turretAngle = normalizeSigned(hiveAngle - robotHeading);// + manualAngleOffsetRadians + f.tangentialVelocity()*multiplier;
        tAngle = turretAngle;
        //will change below based on turret limits
        double targetPos = turretAngle * TICKS_PER_RADIAN;
        turnTurret(targetPos);
    }
    public double getTurretOffset(){
        return encoderPositionOffsetTicks;
    }
    //sets offsets
    public void setOffset(double newOffset){
        encoderPositionOffsetTicks = newOffset;
    }
    //call at beginning of tele
    public void useLastTurretPos(){
        if(Math.abs(t.getCurrentPosition()) < ENCODER_RESET_THRESHOLD_TICKS){
            setOffset(RobotConstants.turretPosTransfer);
        }
        else{
            setOffset(0);
        }
    }
    public int getPosition(){
        return t.getCurrentPosition();
    }
    //adds manual offsets by a little in either direction
    public CommandBuilder incrementLeft(){
        return instant(() -> manualAngleOffsetRadians += 0.1);
    }
    public CommandBuilder incrementRight(){
        return instant(() -> manualAngleOffsetRadians -= 0.1);
    }
    private final ElapsedTime turretTime= new ElapsedTime();
    private double lastTurretError = 0;
    //pid for turret
    public void turnTurret(double tPosition) {
        double cPosition = t.getCurrentPosition() + getTurretOffset();
        double error = tPosition - cPosition;

        double dt = turretTime.seconds();
        if (dt < 0.0001) dt = 0.0001;
        double derivative = (error - lastTurretError) / dt;

        lastTurretError = error;

        turretTime.reset();

        double output = (error * TurretConstants.Kp);
        output = Math.max(-0.5, Math.min(0.5, output)); //slowing it down for testing

        t.setPower(output);
    }
    @SuppressWarnings("FieldMayBeFinal")
    //@Configurable
    public static class TurretConstants {
        private static double Kp = 0.02; //originaly 0.03
        private static double Kf = -0.1;
        private static double Ki = 0;
        public static final double overrideSensitivity = 10;
        private static double angleMultiplier = 0.01;
        private static double magnitudeMultiplier = 0.01;
        private static double lowPassAlpha = 0.2;
        private static double maxChange = 0.05;
    }
    //interpLUT for SOTM
    InterpLUT flightTime = new InterpLUT();
    public void create(){
        flightTime.add(0, 0.22);
        flightTime.add(10000000, 1.02);
        flightTime.createLUT();
    }
    public double getLUT(double input){
        return flightTime.get(input);
    }
}
