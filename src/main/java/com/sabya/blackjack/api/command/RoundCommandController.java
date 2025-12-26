package com.sabya.blackjack.api.command;

import com.sabya.blackjack.application.command.DoubleDownCommand;
import com.sabya.blackjack.application.command.HitCommand;
import com.sabya.blackjack.application.command.InsuranceCommand;
import com.sabya.blackjack.application.command.PlaceBetCommand;
import com.sabya.blackjack.application.command.SplitCommand;
import com.sabya.blackjack.application.command.StandCommand;
import com.sabya.blackjack.application.command.SurrenderCommand;
import com.sabya.blackjack.application.command.handlers.RoundCommandHandler;
import com.sabya.blackjack.domain.services.DealerRules;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/commands/rounds")
public class RoundCommandController {
    private final RoundCommandHandler commandHandler;
    
    public RoundCommandController(RoundCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }
    
    @PostMapping("/{roundId}/bet")
    public ResponseEntity<Map<String, String>> placeBet(
            @PathVariable UUID roundId,
            @RequestBody PlaceBetRequest request) {
        try {
            PlaceBetCommand command = new PlaceBetCommand(
                    roundId,
                    request.playerId(),
                    request.amount()
            );
            commandHandler.handle(command);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Bet placed successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    @PostMapping("/{roundId}/hit")
    public ResponseEntity<Map<String, String>> hit(
            @PathVariable UUID roundId,
            @RequestBody PlayerActionRequest request) {
        try {
            HitCommand command = new HitCommand(
                    roundId,
                    request.playerId(),
                    request.handId()
            );
            commandHandler.handle(command);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Card dealt"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    @PostMapping("/{roundId}/stand")
    public ResponseEntity<Map<String, String>> stand(
            @PathVariable UUID roundId,
            @RequestBody PlayerActionRequest request) {
        try {
            StandCommand command = new StandCommand(
                    roundId,
                    request.playerId(),
                    request.handId()
            );
            commandHandler.handle(command);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Player stood"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    @PostMapping("/{roundId}/double-down")
    public ResponseEntity<Map<String, String>> doubleDown(
            @PathVariable UUID roundId,
            @RequestBody PlayerActionRequest request) {
        try {
            DoubleDownCommand command = new DoubleDownCommand(
                    roundId,
                    request.playerId(),
                    request.handId()
            );
            commandHandler.handle(command);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Bet doubled, card dealt"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    @PostMapping("/{roundId}/split")
    public ResponseEntity<Map<String, String>> split(
            @PathVariable UUID roundId,
            @RequestBody PlayerActionRequest request) {
        try {
            SplitCommand command = new SplitCommand(
                    roundId,
                    request.playerId(),
                    request.handId()
            );
            commandHandler.handle(command);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Hand split, two hands created"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    @PostMapping("/{roundId}/insurance")
    public ResponseEntity<Map<String, String>> takeInsurance(
            @PathVariable UUID roundId,
            @RequestBody InsuranceRequest request) {
        try {
            InsuranceCommand command = new InsuranceCommand(
                    roundId,
                    request.playerId(),
                    request.amount()
            );
            commandHandler.handle(command);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Insurance taken"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    @PostMapping("/{roundId}/complete-insurance")
    public ResponseEntity<Map<String, String>> completeInsurance(
            @PathVariable UUID roundId) {
        try {
            commandHandler.handleCompleteInsurancePhase(roundId);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Insurance phase completed"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    @PostMapping("/{roundId}/surrender")
    public ResponseEntity<Map<String, String>> surrender(
            @PathVariable UUID roundId,
            @RequestBody PlayerActionRequest request) {
        try {
            SurrenderCommand command = new SurrenderCommand(
                    roundId,
                    request.playerId(),
                    request.handId()
            );
            commandHandler.handle(command);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Hand surrendered, 50% of bet returned"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    @PostMapping("/{roundId}/play-dealer")
    public ResponseEntity<Map<String, String>> playDealer(
            @PathVariable UUID roundId,
            @RequestBody(required = false) DealerRulesRequest request) {
        try {
            DealerRules rules = (request != null && request.dealerRules() != null)
                    ? request.dealerRules() 
                    : DealerRules.HIT_ON_SOFT_17;
            
            commandHandler.handlePlayDealerHand(roundId, rules);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Dealer played, round settled"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Internal server error"));
        }
    }
    
    public record PlaceBetRequest(UUID playerId, BigDecimal amount) {}
    public record PlayerActionRequest(UUID playerId, UUID handId) {}
    public record InsuranceRequest(UUID playerId, BigDecimal amount) {}
    public record DealerRulesRequest(DealerRules dealerRules) {}
}

