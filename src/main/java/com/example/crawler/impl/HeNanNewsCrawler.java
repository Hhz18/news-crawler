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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HeNanNewsCrawler implements NewsCrawler {

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        String pageUrl ="https://wsjkw.henan.gov.cn/zwdt/jkyw/";
        List<NewsItem> result =new ArrayList<>();
        try{
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .ignoreHttpErrors(true)
                    .followRedirects(true)
                    .timeout(10000)
                    .get();

            Elements blocks = doc.select("ul.list-group.listmain > li");
            String  targetStr =date.toString();

            for (Element block : blocks) {
                Element aTag = block.selectFirst("a");
                String title = aTag.text().replace("·", "").trim();
                String href = aTag.absUrl("href");

                // 从 <li> 自身的纯文本中提取日期，比如：[ 2025-07-03 ]
                String ownText = block.ownText(); // 可能是 "[ 2025-07-03 ]"
                String dateStr = "";
                // 用正则提取日期字符串
                Matcher matcher = Pattern.compile("\\[\\s*(\\d{4}-\\d{2}-\\d{2})\\s*\\]").matcher(ownText);
                if (matcher.find()) {
                    dateStr = matcher.group(1); // 提取 "2025-07-03"
                }

                if (dateStr.equals(date.toString())) {
                    result.add(new NewsItem(title, href, date));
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
        return "河南省";
    }

}
