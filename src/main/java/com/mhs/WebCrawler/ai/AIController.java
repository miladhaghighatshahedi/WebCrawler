package com.mhs.WebCrawler.ai;

import com.mhs.WebCrawler.ai.crawler.AIWebCrawlerService;
import com.mhs.WebCrawler.ai.dataset.DatasetCreatorService;
import com.mhs.WebCrawler.ai.trainer.ModelTrainer;
import org.springframework.web.bind.annotation.*;

@RestController("PredictionController")
public class AIController {


    private final AIWebCrawlerService aiWebCrawlerService;
    private final DatasetCreatorService datasetCreatorService;
    private final ModelTrainer modelTrainer;

    public AIController(AIWebCrawlerService aiWebCrawlerService,
                        DatasetCreatorService datasetCreatorService,
                        ModelTrainer modelTrainer) {
        this.aiWebCrawlerService = aiWebCrawlerService;
        this.datasetCreatorService = datasetCreatorService;
        this.modelTrainer = modelTrainer;
    }

    // connect extract save features

    @GetMapping("/v1/api/extract_connect_save")
    public void extractFeatureAndSave(@RequestParam(name = "start") long start,
                                      @RequestParam(name = "end") long end){
        aiWebCrawlerService.connectExtractSaveFeatures(start,end,"AIDomainCrawler");
    }

    @GetMapping("/v1/api/extract_connect_save_id")
    public void extractFeatureAndSaveById(@RequestParam(name = "id") long start){
        aiWebCrawlerService.connectExtractSaveFeatureById(start,"AIDomainCrawler");
    }

    @GetMapping("/v1/api/extract_connect_save_status")
    public void extractFeatureAndSaveByStatus(@RequestParam(name = "status") String status){
        aiWebCrawlerService.connectExtractSaveFeatureByStatus(status,"AIDomainCrawler");
    }

    // create dataset

    @GetMapping("/v1/api/dataset")
    public void createAndSaveDataset() throws Exception {
        datasetCreatorService.createAndSaveDataset();
    }


    @GetMapping("/v1/api/train")
    public void trainModel() throws Exception {
        modelTrainer.trainModel();
    }

}
