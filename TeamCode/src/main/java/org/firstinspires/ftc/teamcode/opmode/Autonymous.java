package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.supersystems.AutonomousSupersystem;

@Autonomous(name = "laith boutta lock in")
public class Autonymous extends OpMode {
    private RobotContext robot;
    private AutonomousSupersystem auto;

    public enum AutoState {
        DRIVE_FORWARD,
        DONE
    }

    public AutoState state = AutoState.DRIVE_FORWARD;
    private AutoState lastState = null;

    // 1000 mm = 1 meter forward along the X-axis
    private final Pose2D TARGET_POS = new Pose2D(DistanceUnit.MM, 1000, 0, AngleUnit.RADIANS, 0);

    private void handleDecision(AutonomousSupersystem.Decisions decision) {
        if (decision == AutonomousSupersystem.Decisions.next || decision == AutonomousSupersystem.Decisions.abortToPark) {
            state = AutoState.DONE;
        }
    }

    @Override
    public void init() {
        robot = RobotContext.builder(hardwareMap, telemetry)
                .withDrive()
                .withPosition(true, true)
                .withAutoDrive()
                .build();
        robot.init();
        auto = new AutonomousSupersystem(robot);

        state = AutoState.DRIVE_FORWARD;
        lastState = null;
    }

    @Override
    public void loop() {
        if (robot == null) return;

        // Update odometry & autodrive calculations first
        robot.periodic();

        boolean enteringState = (state != lastState);
        if (enteringState) {
            auto.resetTaskTimer();
            lastState = state;
        }

        switch (state) {
            case DRIVE_FORWARD:
                if (enteringState) {
                    auto.target = TARGET_POS;
                    auto.timeForTask = -1;
                    auto.dfActive = new String[] { "completed", "deadline" };
                    auto.navigation.buildPath();
                }
                break;

            case DONE:
                if (enteringState) {
                    auto.dfActive = new String[] {};
                }
                break;
        }

        auto.drive();

        // Evaluate active decision factors and transition if ready
        handleDecision(auto.makeDecisions());

        telemetry.addData("State", state);
    }

    @Override
    public void start() {
        if (robot != null && robot.position != null) {
            robot.position.resetPose();
        }
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stop();
        }
    }
}
