package com.mhs.WebCrawler.ai.dataset;

import com.mhs.WebCrawler.ai.feature.AIProductFeature;
import com.mhs.WebCrawler.ai.feature.AIProductFeatureService;
import com.mhs.WebCrawler.ai.exception.DatasetProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;
import weka.core.converters.ArffSaver;
import weka.core.converters.ConverterUtils.DataSource;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component("DatasetCreatorService")
public class DatasetCreatorService implements DatasetCreator {

    private final Logger logger = LoggerFactory.getLogger(DatasetCreatorService.class);

    private static final String FILE_ADDRESS = "C:\\Users\\Milad\\Desktop\\My Stuff\\dataset.arff";

    private final ExecutorService executorService = Executors.newFixedThreadPool(20); // Thread pool with 20 threads

    private final AIProductFeatureService AIProductFeatureService;

    public DatasetCreatorService(AIProductFeatureService AIProductFeatureService) {
        this.AIProductFeatureService = AIProductFeatureService;
    }

    // ******************************************* methods

    public Instances createDataset(List<AIProductFeature> AIProductFeatures){

        ArrayList<Attribute> attributes = new ArrayList<>();
        //Keyword Presence
        attributes.add(new Attribute("has_add_to_basket_text"));
        attributes.add(new Attribute("has_price_text"));
        attributes.add(new Attribute("has_product_text"));
        attributes.add(new Attribute("has_availability_text"));
        attributes.add(new Attribute("has_discount_text"));
        attributes.add(new Attribute("has_guaranty_text"));
        attributes.add(new Attribute("has_feature_or_description_text"));
        attributes.add(new Attribute("has_currency_text"));
        attributes.add(new Attribute("has_similar_products_text"));
        attributes.add(new Attribute("has_reviews_text"));
        attributes.add(new Attribute("has_basket_text"));
        attributes.add(new Attribute("has_category_text"));
        attributes.add(new Attribute("has_model_text"));
        attributes.add(new Attribute("has_brand_text"));
        attributes.add(new Attribute("has_size_text"));
        attributes.add(new Attribute("has_color_text"));
        attributes.add(new Attribute("has_add_to_cart_property_class_attribute"));
        //Structural Features:
        attributes.add(new Attribute("has_og:type_product_tag"));
        attributes.add(new Attribute("num_images"));
        attributes.add(new Attribute("num_buttons"));
        attributes.add(new Attribute("num_links"));
        attributes.add(new Attribute("num_scripts"));
        attributes.add(new Attribute("has_table_class_tag"));
        // Textual Features
        attributes.add(new Attribute("text_length"));
        attributes.add(new Attribute("word_count"));
        attributes.add(new Attribute("avg_word_length"));
        //URL Patterns
        attributes.add(new Attribute("has_product_or_item_text_in_url"));
        attributes.add(new Attribute("has_schema_org_product_tag"));

        List<String> classValues = new ArrayList<>();
        classValues.add("product_page");
        classValues.add("non_product_page");
        classValues.add("category_page");
        attributes.add(new Attribute("class",classValues));

        Instances dataset = new Instances("product-page-dataset",attributes, AIProductFeatures.size());
        dataset.setClassIndex(dataset.numAttributes()-1);

        for(AIProductFeature AIProductFeature : AIProductFeatures){
            double[] values = new double[dataset.numAttributes()];
            //Keyword Presence
            values[0] = AIProductFeature.isHas_add_to_basket_text() ? 1: 0;
            values[1] = AIProductFeature.isHas_Price_text() ? 1 : 0;
            values[2] = AIProductFeature.isHas_product_text()? 1 : 0;
            values[3] = AIProductFeature.isHas_availability_text()? 1 : 0;
            values[4] = AIProductFeature.isHas_discount_text()? 1 : 0;
            values[5] = AIProductFeature.isHas_guaranty_text()? 1 : 0;
            values[6] = AIProductFeature.isHas_feature_or_description_Text()? 1 : 0;
            values[7] = AIProductFeature.isHas_currency_text() ? 1 : 0;
            values[8] = AIProductFeature.isHas_similar_products_text() ? 1 : 0;
            values[9] = AIProductFeature.isHas_reviews_text() ? 1 : 0;
            values[10] = AIProductFeature.isHas_basket_text() ? 1 : 0;
            values[11] = AIProductFeature.isHas_category_text() ? 1 : 0;
            values[12] = AIProductFeature.isHas_model_text() ? 1 : 0;
            values[13] = AIProductFeature.isHas_brand_text()? 1 : 0;
            values[14] = AIProductFeature.isHas_size_text() ? 1 : 0;
            values[15] = AIProductFeature.isHas_color_text() ? 1 : 0;
            values[16] = AIProductFeature.isHas_add_to_cart_property_class_attribute() ? 1 : 0;
            //Structural Features:
            values[17] = AIProductFeature.isHas_og_type_product_tag() ? 1 : 0;
            values[18] = AIProductFeature.getNum_images();
            values[19] = AIProductFeature.getNum_buttons();
            values[20] = AIProductFeature.getNum_links();
            values[21] = AIProductFeature.getNum_scripts();
            values[22] = AIProductFeature.isHas_table_class_tag() ? 1 : 0;
            // Textual Features
            values[23] = AIProductFeature.getText_length();
            values[24] = AIProductFeature.getWord_count();
            values[25] = AIProductFeature.getAvg_word_length();
            //URL Patterns
            values[26] = AIProductFeature.isHas_product_or_item_text_in_url() ? 1 : 0;
            values[27] = AIProductFeature.isHas_schema_org_product_tag() ? 1 : 0;

            String classLabel = AIProductFeature.getClassLabel();
            values[dataset.numAttributes()-1] = classValues.indexOf(classLabel);

            DenseInstance instance = new DenseInstance(1.0,values);
            dataset.add(instance);
        }
        return dataset;
    }

