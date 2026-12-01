package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Project;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects() {

    }

    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {

    }

    @GetMapping("/search")
    public ResponseEntity<List<Project>> getProjectsBySkill(@RequestParam String skill) {

    }

    @GetMapping("/developers/{id}")
    public ResponseEntity<List<Project>> getProjectsByDeveloperId(@PathVariable Long id) {

    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project project) {

    }

    @PutMapping("/{id}")
    public ResponseEntity<Project> replaceProject(@PathVariable Long id, @RequestBody Project project) {

    }

    @PatchMapping("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id,
                                                 @RequestBody Map<String, Object> updatedValues) {

    }



}
