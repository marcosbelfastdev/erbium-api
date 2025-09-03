package br.com.erbium.core;

import lombok.Getter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Routers {
    @Getter
    private OutputConfig config;
    @Getter
    final List<ReportRouter> routers = new CopyOnWriteArrayList<>();

    public Routers(OutputConfig config) {
        this.config = config;
    }

    public void setOutputConfiguration(OutputConfig config) {
        this.config = config;
    }

    public OutputConfig getOutputConfiguration() {
        return config;
    }

    public void add(ReportRouter router) {
        routers.add(router);
    }

    public void remove(ReportRouter router) {
        routers.remove(router);
    }

    public void log(LogType level, LogItem LogItem, Object message) {
        log(level, LogItem, message, null);
    }

    public void log(LogType level, LogItem LogItem, Object message, Integer destination) {

        destination = destination == null ? config.getDestination(LogItem) : destination;
        if (level == LogType.ERROR || level == LogType.SEVERE_WARNING) {
            destination = TargetOutput.CONSOLE_REPORT;
        }
        String messageStr = String.valueOf(message);

        if (destination != TargetOutput.NONE) {
            routeToAll(level, LogItem, messageStr, destination);
        }

    }

    public void err(Object message, Throwable throwable) {
        log(LogType.ERROR, LogItem.MESSAGE, String.valueOf(message));
        throw new RuntimeException(throwable);
    }

    public void log(Object message) {
        log(LogType.UDEF, LogItem.MESSAGE, message);
    }

    public void log(LogType level, String message) {
        log(level, LogItem.MESSAGE, message);
    }

    public void log(LogItem item, String message) {
        log(LogType.UDEF, item, message);
    }

    public void console(String message) {
        forceRouteToAll(LogType.UDEF, LogItem.MESSAGE, message, TargetOutput.CONSOLE);
    }

    public void console(LogType level, String message) {
        forceRouteToAll(level, LogItem.MESSAGE, message, TargetOutput.CONSOLE);
    }

    public void console(LogItem item, String message) {
        forceRouteToAll(LogType.UDEF, item, message, TargetOutput.CONSOLE);
    }

    public void console(LogType logType, LogItem item, String message) {
        forceRouteToAll(logType, item, message, TargetOutput.CONSOLE);
    }

    public void report(String message) {
        forceRouteToAll(LogType.UDEF, LogItem.MESSAGE, message, TargetOutput.REPORT);
    }

    public void report(LogType level, String message) {
        forceRouteToAll(level, LogItem.MESSAGE, message, TargetOutput.REPORT);
    }

    public void report(LogItem item, String message) {
        forceRouteToAll(LogType.UDEF, item, message, TargetOutput.REPORT);
    }

    public void report(LogType logType, LogItem item, String message) {
        forceRouteToAll(logType, item, message, TargetOutput.REPORT);
    }

    public void all(String message) {
        forceRouteToAll(LogType.UDEF, LogItem.MESSAGE, message, TargetOutput.CONSOLE_REPORT);
    }

    public void all(LogType level, String message) {
        forceRouteToAll(level, LogItem.MESSAGE, message, TargetOutput.CONSOLE_REPORT);
    }

    public void all(LogItem item, String message) {
        forceRouteToAll(LogType.UDEF, item, message, TargetOutput.CONSOLE_REPORT);
    }

    public void all(LogType logType, LogItem item, String message) {
        forceRouteToAll(logType, item, message, TargetOutput.CONSOLE_REPORT);
    }

    private void routeToAll(LogType level, LogItem logItem, String message, int destination) {
        for (ReportRouter router : routers) {

            if (TargetOutput.includes(destination, TargetOutput.CONSOLE)) {
                if (router.getTargetOutput() == TargetOutput.CONSOLE) {
                    router.route(level, logItem, message);
                }
            }

            if (TargetOutput.includes(destination, TargetOutput.REPORT)) {
                if (router.getTargetOutput() == TargetOutput.REPORT) {
                    router.route(level, logItem, message);
                }
            }

        }
    }

    private void forceRouteToAll(LogType level, LogItem logItem, String message, int destination) {
        for (ReportRouter router : routers) {

            if (router.getTargetOutput() == TargetOutput.CONSOLE) {
                router.route(level, logItem, message);
            }

            if (router.getTargetOutput() == TargetOutput.REPORT) {
                router.route(level, logItem, message);
            }

        }
    }
}
