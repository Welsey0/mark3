package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.framework.input.GamepadInput;
import org.firstinspires.ftc.teamcode.robot.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.KickerSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;

/**
 * Demonstration OpMode implementing basic mecanum drive.
 */
@TeleOp(name = "Mecanum TeleOp (Mark3)")
public class MecanumTeleOp extends OpMode {
    private RobotContext robot;
    private final GamepadInput.AnalogBinding strafe = GamepadInput.axis(
            GamepadInput.StickAxis.LEFT_X);
    private final GamepadInput.AnalogBinding forward = GamepadInput.axis(
            GamepadInput.StickAxis.LEFT_Y);
    private final GamepadInput.AnalogBinding turn = GamepadInput.axis(
            GamepadInput.StickAxis.RIGHT_X);
    private final GamepadInput.ActionBinding slowMode = GamepadInput.hold(
            GamepadInput.Button.LEFT_BUMPER);

    private boolean intakeOn = false;
    private boolean isNectarMode = false;
    private boolean flywheelOn = false;

    @Override
    public void init() {
        robot = RobotContext.builder(hardwareMap, telemetry)
                .withDrive()
                .withPosition(true, false)
                .withIntake()
                .withTurret()
                .withKicker()
                .build();
        robot.init();
    }

    @Override
    public void loop() {
        if (robot != null) {
            double dx = applyDeadband(strafe.value(gamepad1) * Constants.Drive.STRAFE_INPUT_SIGN);
            double dy = applyDeadband(forward.value(gamepad1) * Constants.Drive.FORWARD_INPUT_SIGN);
            double rx = applyDeadband(turn.value(gamepad1) * Constants.Drive.TURN_INPUT_SIGN);
            boolean slowModeActive = slowMode.active(gamepad1);

            // Toggle intake state with B
            if (gamepad1.bWasReleased()) {
                intakeOn = !intakeOn;
            }

            // Right bumper overrides intake to run backward
            if (gamepad1.right_bumper) {
                robot.intake().setMode(IntakeSubsystem.IntakeMode.BACKWARD);
            } else if (intakeOn) {
                robot.intake().setMode(IntakeSubsystem.IntakeMode.FORWARD);
            } else {
                robot.intake().setMode(IntakeSubsystem.IntakeMode.OFF);
            }

            // Kicker runs forward on X, backward when intaking, otherwise off
            if (gamepad1.x) {
                robot.kicker().setMode(KickerSubsystem.KickerMode.FORWARD);
            } else if (intakeOn && !gamepad1.right_bumper) {
                robot.kicker().setMode(KickerSubsystem.KickerMode.BACKWARD);
            } else {
                robot.kicker().setMode(KickerSubsystem.KickerMode.OFF);
            }

            // Toggle turret mode with Y
            if (gamepad1.yWasReleased()) {
                isNectarMode = !isNectarMode;
                robot.turret().setMode(isNectarMode
                        ? TurretSubsystem.TurretMode.NECTAR
                        : TurretSubsystem.TurretMode.POLLEN);
            }

            // Toggle flywheel RPM with A
            if (gamepad1.aWasReleased()) {
                flywheelOn = !flywheelOn;
                robot.turret().setTargetRPM(flywheelOn ? 3000 : 0);
            }

            robot.turret().rotate(Constants.Turret.DEFAULT_ROTATION);

            robot.drive().driveWithHeading(
                    dx * Constants.Drive.TELEOP_POWER_SCALE,
                    dy * Constants.Drive.TELEOP_POWER_SCALE,
                    rx * Constants.Drive.ROTATION_POWER_SCALE,
                    Constants.Drive.FIELD_CENTRIC_ENABLED ? robot.position().getHeading() : 0,
                    slowModeActive
            );
            robot.periodic();
        }
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stop();
        }
    }

    private static double applyDeadband(double value) {
        double deadband = Constants.Drive.JOYSTICK_DEADZONE;
        if (Math.abs(value) <= deadband) return 0.0;
        return value > 0
                ? (value - deadband) / (1.0 - deadband)
                : (value + deadband) / (1.0 - deadband);
    }
}
