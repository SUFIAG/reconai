package com.reconiq.matching.strategy;

import com.reconiq.matching.model.TransactionLike;
import com.reconiq.domain.valueobject.MatchingConfiguration;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Strategy for matching transactions based on transaction date
 * Supports exact date matching and date tolerance
 */
@Component
public class DateMatchingStrategy implements MatchingStrategy {

    @Override
    public StrategyResult evaluate(TransactionLike source, TransactionLike target, MatchingConfiguration config) {
        LocalDate sourceDate = source.getTransactionDate();
        LocalDate targetDate = target.getTransactionDate();

        // Calculate day difference
        long daysDifference = Math.abs(ChronoUnit.DAYS.between(sourceDate, targetDate));

        // Check if exact match
        if (daysDifference == 0) {
            return StrategyResult.match(1.0, "Exact date match",
                new DateDetails(sourceDate, targetDate, daysDifference));
        }

        // Check tolerance
        Integer tolerance = config.getDateTolerance();
        if (tolerance != null && tolerance > 0) {
            if (daysDifference <= tolerance) {
                // Calculate score based on how close the dates are
                // Closer dates get higher scores
                double score = 1.0 - ((double) daysDifference / (tolerance + 1));
                score = Math.max(score, 0.5); // Minimum score of 0.5 for matches within tolerance

                return StrategyResult.match(score,
                    String.format("Within %d day tolerance (%d days difference)", tolerance, daysDifference),
                    new DateDetails(sourceDate, targetDate, daysDifference));
            }
        }

        // No match
        return StrategyResult.noMatch(
            String.format("Date difference of %d days exceeds tolerance of %d days",
                daysDifference, tolerance != null ? tolerance : 0),
            new DateDetails(sourceDate, targetDate, daysDifference));
    }

    @Override
    public String getStrategyName() {
        return "DATE_MATCHING";
    }

    record DateDetails(
        LocalDate sourceDate,
        LocalDate targetDate,
        Long daysDifference
    ) {}
}



