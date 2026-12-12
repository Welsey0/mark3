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
    private final GamepadInput.AnalogBinding shooterTop = GamepadInput.trigger(
            GamepadInput.Trigger.RIGHT);
    private final GamepadInput.AnalogBinding shooterBottom = GamepadInput.trigger(
            GamepadInput.Trigger.LEFT);
    private final GamepadInput.ActionBinding slowMode = GamepadInput.hold(
            GamepadInput.Button.LEFT_BUMPER);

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

    boolean on = false;
    boolean on2 = false;
    boolean on3 = false;

    @Override
    public void loop() {
        if (robot != null) {
            double dx = applyDeadband(strafe.value(gamepad1) * Constants.Drive.STRAFE_INPUT_SIGN);
            double dy = applyDeadband(forward.value(gamepad1) * Constants.Drive.FORWARD_INPUT_SIGN);
            double rx = applyDeadband(turn.value(gamepad1) * Constants.Drive.TURN_INPUT_SIGN);
            double top = shooterTop.value(gamepad1) * Constants.Shooter.INPUT_SIGN;
            double bottom = shooterBottom.value(gamepad1) * Constants.Shooter.INPUT_SIGN;
            boolean slowModeActive = slowMode.active(gamepad1);

            if (gamepad1.bWasReleased()) {
                if(!on) {
                    robot.intake().setMode(IntakeSubsystem.IntakeMode.FORWARD);
                    on = true;
                } else {
                    robot.intake().setMode(IntakeSubsystem.IntakeMode.OFF);
                    on = false;
                }
            }

            if (gamepad1.xWasReleased()) {
                if(!on2) {
                    robot.kicker().setMode(KickerSubsystem.KickerMode.FORWARD);
                    on2 = true;
                } else {
                    robot.kicker().setMode(KickerSubsystem.KickerMode.OFF);
                    on2 = false;
                }
            }

            if (gamepad1.yWasReleased()) {
                if(!on3) {
                    robot.turret.setMode(TurretSubsystem.TurretMode.NECTAR);
                    on3 = true;
                } else {
                    robot.turret.setMode(TurretSubsystem.TurretMode.POLLEN);
                    on3 = false;
                }
            }

            if (gamepad1.a) {
                robot.turret.setTargetRPM(3000);
            } else {
                robot.turret.stop();
            }

            robot.turret.rotate(Constants.Turret.DEFAULT_ROTATION);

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