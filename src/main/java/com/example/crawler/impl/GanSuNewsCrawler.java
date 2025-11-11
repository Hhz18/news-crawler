package com.example.crawler.impl;

import com.example.crawler.core.NewsCrawler;
import com.example.crawler.core.NewsItem;
import com.example.crawler.util.LogUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GanSuNewsCrawler implements NewsCrawler {

    private static Logger logger = LoggerFactory.getLogger(GanSuNewsCrawler.class);

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        String pageUrl ="https://wsjk.gansu.gov.cn/";
        List<NewsItem>result =new ArrayList<>();

        try{
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .header("Referer", "https://wsjk.gansu.gov.cn/")
                    .timeout(10000)
                    .get();

            Elements blocks =doc.select("div.bd >ul >li");
            String targetStr =String.format("%02d-%02d", date.getMonthValue(), date.getDayOfMonth());

            for (Element block:blocks){
                String title = block.select("a").text().trim();
                String dateStr = block.select("span.date").text().trim();
                String href = block.select("a").attr("abs:href");

                if (dateStr.equals(targetStr)){
                    result.add(new NewsItem(title,href,date));
                    LogUtil.info(this,"✅ 匹配到新闻：{}",title);
                }
            }

            if (result.isEmpty()) {
                LogUtil.warn(this, "⚠️ 没有找到{}{}最近几天的新闻",this.getProvinceName(), date);
            }
        }catch (Exception e){
            LogUtil.error(this,"❌ {}爬取失败：{}",this.getProvinceName(),e.getMessage());
        }
        return result;
    }

    @Override
    public String getProvinceName() {
        return "甘肃省";
    }
}



