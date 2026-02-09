package com.example.adoptions;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Collection;

public interface DogRepository extends ListCrudRepository<Dog, Integer> {

    Collection <Dog> findAllByOwner(String owner);
}
