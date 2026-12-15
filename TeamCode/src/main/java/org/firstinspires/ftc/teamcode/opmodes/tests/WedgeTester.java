package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.opmodes.BaseOpMode;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.Wedge;
@TeleOp
public class WedgeTester extends BaseOpMode {
    Wedge wedge;
    Intake i;
    Follower f;
    @Override
    public void init() {
        super.init();
        f = Constants.create(hardwareMap);
        wedge = new Wedge(hardwareMap);
        i = new Intake(hardwareMap);
    }

    @Override
    public void loop() {
        super.loop();
        f.update();
        double forward = -gamepad1.left_stick_y;
        double lateral = -gamepad1.left_stick_x;
        double turn = -gamepad1.right_stick_x;
        f.manual(forward, lateral, turn);

        if(gamepad1.aWasPressed()){
            wedge.down().schedule();
        }
        if(gamepad1.bWasPressed()){
            wedge.up().schedule();
        }

        if(gamepad1.right_bumper){
            i.in().schedule();
        } else if(gamepad1.left_bumper){
            i.out().schedule();
        } else{
            i.stop().schedule();
        }
    }
}
