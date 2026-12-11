package org.firstinspires.ftc.teamcode.hardware.movement;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import java.util.ArrayList;
import java.util.List;
import org.firstinspires.ftc.teamcode.framework.Hardware;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.robot.Constants;

public class IntakeHardware implements Hardware {
    private final List<DcMotor> motors = new ArrayList<>();
    private final List<CRServo> servos = new ArrayList<>();
    private final Constants.Intake.Configuration configuration;
    private final String[] actuatorNames;

    public IntakeHardware() {
        this(Constants.Intake.CONFIGURATION, Constants.Intake.ACTUATORS);
    }

    public IntakeHardware(Constants.Intake.Configuration configuration, String[] actuatorNames) {
        if (configuration == null || actuatorNames == null) {
            throw new IllegalArgumentException("intake configuration and actuator names are required");
        }
        this.configuration = configuration;
        this.actuatorNames = actuatorNames;
    }

    @Override
    public void init(HardwareMap hardwareMap) {
        motors.clear();
        servos.clear();

        try {
            for (String actuator : actuatorNames) {
                if (configuration == Constants.Intake.Configuration.MOTOR) {
                    DcMotor motor = hardwareMap.dcMotor.get(actuator);
                    motor.setDirection(
                            Constants.Intake.ACTUATOR_REVERSED
                                    ? DcMotor.Direction.REVERSE
                                    : DcMotor.Direction.FORWARD
                    );
                    motor.setZeroPowerBehavior(
                            Constants.Intake.ZERO_POWER_BRAKE
                                    ? DcMotor.ZeroPowerBehavior.BRAKE
                                    : DcMotor.ZeroPowerBehavior.FLOAT
                    );
                    motors.add(motor);
                } else {
                    CRServo servo = hardwareMap.crservo.get(actuator);
                    servo.setDirection(
                            Constants.Intake.ACTUATOR_REVERSED
                                    ? CRServo.Direction.REVERSE
                                    : CRServo.Direction.FORWARD
                    );
                    servos.add(servo);
                }
            }
        } catch (RuntimeException exception) {
            throw new RobotInitializationException(
                    "IntakeHardware",
                    "check the configured intake actuator names and type",
                    exception);
        }
    }

    /**
     * Set the power of all intake actuators.
     * @param power the power to set, in the range [-1, 1]
     */
    public void setPower(double power) {
        if (configuration == Constants.Intake.Configuration.MOTOR) {
            for (DcMotor motor : motors) {
                motor.setPower(power);
            }
        } else {
            for (CRServo servo : servos) {
                servo.setPower(power);
            }
        }
    }

    @Override
    public void stop() {
        setPower(0);
    }
}