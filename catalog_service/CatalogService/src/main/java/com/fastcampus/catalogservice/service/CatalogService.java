package com.fastcampus.catalogservice.service;

import blackfriday.protobuf.EdaMessage;
import com.fastcampus.catalogservice.cassandra.entity.Product;
import com.fastcampus.catalogservice.cassandra.repository.ProductRepository;
import com.fastcampus.catalogservice.dto.ProductTagsDto;
import com.fastcampus.catalogservice.dto.RegisterProductDto;
import com.fastcampus.catalogservice.feign.SearchClient;
import com.fastcampus.catalogservice.mysql.entity.SellerProduct;
import com.fastcampus.catalogservice.mysql.repository.SellerProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;
    private final SellerProductRepository sellerProductRepository;

    @Autowired
    SearchClient searchClient;

    @Autowired
    private KafkaTemplate<String, byte[]> kafkaTemplate;

    @Transactional
    public Product registerProduct(RegisterProductDto dto) {
        var sellerProduct = new SellerProduct(dto.sellerId);
        sellerProductRepository.save(sellerProduct);

        Product product = new Product(
                sellerProduct.id,
                dto.sellerId,
                dto.name,
                dto.description,
                dto.price,
                dto.stockCount,
                dto.tags
        );

//        var dto2 = new ProductTagsDto();
//        dto2.productId = product.id;
//        dto2.tags = dto.tags;
//
//        searchClient.addTagCache(dto2);

        var message = EdaMessage.ProductTags.newBuilder()
                .setProductId(product.id)
                .addAllTags(dto.tags)
                .build();

        kafkaTemplate.send("product_tags_added", message.toByteArray());

        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long productId) {
        var product = productRepository.findById(productId);

        if(product.isPresent()) {
//            var dto2 = new ProductTagsDto();
//            dto2.productId = product.get().id;
//            dto2.tags = product.get().tags;
//
//            searchClient.removeTagCache(dto2);

            var message = EdaMessage.ProductTags.newBuilder()
                    .setProductId(product.get().id)
                    .addAllTags(product.get().tags)
                    .build();
            kafkaTemplate.send("product_tags_removed", message.toByteArray());
        }

        sellerProductRepository.deleteById(productId);
        productRepository.deleteById(productId);
    }

    public List<Product> getProductBySellerId(Long sellerId) {
        var sellerProducts = sellerProductRepository.findBySellerId(sellerId);

        var products = new ArrayList<Product>();

        for(var item: sellerProducts) {
            var product = productRepository.findById(item.id);
            product.ifPresent(products::add);
        }
        return products;
    }

    public Product getProductById(Long productId) {
        return productRepository.findById(productId).orElse(null);
    }

    public Product decreaseStockCount(Long productId, Long decreaseStockCount) {
        var product = productRepository.findById(productId).orElseThrow();
        product.stockCount = product.stockCount - decreaseStockCount;
        return productRepository.save(product);
    }
}
