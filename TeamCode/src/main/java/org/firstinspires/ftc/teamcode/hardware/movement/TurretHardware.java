package org.firstinspires.ftc.teamcode.hardware.movement;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import java.util.ArrayList;
import java.util.List;
import org.firstinspires.ftc.teamcode.framework.Hardware;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.robot.Constants;

public class TurretHardware implements Hardware {
    private final List<DcMotorEx> shooterMotors = new ArrayList<>();
    private final List<DcMotorEx> rotationMotors = new ArrayList<>();
    private final List<Servo> rotationServos = new ArrayList<>();
    private final List<CRServo> rotationCRServos = new ArrayList<>();

    // Software-tracked reversal flags for reliable servo inversion
    private final List<Boolean> rotationServoReversed = new ArrayList<>();
    private final List<Boolean> rotationCRServoReversed = new ArrayList<>();

    private Servo presetServo;

    private final Constants.Turret.Configuration configuration;
    private final String[] motorNames;
    private final String[] rotationActuators;
    private final String presetServoName;

    public TurretHardware() {
        this(
                Constants.Turret.CONFIGURATION,
                Constants.Turret.MOTORS,
                Constants.Turret.ROTATIONACTUATORS,
                Constants.Turret.PRESET_SERVO
        );
    }

    public TurretHardware(
            Constants.Turret.Configuration configuration,
            String[] motorNames,
            String[] rotationActuators) {
        this(configuration, motorNames, rotationActuators, null);
    }

    public TurretHardware(
            Constants.Turret.Configuration configuration,
            String[] motorNames,
            String[] rotationActuators,
            String presetServoName) {
        if (configuration == null || motorNames == null || rotationActuators == null) {
            throw new IllegalArgumentException(
                    "turret configuration, motor names, and rotation actuator names are required");
        }

        this.configuration = configuration;
        this.motorNames = motorNames.clone();
        this.rotationActuators = rotationActuators.clone();
        this.presetServoName = presetServoName;
    }

    @Override
    public void init(HardwareMap hardwareMap) {
        if (hardwareMap == null) {
            throw new IllegalArgumentException("hardwareMap cannot be null");
        }

        shooterMotors.clear();
        rotationMotors.clear();
        rotationServos.clear();
        rotationCRServos.clear();
        rotationServoReversed.clear();
        rotationCRServoReversed.clear();
        presetServo = null;

        try {
            for (String motorName : motorNames) {
                DcMotorEx motor = hardwareMap.get(DcMotorEx.class, motorName);
                motor.setDirection(
                        Constants.Turret.MOTOR_REVERSED
                                ? DcMotor.Direction.REVERSE
                                : DcMotor.Direction.FORWARD
                );
                motor.setZeroPowerBehavior(
                        Constants.Turret.ZERO_POWER_BRAKE
                                ? DcMotor.ZeroPowerBehavior.BRAKE
                                : DcMotor.ZeroPowerBehavior.FLOAT
                );
                motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                shooterMotors.add(motor);
            }

            for (int i = 0; i < rotationActuators.length; i++) {
                String actuator = rotationActuators[i];
                boolean isReversed = i < Constants.Turret.ROTATIONACTUATOR_REVERSED.length
                        && Constants.Turret.ROTATIONACTUATOR_REVERSED[i];

                if (configuration == Constants.Turret.Configuration.MOTOR) {
                    DcMotorEx rotationMotor = hardwareMap.get(DcMotorEx.class, actuator);
                    rotationMotor.setDirection(
                            isReversed
                                    ? DcMotor.Direction.REVERSE
                                    : DcMotor.Direction.FORWARD
                    );
                    rotationMotor.setZeroPowerBehavior(
                            Constants.Turret.ZERO_POWER_BRAKE
                                    ? DcMotor.ZeroPowerBehavior.BRAKE
                                    : DcMotor.ZeroPowerBehavior.FLOAT
                    );
                    rotationMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                    rotationMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                    rotationMotors.add(rotationMotor);
                } else if (configuration == Constants.Turret.Configuration.CRSERVO) {
                    CRServo crServo = hardwareMap.get(CRServo.class, actuator);
                    // Force FORWARD in hardware; invert in setRotationPower()
                    crServo.setDirection(DcMotorSimple.Direction.FORWARD);
                    rotationCRServos.add(crServo);
                    rotationCRServoReversed.add(isReversed);
                } else {
                    Servo rotationServo = hardwareMap.get(Servo.class, actuator);
                    // Force FORWARD in hardware; invert in setRotationPower()
                    rotationServo.setDirection(Servo.Direction.FORWARD);
                    rotationServos.add(rotationServo);
                    rotationServoReversed.add(isReversed);
                }
            }

            if (presetServoName != null && !presetServoName.isEmpty()) {
                presetServo = hardwareMap.get(Servo.class, presetServoName);
                presetServo.setDirection(Servo.Direction.FORWARD);
            }
        } catch (RuntimeException exception) {
            throw new RobotInitializationException(
                    "TurretHardware",
                    "check the configured turret motor, rotation actuator, and preset servo names",
                    exception);
        }
    }

