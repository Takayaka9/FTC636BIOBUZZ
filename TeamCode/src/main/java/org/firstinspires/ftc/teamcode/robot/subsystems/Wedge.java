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
    public static double down= 0.236;
    public static double up = 0;

    public Wedge(HardwareMap h) {wedgeR = h.get(Servo.class, "wedgeR");
    wedgeL = h.get(Servo.class, "wedgeL");
    }
    public void setServoPosition(double position){
        wedgeR.setPosition(position);
        wedgeL.setPosition(1-position);
    }
    public CommandBuilder down(){return instant(() -> setServoPosition(down));
    }
    public CommandBuilder up(){return instant(() -> setServoPosition(up));
    }
//


}
