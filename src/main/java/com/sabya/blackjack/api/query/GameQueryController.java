package com.sabya.blackjack.api.query;

import com.sabya.blackjack.infrastructure.readmodels.GameStateView;
import com.sabya.blackjack.infrastructure.readmodels.GameStateViewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/queries/rounds")
public class GameQueryController {
    private final GameStateViewRepository repository;
    
    public GameQueryController(GameStateViewRepository repository) {
        this.repository = repository;
    }
    
    @GetMapping("/{roundId}/state")
    public ResponseEntity<GameStateView> getRoundState(@PathVariable UUID roundId) {
        return repository.findByRoundId(roundId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .build());
    }
    
    @GetMapping("/{roundId}/state/json")
    public ResponseEntity<Map<String, Object>> getRoundStateJson(@PathVariable UUID roundId) {
        return repository.findByRoundId(roundId)
                .map(view -> {
                    Map<String, Object> response = Map.of(
                            "roundId", view.getRoundId(),
                            "gameId", view.getGameId(),
                            "state", view.getState().name(),
                            "playerIds", view.getPlayerIds(),
                            "bets", view.getBets(),
                            "currentPlayerId", view.getCurrentPlayerId() != null ? view.getCurrentPlayerId() : "",
                            "lastUpdated", view.getLastUpdated().toString()
                    );
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Round not found")));
    }
}


