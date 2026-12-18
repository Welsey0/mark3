package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.framework.Subsystem;
import org.firstinspires.ftc.teamcode.framework.TelemetrySource;
import org.firstinspires.ftc.teamcode.hardware.sensors.IMUHardware;
import org.firstinspires.ftc.teamcode.hardware.sensors.PinpointHardware;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;

public class PositionSubsystem implements Subsystem, TelemetrySource {
    private final IMUHardware imuHardware;
    private final PinpointHardware pinpointHardware;
    public PositionSubsystem(IMUHardware imuHardware, PinpointHardware pinpointHardware) {
        if (imuHardware == null && pinpointHardware == null) {
            throw new RobotInitializationException(
                    "PositionSubsystem", "at least one position hardware wrapper is required");
        }
        this.imuHardware = imuHardware;
        this.pinpointHardware = pinpointHardware;
    }
    public double getHeading() {
        IMU imu = imuHardware == null ? null : imuHardware.imu;
        double iHeading = imuHardware == null ? 0.0 : imuHardware.getHeading();
        GoBildaPinpointDriver pinpoint =
                pinpointHardware == null ? null : pinpointHardware.pinpoint;
        double pHeading = pose == null ? 0.0 : pose.getHeading(org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.RADIANS);
        if (imu != null && pinpoint != null) {
            return pHeading;
        }
        return imu != null ? iHeading : pHeading;
    }

    public double x = 2;
    public double y = 0;
    public Pose2D pose = null;

    @Override
    public void periodic() {
        pose = pinpointHardware == null ? null : pinpointHardware.getPosition();
    }

    public void resetPose() {
        if (pinpointHardware != null && pinpointHardware.pinpoint != null) {
            pinpointHardware.pinpoint.setPosition(new Pose2D(org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.MM, 0, 0, org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.RADIANS, 0));
        }
    }

    public double getX() {
        x=pose == null ? 0.0 : pose.getX(org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.MM);
        return x;
    }

    public double getY() {
        y = pose == null ? 0.0 : pose.getY(org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.MM);
        return y;
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("x", getX());
        telemetry.addData("y", getY());
        telemetry.addData("pose", pose);
    }
}