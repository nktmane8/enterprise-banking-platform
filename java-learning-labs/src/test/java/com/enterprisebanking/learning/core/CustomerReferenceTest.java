package com.enterprisebanking.learning.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerReferenceTest {

    @Test
    void equalReferencesHaveEqualHashCodes() {
        CustomerReference first = new CustomerReference(" core-banking ", " CUST-1001 ");
        CustomerReference second = new CustomerReference("CORE-BANKING", "CUST-1001");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void issuerIsPartOfIdentity() {
        CustomerReference core = new CustomerReference("CORE", "CUST-1001");
        CustomerReference cards = new CustomerReference("CARDS", "CUST-1001");

        assertNotEquals(core, cards);
    }

    @Test
    void hashSetTreatsEqualReferencesAsOneLogicalKey() {
        Set<CustomerReference> references = new HashSet<>();
        references.add(new CustomerReference("CORE", "CUST-1001"));
        references.add(new CustomerReference(" core ", " CUST-1001 "));

        assertEquals(1, references.size());
    }

    @Test
    void equalityIsReflexiveSymmetricAndTransitive() {
        CustomerReference first = new CustomerReference("CORE", "CUST-1001");
        CustomerReference second = new CustomerReference("CORE", "CUST-1001");
        CustomerReference third = new CustomerReference("CORE", "CUST-1001");

        assertTrue(first.equals(first));
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertTrue(second.equals(third));
        assertTrue(first.equals(third));
        assertFalse(first.equals(null));
        assertFalse(first.equals("CUST-1001"));
    }

    @Test
    void rejectsNullAndBlankIdentityParts() {
        assertThrows(NullPointerException.class,
                () -> new CustomerReference(null, "CUST-1001"));
        assertThrows(NullPointerException.class,
                () -> new CustomerReference("CORE", null));
        assertThrows(IllegalArgumentException.class,
                () -> new CustomerReference("  ", "CUST-1001"));
        assertThrows(IllegalArgumentException.class,
                () -> new CustomerReference("CORE", "  "));
    }
}