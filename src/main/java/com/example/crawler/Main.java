package com.example.crawler;

import com.example.crawler.core.NewsCrawler;
import com.example.crawler.core.NewsItem;
import com.example.crawler.core.SSLUtil;
import com.example.crawler.impl.*;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SSLUtil.disableSslVerification(); //信任所有https证书
        List<NewsCrawler> crawlers = Arrays.asList(
                new BeijingNewsCrawler(),
                new HunanNewsCrawler(),
                new ShanghaiNewsCrawler(),
                new QingHaiNewsCrawler(),
//                new GanSuNewsCrawler(),这个盘爬不了，反爬技术太强了
                new SiChuanNewsCrawler(),
                new HaiNanNewsCrawler(),
                new HeNanNewsCrawler(),
                new HuBeiNewsCrawler(),
                new HeBeiNewsCrawler(),
                new ShanXiNewsCrawler(),
                new ShanXIiNewsCrawler(),
                new LiaoNingNewsCrawler(),
                new JiLingNewsCrawler(),
                new HeiLongJiangNewsCrawler(),
//                new JiangSuNewsCrawler(), 这个也爬不了太难了
//                new ZheJiangNewsCrawler(),没怕成功
                new GuangXiNewsCrawler(),
//                new GuangDongNewsCrawler(),失败
//                new FuJianNewsCrawler(),这个爬不了
                new ChongQingNewsCrawler(),
                new NeiMengGuNewsCrawler(),
                new ShanDongNewsCrawler(),
                new AnHuiNewsCrawler(),
                new JiangXiNewsCrawler(),
//                云南省的卫健委官网打不开，故放弃
                 new YunNanNewsCrawler(),
                new XingJiangNewsCrawler()
        );



        for (NewsCrawler crawler:crawlers){
            System.out.println("🔍 正在爬取：" + crawler.getProvinceName());

            boolean foundAny = false;

            for (int i =0;i<3;i++){
                LocalDate date = LocalDate.now().minusDays(i);
                List<NewsItem> newsList = crawler.fetchNewsByDate(date);

                if (!newsList.isEmpty()) {
                    System.out.println("📅 " + date + " 的新闻：");
                    newsList.forEach(System.out::println);
                    foundAny = true;
                }
            }
            if (!foundAny){
                System.out.println("⚠️ 最近三天暂无新闻发布。");
            }
            System.out.println();
        }
    }
}
