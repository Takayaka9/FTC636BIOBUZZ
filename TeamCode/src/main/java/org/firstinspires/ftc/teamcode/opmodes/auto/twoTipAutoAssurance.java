package org.firstinspires.ftc.teamcode.opmodes.auto;

import org.firstinspires.ftc.teamcode.opmodes.BaseOpMode;
import org.firstinspires.ftc.teamcode.robot.Robot;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.AutoPaths;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

@Autonomous
public class twoTipAutoAssurance extends BaseOpMode {
    Robot r;
    AutoPaths ap;
    Alliance a;
    public twoTipAutoAssurance(Alliance a){
        ap = new AutoPaths(a);
        this.a = a;
    }
    private Command autoRoutine() {
        return sequential(
                // Add mechanism commands here.
                r.shoot(),
                parallel(
                        r.intake.in(),
                        r.followPath(ap.startToGarden())
                ),
                waitMs(1000),
                r.followPath(ap.gardenToShoot()),
                r.intake.stop(),
                r.shoot(),
                r.followPath(ap.shootToClearence()),

                waitMs(1000),
                r.followPath(ap.flower1Set()),
                r.intake.stop(),
                parallel(
                        r.wedge.down(),
                        r.intake.in(),
                        r.followPath(ap.flower1In())
                ),
                waitMs(1000),
                parallel(
                        r.followPath(ap.flower1Out()),
                        r.wedge.up(),
                        r.intake.stop()
                ),

                r.followPath(ap.flower1ToShoot2()),
                r.shoot(),
                parallel(
                        r.wedge.down(),
                        r.intake.in(),
                        r.followPath(ap.shootToFlower2())
                ),
                waitMs(1000),
                r.shoot(),
                r.followPath(ap.flower2Out()),
                parallel(
                        r.wedge.up(),
                        r.intake.stop(),
                        r.followPath(ap.park())
                )
        );
    }

    public void init() {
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
        r.periodic();
        r.follower.update();
    }

    @Override
    public void stop(){
        r.endAuto();
    }
}