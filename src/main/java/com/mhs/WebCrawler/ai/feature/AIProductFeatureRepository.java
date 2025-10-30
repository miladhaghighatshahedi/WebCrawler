package com.mhs.WebCrawler.ai.feature;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.RestController;

@RestController("AIProductFeatureRepository")
public interface AIProductFeatureRepository extends JpaRepository<AIProductFeature,Long> {

}
