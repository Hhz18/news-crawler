package com.example.crawler.impl;

import com.example.crawler.core.NewsCrawler;
import com.example.crawler.core.NewsItem;
import com.example.crawler.util.LogUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.w3c.dom.ls.LSInput;

import javax.print.Doc;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HunanNewsCrawler implements NewsCrawler {


    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        String pageUrl = " https://wjw.hunan.gov.cn/wjw/xxgk/gzdt/zyxw_1/index.html";
        List<NewsItem> result =new ArrayList<>();
        try{
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            Elements rows =doc.select("tbody.table_list_st tr");
            String targetStr =date.toString();

            for (Element row : rows) {
                Elements tds = row.select("td");
                if (tds.size() < 3) continue;
                String title = tds.get(1).text().trim();
                String link = tds.get(1).select("a").attr("abs:href");
                String dateStr = tds.get(2).text().trim();

                if (dateStr.equals(targetStr)) {
                    result.add(new NewsItem(title, link, date));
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
        return "湖南省";
    }
}
