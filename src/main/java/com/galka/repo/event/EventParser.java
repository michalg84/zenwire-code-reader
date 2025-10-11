package com.galka.repo.event;

import com.galka.dto.HidScanEvent;
import com.galka.dto.ManualScanEvent;
import com.galka.exception.ParseException;
import com.galka.exception.WorkerNotFoundException;
import com.galka.service.TimestampProvider;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EventParser {

    private final String prefix;
    private final String separator;
    private final EventRepo eventRepo;
    private final TimestampProvider timestampProvider;

    public EventParser(@Value("${hid.scan.prefix}") final String prefix, @Value("${hid.scan.separator}") final String separator, @Autowired final EventRepo eventRepo, final TimestampProvider timestampProvider) {
        this.prefix = prefix;
        this.separator = separator;
        this.eventRepo = eventRepo;
        this.timestampProvider = timestampProvider;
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
            throw new WorkerNotFoundException(parsed.toString());
        }
        //todo return list od entities END + Worker i worker has changed
        return new EventEntity.EventEntityBuilder()
                .createDate(Timestamp.valueOf(scanDataTime))
                .updateDate(null)
                .scannedText(scannedText)
                .task(parsed.task())
                .type(parsed.type().name())
                .worker(worker.name().toUpperCase())
                .build();
    }

    public Scanned parseEvent(final ManualScanEvent event) {
        return createEntity(event.getType(), event.getValue(), String.valueOf(true));
    }

    private Worker getWorker(final Scanned parsed) {
        String worker = null;
        if (parsed.isWorker()) {
            worker = parsed.worker();
        }

        final List<EventEntity> workerEvents = eventRepo.findByTypeOrderByCreateDateDesc(Type.WORKER.name());
//            final List<EventEntity> workerEvents2 = eventRepo.findLastByTypeOrderByDateDesc(Type.WORKER.name());
        final LocalDate today = LocalDate.now();
        final Timestamp start = Timestamp.valueOf(today.atStartOfDay());
        Timestamp end = Timestamp.valueOf(today.atTime(23, 59, 59));
//        final List<EventEntity> workerEvents2 = eventRepo.findByTypeWhereCreateDateBetweenOrderByCreateDateDesc(Type.WORKER.name(), start, end);
        //todo fetch last by repo
        final Optional<EventEntity> last = workerEvents.stream()
                .filter(event -> event.getCreateDate().toLocalDateTime().isAfter(timestampProvider.startOfToday().toLocalDateTime()))
                .filter(event -> event.getCreateDate().toLocalDateTime().isBefore(timestampProvider.endOfToday().toLocalDateTime()))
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
        if (StringUtils.contains(rawScanText, prefix)) {
            final int index = StringUtils.indexOf(scanText, prefix);
            //todo - doesn;t detec first separator - prawdopodobnie przez trzymany SHIFT po !!! ?
            scanText = StringUtils.substring(scanText, index + prefix.length(), scanText.length());
        }
        final String[] strings = StringUtils.splitPreserveAllTokens(scanText, separator);
        final String type = strings[1];
        final String typeValue = strings[2];
        return createEntity(type, typeValue, scanText);
    }

    private static Scanned createEntity(final String type, final String typeValue, final String scanRawText) {
        if (Type.TASK.getValue().equalsIgnoreCase(type)) {
            return new Scanned(Type.TASK, typeValue.toUpperCase(), null);
        }
        if (Type.WORKER.getValue().equalsIgnoreCase(type)) {
            return new Scanned(Type.WORKER, null, typeValue);
        }
        throw new ParseException("Failed to parse || " + scanRawText);
    }
}

record Worker(String name, boolean changed) {
}
