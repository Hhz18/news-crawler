package com.example.crawler.impl;

import com.example.crawler.core.NewsCrawler;
import com.example.crawler.core.NewsItem;
import com.example.crawler.util.LogUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class QingHaiNewsCrawler implements NewsCrawler {


    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        List<NewsItem> result =new ArrayList<>();
        String pageUrl ="https://wsjkw.qinghai.gov.cn/zwgk/fdzdgknr/xwfb/";

        try{
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            Elements blocks =doc.select("div.zfxxgk_zdgkc > ul >li");
            //或者一步到位  Elements blocks = doc.select("div.zfxxgk_zdgkc li");
            String targetStr =date.toString();

            for (Element block:blocks){
                String title = block.select("a").text().trim();
                String dateStr = block.select("b").text().trim();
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
        return "青海省";
    }
}
