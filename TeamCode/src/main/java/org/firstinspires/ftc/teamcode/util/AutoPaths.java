package org.firstinspires.ftc.teamcode.util;

import static com.pedropathing.api.Paths.line;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

@Configurable
public class AutoPaths {
    public static double startNonFlowerX = 56; public static double startNonFlowerY = 8; public static double startNonFlowerAngle = Math.toRadians(180);
    public static double flower1PickupX = 20; public static double flower1PickupY = 47.14; public static double flower1PickupAngle = Math.toRadians(180);
    public static double flower1PickupControl1X = 50.65; public static double flower1PickupControl1Y = 45.71; public static double flower1PickupControl1Angle = Math.toRadians(0);
    public static double flowerInsertX = 9.37; public static double flowerInsertY = 46.92; public static double flowerInsertAngle = Math.toRadians(180);
    public static double shoot1X = 47.0598; public static double shoot1Y = 118.878; public static double shoot1Angle = Math.toRadians(-113.712);
    public static double shoot2X = 47.06; public static double shoot2Y = 118.88; public static double shoot2Angle = Math.toRadians(-90);
    public static double flower2PickupX = 48; public static double flower2PickupY = 123.64; public static double flower2PickupAngle = Math.toRadians(90);
    public static double flower2InsertX = 48; public static double flower2InsertY = 125.64; public static double flower2InsertAngle = Math.toRadians(90);
    public static double parkX = 9.7; public static double parkY = 116.47; public static double parkAngle = Math.toRadians(0);
    public static double ramX = 9.69; public static double ramY = 61.7;
    public static double ramParkX = 9.73; public static double ramParkY = 105.34;

    public static double flower1ClearenceX = 55.95; public static double flower1ClearenceY = 14.34; public static double clearenceAngle = Math.toRadians(180);
    public static double gardenX = 8; public static double gardenY = 7.78; public static double gardenAngle = Math.toRadians(180);
    public Pose startNonFlower;
    public Pose flower1Pickup;
    public Pose flower1PickupControl1;
    public Pose flower1Insert;
    public Pose shoot1;
    public Pose shoot2;
    public Pose flower2Pickup;
    public Pose flower2Insert;
    public Pose park;
    public Pose garden;
    public Pose flower1Clearence;
    public Pose ram;
    public Pose ramPark;
    public AutoPaths(Alliance a) {
        PoseFactory factory = (a == Alliance.BLUE)
                ? PoseFactory.radians().mirrorAroundPoint(72, 72)
                : PoseFactory.radians();

        // Initialize poses using public static double variables and the configured factory
        startNonFlower = factory.of(startNonFlowerX, startNonFlowerY, startNonFlowerAngle);
        flower1Pickup = factory.of(flower1PickupX, flower1PickupY, flower1PickupAngle);
        flower1PickupControl1 = factory.of(flower1PickupControl1X, flower1PickupControl1Y, flower1PickupControl1Angle);
        flower1Insert = factory.of(flowerInsertX, flowerInsertY, flowerInsertAngle);
        shoot1 = factory.of(shoot1X, shoot1Y, shoot1Angle);
        shoot2 = factory.of(shoot2X, shoot2Y, shoot2Angle);
        flower2Pickup = factory.of(flower2PickupX, flower2PickupY, flower2PickupAngle);
        flower2Insert = factory.of(flower2InsertX, flower2InsertY, flower2InsertAngle);
        garden = factory.of(gardenX, gardenY, gardenAngle);
        flower1Clearence = factory.of(flower1ClearenceX, flower1ClearenceY, clearenceAngle);
        park = factory.of(parkX, parkY, parkAngle);
        ram = factory.of(ramX, ramY, 0);
        ramPark = factory.of(ramParkX, ramParkY, 0);
    }
    //TODO: make paths, Not true anymore
    public Path flower1Set(){
        return Paths.curve(flower1Clearence, flower1PickupControl1, flower1Pickup).tangent();
    }

    public Path startToGarden(){
        return Paths.line(startNonFlower,garden).tangent();
    }

    public Path shootToClearance(){
        return Paths.line(startNonFlower,flower1Clearence).linear(startNonFlowerAngle, clearenceAngle);
    }
    public Path gardenToShoot(){
        return Paths.line(garden,startNonFlower).reverseTangent();
    }
    public Path flower1In(){
        return Paths.line(flower1Pickup, flower1Insert).tangent();
    }

    public Path flower1Out(){
        return Paths.line(flower1Insert, flower1Pickup).constant(180);//if still doesn't work play around with this
    }
    public Path flower1ToShoot2(){
        return Paths.line(flower1Pickup, flower2Pickup).reverseTangent();
    }
    public Path shootToFlower2(){
        return Paths.line(flower2Pickup, flower2Insert).tangent();
    }
    public Path flower2Out(){
        return Paths.line(flower2Insert, flower2Pickup).constant(Math.PI/2);
    }
    public Path turnToShoot2(){
        return Paths.line(flower2Pickup, shoot2).linear(flower2PickupAngle, shoot2Angle);
    }//Not Necessary
    public Path flower2ToShoot2(){
        return Paths.path(flower2Out(), turnToShoot2());
    }//Not Necessary
    public Path park(){
        return Paths.line(flower2Pickup, park).tangent();
    }
    public Path ramSet(){
        return Paths.line(shoot2, ram).tangent();
    }//Not Necessary
    public Path ramRam(){
        return Paths.line(ram, ramPark).reverseTangent();
    }// Not Necessary
    public Path ram(){
        return Paths.path(ramSet(), ramRam());
    }// Not Necessary
}
