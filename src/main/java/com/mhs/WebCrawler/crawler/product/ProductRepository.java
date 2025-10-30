package com.mhs.WebCrawler.crawler.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository("productRepository")
public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findProductByUrl(String url);

    @Query("SELECT p.currentPrice FROM Product p WHERE p.url= ?1")
    double getCurrentPrice(String url);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END FROM Product p WHERE p.url = ?1")
    boolean existsProductByUrl(String url);

}
