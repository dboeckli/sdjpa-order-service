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

class BaseEntityTest {

    private TestEntity entity;

    @BeforeEach
    void setUp() {
        entity = new TestEntity();
        entity.setId(1L);
    }

    @Test
    void equalsWithSameInstanceReturnsTrue() {
        assertTrue(entity.equals(entity));
    }

    @Test
    void equalsWithNullReturnsFalse() {
        assertFalse(entity.equals(null));
    }

    @Test
    void equalsWithDifferentTypeReturnsFalse() {
        assertFalse(entity.equals("not-an-entity"));
    }

    @Test
    void equalsComparesId() {
        TestEntity sameId = new TestEntity();
        sameId.setId(1L);
        TestEntity otherId = new TestEntity();
        otherId.setId(2L);

        assertAll(() -> assertEquals(entity, sameId), () -> assertNotEquals(entity, otherId),
                () -> assertNotEquals(sameId, otherId));
    }

    @Test
    void equalsWithNullIdReturnsFalse() {
        TestEntity first = new TestEntity();
        TestEntity second = new TestEntity();

        assertFalse(first.equals(second));
    }

    @Test
    void equalsHandlesHibernateProxies() {
        TestEntity proxy = proxy(1L);

        assertAll(() -> assertEquals(entity, proxy), () -> assertEquals(proxy, entity));
    }

    @Test
    void hashCodeUsesImplementationClass() {
        assertEquals(TestEntity.class.hashCode(), entity.hashCode());
    }

    @Test
    void hashCodeUsesPersistentClassForProxy() {
        assertEquals(TestEntity.class.hashCode(), proxy(1L).hashCode());
    }

    private TestEntity proxy(Long id) {
        LazyInitializer lazyInitializer = mock(LazyInitializer.class);
        doReturn(TestEntity.class).when(lazyInitializer).getPersistentClass();
        TestEntity proxy = new TestEntityProxy(lazyInitializer);
        proxy.setId(id);
        return proxy;
    }

    private static class TestEntity extends BaseEntity {

    }

    private static final class TestEntityProxy extends TestEntity implements HibernateProxy {

        private final LazyInitializer lazyInitializer;

        private TestEntityProxy(LazyInitializer lazyInitializer) {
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
