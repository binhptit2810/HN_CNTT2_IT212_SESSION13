package com.smarte_shop.service.impl;

import com.smarte_shop.dto.ProductDTO;
import com.smarte_shop.entity.Product;
import com.smarte_shop.exception.ResourceNotFoundException;
import com.smarte_shop.repository.ProductRepository;
import com.smarte_shop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lớp triển khai các nghiệp vụ của {@link ProductService}.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public ProductDTO.Response createProduct(ProductDTO.Create createDTO) {
        Product product = Product.builder()
                .name(createDTO.name())
                .description(createDTO.description())
                .price(createDTO.price())
                .stock(createDTO.stock())
                .category(createDTO.category())
                .status("ACTIVE")
                .build();

        Product savedProduct = productRepository.save(product);
        return mapToResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductDTO.Response updateProduct(Long id, ProductDTO.Update updateDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + id));

        product.setName(updateDTO.name());
        product.setDescription(updateDTO.description());
        product.setPrice(updateDTO.price());
        product.setStock(updateDTO.stock());
        product.setCategory(updateDTO.category());
        product.setStatus(updateDTO.status());

        Product updatedProduct = productRepository.save(product);
        return mapToResponse(updatedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO.Response getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + id));
        return mapToResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO.Response> getProductsByCategory(String category, Pageable pageable) {
        Page<Product> productPage = productRepository.findByCategoryAndStatus(category, "ACTIVE", pageable);
        return productPage.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO.Response> searchProducts(String query, Pageable pageable) {
        Page<Product> productPage = productRepository.findByNameContainingIgnoreCaseAndStatus(query, "ACTIVE", pageable);
        return productPage.map(this::mapToResponse);
    }

    private ProductDTO.Response mapToResponse(Product product) {
        return new ProductDTO.Response(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategory(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
