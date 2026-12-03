**Guide to issues needing attention**  
No code was changed. The `TeamCode` Java sources compile with `.\gradlew.bat :TeamCode:compileDebugJavaWithJavac --no-daemon`; I found no package test sources, so behavior—especially robot movement—has not been validated on hardware.

### Driving and autonomous

1. **The autonomous OpMode is registered as TeleOp and its routine stops progressing** — `opmode/Autonymous.java:14,47-50`. It starts the path, then switches to `gotonearsideshoot`, for which there is no case. The remaining declared steps never run. As registered, it also won’t appear as an Autonomous OpMode.

2. **Autonomous drive can be enabled without position feedback** — `robot/RobotContext.java:192-196`; `subsystems/PositionSubsystem.java:41-50`. `withAutoDrive()` only checks for a `PositionSubsystem`; with IMU-only configuration, X and Y always read as zero. Path following can then operate without valid location feedback and may keep driving after the profile ends.

3. **Path following has no timeout or heading-completion check** — `subsystems/AutoDriveSubsystem.java:71-94`. It only completes when the motion profile has stopped and the endpoint is within 50 mm. If the robot cannot reach that distance, it keeps issuing commands indefinitely; if it reaches the distance with the wrong heading, it declares success anyway.

4. **Turn input is likely reversed relative to the documented convention** — `opmode/MecanumTeleOp.java:19-20,44`; `robot/Constants.java:28`; `subsystems/DriveSubsystem.java:52-53,93-98`. The drive equations and comments define positive rotation as clockwise, but the OpMode negates horizontal stick input. Pushing the stick right therefore requests negative rotation. Confirm the intended driver mapping and align the sign/configuration.

5. **Field-centric behavior is disabled, and its coordinate convention needs verification before enabling** — `robot/Constants.java:29`; `subsystems/DriveSubsystem.java:82-90`. Heading is passed into the drive method, but it has no effect while `FIELD_CENTRIC_ENABLED` is false. When enabled, verify that the transform’s rotation direction matches the selected sensor’s heading convention and the robot’s forward/left axes.

6. **Pinpoint starting pose is not reset** — `hardware/sensors/PinpointHardware.java:15-27`. It configures the device but never resets its pose/IMU. A stale or uncalibrated starting pose makes autonomous coordinates unreliable; the FTC Pinpoint sample recommends resetting before an autonomous run.

7. **Pinpoint readings are refreshed repeatedly within a control cycle** — `hardware/sensors/PinpointHardware.java:30-45`; `subsystems/PositionSubsystem.java:25-34,41-50`. `getHeading()` reads the position twice, while path following separately reads X, Y, and heading. This adds device traffic and can combine values from different updates. When both sensors are selected, the Pinpoint heading is read even though the IMU heading is returned.

8. **Robot-specific sensor and drivetrain calibration must be checked** — `robot/Constants.java:24-38,68-80`. Pinpoint offsets default to zero, and encoder directions, motor directions, hub orientation, and joystick signs are fixed constants. Incorrect values can invert or distort movement and localization; these need to match the actual robot configuration.

### Hardware behavior and safety

9. **Turret servo control and stop semantics are incorrect for a positional servo** — `hardware/movement/TurretHardware.java:62-72`. The same `setPower` API is used for motors and servos, but servo positions are not signed power values. In the default servo configuration, `stop()` sets position to zero—an endpoint, not a neutral stop or hold. The turret power-scale constant is also unused.

10. **One failed stop call can prevent other mechanisms from stopping** — `robot/RobotContext.java:75-81`. A runtime exception from any subsystem or supersystem `stop()` aborts the remaining stop sequence. That can leave other actuators powered during shutdown.

11. **Intake state can disagree with motor state after stopping** — `subsystems/IntakeSubsystem.java:20-33`. `stop()` turns off the motor but does not clear `intakeOn`; if the subsystem is reused, the next toggle can leave the motor off while the state says it is on. Its constructor also reports a misleading `DriveSubsystem` initialization error.

### Validation, telemetry, and docs

12. **Invalid input values are not consistently rejected at API boundaries** — `framework/input/GamepadInput.java:30-34,121-133`; `subsystems/AutoDriveSubsystem.java:41,147-148,209-210`. Null bindings, `NaN` thresholds/profile limits/headings, and null path points can cause exceptions or propagate invalid values toward drive commands. The existing profile checks do not reject `NaN` or infinity.

13. **Autonomous telemetry can report misleading state** — `subsystems/DriveSubsystem.java:26-32`; `subsystems/AutoDriveSubsystem.java:29-30,59-60,123-127`. Drive’s `complete` and `error` fields are never updated, so its status stays “RUNNING”; both subsystems publish the same “Autonomous state” caption. AutoDrive also reports “RUNNING” before a path starts and after a stop that does not complete or fail it.

14. **Package documentation describes APIs that do not exist** — `robot/RobotConfiguration.md:32-39` refers to `withAutonomous()` and `AutonomousSubsystem`; the current builder uses `withAutoDrive()` and the class is `AutoDriveSubsystem`. `robot/FrameworkUsage.md:74` shows `intake.setEnabled(...)`, which `IntakeSubsystem` does not provide.

15. **Some hardware API documentation is stale** — `hardware/movement/ShooterHardware.java:63-68` documents front-left/right drivetrain motor ordering for the shooter’s `top, bottom` arguments. The shooter configuration also treats `DOUBLE_WHEEL` and `TWIN_SINGLE_WHEEL` identically; clarify whether they are intended to differ or remove the ambiguous distinction.

The mecanum wheel normalization in `DriveSubsystem.calculateWheelPowers()` does constrain outputs for finite inputs. The primary driving concerns are the control-sign convention, field/robot coordinate handling, and ensuring autonomous has valid feedback and a bounded failure path.