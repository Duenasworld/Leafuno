package com.duenasworld.leafuno.domain.model;

/**
 * Contains the outcome and reason code of a light or temperature assessment.
 * The reason is language-neutral; the presentation layer resolves it to text.
 *
 * @param suitability the outcome category of the assessment
 * @param reason the code allowing to explain the outcome
 * @author Patricia Lüthi
 */
public record AssessmentResult(Suitability suitability, AssessmentReason reason) {
}
