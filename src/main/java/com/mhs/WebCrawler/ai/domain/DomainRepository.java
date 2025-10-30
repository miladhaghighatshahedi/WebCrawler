package com.mhs.WebCrawler.ai.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController("domainRepository")
public interface DomainRepository extends JpaRepository<AIDomain,Long> {

   @Query("SELECT CASE WHEN COUNT(d) > 0 THEN TRUE ELSE FALSE END FROM AIDomain d WHERE d.url LIKE CONCAT('%', :url , '%' )")
   boolean existsDomainByUrl(String url);

   Optional<AIDomain> findById(long id);

   List<AIDomain> findAllByClassLabel(String classLabel);

   List<AIDomain> findAllByStatus(String status);

   @Query("SELECT d FROM AIDomain d WHERE d.id BETWEEN :start AND :end")
   List<AIDomain> findDomainsBetweenStartAndEnd(@Param("start") long start, @Param("end") long end);

   long countByClassLabel(String classLabel);

}
