# Java URL Shortener

**Programming Visualized · Java Project Lab · Episode 01**

Build a small Spring Boot application that turns a long URL into a local link. Follow the link to see how an HTTP redirect works, then restart the app to discover what an in-memory store loses.

For students, job seekers and junior developers who know Java syntax and want to connect a web form, an HTTP API, a thread-safe service and automated tests in one project.

[Video tutorial and walkthrough](docs/episode-01.md) · [Episode 01 source](https://github.com/richael159/url-shorter/tree/episode-01) · [Discussions](https://github.com/richael159/url-shorter/discussions)

## Run locally

Use JDK 21 and Maven 3.9. Check that `mvn -v` reports Java 21. Spring Boot 3.5, Spring Web and the test starter are managed by Maven. The page uses plain HTML, CSS and JavaScript. No database, account or API key is required.

```sh
git clone https://github.com/richael159/url-shorter.git
cd url-shorter
git switch --detach episode-01
mvn verify
mvn spring-boot:run
```

Open [the local app](http://127.0.0.1:8080/). Paste `http://127.0.0.1:8080/guide.html?course=java#maps`, click **Shorten**, then open the result. Stop the server with Ctrl+C. To edit a pinned lesson, create a branch with `git switch -c my-lab`.

## Trace a request

Run these commands in a second terminal (Bash). On Windows PowerShell use `curl.exe` with PowerShell 7.3+.

```sh
curl -i -H 'Content-Type: application/json' -d '{"url":"https://example.org/docs?q=java#maps"}' http://127.0.0.1:8080/api/links
```

A successful POST returns **201 Created**. On a fresh process, the body is `{"path":"/s/1"}` and the Location header is `/s/1`. Substitute your actual path below.

```sh
curl -i http://127.0.0.1:8080/s/1
```

GET returns **302 Found** with the destination in Location. The browser follows it. The server does no fetching. An unknown code returns **404**. Missing or malformed JSON and invalid destinations return **400** with an `error` field. Use absolute HTTP(S) addresses with a host, no embedded credentials, and at most 2,048 Java string units.

## Why keep this local?

- One Spring service holds a ConcurrentHashMap. Links accumulate without eviction. Restarting loses all mappings. Separate instances do not share state.
- AtomicLong allocates a number per submission. Base 36 writes 10 as `a` and 36 as `10`. Repeating a URL creates another code. Codes are predictable and may be reused after a restart. Never treat one as a secret.
- The app binds to IPv4 loopback. URL syntax checks cannot tell whether a destination is trustworthy. This teaching example allows arbitrary web destinations and has no abuse controls. Do not expose it as a public redirect service.

## Roadmap

Every lesson has its own Git tag. Future rows are plans only.

| Episode | Goal | Status |
| --- | --- | --- |
| [01](docs/episode-01.md) | Create and follow links in memory | `episode-01` |
| 02 | Persist links across application restarts | [MySQL](https://github.com/richael159/url-shorter/issues/1) |
| 03 | Cache redirect lookups with Redis | [Redis](https://github.com/richael159/url-shorter/issues/2) |
| 04 | Protect link creation with Spring Security | [Spring Security](https://github.com/richael159/url-shorter/issues/3) |
| 05 | Run the complete lab locally with Docker Compose | [Docker](https://github.com/richael159/url-shorter/issues/4) |

See [milestones](https://github.com/richael159/url-shorter/milestones) for the planned sequence. GitHub Actions runs `mvn verify` on pushes and pull requests.

## License

[MIT](LICENSE)
