package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
public class DeveloperController {

    // ─── In-Memory Storage ────────────────────────────────────────
    // ConcurrentHashMap is thread-safe — safe for concurrent requests
    // AtomicLong is thread-safe for ID generation
    // WARNING: All data is lost when the server restarts!
    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @GetMapping("/api/v1/developers")
    public List<Developer> getDevelopers() {
        return new ArrayList<>(developerStore.values());
    }

    @GetMapping("/api/v1/developers/{id}")
    public Developer getDeveloper(@PathVariable Long id) {
        if(!developerStore.containsKey(id)) {
            return new Developer();
        }

        return developerStore.get(id);
    }

    @GetMapping("/api/v1/developers/search")
    public List<Developer> getDeveloperBySkill(
            @RequestParam String skill,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "10") int count) {
        List<Developer> developersWithSkill = new ArrayList<>();

        for(Developer developer : developerStore.values()) {
            if(developer.getSkills().contains(skill)) {
                developersWithSkill.add(developer);
            }
        }
        return developersWithSkill;
    }

    @PostMapping("/api/v1/developers")
    public Developer createDeveloper(@RequestBody Developer developer) {
        developer.setId(counter.getAndIncrement());
        if(developer.getId() > 3) {
            developer.addSkill("React");
            developer.addSkill("Java");
        }
        developer.addSkill("JavaScript");
        developer.addSkill("Python");
        developer.addSkill("Numpy");
        developerStore.put(developer.getId(), developer);


        return developer;
    }
}
