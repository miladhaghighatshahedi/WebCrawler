package com.mhs.WebCrawler.ai.trainer;

import weka.core.Instances;

public interface ModelTrainer {

     void loadData(String filePath) throws Exception;

     Instances[] splitData(double trainRatio);

     void initializeModel();

    void buildClassifier(Instances trainData) throws Exception;

    void evaluateModel(Instances testData) throws Exception;

    void saveModel(String filePath) throws Exception;

    void trainModel() throws Exception;

}
