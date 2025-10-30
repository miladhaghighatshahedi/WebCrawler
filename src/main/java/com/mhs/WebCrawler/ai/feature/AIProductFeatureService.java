package com.mhs.WebCrawler.ai.feature;

import java.io.IOException;
import java.util.List;

public interface AIProductFeatureService {

    AIProductFeature createProductFeature(double[] features, String classLabel) throws IOException ;

    List<AIProductFeature> loadProductFeature();

}
