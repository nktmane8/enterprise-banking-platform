package com.enterprisebanking.learning.optional;

import com.enterprisebanking.learning.core.CustomerReference;

import java.util.Collection;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Demonstrates Optional as a return type for a lookup that may not find a
 * synthetic customer reference. Optional is not used as a field or parameter.
 */
public final class CustomerReferenceLookup {

    private CustomerReferenceLookup() {
    }

    /**
     * Finds a reference by issuer and value.
     *
     * @param references available synthetic references; must not be null
     * @param issuer issuer name; null or blank means no match
     * @param value reference value; null or blank means no match
     * @return the matching reference, or Optional.empty() when inputs are blank
     *         or no reference exists
     */
    public static Optional<CustomerReference> find(
            Collection<CustomerReference> references,
            String issuer,
            String value) {

        Objects.requireNonNull(references, "references must not be null");

        Optional<String> normalizedIssuer = normalize(issuer)
                .map(text -> text.toUpperCase(Locale.ROOT));
        Optional<String> normalizedValue = normalize(value);

        if (normalizedIssuer.isEmpty() || normalizedValue.isEmpty()) {
            return Optional.empty();
        }

        return references.stream()
                .filter(Objects::nonNull)
                .filter(reference -> reference.issuer().equals(normalizedIssuer.orElseThrow()))
                .filter(reference -> reference.value().equals(normalizedValue.orElseThrow()))
                .findFirst();
    }

    private static Optional<String> normalize(String text) {
        return Optional.ofNullable(text)
                .map(String::trim)
                .filter(value -> !value.isEmpty());
    }
}
