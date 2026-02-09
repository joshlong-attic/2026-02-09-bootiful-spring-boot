package com.example.adoptions.dogs;

import com.example.adoptions.Dog;
import com.example.adoptions.DogRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Collection;
import java.util.Map;

@Controller
@ResponseBody
class DogsController {

    private final DogRepository repository;

    DogsController(DogRepository repository) {
        this.repository = repository;
    }

    @GetMapping (value = "/dogs",version = "1.1")
    Collection<Dog> allv11 (){
        return this.repository.findAll();
    }

    @GetMapping(value = "/dogs" ,version = "1.0")
    Collection<Map<String, Object>> allv10() {
        return this.repository
                .findAll()
                .stream()
                .map(d -> Map.of("id", (Object) d.id(), "fullName", d.name()))
                .toList();
    }
}
