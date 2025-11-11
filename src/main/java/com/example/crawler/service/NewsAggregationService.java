package com.example.crawler.service;


import com.example.crawler.core.NewsCrawler;
import com.example.crawler.core.NewsItem;
import com.example.crawler.core.SSLUtil;
import com.example.crawler.impl.*;
import com.example.crawler.util.LogUtil;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class NewsAggregationService {

    private static final Logger logger = LoggerFactory.getLogger(NewsAggregationService.class);

    @Async("crawlerExecutor")
    public CompletableFuture<List<NewsItem>> fetchByCrawler(NewsCrawler newsCrawler, LocalDate date){
        List<NewsItem> newsList =newsCrawler.fetchNewsByDate(date);
        return CompletableFuture.completedFuture(newsList);
    }

    public List<NewsItem> fetchAllNews(int days){
        SSLUtil.disableSslVerification();

        List<NewsCrawler> crawlers = Arrays.asList(
                new BeijingNewsCrawler(),new AnHuiNewsCrawler(),
                new ChongQingNewsCrawler(),new FuJianNewsCrawler(),
                new GuangXiNewsCrawler(),new GuangDongNewsCrawler(),
                new GanSuNewsCrawler(),new HaiNanNewsCrawler(),
                new HeBeiNewsCrawler(),new HeNanNewsCrawler(),
                new HuBeiNewsCrawler(),new HunanNewsCrawler(),
                new JiangSuNewsCrawler(),new JiangXiNewsCrawler(),
                new JiLingNewsCrawler(),new LiaoNingNewsCrawler(),
                new NeiMengGuNewsCrawler(),new QingHaiNewsCrawler(),
                new ShanDongNewsCrawler(),new ShanghaiNewsCrawler(),
                new ShanXIiNewsCrawler(),new ShanXiNewsCrawler(),
                new SiChuanNewsCrawler(),new XingJiangNewsCrawler(),
                new YunNanNewsCrawler(),new ZheJiangNewsCrawler()
        );

        LocalDate today =LocalDate.now();
        List<CompletableFuture<List<NewsItem>>> futureList =new ArrayList<>();

        for (NewsCrawler crawler :crawlers){
            for (int i =0;i<days;i++){
                LocalDate date =today.minusDays(i);
                futureList.add(fetchByCrawler(crawler,date));
            }
        }

        return futureList.stream()
                .map(CompletableFuture::join)
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }


/*    //进阶版方法 可以打印日志
    public void useNewsAggregationsService(){
        logger.info("🕸️ 启动新闻聚合服务");
        SSLUtil.disableSslVerification();

        List<NewsCrawler> crawlers = Arrays.asList(
                new BeijingNewsCrawler(),
                new HunanNewsCrawler(),
                new ShanghaiNewsCrawler(),
                new QingHaiNewsCrawler(),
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
                new GuangXiNewsCrawler(),
                new ChongQingNewsCrawler(),
                new NeiMengGuNewsCrawler(),
                new ShanDongNewsCrawler(),
                new AnHuiNewsCrawler(),
                new JiangXiNewsCrawler(),
                new YunNanNewsCrawler(),
                new XingJiangNewsCrawler()
        );

        for (NewsCrawler crawler:crawlers){
            String province =crawler.getProvinceName();
            logger.info("🔍 正在爬取：{}", province);
            boolean foundAny =false;

            for (int i=0;i<3;i++){
                LocalDate date =LocalDate.now().minusDays(i);

                try{
                    List<NewsItem> newsList = crawler.fetchNewsByDate(date);
                    if (!newsList.isEmpty()){
                        logger.info("📅 {} 的 [{}] 新闻：", date, province);
                        for (NewsItem item :newsList){
                            logger.info("📰 标题: {}, 链接: {}", item.getTitle(), item.getUrl());
                        }
                        foundAny =true;
                    }
                }catch (Exception e){
                    logger.warn("❌ [{}] 日期 [{}] 爬取失败: {}", province, date, e.getMessage(), e);
                }

                if (!foundAny){
                    logger.info("⚠️ [{}] 最近三天暂无新闻发布", province);
                }
            }

            logger.info("✅ 所有爬取任务已完成");
        }
    }
    */



    public void useNewsAggregationsService() {
        LogUtil.info(this, "🕸️ 启动新闻聚合服务");
        SSLUtil.disableSslVerification();

        List<NewsCrawler> crawlers = Arrays.asList(
                new BeijingNewsCrawler(),
                new HunanNewsCrawler(),
                new ShanghaiNewsCrawler(),
                new QingHaiNewsCrawler(),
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
                new GuangXiNewsCrawler(),
                new ChongQingNewsCrawler(),
                new NeiMengGuNewsCrawler(),
                new ShanDongNewsCrawler(),
                new AnHuiNewsCrawler(),
                new JiangXiNewsCrawler(),
                new YunNanNewsCrawler(),
                new XingJiangNewsCrawler()
        );

        for (NewsCrawler crawler : crawlers) {
            String province = crawler.getProvinceName();
            LogUtil.info(this, "🔍 正在爬取：{}", province);
            boolean foundAny = false;

            for (int i = 0; i < 3; i++) {
                LocalDate date = LocalDate.now().minusDays(i);
                try {
                    List<NewsItem> newsList = crawler.fetchNewsByDate(date);
                    if (!newsList.isEmpty()) {
                        LogUtil.info(this, "📅 {} 的 [{}] 新闻：", date, province);
                        for (NewsItem item : newsList) {
                            LogUtil.info(this, "📰 标题: {}, 链接: {}", item.getTitle(), item.getUrl());
                        }
                        foundAny = true;
                    }
                } catch (Exception e) {
                    LogUtil.warn(this, "❌ [{}] 日期 [{}] 爬取失败: {}", province, date, e.getMessage());
                }
            }

            if (!foundAny) {
                LogUtil.info(this, "⚠️ [{}] 最近三天暂无新闻发布", province);
            }

            LogUtil.info(this, "✅ [{}] 所有爬取任务已完成", province);
        }
    }
}
