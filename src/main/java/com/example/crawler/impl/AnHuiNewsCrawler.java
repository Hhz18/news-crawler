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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AnHuiNewsCrawler implements NewsCrawler {

    private static Logger logger = LoggerFactory.getLogger(AnHuiNewsCrawler.class);

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        final String baseUrl = "https://wjw.ah.gov.cn";
        final String pageUrl = baseUrl + "/index.html";
        // 网页中的日期格式是"MM-dd"（没有年份）
        final DateTimeFormatter webpageDateFormatter = DateTimeFormatter.ofPattern("MM-dd");
        // 用于匹配当前年份
        final DateTimeFormatter currentYearFormatter = DateTimeFormatter.ofPattern("yyyy");

        List<NewsItem> result = new ArrayList<>();

        try {
            LogUtil.info(this,"开始爬取 {} 的新闻",date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            // 选择所有tab下的新闻条目（或者指定特定tab，如atab1）
            Elements newsItems = doc.select("div.ls-newslist ul.con li");
            // 获取当前年份（因为网页日期只有月日）
            String currentYear = currentYearFormatter.format(LocalDate.now());
            // 目标日期格式化为网页中的格式（MM-dd）
            String targetDateStr = webpageDateFormatter.format(date);
            // 完整的日期字符串（用于比较）
            String fullTargetDateStr = currentYear + "-" + targetDateStr;

            for (Element item : newsItems) {
                Element link = item.selectFirst("a.left");
                Element dateSpan = item.selectFirst("span.right.date");

                if (link != null && dateSpan != null) {
                    String title = link.attr("title"); // 使用title属性获取完整标题
                    if (title == null || title.isEmpty()) {
                        title = link.text().trim(); // 如果title属性为空，使用文本内容
                    }
                    String dateStr = dateSpan.text().trim();
                    String href = link.attr("href");

                    // 构建完整URL
                    if (!href.startsWith("http")) {
                        href = href.startsWith("/") ? baseUrl + href : baseUrl + "/" + href;
                    }

                    // 比较日期（只比较月日部分）
                    if (dateStr.equals(targetDateStr)) {
                        // 使用完整日期创建NewsItem
                        LocalDate newsDate = LocalDate.parse(fullTargetDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                        result.add(new NewsItem(title, href, newsDate));
                    }
                }
                if (result.isEmpty()){
                    LogUtil.warn(this,"⚠️ 没有找{}近几天的新闻",this.getProvinceName(),date);
                }
            }
        } catch (IOException e) {
            LogUtil.error(this,"❌ {}爬取失败:{}",this.getProvinceName(),e.getMessage());
        }
        return result;
    }

    @Override
    public String getProvinceName() {
        return "安徽省";
    }
}