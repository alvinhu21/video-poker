package com.cardGames.poker.controller;

import org.springframework.web.bind.annotation.*;

import com.cardGames.poker.enums.Suit;
import com.cardGames.poker.enums.PokerHandName;
import com.cardGames.poker.models.Card;
import com.cardGames.poker.models.Player;
import com.cardGames.poker.models.PokerHand;
import com.cardGames.poker.models.Task;
import com.cardGames.poker.services.PokerService;
import com.cardGames.poker.services.TaskService;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/poker")
@CrossOrigin(origins = "http://localhost:4200")
public class PokerController {

    private final PokerService service;

    public PokerController(PokerService service) {
        this.service = service;
    }

    @GetMapping
    public List<Integer> getInt() {
        List<Integer> f = new ArrayList<Integer>();
        f.add(2);
        f.add(6);
        f.add(15);
        return f;
    }

    @GetMapping(value = "/search")
    public List<Integer> getInt2() {
        List<Integer> f = new ArrayList<Integer>();
        f.add(2);
        f.add(6);
        f.add(10);
        return f;
    }

    @PostMapping
    public PokerHand evaluateHand(@RequestBody Card[] hand) {
        return service.evaluateHand(hand);
    }

    // SAFE WAY
    @PostMapping("/save")
    public void save(@RequestBody Player player) {
        // Pass individual values so the Service can fetch a FRESH copy from the DB
        service.saveGame(player);
    }
}