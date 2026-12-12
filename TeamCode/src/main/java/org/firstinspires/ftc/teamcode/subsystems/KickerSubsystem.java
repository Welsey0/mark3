package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.framework.Subsystem;
import org.firstinspires.ftc.teamcode.framework.TelemetrySource;
import org.firstinspires.ftc.teamcode.hardware.movement.KickerHardware;
import org.firstinspires.ftc.teamcode.robot.Constants;

public class KickerSubsystem implements Subsystem, TelemetrySource {
    public enum KickerMode {
        FORWARD,
        BACKWARD,
        OFF
    }

    private final KickerHardware intakeHardware;
    private KickerMode currentMode = KickerMode.OFF;

    public KickerSubsystem(KickerHardware hardware) {
        if (hardware == null) {
            throw new RobotInitializationException("KickerSubsystem", "KickerHardware is null");
        }
        this.intakeHardware = hardware;
    }

    public void setMode(KickerMode mode) {
        if (mode == null) {
            return;
        }
        currentMode = mode;
        switch (mode) {
            case FORWARD:
                intakeHardware.setPower(Constants.Kicker.INTAKE_POWER);
                break;
            case BACKWARD:
                intakeHardware.setPower(-Constants.Kicker.INTAKE_POWER);
                break;
            case OFF:
            default:
                intakeHardware.setPower(0);
                break;
        }
    }

    public KickerMode getMode() {
        return currentMode;
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Kicker Mode", currentMode);
    }

    @Override
    public void stop() {
        setMode(KickerMode.OFF);
    }
}
