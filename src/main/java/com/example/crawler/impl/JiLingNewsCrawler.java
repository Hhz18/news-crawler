package com.example.crawler.impl;

import com.example.crawler.core.NewsCrawler;
import com.example.crawler.core.NewsItem;
import com.example.crawler.util.LogUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JiLingNewsCrawler implements NewsCrawler {

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        String pageUrl ="http://wsjkw.jl.gov.cn/xwzx/gzdt/wzdw/";
        List<NewsItem> result =new ArrayList<>();

        try{
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            Elements blocks = doc.select("div.xx.e_zfxxgk > div.xxl.xl"); // 每条新闻块
            String  targetStr =date.toString();

            for (Element block:blocks){
                String title = block.selectFirst("a").text().trim();
                String href = block.selectFirst("a").absUrl("href");
                String dateStr = block.selectFirst("span").text().trim();

                if (dateStr.equals(targetStr)){
                    result.add(new NewsItem(title,href,date));
                    LogUtil.info(this,"✅ 匹配到新闻：{}",title);
                }
            }

            if (result.isEmpty()) {
                LogUtil.warn(this, "⚠️ 没有找到{}{}最近几天的新闻",this.getProvinceName(), date);
            }
        } catch (IOException e) {
            LogUtil.error(this,"❌ {}爬取失败：{}",this.getProvinceName(),e.getMessage());
        }
        return result;
    }
    @Override
    public String getProvinceName() {
        return "吉林省";
    }
}
