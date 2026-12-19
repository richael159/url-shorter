# Build Your Own URL Shortener with Java & Spring Boot

**Video status** · The video has not been published. This page is the permanent tutorial entry for the lesson. [Ask a question](https://github.com/richael159/url-shorter/discussions) or follow the lab below.

Start with [the run instructions](../README.md#run-locally). Use the [episode-01 tag](https://github.com/richael159/url-shorter/tree/episode-01) to compare your work at each step.

1. Open [pom.xml](../pom.xml) as a Maven project and select JDK 21. Locate the web and test starters. Start [Application](../src/main/java/lab/shortener/Application.java).
2. In [LinkStore](../src/main/java/lab/shortener/LinkStore.java), trace one call to save. Predict what happens to the tenth call. Why would a separate read and write of a shared integer be unsafe?
3. In [LinkController](../src/main/java/lab/shortener/LinkController.java), find the validation step before save. Compare the two Location headers. Which one changes the browser's address?
4. Open [the form](../src/main/resources/static/index.html). Follow the submit event through fetch and inspect the request in your browser's Network tab.
5. Try the [curl commands](../README.md#trace-a-request) without following redirects. Send `{"url":"hello"}` and compare the result with a GET for `/s/missing`.
6. Run `mvn verify` and read [the tests](../src/test/java/lab/shortener/LinkTests.java). Notice how the round trip gets its path from the response.
7. Save a short path. Restart the server and request it before creating anything. Now shorten a different destination. Explain why the old path might become valid again.

Next, [design a persistent store](https://github.com/richael159/url-shorter/issues/1).
