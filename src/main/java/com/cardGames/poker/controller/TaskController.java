package com.cardGames.poker.controller;

import org.springframework.web.bind.annotation.*;

import com.cardGames.poker.models.Task;
import com.cardGames.poker.services.TaskService;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    public List<Task> getTasks() {
        return service.getAllTasks();
    }

    @PostMapping
    public Task addTask(@RequestBody Task task) {
        return service.createTask(task);
    }
}