package com.enterprisebanking.learning.optional;

import com.enterprisebanking.learning.core.CustomerReference;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerReferenceLookupTest {

    private final List<CustomerReference> references = List.of(
            new CustomerReference("CORE", "CUST-1001"),
            new CustomerReference("CARDS", "CUST-1001"),
            new CustomerReference("CORE", "CUST-1002"));

    @Test
    void returnsMatchingReference() {
        Optional<CustomerReference> result =
                CustomerReferenceLookup.find(references, " core ", "CUST-1001");

        assertTrue(result.isPresent());
        assertEquals(new CustomerReference("CORE", "CUST-1001"), result.orElseThrow());
    }

    @Test
    void returnsEmptyWhenReferenceDoesNotExist() {
        assertTrue(CustomerReferenceLookup.find(references, "CORE", "CUST-9999").isEmpty());
    }

    @Test
    void returnsEmptyForNullOrBlankSearchParts() {
        assertEquals(Optional.empty(), CustomerReferenceLookup.find(references, null, "CUST-1001"));
        assertEquals(Optional.empty(), CustomerReferenceLookup.find(references, "CORE", null));
        assertFalse(CustomerReferenceLookup.find(references, "  ", "CUST-1001").isPresent());
        assertFalse(CustomerReferenceLookup.find(references, "CORE", "  ").isPresent());
    }

    @Test
    void rejectsNullCollection() {
        assertThrows(NullPointerException.class,
                () -> CustomerReferenceLookup.find(null, "CORE", "CUST-1001"));
    }

    @Test
    void optionalCanBeMappedAndFilteredWithoutNullChecks() {
        Optional<String> maskedReference = CustomerReferenceLookup
                .find(references, "CORE", "CUST-1001")
                .map(CustomerReference::value)
                .filter(value -> value.endsWith("1001"));

        assertEquals(Optional.of("CUST-1001"), maskedReference);
    }
}
