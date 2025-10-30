package com.mhs.WebCrawler.ai.trainer;

import com.mhs.WebCrawler.ai.dataset.DatasetCreatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.trees.RandomForest;
import weka.core.Instances;
import weka.core.SerializationHelper;
import weka.core.converters.ConverterUtils;

@Service("ModelTrainerService")
public class ModelTrainerService implements ModelTrainer{

    private final Logger logger = LoggerFactory.getLogger(DatasetCreatorService.class);

    private static final String FILE_ADDRESS = "C:\\Users\\Milad\\Desktop\\My Stuff\\dataset.arff";
    private static final String MODEL_ADDRESS = "C:\\Users\\Milad\\Desktop\\My Stuff\\model.model";

    private Instances dataset;
    private Classifier model;

    // Step 1: Load and prepare data
    public void loadData(String filePath) throws Exception {
        ConverterUtils.DataSource dataSource = new ConverterUtils.DataSource(filePath);
        dataset = dataSource.getDataSet();
        if(dataset.classIndex() == -1){
            dataset.setClassIndex(dataset.numAttributes() -1);
        }
    }

    // Step 2: Split data into training and testing sets
    public Instances[] splitData(double trainRatio){
        int trainSize = (int)Math.round(dataset.numInstances() * trainRatio);
        int testSize =    dataset.numInstances() - trainSize;
        Instances train = new Instances(dataset,0,trainSize);
        Instances test = new Instances(dataset,trainSize,testSize);
        return new Instances[] {train,test};
    }

    // Step 3: Initialize the model
    public void initializeModel() {
        model = new RandomForest();
    }

    // Step 4: Train the model
    public void buildClassifier(Instances trainData) throws Exception {
        model.buildClassifier(trainData);
    }

    // Step 5: Evaluate the model
    public void evaluateModel(Instances testData) throws Exception {
        Evaluation evaluation = new Evaluation(testData);
        evaluation.evaluateModel(model,testData);
        System.out.println("Accuracy: " + evaluation.pctCorrect());
        System.out.println("Precision: " + evaluation.weightedPrecision());
        System.out.println("Recall: " + evaluation.weightedRecall());
        System.out.println("F1-Score: " + evaluation.weightedFMeasure());
    }

    // Step 6: Save the model
    public  void saveModel(String filePath) throws Exception {
        SerializationHelper.write(filePath, model);
    }

    public void trainModel() throws Exception {
        loadData(FILE_ADDRESS);

        Instances[] splitData = splitData(0.8);
        Instances trainData = splitData[0];
        Instances testData = splitData[1];

        initializeModel();

        buildClassifier(trainData);

        evaluateModel(testData);

        saveModel(MODEL_ADDRESS);
    }


}
