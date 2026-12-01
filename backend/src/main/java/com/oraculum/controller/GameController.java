package com.oraculum.controller;

import com.oraculum.dto.GameDtos.*;
import com.oraculum.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
@Tag(name = "Gameplay Engine", description = "Bayesian guessing game lifecycle endpoints")
public class GameController {

    private final GameService gameService;

    @PostMapping("/start")
    @Operation(summary = "Start a new guessing game session")
    public ResponseEntity<GameStateResponse> startGame(
            @RequestBody(required = false) StartGameRequest request,
            HttpServletRequest servletRequest) {
        String clientIp = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(gameService.startGame(request, clientIp));
    }

    @PostMapping("/{sessionId}/answer")
    @Operation(summary = "Submit an answer for the current question and update Bayesian probabilities")
    public ResponseEntity<GameStateResponse> submitAnswer(
            @PathVariable String sessionId,
            @Valid @RequestBody AnswerRequest request) {
        return ResponseEntity.ok(gameService.submitAnswer(sessionId, request));
    }

    @PostMapping("/{sessionId}/undo")
    @Operation(summary = "Undo the last answered question in the session and recalculate probabilities")
    public ResponseEntity<GameStateResponse> undoLastAnswer(@PathVariable String sessionId) {
        return ResponseEntity.ok(gameService.undoLastAnswer(sessionId));
    }

    @GetMapping("/{sessionId}/question")
    @Operation(summary = "Get the next highest Information Gain question for the session")
    public ResponseEntity<QuestionDto> getQuestion(@PathVariable String sessionId) {
        return ResponseEntity.ok(gameService.getCurrentQuestion(sessionId));
    }

    @GetMapping("/{sessionId}/prediction")
    @Operation(summary = "Get the current Bayesian candidate predictions and session state")
    public ResponseEntity<GameStateResponse> getPrediction(@PathVariable String sessionId) {
        return ResponseEntity.ok(gameService.getGameState(sessionId));
    }

    @PostMapping("/{sessionId}/confirm")
    @Operation(summary = "Confirm that the AI guess is correct")
    public ResponseEntity<GameStateResponse> confirmGuess(
            @PathVariable String sessionId,
            @RequestBody(required = false) ConfirmGuessRequest request) {
        return ResponseEntity.ok(gameService.confirmGuess(sessionId, request));
    }

    @PostMapping("/{sessionId}/reject")
    @Operation(summary = "Reject the AI guess and continue narrowing down or trigger learning")
    public ResponseEntity<GameStateResponse> rejectGuess(
            @PathVariable String sessionId,
            @RequestBody(required = false) RejectGuessRequest request) {
        return ResponseEntity.ok(gameService.rejectGuess(sessionId, request));
    }

    @PostMapping("/{sessionId}/learn")
    @Operation(summary = "Submit the actual candidate or propose a new candidate after an incorrect guess")
    public ResponseEntity<Map<String, Object>> submitLearning(
            @PathVariable String sessionId,
            @Valid @RequestBody LearnFeedbackRequest request) {
        return ResponseEntity.ok(gameService.submitLearningFeedback(sessionId, request));
    }
}
