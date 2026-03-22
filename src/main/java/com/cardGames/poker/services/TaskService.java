package com.cardGames.poker.services;

import org.springframework.stereotype.Service;
import com.cardGames.poker.models.Task;
import com.cardGames.poker.repositories.TaskRepository;

import java.util.*;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    // Spring automatically injects the repository here
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        // This runs "SELECT * FROM tasks" behind the scenes
        return taskRepository.findAll();
    }

    public Task createTask(Task task) {
        // This runs "INSERT INTO tasks..." (or UPDATE if the ID already exists)
        return taskRepository.save(task);
    }
}