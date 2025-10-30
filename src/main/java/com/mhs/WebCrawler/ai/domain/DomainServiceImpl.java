package com.mhs.WebCrawler.ai.domain;



import com.mhs.WebCrawler.ai.exception.EntityNotFoundException;
import com.mhs.WebCrawler.ai.exception.EntityWithDuplicateUrlAlreadyExistsException;
import com.mhs.WebCrawler.ai.exception.EntityWithFeatureAlreadyExistsException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@Service("DomainService")
@Transactional
public class DomainServiceImpl implements DomainService{

    private final DomainRepository domainRepository;

    public DomainServiceImpl(DomainRepository domainRepository) {
        this.domainRepository = domainRepository;
    }


    public void saveDomain(AIDomain AIDomain){
        boolean exists = existByUrl(AIDomain.getUrl());
        if(exists){
            throw new EntityWithDuplicateUrlAlreadyExistsException("duplicate domain :" + AIDomain.getUrl() + " \n ");
        }
       domainRepository.save(AIDomain);
    }

    @Override
    public void updateDomain(AIDomain AIDomain) {
        AIDomain returnedAIDomain = findById(AIDomain.getId());
        if(returnedAIDomain.getAIProductFeature() != null)
        {
            throw new EntityWithFeatureAlreadyExistsException("ERROR: Entity with feature already exists: "+ returnedAIDomain.getUrl());
        }

            returnedAIDomain.setStatus(AIDomain.getStatus());
            returnedAIDomain.setAIProductFeature(AIDomain.getAIProductFeature());
            domainRepository.save(AIDomain);

    }

    @Override
    public AIDomain findById(long id) {
        return domainRepository.findById(id).orElseThrow((()-> new EntityNotFoundException("entity with the given id: "+ id +" does not exists!")));
    }

    public List<AIDomain> findAllByClassLabel(String classLabel){
       return domainRepository.findAllByClassLabel(classLabel);
    }

    @Override
    public List<AIDomain> findAllByStatus(String status) {
        return domainRepository.findAllByStatus(status);
    }

    public List<AIDomain> findDomainsBetweenStartAndEnd(long start, long end){
        return domainRepository.findDomainsBetweenStartAndEnd(start,end);
    }

    @Override
    public long countByClassLabel(String classLabel) {
        return domainRepository.countByClassLabel(classLabel);
    }


    // helper methods

    public boolean existByUrl(String url) {
       return domainRepository.existsDomainByUrl(url);
    }

    private String extractDomain(String url){
        try {
            URI uri = new URI(url);
            return uri.getHost();
        } catch (URISyntaxException e) {
            throw new RuntimeException("Invalid URL formate"+e);
        }
    }

    public boolean existByDomain(String url){
        String domain = extractDomain(url);
        return domainRepository.existsDomainByUrl(domain);
    }


}
