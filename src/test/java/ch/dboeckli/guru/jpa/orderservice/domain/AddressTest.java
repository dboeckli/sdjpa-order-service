package ch.dboeckli.guru.jpa.orderservice.domain;

import org.hibernate.proxy.HibernateProxy;
import org.hibernate.proxy.LazyInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class AddressTest {

    private Address address1;

    private Address address2;

    private Address address3;

    @BeforeEach
    void setUp() {
        address1 = new Address();
        address1.setStreet("123 Main St");
        address1.setCity("Springfield");
        address1.setState("IL");
        address1.setZipCode("62701");

        address2 = new Address();
        address2.setStreet("123 Main St");
        address2.setCity("Springfield");
        address2.setState("IL");
        address2.setZipCode("62701");

        address3 = new Address();
        address3.setStreet("456 Elm St");
        address3.setCity("Springfield");
        address3.setState("IL");
        address3.setZipCode("62701");
    }

    @Test
    void testEquals() {
        assertAll(() -> assertEquals(address1, address2, "Equal addresses should be equal"),
                () -> assertNotEquals(address1, address3, "Different addresses should not be equal"),
                () -> assertNotEquals(null, address1, "Address should not be equal to null"),
                () -> assertEquals(address1, address1, "Address should be equal to itself"),
                () -> assertAll("Symmetry test", () -> assertEquals(address1, address2),
                        () -> assertEquals(address2, address1)),
                () -> assertNotEquals(new Object(), address1,
                        "Address should not be equal to object of different type"));
    }

    @Test
    void equalsWithNullReturnsFalse() {
        assertFalse(address1.equals(null));
    }

    @Test
    void equalsWithDifferentTypeReturnsFalse() {
        assertFalse(address1.equals(new Object()));
    }

    @Test
    void equalsWithNullFieldsReturnsFalse() {
        Address complete = address("123 Main St", "Springfield", "IL", "62701");

        assertAll(() -> assertFalse(address(null, "Springfield", "IL", "62701").equals(complete)),
                () -> assertFalse(address("123 Main St", null, "IL", "62701").equals(complete)),
                () -> assertFalse(address("123 Main St", "Springfield", null, "62701").equals(complete)),
                () -> assertFalse(address("123 Main St", "Springfield", "IL", null).equals(complete)));
    }

    @Test
    void equalsWithDifferentFieldsReturnsFalse() {
        Address complete = address("123 Main St", "Springfield", "IL", "62701");

        assertAll(() -> assertFalse(complete.equals(address("456 Elm St", "Springfield", "IL", "62701"))),
                () -> assertFalse(complete.equals(address("123 Main St", "Other", "IL", "62701"))),
                () -> assertFalse(complete.equals(address("123 Main St", "Springfield", "XX", "62701"))),
                () -> assertFalse(complete.equals(address("123 Main St", "Springfield", "IL", "00000"))));
    }

    @Test
    void equalsHandlesHibernateProxies() {
        LazyInitializer lazyInitializer = mock(LazyInitializer.class);
        doReturn(Address.class).when(lazyInitializer).getPersistentClass();
        Address proxy = new AddressProxy(lazyInitializer);
        proxy.setStreet(address1.getStreet());
        proxy.setCity(address1.getCity());
        proxy.setState(address1.getState());
        proxy.setZipCode(address1.getZipCode());

        assertAll(() -> assertEquals(address1, proxy), () -> assertEquals(proxy, address1),
                () -> assertTrue(proxy.equals(proxy)));
    }

    @Test
    void testHashCode() {
        int initialHashCode = address1.hashCode();
        assertAll(
                () -> assertEquals(address1.hashCode(), address2.hashCode(),
                        "Equal addresses should have the same hash code"),
                () -> assertNotEquals(address1.hashCode(), address3.hashCode(),
                        "Different addresses should have different hash codes"),
                () -> assertEquals(initialHashCode, address1.hashCode(), "Hash code should be consistent"),
                () -> assertEquals(initialHashCode, address1.hashCode(),
                        "Hash code should be consistent on multiple calls"));
    }

    private Address address(String address, String city, String state, String zipCode) {
        Address result = new Address();
        result.setStreet(address);
        result.setCity(city);
        result.setState(state);
        result.setZipCode(zipCode);
        return result;
    }

    private static final class AddressProxy extends Address implements HibernateProxy {

        private final LazyInitializer lazyInitializer;

        private AddressProxy(LazyInitializer lazyInitializer) {
            this.lazyInitializer = lazyInitializer;
        }

        @Override
        public LazyInitializer getHibernateLazyInitializer() {
            return lazyInitializer;
        }

        @Override
        public Object writeReplace() {
            return this;
        }

    }

}
