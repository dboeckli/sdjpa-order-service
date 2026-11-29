package ch.dboeckli.guru.jpa.orderservice.bootstrap;

import ch.dboeckli.guru.jpa.orderservice.domain.Category;
import ch.dboeckli.guru.jpa.orderservice.domain.OrderHeader;
import ch.dboeckli.guru.jpa.orderservice.domain.OrderLine;
import ch.dboeckli.guru.jpa.orderservice.domain.Product;
import ch.dboeckli.guru.jpa.orderservice.repository.CustomerRepository;
import ch.dboeckli.guru.jpa.orderservice.repository.OrderHeaderRepository;
import ch.dboeckli.guru.jpa.orderservice.repository.ProductRepository;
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
class TestDataLoaderLazyLoadingTest {

    @Mock
    private OrderHeaderRepository orderHeaderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BootstrapOrderService bootstrapOrderService;

    @InjectMocks
    private TestDataLoader testDataLoader;

    @Test
    void demonstrateLazyLoadingIteratesCategories() {
        when(orderHeaderRepository.findById(1L)).thenReturn(Optional.of(orderHeaderWith(categoryProduct())));

        assertDoesNotThrow(() -> testDataLoader.demonstrateLazyLoading(1L));
    }

    @Test
    void demonstrateLazyLoadingHandlesLazyInitializationException() {
        Product product = mock(Product.class);
        when(product.getCategories()).thenThrow(new LazyInitializationException("lazy"));
        when(orderHeaderRepository.findById(1L)).thenReturn(Optional.of(orderHeaderWith(product)));

        assertDoesNotThrow(() -> testDataLoader.demonstrateLazyLoading(1L));
    }

    @Test
    void demonstrateLazyLoadingThrowsForUnknownOrder() {
        when(orderHeaderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> testDataLoader.demonstrateLazyLoading(1L));
    }

    private Product categoryProduct() {
        Category category = new Category();
        category.setDescription("Category");

        Product product = new Product();
        product.setDescription("Product");
        product.setCategories(Set.of(category));
        return product;
    }

    private OrderHeader orderHeaderWith(Product product) {
        OrderLine orderLine = new OrderLine();
        orderLine.setProduct(product);

        OrderHeader orderHeader = new OrderHeader();
        orderHeader.addOrderLine(orderLine);
        return orderHeader;
    }

}
