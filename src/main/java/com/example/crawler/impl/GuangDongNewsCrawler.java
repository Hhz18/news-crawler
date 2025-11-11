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

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GuangDongNewsCrawler implements NewsCrawler {

    private static Logger logger = LoggerFactory.getLogger(GuangDongNewsCrawler.class);

        @Override
        public List<NewsItem> fetchNewsByDate(LocalDate date) {

             String pageUrl ="https://wsjkw.gd.gov.cn/zwyw/index.html";
            List<NewsItem> result =new ArrayList<>();
            try{
                LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
                Document doc = Jsoup.connect(pageUrl)
                        .userAgent("Mozilla/5.0")
                        .timeout(10000)
                        .get();

                Elements blocks = doc.select("ul#zscd_pushDataInfo > li"); //直接选择ul下所有 li（推荐）
                String  targetStr =date.toString();

                for (Element block:blocks){
                    String title = block.select("a").text().trim();
                    String dateStr = block.select("span").text().trim();
                    String href = block.select("a").attr("abs:href");

                    System.out.println(title);
                    System.out.println(dateStr);
                    System.out.println(href);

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
        return "广东省";
    }
}
