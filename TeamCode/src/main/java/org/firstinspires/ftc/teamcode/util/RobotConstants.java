package org.firstinspires.ftc.teamcode.util;

import com.pedropathing.math.Pose;

public class RobotConstants {
    public static double turretPosTransfer = 0; //to transfer turret position between opmodes
    public static Pose poseTransfer = new Pose(72, 72, 0);
    //OFFICIALLY, x for red is 58 and x for blue is 84. CHANGE FOR COMP/IF IT ISN'T AIMING AS WELL WITH FULL FIELD
    public static final Pose redHiveFlower = new Pose(54, 82); //this means flower side
    public static final Pose redHive = new Pose(54, 60);
    public static final Pose blueHiveFlower = new Pose(80, 60);
    public static final Pose blueHive = new Pose(80, 82);
    public static Pose reloc = new Pose(7.3, 110, Math.toRadians(90));

}
