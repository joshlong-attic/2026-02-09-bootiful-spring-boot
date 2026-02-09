package com.example.adoptions.cats;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.registry.ImportHttpServices;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicInteger;

@EnableResilientMethods
@ImportHttpServices(CatFactClient.class)
@Configuration
class CatFactConfiguration {
}

@Controller
@ResponseBody
class CatFactController {

    private final CatFactClient catFactClient;

    private final AtomicInteger counter = new AtomicInteger(0);

    CatFactController(CatFactClient catFactClient) {
        this.catFactClient = catFactClient;
    }

    @ConcurrencyLimit (10)
    @Retryable(maxRetries = 4, includes = IllegalStateException.class)
    @GetMapping("/cats")
    CatFacts facts() {

        if (this.counter.incrementAndGet() < 4) {
            IO.println("ouch!");
            throw new IllegalStateException("ouch!");
        }
        IO.println("got 'em!");

        return this.catFactClient.facts();
    }
}

interface CatFactClient {

    @GetExchange("https://www.catfacts.net/api")
    CatFacts facts();
}
/*

@Component
class CatFactClient {

    private final RestClient http;

    CatFactClient(RestClient.Builder http) {
        this.http = http.build();
    }

    CatFacts facts() {
        return this.http
                .get()
                .uri("https://www.catfacts.net/api")
                .retrieve()
                .body(CatFacts.class);
    }
}
*/

record CatFact(String fact) {
}

record CatFacts(Collection<CatFact> facts) {
}
