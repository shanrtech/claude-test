package com.bos.t24.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaintenanceWindowStateScheduler {

    private volatile boolean inMaintenanceWindow;

    @Value("${maintenance.window.connection.host}")
    private String host;

    @Value("${maintenance.window.connection.port}")
    private int port;

    public boolean isInMaintenanceWindowNow() {
        return inMaintenanceWindow;
    }

    public void setMaintenanceState(boolean newState) {
        boolean old = inMaintenanceWindow;
        if (old != newState) {
            inMaintenanceWindow = newState;
            log.info("[MAINTENANCE] State changed: {} -> {}", old, newState);
        }
    }

    @Scheduled(fixedDelayString = "${maintenance.window.scheduler.fixed-delay}")
    public void evaluateMaintenanceWindow() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);
            setMaintenanceState(false);
        } catch (IOException ex) {
            log.debug("[MAINTENANCE] Connection to {}:{} failed (Expected if maintenance is ON)", host, port, ex);
            setMaintenanceState(true);
        }
    }
}
