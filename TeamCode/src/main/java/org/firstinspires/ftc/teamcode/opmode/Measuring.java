package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.supersystems.AutonomousSupersystem;

@Autonomous(name = "measuring boutta lock in")
public class Measuring extends OpMode {
    private RobotContext robot;
    private AutonomousSupersystem auto;

    public enum AutoState {
        MEASURE
    }

    public AutoState state = AutoState.MEASURE;
    private AutoState lastState = null;

    // 1000 mm = 1 meter forward along the X-axis
    private final Pose2D TARGET_POS = new Pose2D(DistanceUnit.MM, 1000, 0, AngleUnit.RADIANS, 0);

    private void handleDecision(AutonomousSupersystem.Decisions decision) {
        if (decision == AutonomousSupersystem.Decisions.next || decision == AutonomousSupersystem.Decisions.abortToPark) {
            state = AutoState.MEASURE;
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

        state = AutoState.MEASURE;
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
            case MEASURE:

                break;
        }

        // Evaluate active decision factors and transition if ready
        handleDecision(auto.makeDecisions());

        telemetry.addData("State", state);
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stop();
        }
    }
}
