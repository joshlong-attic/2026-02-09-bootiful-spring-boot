package com.example.adoptions;

import org.springframework.data.annotation.Id;

// spring data jdbc
public record Dog(@Id int id, String name, String description, String owner) {
}
