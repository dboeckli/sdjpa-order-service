package ch.dboeckli.guru.jpa.orderservice.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class OrderApprovalTest {

    @Test
    void equalsAndHashCodeUseIdentity() {
        OrderApproval first = new OrderApproval();
        first.setId(1L);
        first.setApprovedBy("alice");
        OrderApproval second = new OrderApproval();
        second.setId(1L);
        second.setApprovedBy("bob");
        OrderApproval other = new OrderApproval();
        other.setId(2L);

        assertAll(() -> assertEquals(first, second), () -> assertEquals(first.hashCode(), second.hashCode()),
                () -> assertNotEquals(first, other));
    }

}
