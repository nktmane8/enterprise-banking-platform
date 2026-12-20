package com.enterprisebanking.learning.optional;

import com.enterprisebanking.learning.core.CustomerReference;
import java.util.Collection;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/** Optional-returning lookup over synthetic customer references. */
public final class CustomerReferenceLookup {
    private CustomerReferenceLookup() {}

    public static Optional<CustomerReference> find(
            Collection<CustomerReference> references, String issuer, String value) {
        Objects.requireNonNull(references, "references must not be null");
        Optional<String> normalizedIssuer = normalize(issuer)
                .map(text -> text.toUpperCase(Locale.ROOT));
        Optional<String> normalizedValue = normalize(value);
        if (normalizedIssuer.isEmpty() || normalizedValue.isEmpty()) {
            return Optional.empty();
        }
        return references.stream()
                .filter(Objects::nonNull)
                .filter(ref -> ref.issuer().equals(normalizedIssuer.orElseThrow()))
                .filter(ref -> ref.value().equals(normalizedValue.orElseThrow()))
                .findFirst();
    }

    private static Optional<String> normalize(String text) {
        return Optional.ofNullable(text).map(String::trim).filter(value -> !value.isEmpty());
    }
}
