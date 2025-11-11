package com.example.crawler.controller;


import com.example.crawler.core.NewsItem;
import com.example.crawler.service.NewsAggregationService;
import org.checkerframework.checker.units.qual.N;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/crawler")
public class CrawlerController {
    @Autowired
    NewsAggregationService aggregationService;
    private static final Logger logger = LoggerFactory.getLogger(NewsAggregationService.class);

    public CrawlerController(NewsAggregationService aggregationService){
        this.aggregationService=aggregationService;
    }

    @GetMapping("/latest")
    public List<NewsItem> getLatest(@RequestParam(defaultValue = "3") int days) {

        return aggregationService.fetchAllNews(days);
    }

    @GetMapping("/lognews")
    public void lognews () {
        aggregationService.useNewsAggregationsService();
    }
}
