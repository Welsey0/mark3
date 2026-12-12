package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.framework.Subsystem;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.framework.TelemetrySource;
import org.firstinspires.ftc.teamcode.hardware.movement.DriveHardware;
import org.firstinspires.ftc.teamcode.robot.Constants;

/**
 * High-level drivetrain behavior.
 * <p>
 * This subsystem converts desired translation/rotation commands into mecanum
 * wheel powers and delegates low-level outputs to DriveHardware.
 */
public class DriveSubsystem implements Subsystem, TelemetrySource {

	private final DriveHardware hardware;

	// Motor power tracking for telemetry
	private double frontLeftPower;
	private double frontRightPower;
	private double backLeftPower;
	private double backRightPower;

	// Autonomous state tracking (optional, kept from your original code)
	private boolean complete = false;
	private String error = null;

	public DriveSubsystem(DriveHardware hardware) {
		if (hardware == null) {
			throw new RobotInitializationException("DriveSubsystem", "DriveHardware is null");
		}
		this.hardware = hardware;
	}

	@Override
	public void addTelemetry(Telemetry telemetry) {
		telemetry.addData("Drive State", error != null ? "ERROR" : complete ? "COMPLETE" : "RUNNING");
		if (error != null) {
			telemetry.addData("Drive Error", error);
		}
		telemetry.addData("Front Left (m1)", "%.2f", frontLeftPower);
		telemetry.addData("Front Right (m2)", "%.2f", frontRightPower);
		telemetry.addData("Back Left (m3)", "%.2f", backLeftPower);
		telemetry.addData("Back Right (m4)", "%.2f", backRightPower);
	}

	/**
	 * Drive with explicit heading compensation (field-centric when heading != 0).
	 *
	 * @param dx             strafe command (+ right), from left stick x
	 * @param dy             forward command (+ forward), from -left stick y
	 * @param rx             rotation command (+ clockwise), from right stick x
	 * @param headingRadians current robot heading in radians (CCW positive)
	 */
	public void driveWithHeading(double dx, double dy, double rx, double headingRadians) {
		double[] powers = calculateWheelPowers(dx, dy, rx, headingRadians);
		frontLeftPower = powers[0];
		frontRightPower = powers[1];
		backLeftPower = powers[2];
		backRightPower = powers[3];

		hardware.setMotorPowers(frontLeftPower, frontRightPower, backLeftPower, backRightPower);
	}

	/**
	 * Drive with the configured slow-mode scaling applied by the drivetrain.
	 * The opmode supplies the already-remapped action state.
	 */
	public void driveWithHeading(double dx, double dy, double rx,
	                             double headingRadians, boolean slowMode) {
		double scale = slowMode ? Constants.Drive.SLOW_MODE_SCALE : 1.0;
		driveWithHeading(dx * scale, dy * scale, rx * scale, headingRadians);
	}

	/**
	 * Math helper for mecanum power computation.
	 * <p>
	 * Inputs are expected in -1..1 and should already be deadbanded/scaled by caller.
	 * Returns powers ordered as: frontLeft, frontRight, backLeft, backRight.
	 */
	public double[] calculateWheelPowers(double dx, double dy, double rx, double headingRadians) {
		double correctedHeading = headingRadians + Constants.Drive.HEADING_OFFSET_RADIANS;
		double cos = Math.cos(correctedHeading);
		double sin = Math.sin(correctedHeading);

		// Rotate field vector by -heading into robot frame (CCW-positive heading)
		double x = dx * cos + dy * sin;
		double y = -dx * sin + dy * cos;

		double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
		double frontLeft = (y - x + rx) / denominator;
		double frontRight = (y - x - rx) / denominator;
		double backLeft = (y + x + rx) / denominator;
		double backRight = (y + x - rx) / denominator;

		return new double[]{frontLeft, frontRight, backLeft, backRight};
	}

	/**
	 * Convenience override for robot-centric control.
	 */
	public void driveWithoutHeading(double dx, double dy, double rx) {
		driveWithHeading(dx, dy, rx, 0.0);
	}

	public void stop() {
		frontLeftPower = 0.0;
		frontRightPower = 0.0;
		backLeftPower = 0.0;
		backRightPower = 0.0;
		hardware.stop();
	}

	// Setters for autonomous state if used externally
	public void setComplete(boolean complete) {
		this.complete = complete;
	}

	public void setError(String error) {
		this.error = error;
	}
}