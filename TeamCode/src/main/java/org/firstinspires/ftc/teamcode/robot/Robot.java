package org.firstinspires.ftc.teamcode.robot;

//import com.bylazar.configurables.annotations.Configurable;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.Stopper;
import org.firstinspires.ftc.teamcode.robot.subsystems.Turret;
import org.firstinspires.ftc.teamcode.robot.subsystems.Wedge;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.RobotConstants;
import org.firstinspires.ftc.teamcode.util.ShotSolver;
import org.firstinspires.ftc.teamcode.util.Sides;

@Configurable
public class Robot {
    //our robot class; name to be changed
    //add all functions that require multiple subsystems that are used in both auto and tele here
    public Follower follower;
    public TelemetryManager telemetry;
    public final Flywheel fly;
    //public final Hood hood;
    public final Intake intake;
    public final Stopper stop;
    public final Turret turret;
    public final Wedge wedge;
    //public final Webcam webcam;
    public Pose hivePos;
    public Pose flowerHivePos; //flower side hive
    public Pose hiveAim; //the alliance AND side we're aiming at (naming up for debate)
    Sides side;
    //initializing all of our subsystems
    public Robot(HardwareMap h, Alliance a){
        follower = Constants.create(h);
        telemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        fly = new Flywheel(h);
        turret = new Turret(h);
        //hood = new Hood(h);
        intake = new Intake(h);
        stop = new Stopper(h);
        wedge = new Wedge(h);
        //webcam = new Webcam(h);
        setHives(a);
        hiveAim = hivePos; //default hive side is non-flower side (up at start of auto)
        side = Sides.NONFLOWER; //default hive side is non-flower side (up at start of auto)
    }
    public void periodic(){
        follower.update();
        telemetry.update();
        returnData("Pose", follower.pose());
        turret.aim(hiveAim, follower.pose(), follower);
        fly.setTarget(flySpeedManual);
        if (fly.getTarget() > 0) {
            fly.run(fly.getTarget());
        } else {
            fly.stop();
        }
    }
    public final ShotSolver solver = new ShotSolver();
    public void automatic(){
        switchSide();
        // field-relative velocity from the Pinpoint (in/s, rad/s)
//        double vx = follower.velocity().toVector2D().x();
//        double vy = follower.velocity().toVector2D().y();
//        double omega = follower.velocity().omega;
//        solver.update(follower.pose(), vx, vy, omega, hiveAim);
//
//        // aim everything at the VIRTUAL hive, from where we'll be when the ball leaves
//        turret.aim(solver.virtualGoal, solver.futurePose, solver.omega);
//        //hood.angleHood(solver.virtualGoal, solver.futurePose);
//        fly.run(flySpeedManual);
        turret.aim(hiveAim, follower.pose(), follower);
        fly.run(flySpeedManual);

        returnData("SOTM vx", solver.vx);
        returnData("SOTM vy", solver.vy);
        returnData("SOTM virtual hive", solver.virtualGoal);
        returnData("SOTM dist", solver.distance);
        returnData("SOTM ready", readyToShoot());
    }
    public boolean readyToShoot(){
        return turret.onTarget() && fly.atSpeed();
    }
    public static int flySpeedManual = 1410;
    public void manual(){
        turret.turnTurret(0);
        //hood.setPosition(0.9);
        fly.setTarget(flySpeedManual);
        //find neutral values for both!
    }
    private void setHives(Alliance a){
        if(a == Alliance.RED){
            hivePos = RobotConstants.redHive;
            flowerHivePos = RobotConstants.redHiveFlower;
        } else if(a == Alliance.BLUE){
            hivePos = RobotConstants.blueHive;
            flowerHivePos = RobotConstants.blueHiveFlower;
        }
    }
    public void switchSide(){
        if(follower.pose().x()>=72){
            hiveAim = flowerHivePos;
            side = Sides.FLOWER;
        } else if(follower.pose().x()<72){
            hiveAim = hivePos;
            side = Sides.NONFLOWER;
        }
    }
    public void endAuto(){
        //webcam.close();
        RobotConstants.turretPosTransfer = turret.getPosition();
        RobotConstants.poseTransfer = follower.pose();
    }
    public static int shootWait = 2000;
    public Command shoot(){
        return sequential(
                intake.stop(),
                stop.open(),
                waitMs(500),
                intake.in(),
                waitMs(shootWait),
                intake.stop(),
                stop.close()
        );
    }
    public Command followPath(Path p){
        return follow(follower, p);
    }
    public void relocalize(){
        follower.setPose(RobotConstants.reloc);
    }
    public void returnData(String key, Object value){
        telemetry.addData(key, value);
    }
}