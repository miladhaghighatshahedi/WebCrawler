package com.mhs.WebCrawler.ai.domain;

import java.util.List;
public interface DomainService {

     void saveDomain(AIDomain AIDomain);

     void updateDomain(AIDomain AIDomain);

     AIDomain findById(long id);

     List<AIDomain> findAllByClassLabel(String classLabel);

     List<AIDomain> findAllByStatus(String status);

     List<AIDomain> findDomainsBetweenStartAndEnd(long start, long end);

     boolean existByUrl(String url);

     long countByClassLabel(String classLabel);

}
