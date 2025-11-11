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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ShanDongNewsCrawler implements NewsCrawler {

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {

        String baseUrl = "http://wsjkw.shandong.gov.cn";
        String pageUrl = baseUrl + "/ywdt/wndt/";
        // 网页中的日期格式是"yyyy-MM-dd"（没有斜杠）
        DateTimeFormatter webpageDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<NewsItem> result = new ArrayList<>();

        try {
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            // 修正选择器 - 直接选择ul.news-list下的所有span.newstxt
            Elements newsItems = doc.select("ul.news-list span.newstxt");
            String targetDateStr = webpageDateFormatter.format(date);

            for (Element newsItem : newsItems) {
                Element link = newsItem.selectFirst("a");
                if (link != null) {
                    String title = link.text().replace("·", "").trim();
                    String href = link.attr("href");

                    // 获取对应的日期元素 - 下一个兄弟元素
                    Element dateSpan = newsItem.nextElementSibling();
                    if (dateSpan == null || !dateSpan.hasClass("date")) {
                        continue;
                    }
                    String dateStr = dateSpan.text().trim();
                    // 构建完整URL
                    if (!href.startsWith("http")) {
                        href = baseUrl + "/ywdt/wndt/" + (href.startsWith("/") ? href.substring(1) : href);
                    }

                    if (dateStr.equals(targetDateStr)) {
                        result.add(new NewsItem(title, href, date));
                        LogUtil.info(this,"✅ 匹配到新闻：{}",title);
                    }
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
        return "山东省";
    }
}