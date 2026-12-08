package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.opmodes.BaseOpMode;
import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.util.Alliance;
@TeleOp
public class OffsetTester extends BaseOpMode {
    Robot robot;
    @Override
    public void init() {
        super.init();
        robot = new Robot(hardwareMap, Alliance.RED);
    }

    @Override
    public void loop() {
        super.loop();
        robot.follower.update();
        robot.telemetry.update();

        double forward = -gamepad1.left_stick_y;
        double lateral = -gamepad1.left_stick_x;
        double turn = -gamepad1.right_stick_x;

        robot.follower.manual(forward, lateral, turn);

        robot.telemetry.addData("x", robot.follower.pose().x());
        robot.telemetry.addData("y", robot.follower.pose().y());
    }
}
