package com.galka.deprecated;

import org.hid4java.HidServicesListener;
import org.hid4java.event.HidServicesEvent;

class MyHidServicesListener implements HidServicesListener {
    @Override
    public void hidDeviceAttached(final HidServicesEvent hidServicesEvent) {
        System.out.println("new attached " + hidServicesEvent);
    }

    @Override
    public void hidDeviceDetached(final HidServicesEvent hidServicesEvent) {
        System.out.println("new detached " + hidServicesEvent);

    }

    @Override
    public void hidFailure(final HidServicesEvent hidServicesEvent) {
        System.out.println("new failure " + hidServicesEvent);

    }

    @Override
    public void hidDataReceived(final HidServicesEvent hidServicesEvent) {
        System.out.println("new received " + hidServicesEvent);

    }
}
