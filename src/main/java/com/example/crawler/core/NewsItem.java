package com.example.crawler.core;

import java.time.LocalDate;

public class NewsItem {
    public String title;
    public String url;
    public LocalDate date;

    public NewsItem(String title,String url,LocalDate date){
        this.title =title;
        this.url =url;
        this.date =date;
    }


    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public LocalDate getDate() {
        return date;
    }
    @Override
    public String toString() {
        return "- " + title + "（" + url + "）";
    }
}
