package org.firstinspires.ftc.teamcode.opmodes.auto;

import org.firstinspires.ftc.teamcode.opmodes.BaseOpMode;
import org.firstinspires.ftc.teamcode.robot.Robot;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.AutoPaths;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

public class twoTipAutoAssurance extends BaseOpMode {
    Robot r;
    AutoPaths ap;
    Alliance a;
    public twoTipAutoAssurance(Alliance a){
        ap = new AutoPaths(a);
        this.a = a;
    }
    public static int status = 0;
    private Command incrementStatus(){
        return instant(() -> status++);
    }
    private Command autoRoutine() {
        return sequential(
                // Add mechanism commands here.
                incrementStatus(),//1
                waitMs(2000),
                r.shoot(),
                r.wedge.up(),
                incrementStatus(),
                parallel(
                        r.intake.in(),
                        r.followPath(ap.startToGarden())
                ),
                incrementStatus(),//2
                waitMs(1000),
                r.followPath(ap.gardenToShoot()),
                r.intake.stop(),
                r.shoot(),
                r.wedge.down(),
                incrementStatus(),//3
                r.followPath(ap.shootToClearance()),
                waitMs(1000),
                r.followPath(ap.flower1Set()),
                //r.wedge.down(),
                r.intake.stop(),
                parallel(
                        r.intake.in(),
                        r.followPath(ap.flower1In())
                ),
                incrementStatus(),//4
                waitMs(1000),
                parallel(
                        r.followPath(ap.flower1Out()),
                        r.intake.stop()
                ),

                r.followPath(ap.flower1ToShoot2()),
                r.shoot(),
                incrementStatus(),//5
                parallel(
                        r.wedge.down(),
                        r.intake.in(),
                        r.followPath(ap.shootToFlower2())
                ),
                waitMs(1000),
                r.shoot(),
                incrementStatus(),//6
                r.followPath(ap.flower2Out()),
                parallel(
                        r.wedge.up(),
                        r.intake.stop(),
                        r.followPath(ap.park())
                ),
                incrementStatus()//7
        );
    }

    @Override
    public void init() {
        super.init();
        status = 0;
        r = new Robot(hardwareMap, a);
        r.follower.setPose(ap.startNonFlower);
        r.follower.update();
    }

    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        super.loop();
        r.periodic();
        r.follower.update();
        r.telemetry.addData("status", status);
    }

    @Override
    public void stop(){
        r.endAuto();
    }
}