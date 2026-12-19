package lab.shortener;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

@Service
public class LinkStore {
    private final ConcurrentHashMap<String, String> links = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong();

    public String save(String destination) {
        long id = counter.incrementAndGet();
        String code = Long.toString(id, 36);
        links.put(code, destination);
        return code;
    }

    public Optional<String> find(String code) {
        return Optional.ofNullable(links.get(code));
    }
}
