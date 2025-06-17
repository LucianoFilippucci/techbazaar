package it.lucianofilippucci.techbazaar.services;


import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import it.lucianofilippucci.techbazaar.entities.CategoryEntity;
import it.lucianofilippucci.techbazaar.entities.ProductEntity;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductRequest;
import it.lucianofilippucci.techbazaar.helpers.GenerateUUID;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import it.lucianofilippucci.techbazaar.helpers.UnifiedAccessObject;
import it.lucianofilippucci.techbazaar.helpers.elasticsearch.ProductDocument;
import it.lucianofilippucci.techbazaar.helpers.elasticsearch.ProductMapper;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ProductNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UnauthorizedAccess;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UserNotExistsException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UsernameNotFoundException;
import it.lucianofilippucci.techbazaar.repositories.ProductCategoryRepository;
import it.lucianofilippucci.techbazaar.repositories.ProductRepository;
import it.lucianofilippucci.techbazaar.repositories.ProductSubCategoryRepository;
import it.lucianofilippucci.techbazaar.repositories.elasticsearch.ProductSearchRepository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.Queries;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilterBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductSubCategoryRepository productSubCategoryRepository;
    private final UnifiedAccessObject unifiedAccessObject;
    private final ProductSearchRepository productSearchRepository;
    private final ElasticsearchTemplate elasticsearchTemplate;

    public ProductService(ProductRepository productRepository, ProductCategoryRepository productCategoryRepository, ProductSubCategoryRepository productSubCategoryRepository, UnifiedAccessObject unifiedAccessObject, ProductSearchRepository productSearchRepository, ElasticsearchTemplate elasticsearchTemplate) {
        this.productRepository = productRepository;
        this.productCategoryRepository = productCategoryRepository;
        this.productSubCategoryRepository = productSubCategoryRepository;
        this.unifiedAccessObject = unifiedAccessObject;
        this.productSearchRepository = productSearchRepository;
        this.elasticsearchTemplate = elasticsearchTemplate;
    }

    @Transactional
    public List<CategoryEntity> getAllCategories() {
        return productCategoryRepository.findAll();
    }

    @Transactional
    public boolean createProduct(ProductRequest productRequest, String storeId) throws UsernameNotFoundException {
        List<ProductEntity> products = new ArrayList<>();
        UserEntity store;

        try {
            store = this.unifiedAccessObject.getUser(storeId);
        } catch (UserNotExistsException e) {
            System.out.println("User not exists");
            return false;
        }
        ProductEntity product = new ProductEntity();
        product.setStore(store);
        product.setCreatedAt(LocalDate.now());
        product.setUpdatedAt(LocalDate.now());
        product.setDescription(productRequest.getProductDescription());
        product.setName(productRequest.getProductName());
        Optional<CategoryEntity> category = this.productCategoryRepository.findById(productRequest.getCategory());
        // Optional<SubCategoryEntity> subCategory = this.productSubCategoryRepository.findById(productRequest.getSubCategory());

        if(category.isEmpty()) {
            System.out.println("Category not found");
            return false;
        }
        product.setCategory(category.get());


        for(ProductSpecs productSpec : productRequest.getProductVariants()) {
            productSpec.setModelId(GenerateUUID.generateUUID());
        }

        product.setTechnicalDetails(productRequest.getProductVariants());
        this.productRepository.save(product);
        this.productSearchRepository.save(ProductMapper.toDocument(product));

        return true;
    }

    @Transactional
    public ProductRequest getProduct(Long productId) throws ProductNotFoundException {
        Optional<ProductEntity> product = productRepository.findById(productId);
        if(product.isEmpty()) throw new ProductNotFoundException("Product not found");
        ProductRequest productRequest = new ProductRequest();
        productRequest.setProductDescription(product.get().getDescription());
        productRequest.setProductName(product.get().getName());
        productRequest.setCategory(product.get().getCategory().getId());
        productRequest.setCreatedAt(product.get().getCreatedAt());
        productRequest.setUpdatedAt(product.get().getUpdatedAt());
        productRequest.setProductId(product.get().getId());
        productRequest.setProductId(product.get().getId());
        //productRequest.setSubCategory(product.get().getSubCategory().getId());
        productRequest.setProductVariants(product.get().getTechnicalDetails());
        return productRequest;
    }


    @Transactional
    public void deleteProduct(Long productId, String requesterStoreId) throws ProductNotFoundException, UnauthorizedAccess {
        Optional<ProductEntity> tmp = productRepository.findById(productId);
        if(tmp.isEmpty()) throw new ProductNotFoundException("Product not found");
        ProductEntity product = tmp.get();
        if(!product.getStore().getUsername().equals(requesterStoreId)) throw new UnauthorizedAccess("User not exists");
        productRepository.delete(product);
    }

    @Transactional
    public void updateProduct(ProductRequest productRequest, String storeId) throws ProductNotFoundException, UnauthorizedAccess {
        Optional<ProductEntity> tmp = this.productRepository.findById(productRequest.getProductId());
        if(tmp.isEmpty()) throw new ProductNotFoundException("Product not found");
        ProductEntity product = tmp.get();
        if(!product.getStore().getUsername().equals(storeId)) throw new UnauthorizedAccess("Not Your product.");
        product.setDescription(productRequest.getProductDescription());
        product.setName(productRequest.getProductName());
        Optional<CategoryEntity> category = this.productCategoryRepository.findById(productRequest.getCategory());
        if(category.isEmpty()) throw new ProductNotFoundException("Category not found");
        product.setCategory(category.get());
        product.setUpdatedAt(LocalDate.now());
        product.setTechnicalDetails(productRequest.getProductVariants());
        this.productRepository.save(product);
        this.productSearchRepository.save(ProductMapper.toDocument(product));
    }


    @Transactional
    public List<ProductDocument> searchProduct(String searchQuery, Pageable page) throws IOException {

        Query matchQuery = MatchQuery.of(m -> m
                .field("name")
                .query(searchQuery)
                .operator(Operator.And)
                .fuzziness("AUTO"))._toQuery();

        NativeQuery query = NativeQuery.builder()
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build())
                .withQuery(matchQuery)
                .withPageable(page)
//                .withSort(Sort.by(Sort.Direction.DESC, "name.keyword"))
                .build();

        SearchHits<ProductDocument> hits = elasticsearchTemplate.search(query, ProductDocument.class);
        return hits.stream().map(SearchHit::getContent).toList();
    }


    @Transactional
    public ProductEntity getFullProduct(Long productId) throws ProductNotFoundException {
        Optional<ProductEntity> tmp = this.productRepository.findById(productId);
        if(tmp.isEmpty()) throw new ProductNotFoundException("Product not found");
        return tmp.get();
    }




}
