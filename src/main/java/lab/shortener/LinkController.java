package lab.shortener;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

@RestController
public class LinkController {
    private final LinkStore store;

    public LinkController(LinkStore store) {
        this.store = store;
    }

    record CreateLink(String url) {}
    record ShortLink(String path) {}

    @PostMapping("/api/links")
    public ResponseEntity<ShortLink> create(@RequestBody CreateLink input) {
        String destination = validate(input.url());
        String code = store.save(destination);
        String path = "/s/" + code;
        return ResponseEntity.created(URI.create(path))
                .body(new ShortLink(path));
    }

    @GetMapping("/s/{code}")
    public ResponseEntity<Void> follow(@PathVariable String code) {
        return store.find(code)
                .map(url -> ResponseEntity.status(HttpStatus.FOUND)
                        .location(URI.create(url)).<Void>build())
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private String validate(String url) {
        if (url == null || url.isBlank() || url.length() > 2048) {
            throw new InvalidUrl();
        }
        try {
            URI uri = new URI(url);
            boolean web = "http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme());
            if (!web || uri.getHost() == null || uri.getUserInfo() != null
                    || uri.getPort() == 0 || uri.getPort() > 65535
                    || uri.getRawAuthority().endsWith(":")) {
                throw new InvalidUrl();
            }
            return uri.toASCIIString();
        } catch (URISyntaxException ex) {
            throw new InvalidUrl();
        }
    }

    private static class InvalidUrl extends RuntimeException {}

    @ExceptionHandler(InvalidUrl.class)
    ResponseEntity<Map<String, String>> invalidUrl() {
        return ResponseEntity.badRequest().body(Map.of("error",
                "Use an HTTP or HTTPS URL without credentials (up to 2048 characters)."));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, String>> invalidBody() {
        return ResponseEntity.badRequest().body(Map.of("error",
                "Send a JSON object with a url field."));
    }
}
