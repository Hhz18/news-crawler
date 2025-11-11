package com.example.crawler.impl;

import com.example.crawler.core.NewsCrawler;
import com.example.crawler.core.NewsItem;
import org.apache.juli.logging.Log;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import com.example.crawler.util.LogUtil;

public class ChongQingNewsCrawler implements NewsCrawler {

    private static Logger logger = LoggerFactory.getLogger(ChongQingNewsCrawler.class);

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        String pageUrl ="http://www.wsjkw.cq.gov.cn/zwgk_242/zxgk/";
        List<NewsItem> result =new ArrayList<>();

        try{
            LogUtil.info(this,"开始抓取{}{} 的新闻",this.getProvinceName(),date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();
            Elements blocks = doc.select("ul.gl-list.gl-list2 >li"); //直接选择ul下所有 li（推荐）
            String  targetStr =date.toString();

            for (Element block:blocks){
                String title = block.select("a").text().trim();
                String dateStr = block.select("span").text().trim();
                String href = block.select("a").attr("abs:href");

                if (dateStr.equals(targetStr)){
                    result.add(new NewsItem(title,href,date));
                    LogUtil.info(this,"✅ 匹配到新闻：{}",title);
                }
            }

            if (result.isEmpty()){
                LogUtil.warn(this, "⚠️ 没有找到{}{}最近几天的新闻",this.getProvinceName(), date);
            }
        } catch (IOException e) {
            LogUtil.error(this,"❌ {}爬取失败：{}",this.getProvinceName(),e.getMessage());
        }
        return result;
    }

    @Override
    public String getProvinceName() {
        return "重庆市";
    }
}