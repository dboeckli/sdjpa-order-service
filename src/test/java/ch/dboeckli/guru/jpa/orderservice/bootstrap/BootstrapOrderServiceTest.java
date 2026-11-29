package ch.dboeckli.guru.jpa.orderservice.bootstrap;

import ch.dboeckli.guru.jpa.orderservice.domain.Category;
import ch.dboeckli.guru.jpa.orderservice.domain.OrderHeader;
import ch.dboeckli.guru.jpa.orderservice.domain.OrderLine;
import ch.dboeckli.guru.jpa.orderservice.domain.Product;
import ch.dboeckli.guru.jpa.orderservice.repository.OrderHeaderRepository;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootstrapOrderServiceTest {

    @Mock
    private OrderHeaderRepository orderHeaderRepository;

    @InjectMocks
    private BootstrapOrderService bootstrapOrderService;

    @Test
    void demonstrateLazyLoadingLoadsCategories() {
        OrderHeader orderHeader = orderHeaderWith(new Product());
        when(orderHeaderRepository.findById(1L)).thenReturn(Optional.of(orderHeader));

        assertDoesNotThrow(() -> bootstrapOrderService.demonstrateLazyLoading(1L));
    }

    @Test
    void demonstrateLazyLoadingHandlesLazyInitializationException() {
        Product product = mock(Product.class);
        when(product.getCategories()).thenThrow(new LazyInitializationException("lazy"));
        OrderHeader orderHeader = orderHeaderWith(product);
        when(orderHeaderRepository.findById(1L)).thenReturn(Optional.of(orderHeader));

        assertDoesNotThrow(() -> bootstrapOrderService.demonstrateLazyLoading(1L));
    }

    @Test
    void demonstrateLazyLoadingThrowsForUnknownOrder() {
        when(orderHeaderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> bootstrapOrderService.demonstrateLazyLoading(1L));
    }

    private OrderHeader orderHeaderWith(Product product) {
        Category category = new Category();
        category.setDescription("Category");
        product.setDescription("Product");
        product.setCategories(Set.of(category));

        OrderLine orderLine = new OrderLine();
        orderLine.setProduct(product);

        OrderHeader orderHeader = new OrderHeader();
        orderHeader.addOrderLine(orderLine);
        return orderHeader;
    }

}
