package com.mhs.WebCrawler.ai.dataset;

import com.mhs.WebCrawler.ai.feature.AIProductFeature;
import weka.core.Instances;

import java.io.IOException;
import java.util.List;

public interface DatasetCreator {


    Instances createDataset(List<AIProductFeature> AIProductFeatures);

    void saveDataset(Instances dataset,String filePath) throws IOException;

    boolean datasetExists(String filePath);

    Instances loadDataset(String filePath) throws Exception;

}
