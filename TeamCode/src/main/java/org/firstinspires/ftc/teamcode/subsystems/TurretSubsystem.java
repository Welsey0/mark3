package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.util.Range;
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

    // Shooter Velocity PIDF state variables
    private boolean velocityClosedLoopEnabled = false;
    private double targetRPM = 0.0;
    private double integralSum = 0.0;
    private double lastError = 0.0;
    private long lastTimeNs = System.nanoTime();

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

    /**
     * Open-loop shooter power control. Disables velocity PIDF control.
     * @param power motor power [-1, 1]
     */
    public void setPower(double power) {
        velocityClosedLoopEnabled = false;
        currentPower = power;
        hardware.setPower(power);
    }

    /**
     * Set a target shooter flywheel speed in RPM for the PIDF controller to maintain.
     * @param rpm target speed in RPM
     */
    public void setTargetRPM(double rpm) {
        double clampedRPM = Range.clip(rpm, -Constants.Turret.MAX_SHOOTER_RPM, Constants.Turret.MAX_SHOOTER_RPM);
        if (!velocityClosedLoopEnabled) {
            integralSum = 0.0;
            lastError = rpmToTicksPerSec(clampedRPM) - hardware.getShooterVelocityTicksPerSec();
            lastTimeNs = System.nanoTime();
        }
        this.targetRPM = clampedRPM;
        this.velocityClosedLoopEnabled = true;
    }

    /**
     * Call this method every loop iteration to update the shooter velocity PIDF loop.
     */
    public void update() {
        if (!velocityClosedLoopEnabled) {
            return;
        }

        long now = System.nanoTime();
        double dt = (now - lastTimeNs) / 1e9;
        lastTimeNs = now;

        double targetTicksPerSec = rpmToTicksPerSec(targetRPM);
        double currentTicksPerSec = hardware.getShooterVelocityTicksPerSec();
        double error = targetTicksPerSec - currentTicksPerSec;

        if (dt > 0) {
            integralSum += error * dt;
        }
        double derivative = (dt > 0) ? (error - lastError) / dt : 0.0;
        lastError = error;

        double output = (Constants.Turret.kP * error)
                + (Constants.Turret.kI * integralSum)
                + (Constants.Turret.kD * derivative)
                + (Constants.Turret.kF * targetTicksPerSec);

        output = Range.clip(output, -1.0, 1.0);
        currentPower = output;
        hardware.setPower(output);
    }

    public boolean isAtTargetRPM() {
        if (!velocityClosedLoopEnabled) {
            return true;
        }
        return Math.abs(targetRPM - hardware.getShooterRPM()) <= Constants.Turret.VELOCITY_TOLERANCE_RPM;
    }

    public double getCurrentRPM() {
        return hardware.getShooterRPM();
    }

    public double getTargetRPM() {
        return targetRPM;
    }

    /**
     * Open-loop rotation control for the two continuous servos.
     * @param rotation power [-1, 1]
     */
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

    @Override
    public void periodic() {
        update();
    }

    public TurretMode getMode() {
        return currentMode;
    }

    private double rpmToTicksPerSec(double rpm) {
        return (rpm / 60.0) * Constants.Turret.TICKS_PER_REV;
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Turret Mode", currentMode);
        telemetry.addData("Shooter Power", "%.2f", currentPower);
        telemetry.addData("Shooter RPM", "%.0f", hardware.getShooterRPM());
        if (velocityClosedLoopEnabled) {
            telemetry.addData("Shooter Target RPM", "%.0f", targetRPM);
            telemetry.addData("Shooter At Speed", isAtTargetRPM());
        }
        telemetry.addData("Turret Rotation Power", "%.2f", currentRotation);
    }

    @Override
    public void stop() {
        velocityClosedLoopEnabled = false;
        currentPower = 0.0;
        currentRotation = 0.0;
        hardware.stop();
    }
}