package lab.shortener;

import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LinkTests {
    @Autowired
    MockMvc mvc;

    @Test
    void roundTrip() throws Exception {
        String url = "https://example.org/a%20b?q=java&part=1#maps";
        String path = mvc.perform(post("/api/links").contentType(APPLICATION_JSON)
                        .content("{\"url\":\"" + url + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        assertThat(path).matches("/s/[0-9a-z]+");
        mvc.perform(get(path))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", url));
    }

    @Test
    void responseBodyMatchesLocation() throws Exception {
        var result = mvc.perform(post("/api/links").contentType(APPLICATION_JSON)
                        .content("{\"url\":\"http://127.0.0.1:8080/guide.html\"}"))
                .andExpect(status().isCreated()).andReturn();
        jsonPath("$.path").value(result.getResponse().getHeader("Location")).match(result);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "hello", "//example.org", "https:/a", "https://",
            "ftp://example.org", "javascript:alert(1)", "https://user@example.org",
            "http://example.org:0", "https://example.org:65536", "http://example.org:",
            "https://example.org/bad path", "http://example.org/%zz"})
    void rejectsInvalidDestinations(String url) throws Exception {
        mvc.perform(post("/api/links").contentType(APPLICATION_JSON)
                        .content("{\"url\":\"" + url + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "{}", "null", "{\"url\":null}", "{\"url\":[]}"})
    void rejectsMissingOrBrokenInput(String body) throws Exception {
        mvc.perform(post("/api/links").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isString());
    }

    @Test
    void rejectsLongUrl() throws Exception {
        rejectsInvalidDestinations("https://example.org/" + "a".repeat(2048));
    }

    @Test
    void unknownCode() throws Exception {
        mvc.perform(get("/s/missing")).andExpect(status().isNotFound())
                .andExpect(header().doesNotExist("Location"));
    }

    @Test
    void repeatedUrlsGetNewBase36Codes() {
        var store = new LinkStore();
        assertThat(store.save("https://example.org")).isEqualTo("1");
        for (int i = 2; i <= 9; i++) {
            store.save("https://example.org");
        }
        assertThat(store.save("https://example.org")).isEqualTo("a");
    }

    @Test
    void concurrentWritesPreserveEveryDestination() throws Exception {
        var store = new LinkStore();
        List<Callable<String>> tasks = IntStream.range(0, 500)
                .<Callable<String>>mapToObj(i -> () -> store.save("https://example.org/" + i))
                .toList();
        try (var pool = Executors.newFixedThreadPool(12)) {
            var results = pool.invokeAll(tasks);
            var codes = new HashSet<String>();
            for (int i = 0; i < results.size(); i++) {
                String code = results.get(i).get();
                assertThat(codes.add(code)).isTrue();
                assertThat(store.find(code)).contains("https://example.org/" + i);
            }
        }
    }
}
