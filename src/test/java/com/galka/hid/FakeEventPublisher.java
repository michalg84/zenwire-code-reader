package com.galka.hid;

import com.galka.dto.ScanEvent;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;

import java.util.ArrayList;
import java.util.List;

@Getter
public class FakeEventPublisher extends EventPublisher {
    private final List<ScanEvent> hidScanEvents = new ArrayList<>();

    public FakeEventPublisher(final ApplicationEventPublisher applicationEventPublisher) {
        super(applicationEventPublisher);
    }

    @Override
    public void publishEvent(final ScanEvent hidScanEvent) {
        hidScanEvents.add(hidScanEvent);
    }

}
