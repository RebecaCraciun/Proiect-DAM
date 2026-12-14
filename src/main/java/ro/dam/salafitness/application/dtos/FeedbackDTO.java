package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.time.LocalDateTime;

@JsonRootName("feedback")
public record FeedbackDTO(Long idFeedback, Integer rating, String comentariu, LocalDateTime dataFeedback) {
}
