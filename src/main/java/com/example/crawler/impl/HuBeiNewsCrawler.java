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

public class HuBeiNewsCrawler implements NewsCrawler {

    @Override
    public List<NewsItem> fetchNewsByDate(LocalDate date) {
        String pageUrl ="https://wjw.hubei.gov.cn/bmdt/ttxw/";
        List<NewsItem> result =new ArrayList<>();
        try{
            LogUtil.info(this, "开始抓取{}{} 的新闻",this.getProvinceName(), date);
            Document doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            Elements blocks = doc.select("ul.list-b.hover-style1#share > li");  //选择 id="zfyw" 的 <ul> 下的所有 <li> 元素。
            String  targetStr =date.toString();

            for (Element block : blocks) {
                Element aTag = block.selectFirst("a");

                // 提取标题（推荐用 h4.text()，更干净）
                String title = aTag.selectFirst("h4").text().trim();
                // 提取链接
                String href = aTag.absUrl("href");
                // 提取时间文本
                String pText = aTag.selectFirst("p").text(); // eg. 时间：2025-07-04 来源：新华社
                // 用正则提取日期
                String dateStr = "";
                Matcher matcher = Pattern.compile("时间[:：]\\s*(\\d{4}-\\d{2}-\\d{2})").matcher(pText);
                if (matcher.find()) {
                    dateStr = matcher.group(1);
                }

                // 判断是否匹配目标日期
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
        return "湖北省";
    }
}
