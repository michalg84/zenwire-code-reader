package com.galka.hid;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TraceLogger {

    public void traceOnDev(TraceEvent event) {
        if (log.isTraceEnabled() && System.getProperty("env", "not defined").equals("DEV")) {
            log.trace(event.toString());
        }
    }


    public boolean isTraceEnabled() {
        return log.isTraceEnabled();
    }
}
