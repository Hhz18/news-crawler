package com.example.crawler.impl;

import com.example.crawler.core.NewsCrawler;
import com.example.crawler.core.NewsItem;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.crawler.util.LogUtil;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


//接入日志系统来替代println,增强调试和异常追踪
public class BeijingNewsCrawler implements NewsCrawler {

    @Override
    public String getProvinceName(){
        return "北京市";
    }

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        List<NewsItem> result =new ArrayList<>();
        String baseUrl ="http://wjw.beijing.gov.cn/xwzx_20031/xwfb/";

        try{
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(baseUrl)
                   .userAgent("Mozilla/5.0")
                   .timeout(10000)
                   .get();

           Elements blocks =doc.select("div.weinei_left_con_line");
           String targetStr =date.toString();

           for (Element block : blocks) {
               String title = block.select("span.pc-hide").text().trim();
               String dateStr = block.select("div.weinei_left_con_line_date").text().trim();

               if (dateStr.equals(date.toString())){
                   String href = block.select("a").attr("href");
                   String fullUrl = href.startsWith("http") ? href : baseUrl + href.replaceFirst("^\\./", "");
                   result.add(new NewsItem(title, fullUrl, date));
                   //添加日志
                   LogUtil.info(this,"✅ 匹配到新闻：{}",title);
               }
           }

            if (result.isEmpty()) {
                LogUtil.warn(this, "⚠️ 没有找到{}{}最近几天的新闻",this.getProvinceName(), date);
            }
       }catch (Exception e) {
            LogUtil.error(this,"❌ {}爬取失败：{}",this.getProvinceName(),e.getMessage());
       }
       return result;
    }
}
