package org.firstinspires.ftc.teamcode.robot.subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;

//import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.CommandBuilder;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
@Configurable
public class Wedge {
    private Servo wedgeR;
    private Servo wedgeL;
    public static double downR= 0.425;
    public static double downL = 0.68;
    public static double upR = 0.09;
    public static double upL = 1;

    public Wedge(HardwareMap h) {wedgeR = h.get(Servo.class, "wedgeR");
    wedgeL = h.get(Servo.class, "wedgeL");
    }
    public void setServoPosition(double positionR, double positionL){
        wedgeR.setPosition(positionR);
        wedgeL.setPosition(positionL);
    }
    public CommandBuilder down(){return instant(() -> setServoPosition(downR, downL));
    }
    public CommandBuilder up(){return instant(() -> setServoPosition(upR, upL));
    }
//


}
