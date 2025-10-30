package com.mhs.WebCrawler.ai.feature;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service("AIProductFeatureServiceImpl")
public class AIProductFeatureServiceImpl implements AIProductFeatureService {

    private final AIProductFeatureRepository AIProductFeatureRepository;

    public AIProductFeatureServiceImpl(AIProductFeatureRepository AIProductFeatureRepository) {
        this.AIProductFeatureRepository = AIProductFeatureRepository;
    }




    public AIProductFeature createProductFeature(double[] features, String classLabel) throws IOException {

        AIProductFeature AIProductFeature = new AIProductFeature();

        //Keyword Presence
        AIProductFeature.setHas_add_to_basket_text(features[0] == 1);
        AIProductFeature.setHas_Price_text(features[1] == 1);
        AIProductFeature.setHas_product_text(features[2] == 1);
        AIProductFeature.setHas_availability_text(features[3] == 1);
        AIProductFeature.setHas_discount_text(features[4] == 1);
        AIProductFeature.setHas_guaranty_text(features[5] == 1);
        AIProductFeature.setHas_feature_or_description_Text(features[6] == 1);
        AIProductFeature.setHas_currency_text(features[7] == 1);
        AIProductFeature.setHas_similar_products_text(features[8] == 1);
        AIProductFeature.setHas_reviews_text(features[9] == 1);
        AIProductFeature.setHas_basket_text(features[10] == 1);
        AIProductFeature.setHas_category_text(features[11] == 1);
        AIProductFeature.setHas_model_text(features[12] == 1);
        AIProductFeature.setHas_brand_text(features[13] == 1);
        AIProductFeature.setHas_size_text(features[14] == 1);
        AIProductFeature.setHas_color_text(features[15] == 1);
        AIProductFeature.setHas_add_to_cart_property_class_attribute(features[16] == 1);
        //Structural Features:
        AIProductFeature.setHas_og_type_product_tag(features[17] == 1);
        AIProductFeature.setNum_images((int) features[18]);
        AIProductFeature.setNum_buttons((int) features[19]);
        AIProductFeature.setNum_links((int) features[20]);
        AIProductFeature.setNum_scripts((int) features[21]);
        AIProductFeature.setHas_table_class_tag(features[22] == 1);
        // Textual Features
        AIProductFeature.setText_length((int) features[23]);
        AIProductFeature.setWord_count((int) features[24]);
        AIProductFeature.setAvg_word_length((int) features[25]);
        //URL Patterns
        AIProductFeature.setHas_product_or_item_text_in_url(features[26] == 1);
        AIProductFeature.setHas_schema_org_product_tag(features[27] == 1);

        AIProductFeature.setClassLabel(classLabel);
        return AIProductFeature;
    }

    @Transactional
    public List<AIProductFeature> loadProductFeature(){
        return AIProductFeatureRepository.findAll();
    }

}
