package com.cardGames.poker.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cardGames.poker.models.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Basic CRUD operations are built-in!
}