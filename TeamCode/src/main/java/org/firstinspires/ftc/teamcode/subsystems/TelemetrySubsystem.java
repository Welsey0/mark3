package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.framework.Subsystem;
import org.firstinspires.ftc.teamcode.framework.TelemetrySource;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

public final class TelemetrySubsystem implements Subsystem {
    private final Telemetry driverStationTelemetry;
    private final Telemetry mirroredTelemetry;
    private final List<TelemetrySource> sources = new ArrayList<>();
    private TelemetryManager panelsTelemetry;

    public TelemetrySubsystem(Telemetry telemetry) {
        if (telemetry == null) {
            throw new RobotInitializationException("TelemetrySubsystem", "Telemetry is null");
        }
        this.driverStationTelemetry = telemetry;
        this.mirroredTelemetry = createMirroredTelemetry(telemetry);
    }

    private TelemetryManager getPanelsTelemetry() {
        if (panelsTelemetry == null) {
            try {
                panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
            } catch (Throwable ignored) {
                // Panels not initialized yet; will retry next cycle
            }
        }
        return panelsTelemetry;
    }

    public void addSource(TelemetrySource source) {
        if (source == null) {
            throw new RobotInitializationException("TelemetrySubsystem", "telemetry source is null");
        }
        sources.add(source);
    }

    @Override
    public void periodic() {
        for (TelemetrySource source : sources) {
            source.addTelemetry(mirroredTelemetry);
        }

        TelemetryManager panels = getPanelsTelemetry();
        if (panels != null) {
            panels.update(driverStationTelemetry);
        } else {
            driverStationTelemetry.update();
        }
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
    }

    public void status(String status) {
        mirroredTelemetry.addData("Status", status);
    }

    private Telemetry createMirroredTelemetry(Telemetry delegate) {
        return (Telemetry) Proxy.newProxyInstance(
                Telemetry.class.getClassLoader(),
                new Class<?>[]{Telemetry.class},
                (proxy, method, args) -> {
                    TelemetryManager panels = getPanelsTelemetry();
                    String name = method.getName();

                    if (panels != null && args != null) {
                        if ("addData".equals(name)) {
                            String caption = String.valueOf(args[0]);
                            if (args.length == 2) {
                                panels.addData(caption, String.valueOf(args[1]));
                            } else if (args.length == 3 && args[1] instanceof String) {
                                String formatted = String.format((String) args[1], (Object[]) args[2]);
                                panels.addData(caption, formatted);
                            }
                        } else if ("addLine".equals(name) && args.length == 1) {
                            panels.addLine(String.valueOf(args[0]));
                        }
                    }

                    return method.invoke(delegate, args);
                }
        );
    }
}
