package com.enterprisebanking.learning.functional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Evaluates synthetic transfer commands using caller-supplied functional policies.
 *
 * This is a deterministic, in-memory learning example. It does not authorize,
 * reserve, debit, persist or execute a real transfer.
 */
public final class TransferBatchProcessor {

    private static final String POLICY_REJECTED = "POLICY_REJECTED";

    private TransferBatchProcessor() {
    }

    /**
     * Evaluates every command in encounter order and returns an immutable result.
     *
     * @param commands commands to evaluate
     * @param eligibility predicate that decides whether the approved mapper is invoked
     * @param approvedMapper creates an approval decision for an eligible command
     * @return immutable decisions in the same order as the input
     */
    public static List<TransferDecision> evaluate(
            Collection<TransferCommand> commands,
            Predicate<? super TransferCommand> eligibility,
            Function<? super TransferCommand, ? extends TransferDecision> approvedMapper) {

        List<TransferCommand> snapshot = List.copyOf(
                Objects.requireNonNull(commands, "commands must not be null"));
        Objects.requireNonNull(eligibility, "eligibility must not be null");
        Objects.requireNonNull(approvedMapper, "approvedMapper must not be null");

        List<TransferDecision> decisions = new ArrayList<>(snapshot.size());
        for (TransferCommand command : snapshot) {
            if (eligibility.test(command)) {
                TransferDecision decision = Objects.requireNonNull(
                        approvedMapper.apply(command),
                        "approvedMapper must not return null");
                if (!command.reference().equals(decision.reference())) {
                    throw new IllegalArgumentException(
                            "decision reference must match command reference");
                }
                if (decision.outcome() != TransferDecision.Outcome.APPROVED) {
                    throw new IllegalArgumentException(
                            "approvedMapper must return an approved decision");
                }
                decisions.add(decision);
            } else {
                decisions.add(TransferDecision.rejected(command.reference(), POLICY_REJECTED));
            }
        }
        return List.copyOf(decisions);
    }
}
