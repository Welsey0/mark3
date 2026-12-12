package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.robot.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.supersystems.AutonomousSupersystem;

/**
 * Demonstration OpMode implementing basic mecanum drive.
 */

@Autonomous(name = "laith boutta lock in")
public class Autonymous extends OpMode {
    private RobotContext robot;
    public enum AutoState {
        one,
        two,
        three,
    }
    public AutoState State = AutoState.one;
    private AutoState LastState;
    private AutonomousSupersystem auto;
    private void decision(AutonomousSupersystem.Decisions input) {
        if (input == AutonomousSupersystem.Decisions.nothing) {
        }
    }

    @Override
    public void init() {
        robot = RobotContext.builder(hardwareMap, telemetry)
                .withDrive()
                .withPosition(true, true)
                .withShooter()
                .withAutoDrive()
                .build();
        robot.init();
        auto = new AutonomousSupersystem(robot);
    }

    @Override
    public void loop() {

        if (robot == null) {return;}

        switch (State) {
            case one:
                decision(auto.makeDecisions());
                // go to point a
                if (State != LastState) {
                    // only runs the first time
                    auto.navigation.buildPath();
                    auto.target = new Pose2D(DistanceUnit.MM,1000, 0, AngleUnit.RADIANS, 0);
                    auto.timeForTask = -1;
                    auto.dfActive = new String[] { "timeToTask", "deadline" };
                    LastState = State;
                }
                auto.drive();
            break;

            /*case two:
                //go to point b
                auto.target = pointb;
                auto.timeForTask = -1;
                auto.dfActive = new String[] { "timeToTask", "deadline" };
                auto.drive();
            break;*/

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