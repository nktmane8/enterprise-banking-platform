package com.enterprisebanking.learning.optional;

import com.enterprisebanking.learning.core.CustomerReference;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class CustomerReferenceLookupTest {
    private final List<CustomerReference> references = List.of(
            new CustomerReference("CORE", "CUST-1001"),
            new CustomerReference("CARDS", "CUST-1001"),
            new CustomerReference("CORE", "CUST-1002"));

    @Test void returnsMatchingReference() {
        assertEquals(Optional.of(new CustomerReference("CORE", "CUST-1001")),
                CustomerReferenceLookup.find(references, " core ", "CUST-1001"));
    }

    @Test void returnsEmptyWhenNoMatchExists() {
        assertTrue(CustomerReferenceLookup.find(references, "CORE", "CUST-9999").isEmpty());
    }

    @Test void returnsEmptyForNullOrBlankSearchParts() {
        assertTrue(CustomerReferenceLookup.find(references, null, "CUST-1001").isEmpty());
        assertTrue(CustomerReferenceLookup.find(references, "CORE", null).isEmpty());
        assertTrue(CustomerReferenceLookup.find(references, "  ", "CUST-1001").isEmpty());
        assertTrue(CustomerReferenceLookup.find(references, "CORE", "  ").isEmpty());
    }

    @Test void rejectsNullCollection() {
        assertThrows(NullPointerException.class,
                () -> CustomerReferenceLookup.find(null, "CORE", "CUST-1001"));
    }

    @Test void supportsMapAndFilterComposition() {
        Optional<String> value = CustomerReferenceLookup.find(references, "CORE", "CUST-1001")
                .map(CustomerReference::value)
                .filter(text -> text.endsWith("1001"));
        assertEquals(Optional.of("CUST-1001"), value);
    }
}
