package com.galka.repo;

import com.galka.dto.HidScanEvent;
import com.galka.dto.ManualScanEvent;
import com.galka.exception.ParseException;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EventParser {

    public final String prefix;
    public final EventRepo eventRepo;

    public EventParser(@Value("${app.prefix}") final String prefix, @Autowired final EventRepo eventRepo) {
        this.prefix = prefix;
        this.eventRepo = eventRepo;
    }

    public EventEntity toEntity(final ManualScanEvent event) {
        final Scanned parsed = this.parseEvent(event);
        return createEntity(parsed, "n/a - web scan", event.getScanDateTime());

    }

    public EventEntity toEntity(final HidScanEvent event) {
        final Scanned parsed = parseRawText(event.getScannedText());
        return createEntity(parsed, event.getScannedText(), event.getScanDateTime());
    }

    private EventEntity createEntity(final Scanned parsed, final String scannedText, final LocalDateTime scanDataTime) {
        final Worker worker = getWorker(parsed);
        if (worker.name() == null) {
            return null;
        }
        //todo return list od entities END + Worker i worker has changed
        return new EventEntity.EventEntityBuilder()
                .createDate(Timestamp.valueOf(scanDataTime))
                .updateDate(null)
                .scannedText(scannedText)
                .task(parsed.task())
                .type(parsed.type().name())
                .worker(worker.name())
                .build();
    }

    public Scanned parseEvent(final ManualScanEvent event) {
        return createEntity(event.getType(), event.getValue(), event.getScanDateTime().toString(), String.valueOf(true));
    }

    private Worker getWorker(final Scanned parsed) {
        String worker = null;
        if (parsed.isWorker()) {
            worker = parsed.worker();
        }

        final List<EventEntity> workerEvents = eventRepo.findByTypeOrderByCreateDateDesc(Type.WORKER.name());
//            final List<EventEntity> workerEvents2 = eventRepo.findLastByTypeOrderByDateDesc(Type.WORKER.name());
        //todo fetch last by repo
        final Optional<EventEntity> last = workerEvents.stream()
                .sorted(Comparator.comparing(EventEntity::getCreateDate))
                .toList()
                .reversed()
                .stream()
                .findFirst();
        String lastWorker = null;


        if (last.isPresent()) {
            lastWorker = last.get().getWorker();
        }
//todo have to unit test
        if (parsed.isTask()) {
            worker = lastWorker;
        }
        return new Worker(worker, Objects.equals(lastWorker, worker));
    }

    private Scanned parseRawText(final String rawScanText) {
        String scanText = rawScanText;
        if (StringUtils.startsWith(rawScanText, prefix)) {
            scanText = StringUtils.substringAfter(rawScanText, prefix);
        }
        final String[] strings = StringUtils.splitPreserveAllTokens(scanText, ":");
        final String type = strings[0];
        final String typeValue = strings[1];
        final String data = strings[2];
        return createEntity(type, typeValue, data, scanText);
    }

    private static Scanned createEntity(final String type, final String typeValue, final String scanTextValue, final String scanRawText) {
        if (Type.TASK.getValue().equalsIgnoreCase(type)) {
            return new Scanned(Type.TASK, typeValue, null);
        }
        if (Type.WORKER.getValue().equalsIgnoreCase(type)) {
            return new Scanned(Type.WORKER, null, typeValue);
        }
        throw new ParseException("Failed to parse || " + scanRawText);
    }

    private static boolean isValid(final String typeValue, final Type typeEnum) {
        return typeEnum.getValue().equalsIgnoreCase(typeValue);
    }

}

record Worker(String name, boolean changed) {

}
