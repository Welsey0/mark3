package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.framework.Subsystem;
import org.firstinspires.ftc.teamcode.framework.TelemetrySource;
import org.firstinspires.ftc.teamcode.hardware.movement.TurretHardware;
import org.firstinspires.ftc.teamcode.robot.Constants;

public class TurretSubsystem implements Subsystem, TelemetrySource {
    private final TurretHardware hardware;
    private TurretMode currentMode = TurretMode.POLLEN;
    private double currentPower = 0.0;
    private double currentRotation = 0.0;

    public enum TurretMode {
        POLLEN,
        NECTAR
    }

    public TurretSubsystem(TurretHardware hardware) {
        if (hardware == null) {
            throw new RobotInitializationException("TurretSubsystem", "TurretHardware is null");
        }
        this.hardware = hardware;
    }

    public void setPower(double power) {
        currentPower = power;
        hardware.setPower(power);
    }

    public void rotate(double rotation) {
        currentRotation = rotation;
        hardware.setRotationPower(rotation);
    }

    public void setMode(TurretMode mode) {
        if (mode == null) {
            return;
        }
        currentMode = mode;
        if (mode == TurretMode.NECTAR) {
            hardware.setPresetPosition(Constants.Turret.PRESET_NECTAR_POS);
        } else if (mode == TurretMode.POLLEN) {
            hardware.setPresetPosition(Constants.Turret.PRESET_POLLEN_POS);
        }
    }

    public TurretMode getMode() {
        return currentMode;
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Turret Mode", currentMode);
        telemetry.addData("Turret Power", "%.2f", currentPower);
        telemetry.addData("Turret Rotation", "%.2f", currentRotation);
    }

    @Override
    public void stop() {
        currentPower = 0.0;
        currentRotation = 0.0;
        hardware.stop();
    }
}