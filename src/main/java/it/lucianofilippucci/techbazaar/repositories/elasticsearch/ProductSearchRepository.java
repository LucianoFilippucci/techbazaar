package it.lucianofilippucci.techbazaar.repositories.elasticsearch;

import it.lucianofilippucci.techbazaar.helpers.elasticsearch.ProductDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductSearchRepository extends ElasticsearchRepository<ProductDocument, Long> {
    List<ProductDocument> findByNameContainingIgnoreCase(String productName);
    List<ProductDocument> findByCategory(String category);

}
