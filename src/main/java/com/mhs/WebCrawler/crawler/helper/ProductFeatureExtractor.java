package com.mhs.WebCrawler.crawler.helper;


import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component("ProductFeatureExtractor")
public class ProductFeatureExtractor {

    public double[] extractFeatures(Document document,String url)  {

        double[] features = new double[28];

        //Keyword Presence
        features[0] = containsAddToBasketText(document.text()) ? 1 : 0;
        features[1] = containsPriceText(document.text()) ? 1 : 0;
        features[2] = containsProductText(document.text()) ? 1 : 0;
        features[3] = containsAvailabilityText(document.text()) ? 1 : 0;
        features[4] = containsDiscountText(document.text()) ? 1 : 0;
        features[5] = containsGuarantyText(document.text()) ? 1 : 0;
        features[6] = containsFeatureOrDescriptionText(document.text()) ? 1 : 0;
        features[7] = containsCurrencyText(document.text()) ? 1 : 0;
        features[8] = containsSimilarProductText(cleanText(document.text())) ? 1 : 0;
        features[9] = containsReviewsText(cleanText(document.text())) ? 1 : 0;
        features[10] = document.text().contains(cleanText("سبد خرید")) ? 1 : 0;
        features[11] = document.text().contains(cleanText("دسته بندی")) ? 1 : 0;
        features[12] = document.text().contains(cleanText("مدل")) ? 1 : 0;
        features[13] = document.text().contains(cleanText("برند")) ? 1 : 0;
        features[14] = document.text().contains(cleanText("سایز")) ? 1 : 0;
        features[15] = document.text().contains(cleanText("رنگ")) ? 1 : 0;
        features[16] = containsAddToCartPropertyClassAttribute(document) ? 1 : 0;
        //Structural Features:
        features[17] = document.select("meta[property=og:type]").attr("content").equalsIgnoreCase("product") ? 1 : 0;
        features[18] = document.select("img").size();
        features[19] = document.select("button, a[type=button]").size();
        features[20] = document.select("a").size();
        features[21] = document.select("script").size();
        features[22] = containsTableStructureWithTableDiv(document) ? 1 : 0;
        // Textual Features
        features[23] = document.body().text().length();
        features[24] = getWordCount(document.body().text());
        features[25] = getAverageWordLength(document.body().text());
        //URL Patterns
        features[26] = containsProductCategoryTextInURL(url) ? 1 : 0;
        features[27] = containsSchemaOrgProduct(document) ? 1 : 0;
        //structural pattern

        return features;
    }

    //Keyword Presence

    public String cleanText(String keyword){
        return keyword.replaceAll("\\s+", " ").trim();
    }

    public boolean containsAddToBasketText(String text){
        return cleanText(text).matches(".*(خرید|ثبت سفارش|افزودن به سبد خرید|افزودن به سبد|خرید آنلاین|خرید محصول).*");
    }

    public boolean containsPriceText(String text){
        return cleanText(text).matches(".*(قیمت|مبلغ).*");
    }

    public boolean containsProductText(String text){
        return cleanText(text).matches(".*(درباره محصول|محصول|محصولات|کالا).*");
    }

    public boolean containsAvailabilityText(String text){
        return cleanText(text).matches(".*(موجود|موجودی|ناموجود).*");
    }

    public boolean containsDiscountText(String text){
        return cleanText(text).matches(".*(تخفیف).*");
    }

    public boolean containsGuarantyText(String text){
        return cleanText(text).matches(".*(ضمانت|گارانتی).*");
    }

    public boolean containsFeatureOrDescriptionText(String text){
        return cleanText(text).matches(".*(مشخصات فنی|ویژگی های محصول|ویژگی|ویژگی محصول|مشخصات فنی محصول|معرفی کوتاه محصول|مشخصات|نقد و بررسی|توضیحات|توضیحات محصول|توضیحات تکمیلی).*");
    }

    public boolean containsCurrencyText(String text){
        return cleanText(text).matches(".*(تومان|ریال).*");
    }

    public boolean containsSimilarProductText(String text){
        return cleanText(text).matches(".*(محصولات مرتبط|محصولات مشابه|کالای مشابه|کالاهای مشابه).*");
    }

    public boolean containsReviewsText(String text){
        return cleanText(text).matches(".*(پرسش و پاسخ|تجربه های خریداران|نظرات|دیدگاه ها).*");
    }

    public boolean containsAddToCartPropertyClassAttribute(Document document) {
        Elements elements = document.select("*");

        for (Element element : elements) {

            for(Attribute attribute:element.attributes()){
                if(containsAddToCartText(attribute.getValue().toLowerCase())){
                    return true;
                }
            }

            if (containsAddToCartText(element.text())) {
                return true;
            }
            for (String className : element.classNames()) {
                if (containsAddToCartText(className)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean containsAddToCartText(String text) {
        String regex = "(?i)\\b(?:\\w+[ _-]|)?add[ _-]?to[ _-]?cart\\b";
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);
        return matcher.find();
    }

    // Textual Features

    public int getWordCount(String text) {
        return text.split("\\s+").length;
    }

    public float getAverageWordLength(String text){
        String[] words = text.split("\\s+");
        int totalLength = 0;
        for(String word: words){
            totalLength += word.length();
        }
        return  totalLength | words.length;
    }

    //URL Patterns

    public boolean containsProductCategoryTextInURL(String baseURL) {
        String regex = "(?i)\\b(products?|items?|product-category|category|categories|kala|goods|merchandise|store|shop)\\b";
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(baseURL);
        return matcher.find();
    }

    public boolean containsSchemaOrgProduct(Document document) {
        Elements jsonScript  = document.select("script[type=application/ld+json]");

        for (Element script : jsonScript) {
            String json = script.html();

            if (json.contains("\"@type\": \"Product\"")) {
                return true;
            }
        }
        return false;
    }

    //structural pattern

//    public int containsButton(Document document){
//       int regularButtonCount =  document.select("button").size() ;
//       int aTagButtonCount = document.select("a[type=button]").size();
//       return (regularButtonCount == 0) ? aTagButtonCount : regularButtonCount;
//    }

    public boolean containsTableStructureOrClass(String text){
        String regex = "(?i)\\b(?:\\w+[ _-])?table";
        Pattern pattern = Pattern.compile(regex,Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);
        return matcher.find();
    }

    public boolean containsTableStructureWithTableDiv(Document document){
        Elements elements = document.select("*");
        for(Element element:elements){
            for(String classname:element.classNames()){
                if(containsTableStructureOrClass(classname)){
                    return true;
                }
            }
        }
        return false;
    }

}
