package com.mhs.WebCrawler.ai.domain;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController("DomainController")
public class DomainController {

    private final DomainService domainService;

    public DomainController(DomainService domainService) {
        this.domainService = domainService;
    }

    @GetMapping("/domain/save")
    public void saveDomain(
                           @RequestParam(name = "classLabel") String classLabel,
                           @RequestParam(name = "url") String url){
        AIDomain AIDomain = new AIDomain();
        AIDomain.setClassLabel(classLabel);
        AIDomain.setUrl(url);
        domainService.saveDomain(AIDomain);
    }

    @PostMapping(value = "/domain/save/productPage")
    public ResponseEntity<?> saveProductPage(@RequestBody AIDomain AIDomain){
        AIDomain.setClassLabel("product_page");
        AIDomain.setUrl( URLDecoder.decode(AIDomain.getUrl(), StandardCharsets.UTF_8));
        domainService.saveDomain(AIDomain);
        return new ResponseEntity<>("",HttpStatus.CREATED);
    }

    @PostMapping(value = "/domain/save/nonProductPage")
    public ResponseEntity<?> saveNonProductPage(@RequestBody AIDomain AIDomain){
        AIDomain.setClassLabel("non_product_page");
        AIDomain.setUrl( URLDecoder.decode(AIDomain.getUrl(), StandardCharsets.UTF_8));
        domainService.saveDomain(AIDomain);
        return new ResponseEntity<>("",HttpStatus.CREATED);
    }

    @PostMapping(value = "/domain/save/categoryPage")
    public ResponseEntity<?> saveCategoryPage(@RequestBody AIDomain AIDomain){
        AIDomain.setClassLabel("category_page");
        AIDomain.setUrl( URLDecoder.decode(AIDomain.getUrl(), StandardCharsets.UTF_8));
        domainService.saveDomain(AIDomain);
        return new ResponseEntity<>("",HttpStatus.CREATED);
    }

    @GetMapping(value = "/domain/update")
    public ResponseEntity<AIDomain> updateDomain(@RequestParam("id") long id, @RequestParam("url") String url){
        AIDomain AIDomain = domainService.findById(id);
        AIDomain.setUrl(url);
        domainService.updateDomain(AIDomain);
        return new ResponseEntity<>(AIDomain,HttpStatus.OK);
    }


    @GetMapping("/domain/findByLabel")
    public ResponseEntity<List<AIDomain>> findAllDomains(@RequestParam("classLabel") String classLabel){
        List<AIDomain> allByClassLabel = domainService.findAllByClassLabel(classLabel);
        return new ResponseEntity<>(allByClassLabel, HttpStatus.FOUND);
    }

    @GetMapping("/domain/count")
    public ResponseEntity<Long> count(@RequestParam(name = "classLabel") String classLabel) {
        long count = domainService.countByClassLabel(classLabel);
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}
