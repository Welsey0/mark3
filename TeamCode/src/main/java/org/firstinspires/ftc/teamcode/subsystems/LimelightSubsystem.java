package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.framework.Subsystem;
import org.firstinspires.ftc.teamcode.hardware.movement.ShooterHardware;
import org.firstinspires.ftc.teamcode.hardware.movement.TurretHardware;
import org.firstinspires.ftc.teamcode.hardware.sensors.TurretCameraHardware;

public class LimelightSubsystem implements Subsystem {

    private final TurretCameraHardware limelightHardware;

    public LimelightSubsystem(TurretCameraHardware limeLightHardware) {
        this.limelightHardware = limeLightHardware;
    }

    public double[] getXZmeters() {
        return(limelightHardware.getXZMeters(-1));
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {

    }
}
