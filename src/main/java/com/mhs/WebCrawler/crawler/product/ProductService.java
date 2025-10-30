package com.mhs.WebCrawler.crawler.product;

import com.mhs.WebCrawler.crawler.helper.ProductData;

import java.util.List;

public interface ProductService {

    List<Product> findAll();
    Product findProductByUrl(String url);

    Product save(ProductData productData);
    Product update(Product product);
    double getCurrentPrice(String url);

    void updateProductIfNeeded(String url, ProductData productData);

    boolean existsProductByUrl(String url);

}
