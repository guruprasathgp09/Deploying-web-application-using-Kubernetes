package com.oraculum.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "oraculum.engine")
public class PredictionProperties {
    private double strongGuessThreshold = 0.88;
    private double considerGuessThreshold = 0.68;
    private int minQuestionsBeforeGuess = 5;
    private int considerGuessMinQuestions = 7;
    private int maxQuestionsPerSession = 20;
    private double laplaceSmoothing = 0.025;
    private double priorAlpha = 10.0;
    private int sessionTtlMinutes = 120;
}
