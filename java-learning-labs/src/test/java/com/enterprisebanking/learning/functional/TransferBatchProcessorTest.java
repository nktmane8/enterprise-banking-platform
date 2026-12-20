package com.enterprisebanking.learning.functional;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferBatchProcessorTest {

    @Test
    void evaluatesCommandsInEncounterOrderAndReturnsImmutableResults() {
        List<TransferCommand> commands = List.of(
                command("TX-1", "10.00"),
                command("TX-2", "150.00"),
                command("TX-3", "20.00"));
        Predicate<TransferCommand> underLimit =
                item -> item.amount().compareTo(new BigDecimal("100.00")) <= 0;

        List<TransferDecision> decisions = TransferBatchProcessor.evaluate(
                commands,
                underLimit,
                item -> TransferDecision.approved(item.reference()));

        assertEquals(List.of(
                TransferDecision.approved("TX-1"),
                TransferDecision.rejected("TX-2", "POLICY_REJECTED"),
                TransferDecision.approved("TX-3")), decisions);
        assertThrows(UnsupportedOperationException.class,
                () -> decisions.add(TransferDecision.approved("TX-4")));
    }

    @Test
    void composesPredicatesToExpressMultiplePolicyConditions() {
        Predicate<TransferCommand> underLimit =
                item -> item.amount().compareTo(new BigDecimal("100.00")) <= 0;
        Predicate<TransferCommand> referenceStartsWithTx =
                item -> item.reference().startsWith("TX-");
        Predicate<TransferCommand> policy = underLimit.and(referenceStartsWithTx);

        List<TransferDecision> decisions = TransferBatchProcessor.evaluate(
                List.of(command("TX-10", "25.00"), command("MANUAL-11", "25.00")),
                policy,
                item -> TransferDecision.approved(item.reference()));

        assertEquals(TransferDecision.Outcome.APPROVED, decisions.get(0).outcome());
        assertEquals(TransferDecision.Outcome.REJECTED, decisions.get(1).outcome());
    }

    @Test
    void rejectsNullArgumentsAndNullElementsAtTheBoundary() {
        assertThrows(NullPointerException.class,
                () -> TransferBatchProcessor.evaluate(null, item -> true,
                        item -> TransferDecision.approved(item.reference())));
        assertThrows(NullPointerException.class,
                () -> TransferBatchProcessor.evaluate(List.of(command("TX-1", "1.00")),
                        null, item -> TransferDecision.approved(item.reference())));
        assertThrows(NullPointerException.class,
                () -> TransferBatchProcessor.evaluate(List.of(command("TX-1", "1.00")),
                        item -> true, null));
        assertThrows(NullPointerException.class,
                () -> TransferBatchProcessor.evaluate(
                        java.util.Arrays.asList(command("TX-1", "1.00"), null),
                        item -> true,
                        item -> TransferDecision.approved(item.reference())));
    }

    @Test
    void rejectsMapperResultsThatViolateTheCommandContract() {
        assertThrows(IllegalArgumentException.class,
                () -> TransferBatchProcessor.evaluate(
                        List.of(command("TX-1", "10.00")),
                        item -> true,
                        item -> TransferDecision.approved("DIFFERENT-REFERENCE")));
        assertThrows(IllegalArgumentException.class,
                () -> TransferBatchProcessor.evaluate(
                        List.of(command("TX-1", "10.00")),
                        item -> true,
                        item -> TransferDecision.rejected(item.reference(), "DECLINED")));
    }

    @Test
    void propagatesPredicateAndMapperFailuresWithoutReturningPartialResults() {
        assertThrows(IllegalStateException.class,
                () -> TransferBatchProcessor.evaluate(
                        List.of(command("TX-1", "10.00")),
                        item -> {
                            throw new IllegalStateException("policy unavailable");
                        },
                        item -> TransferDecision.approved(item.reference())));
        assertThrows(IllegalStateException.class,
                () -> TransferBatchProcessor.evaluate(
                        List.of(command("TX-1", "10.00")),
                        item -> true,
                        item -> {
                            throw new IllegalStateException("mapper failed");
                        }));
    }

    @Test
    void validatesCommandAndDecisionInvariants() {
        assertThrows(IllegalArgumentException.class, () -> command(" ", "1.00"));
        assertThrows(IllegalArgumentException.class, () -> command("TX-1", "0.00"));
        assertThrows(IllegalArgumentException.class,
                () -> new TransferDecision("TX-1", TransferDecision.Outcome.REJECTED, ""));
        assertThrows(IllegalArgumentException.class,
                () -> new TransferDecision("TX-1", TransferDecision.Outcome.APPROVED, "NOT_EMPTY"));
    }

    private static TransferCommand command(String reference, String amount) {
        return new TransferCommand(reference, new BigDecimal(amount));
    }
}
