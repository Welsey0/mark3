package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.supersystems.AutonomousSupersystem;

/**
 * Demonstration OpMode implementing basic mecanum drive.
 */

@TeleOp(name = "laith boutta lock in")
public class Autonymous extends OpMode {
    private RobotContext robot;
    public enum AutoState {
        one,
        two,
        three
    }

    private AutoState State = AutoState.one;

    private AutonomousSupersystem auto;

    @Override
    public void init() {
        robot = RobotContext.builder(hardwareMap, telemetry)
                .withDrive()
                .withPosition(true, true)
                //.withShooter()
                .withAutoDrive()
                .build();
        robot.init();
        auto = new AutonomousSupersystem(robot);

    }

    @Override
    public void loop() {

        if (robot == null) {return;}

        auto.makeDecisions();

        switch (State) {
            case one:
                // go to point a
                auto.target = pointa;
                auto.timeForTask = -1;
                auto.dfActive = new String[] { "timeToTask", "deadline" };
                auto.drive();
            break;

            case two:
                //go to point b
                auto.target = pointb;
                auto.timeForTask = -1;
                auto.dfActive = new String[] { "timeToTask", "deadline" };
                auto.drive();
            break;

//            case two:
//                // shoot
//                auto.target = auto.dynamic.shootingPosition();
//                auto.timeForTask = -1; // put proper time tracking system here
//                auto.makeDecisions();
//                auto.shoot();
//                auto.holdPosition;
//            break;
//
//            case three:
//                // intake pollen around field
//                auto.target = auto.dynamic.pollenRoute();
//                auto.makeDecisions();
//                auto.intake.on;
//                auto.drive;
//            break;
        }
        robot.periodic();
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stop();
        }
    }
}