    /**
     * Set the power of the shooter motors.
     * @param power the power to set, in the range [-1, 1]
     */
    public void setPower(double power) {
        double clamped = Math.max(-1.0, Math.min(1.0, power));
        double scaledPower = clamped * Constants.Turret.POWER_SCALE;
        for (DcMotorEx motor : shooterMotors) {
            motor.setPower(scaledPower);
        }
    }

    /**
     * Get the average velocity of the shooter motors in ticks per second.
     * @return average velocity in ticks/sec
     */
    public double getShooterVelocityTicksPerSec() {
        if (shooterMotors.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (DcMotorEx motor : shooterMotors) {
            sum += motor.getVelocity();
        }
        return sum / shooterMotors.size();
    }

    /**
     * Get the average velocity of the shooter motors in RPM.
     * @return average velocity in RPM
     */
    public double getShooterRPM() {
        if (Constants.Turret.TICKS_PER_REV <= 0) {
            return 0.0;
        }
        return (getShooterVelocityTicksPerSec() / Constants.Turret.TICKS_PER_REV) * 60.0;
    }

    /**
     * Set the power or position of the turret rotation actuators (open-loop).
     * @param value power [-1, 1] for motors/CRServos, or position [0, 1] for standard servos
     */
    public void setRotationPower(double value) {
        if (configuration == Constants.Turret.Configuration.MOTOR) {
            double clamped = Math.max(-1.0, Math.min(1.0, value));
            double scaledPower = clamped * Constants.Turret.POWER_SCALE;
            for (DcMotorEx motor : rotationMotors) {
                motor.setPower(scaledPower);
            }
        } else if (configuration == Constants.Turret.Configuration.CRSERVO) {
            double clamped = Math.max(-1.0, Math.min(1.0, value));
            double scaledPower = clamped * Constants.Turret.POWER_SCALE;
            for (int i = 0; i < rotationCRServos.size(); i++) {
                double power = rotationCRServoReversed.get(i) ? -scaledPower : scaledPower;
                rotationCRServos.get(i).setPower(power);
            }
        } else {
            double clampedPosition = Math.max(0.0, Math.min(1.0, value));
            for (int i = 0; i < rotationServos.size(); i++) {
                double position = rotationServoReversed.get(i) ? (1.0 - clampedPosition) : clampedPosition;
                rotationServos.get(i).setPosition(position);
            }
        }
    }

    /**
     * Set the target position for the preset servo (matches TurretSubsystem.setMode).
     * @param position target position in the range [0, 1]
     */
    public void setPresetPosition(double position) {
        if (presetServo != null) {
            double clamped = Math.max(0.0, Math.min(1.0, position));
            // Change to Constants.Turret.PRESET_SERVO_REVERSED if you add that constant
            boolean isReversed = false;
            presetServo.setPosition(isReversed ? (1.0 - clamped) : clamped);
        }
    }

    /**
     * Stop all shooter and rotation actuators.
     */
    public void stop() {
        setPower(0.0);
        if (configuration == Constants.Turret.Configuration.MOTOR
                || configuration == Constants.Turret.Configuration.CRSERVO) {
            setRotationPower(0.0);
        }
    }
}
