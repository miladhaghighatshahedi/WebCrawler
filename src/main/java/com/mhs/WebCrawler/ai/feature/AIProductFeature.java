package com.mhs.WebCrawler.ai.feature;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
@Entity
@Table(name = "tbl_ai_product_feature")
public class AIProductFeature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    //Keyword Presence
    private boolean has_add_to_basket_text;
    private boolean has_Price_text;
    private boolean has_product_text;
    private boolean has_availability_text;
    private boolean has_discount_text;
    private boolean has_guaranty_text;
    private boolean has_feature_or_description_Text;
    private boolean has_currency_text;
    private boolean has_similar_products_text;
    private boolean has_reviews_text;
    private boolean has_basket_text;
    private boolean has_category_text;
    private boolean has_model_text;
    private boolean has_brand_text;
    private boolean has_size_text;
    private boolean has_color_text;
    private boolean has_add_to_cart_property_class_attribute;
    //Structural Features:
    private boolean has_og_type_product_tag;
    private int num_images;
    private int num_buttons;
    private int num_links;
    private int num_scripts;
    private boolean has_table_class_tag;
    // Textual Features
    private int text_length;
    private int word_count;
    private float avg_word_length;
    //URL Patterns
    private boolean has_product_or_item_text_in_url;

    private boolean has_schema_org_product_tag;

    private String classLabel;

}
