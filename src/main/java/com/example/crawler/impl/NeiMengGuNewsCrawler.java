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

public class NeiMengGuNewsCrawler implements NewsCrawler {

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        String baseUrl = "https://wjw.nmg.gov.cn";
        String pageUrl = baseUrl + "/xwzx/";
        // 网页中的日期格式是"/yyyy-MM-dd"
        DateTimeFormatter webpageDateFormatter = DateTimeFormatter.ofPattern("/yyyy-MM-dd");
        List<NewsItem> result = new ArrayList<>();

        try {
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            // 更精确的选择器
            Elements newsItems = doc.select("div#c_newstab_1 ul li");
            // 格式化目标日期以匹配网页格式
            String targetDateStr = webpageDateFormatter.format(date);

            for (Element item : newsItems) {
                Element link = item.selectFirst("a.p15.hui4");
                Element dateSpan = item.selectFirst("span.p14.hui8");

                if (link != null && dateSpan != null) {
                    String title = link.text().trim();
                    String dateStr = dateSpan.text().trim();
                    String href = link.attr("href");
                    // 确保URL是绝对路径
                    if (!href.startsWith("http")) {
                        href = baseUrl + (href.startsWith("/") ? href : "/" + href);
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
        return "内蒙古自治区";
    }
}