    public void saveDataset(Instances dataset,String filePath) throws IOException {
        ArffSaver saver = new ArffSaver();
        File file = new File(filePath);

        if(file.exists()){
            try {
                DataSource dataSource = new DataSource(filePath);
                Instances existingDataset = dataSource.getDataSet();

                for (int i = 0; i < dataset.numInstances(); i++) {
                    existingDataset.add(dataset.instance(i));
                }
                saver.setInstances(existingDataset);
            }catch (Exception e){
                throw new IOException("Failed to load existing dataset: " + e.getMessage(), e);
            }
        }
        else {
            saver.setInstances(dataset);
        }
        saver.setFile(file);
        saver.writeBatch();
        System.out.println("Dataset saved to:"+ filePath);
    }

    public boolean datasetExists(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }

    public Instances loadDataset(String filePath) throws Exception {
        DataSource source = new DataSource(filePath);
        Instances dataset = source.getDataSet();
        if (dataset.classIndex() == -1) {
            dataset.setClassIndex(dataset.numAttributes() - 1); // Set the last attribute as the class label
        }
        return dataset;
    }

    public void createAndSaveDataset(){
        logger.info("Starting dataset creating process ......");

        List<AIProductFeature> AIProductFeatureList = AIProductFeatureService.loadProductFeature();

        if(AIProductFeatureList.isEmpty()){
            logger.warn("No product feature found, dataset creation skipped! ");
            return;
        }

        Instances instances = createDataset(AIProductFeatureList);

        try {
            saveDataset(instances,FILE_ADDRESS);
            logger.info("Dataset successfully saved at: {}", FILE_ADDRESS);
        } catch (IOException e) {
            logger.error("Failed to save dataset to {}: {}",FILE_ADDRESS,e.getMessage());
            throw new DatasetProcessingException("Error while saving dataset ",e);
        }finally {
            executorService.shutdown(); //shutdown thread pool
        }
    }

}
