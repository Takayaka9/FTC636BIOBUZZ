package org.firstinspires.ftc.teamcode.opmodes.tests;

//import com.bylazar.configurables.annotations.Configurable;
//import com.bylazar.telemetry.PanelsTelemetry;
//import com.bylazar.telemetry.TelemetryManager;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.opmodes.BaseOpMode;
import org.firstinspires.ftc.teamcode.robot.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.robot.subsystems.Hood;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.Stopper;
import org.firstinspires.ftc.teamcode.robot.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.RobotConstants;
//@Configurable
@TeleOp
@Configurable
public class FlyHoodTester extends BaseOpMode {
    //Hood hood;
    Flywheel fly;
    Intake i;
    Stopper s;
    Turret t;
    public static double position = 0.9;
    public static double flypower = 1435;
    TelemetryManager telemetryManager;
    DcMotorEx frontRight;
    Pose hive = RobotConstants.redHive;
    //public TelemetryManager telemetry;
    //Follower follower;
    @Override
    public void init() {
       // hood = new Hood(hardwareMap);
        fly = new Flywheel(hardwareMap);
        i = new Intake(hardwareMap);
        s = new Stopper(hardwareMap);
        t = new Turret(hardwareMap);
        //frontRight = hardwareMap.get(DcMotorEx.class, "fr");
        telemetryManager = PanelsTelemetry.INSTANCE.getTelemetry();
        //telemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        //telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        //follower = Constants.create(hardwareMap);
    }

    @Override
    public void loop() {
        telemetryManager.update();
        telemetryManager.addData("fly speed", fly.telemetry());
        telemetryManager.addData("target", flypower);
        telemetryManager.addData("intakeRPM", i.motorRPM());
        telemetryManager.addData("intakeTarget", Intake.intakeRPM);
        //telemetry.update();
       // hood.setPosition(position);
        fly.run(flypower);
        t.turnTurret(0);
        if(gamepad1.right_bumper){
            i.in().schedule();
        }
        else if(gamepad1.left_bumper){
            i.setMotorPower(-1);
            //frontRight.setPower(1);
        }
        else{
            i.setMotorPower(0);
        }

        if(gamepad1.a){
            s.open().schedule();
        }
        else if(gamepad1.b){
            s.close().schedule();
        }
//        if(gamepad1.a){
//            s.open().schedule();
//        }
//        if(gamepad1.b){
//            s.close().schedule();
//        }
        //telemetry.addData("distance from non-flower red hive", hive.distance(follower.pose()));
//        telemetry.debug("hood angle", position);
//        telemetry.debug("flywheel power", flypower);
    }
    public static int shootWait = 1000;
    public Command shoot(){
        return sequential(
                s.open(),
                i.in(),
                waitMs(shootWait),
                i.stop(),
                s.close()
        );
    }
}
