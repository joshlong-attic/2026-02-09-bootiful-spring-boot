package com.example.adoptions.adoptions;

import org.springframework.modulith.events.Externalized;

@Externalized // ("fooMessageChannel")
public record DogAdoptedEvent(int dogId) {
}
