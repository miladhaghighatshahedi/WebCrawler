package com.mhs.WebCrawler.crawler.product;

import com.mhs.WebCrawler.crawler.helper.ProductData;
import com.mhs.WebCrawler.crawler.exception.EntityNotFoundException;
import com.mhs.WebCrawler.crawler.exception.DuplicateEntityAlreadyExistsException;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service("productService")
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public ProductServiceImpl(ProductRepository productRepository, ApplicationEventPublisher applicationEventPublisher) {
        this.productRepository = productRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public Product findProductByUrl(String url) {
        return productRepository.findProductByUrl(url).orElseThrow(()-> new EntityNotFoundException("entity with the given url: "+url+" does not exists!"));
    }

    @Override
    public Product save(ProductData productData) {
        boolean exists = existsProductByUrl(productData.getUrl());
        if(exists){
            throw new DuplicateEntityAlreadyExistsException("product with the url "+productData.getUrl()+" already exists");
        }
        Product product = new Product();
        product.setUrl(productData.getUrl());
        product.setTitle(productData.getName());
        product.setCurrentPrice(productData.getCurrentPrice());
        product.setOldPrice(productData.getOldPrice());
        product.setAvailability(productData.isAvailability());
        product.setLast_checked_at(LocalDateTime.now());
        return productRepository.save(product);
    }

    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public Product update(Product product) {
        return productRepository.save(product);
    }

    @Override
    public double getCurrentPrice(String url) {
        return productRepository.getCurrentPrice(url);
    }

    @Override
    @Transactional
    public void updateProductIfNeeded(String url, ProductData productData) {
        Product productByUrl = findProductByUrl(url);

        double  storedPrice = productByUrl.getCurrentPrice();
        boolean storedAvailability = productByUrl.isAvailability();

        if(storedPrice != productData.getCurrentPrice() || storedAvailability != productData.isAvailability()){

            productByUrl.setOldPrice(storedPrice);
            productByUrl.setCurrentPrice(productData.getCurrentPrice());
            productByUrl.setAvailability(productData.isAvailability());
            update(productByUrl);

         //   applicationEventPublisher.publishEvent(new PriceAndAvailabilityChangeEvent(this,url,storedPrice,productData.getCurrentPrice(),productData.isAvailability()));
        }
    }

    @Override
    public boolean existsProductByUrl(String url) {
        return productRepository.existsProductByUrl(url);
    }
}
