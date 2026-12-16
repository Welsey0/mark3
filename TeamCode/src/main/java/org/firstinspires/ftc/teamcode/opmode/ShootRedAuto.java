package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.KickerSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.supersystems.AutonomousSupersystem;

@Autonomous(name = "welsey boutta lock in")
public class ShootRedAuto extends OpMode {
    private RobotContext robot;
    private AutonomousSupersystem auto;

    public enum AutoState {
        DRIVE_TO_SHOOT,
        SPIN_UP_SHOOTER,
        KICK_AND_SHOOT,
        DRIVE_TO_SECOND_POS,
        DONE
    }

    public AutoState state = AutoState.DRIVE_TO_SHOOT;
    private AutoState lastState = null;

    private final Pose2D SHOOT_POS = new Pose2D(DistanceUnit.MM, 500, 0, AngleUnit.RADIANS, 0);
    private final Pose2D SECOND_POS = new Pose2D(DistanceUnit.MM, 250, 1500, AngleUnit.RADIANS, 0);
    private static final double KICKER_RUN_TIME = 8; // seconds

    private void advanceState() {
        switch (state) {
            case DRIVE_TO_SHOOT:
                state = AutoState.SPIN_UP_SHOOTER;
                break;
            case SPIN_UP_SHOOTER:
                state = AutoState.KICK_AND_SHOOT;
                break;
            case KICK_AND_SHOOT:
                state = AutoState.DRIVE_TO_SECOND_POS;
                break;
            case DRIVE_TO_SECOND_POS:
                state = AutoState.DONE;
                break;
            case DONE:
                break;
        }
    }

    private void handleDecision(AutonomousSupersystem.Decisions decision) {
        if (decision == AutonomousSupersystem.Decisions.next) {
            advanceState();
        } else if (decision == AutonomousSupersystem.Decisions.abortToPark) {
            state = AutoState.DONE;
        }
    }

    @Override
    public void init() {
        robot = RobotContext.builder(hardwareMap, telemetry)
                .withDrive()
                .withPosition(true, true)
                .withAutoDrive()
                .withIntake()
                .withTurret()
                .withKicker()
                .build();
        robot.init();
        auto = new AutonomousSupersystem(robot);

        state = AutoState.DRIVE_TO_SHOOT;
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
            case DRIVE_TO_SHOOT:
                if (enteringState) {
                    robot.intake.setMode(IntakeSubsystem.IntakeMode.FORWARD);
                    robot.kicker.setMode(KickerSubsystem.KickerMode.BACKWARD);
                    auto.target = SHOOT_POS;
                    auto.timeForTask = -1;
                    auto.dfActive = new String[] { "completed", "deadline" };
                    auto.navigation.buildPath();
                }
                break;

            case SPIN_UP_SHOOTER:
                if (enteringState) {
                    robot.turret.setTargetRPM(3000);
                    robot.turret.setMode(TurretSubsystem.TurretMode.POLLEN);
                    auto.timeForTask = 1.0; // wait 1 second
                    auto.dfActive = new String[] { "timeToTask", "deadline" };
                }
                break;

            case KICK_AND_SHOOT:
                if (enteringState) {
                    robot.intake.setMode(IntakeSubsystem.IntakeMode.FORWARD);
                    robot.kicker.setMode(KickerSubsystem.KickerMode.FORWARD);
                    auto.timeForTask = KICKER_RUN_TIME; // run kicker for set time
                    auto.dfActive = new String[] { "timeToTask", "deadline" };
                }
                break;

            case DRIVE_TO_SECOND_POS:
                if (enteringState) {
                    robot.turret.setTargetRPM(1000);
                    robot.intake.setMode(IntakeSubsystem.IntakeMode.FORWARD);
                    robot.kicker.setMode(KickerSubsystem.KickerMode.BACKWARD);
                    auto.target = SECOND_POS;
                    auto.timeForTask = -1;
                    auto.dfActive = new String[] { "completed", "deadline" };
                    auto.navigation.buildPath();
                }
                break;

            case DONE:
                if (enteringState) {
                    robot.autodrive.stop();
                    robot.intake.setMode(IntakeSubsystem.IntakeMode.OFF);
                    robot.turret.setTargetRPM(0);
                    robot.kicker.setMode(KickerSubsystem.KickerMode.OFF);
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
