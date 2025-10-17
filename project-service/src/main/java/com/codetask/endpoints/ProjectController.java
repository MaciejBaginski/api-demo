package com.codetask.endpoints;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    @GetMapping("/{projectId}")
    public String getProjectById(@PathVariable(name = "projectId") Long projectId) {
        return "Requested id was: " + projectId;
    }
}
