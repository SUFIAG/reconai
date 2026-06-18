package com.reconiq.matching.strategy;

import com.reconiq.matching.model.TransactionLike;
import com.reconiq.domain.valueobject.MatchingConfiguration;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for matching transactions based on amount
 * Supports both exact matching and tolerance-based matching
 */
@Component
public class AmountMatchingStrategy implements MatchingStrategy {

    @Override
    public StrategyResult evaluate(TransactionLike source, TransactionLike target, MatchingConfiguration config) {
        BigDecimal sourceAmount = source.getAmount().abs();
        BigDecimal targetAmount = target.getAmount().abs();

        // Calculate difference
        BigDecimal difference = sourceAmount.subtract(targetAmount).abs();

        // Check if exact match
        if (difference.compareTo(BigDecimal.ZERO) == 0) {
            return StrategyResult.match(1.0, "Exact amount match",
                new AmountDetails(sourceAmount, targetAmount, difference, 0.0));
        }

        // Check absolute tolerance
        if (config.getAmountTolerance() != null &&
            config.getAmountTolerance().compareTo(BigDecimal.ZERO) > 0) {

            if (difference.compareTo(config.getAmountTolerance()) <= 0) {
                double score = calculateToleranceScore(difference, config.getAmountTolerance());
                return StrategyResult.match(score,
                    String.format("Within absolute tolerance of %s", config.getAmountTolerance()),
                    new AmountDetails(sourceAmount, targetAmount, difference,
                        difference.divide(sourceAmount, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).doubleValue()));
            }
        }

        // Check percentage tolerance
        if (config.getAmountTolerancePercentage() != null &&
            config.getAmountTolerancePercentage() > 0) {

            BigDecimal threshold = sourceAmount
                .multiply(BigDecimal.valueOf(config.getAmountTolerancePercentage()))
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

            if (difference.compareTo(threshold) <= 0) {
                double percentageDiff = difference.divide(sourceAmount, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue();
                double score = 1.0 - (percentageDiff / config.getAmountTolerancePercentage());

                return StrategyResult.match(Math.max(score, 0.5),
                    String.format("Within %.2f%% tolerance", config.getAmountTolerancePercentage()),
                    new AmountDetails(sourceAmount, targetAmount, difference, percentageDiff));
            }
        }

        // No match
        double percentageDiff = difference.divide(sourceAmount, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100)).doubleValue();
        return StrategyResult.noMatch(
            String.format("Amount difference %.2f%% exceeds tolerance", percentageDiff),
            new AmountDetails(sourceAmount, targetAmount, difference, percentageDiff));
    }

    private double calculateToleranceScore(BigDecimal difference, BigDecimal tolerance) {
        BigDecimal ratio = difference.divide(tolerance, 4, RoundingMode.HALF_UP);
        return Math.max(1.0 - ratio.doubleValue(), 0.5);
    }

    @Override
    public String getStrategyName() {
        return "AMOUNT_MATCHING";
    }

    record AmountDetails(
        BigDecimal sourceAmount,
        BigDecimal targetAmount,
        BigDecimal difference,
        Double percentageDifference
    ) {}
}



