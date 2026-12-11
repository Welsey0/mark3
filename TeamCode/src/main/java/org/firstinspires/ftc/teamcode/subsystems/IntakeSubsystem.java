package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.framework.Subsystem;
import org.firstinspires.ftc.teamcode.framework.TelemetrySource;
import org.firstinspires.ftc.teamcode.hardware.movement.IntakeHardware;
import org.firstinspires.ftc.teamcode.robot.Constants;

public class IntakeSubsystem implements Subsystem, TelemetrySource {
    public enum IntakeMode {
        FORWARD,
        BACKWARD,
        OFF
    }

    private final IntakeHardware intakeHardware;
    private IntakeMode currentMode = IntakeMode.OFF;

    public IntakeSubsystem(IntakeHardware hardware) {
        if (hardware == null) {
            throw new RobotInitializationException("IntakeSubsystem", "IntakeHardware is null");
        }
        this.intakeHardware = hardware;
    }

    public void setMode(IntakeMode mode) {
        if (mode == null) {
            return;
        }
        currentMode = mode;
        switch (mode) {
            case FORWARD:
                intakeHardware.setPower(Constants.Intake.INTAKE_POWER);
                break;
            case BACKWARD:
                intakeHardware.setPower(-Constants.Intake.INTAKE_POWER);
                break;
            case OFF:
            default:
                intakeHardware.setPower(0);
                break;
        }
    }

    public IntakeMode getMode() {
        return currentMode;
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Intake Mode", currentMode);
    }

    @Override
    public void stop() {
        setMode(IntakeMode.OFF);
    }
}
