package com.example;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class WebScraper {

    public static void main(String[] args) {
        System.out.println("Web Scraper Application Started");

        // Example usage
        List<String> urls = List.of(
            "https://example.com/page1",
            "https://example.com/page2",
            "https://example.com/page3"
        );

        int numberOfThreads = Runtime.getRuntime().availableProcessors();
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);

        List<Future<String>> futures = new ArrayList<>();

        for (String url : urls) {
            futures.add(executorService.submit(new WebScrapingTask(url)));
        }

        try {
            for (Future<String> future : futures) {
                System.out.println("Scraped content: " + future.get());
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        } finally {
            executorService.shutdown();
        }
    }

    static class WebScrapingTask implements Callable<String> {
        private final String url;

        public WebScrapingTask(String url) {
            this.url = url;
        }

        @Override
        public String call() throws Exception {
            CloseableHttpClient httpClient = HttpClients.createDefault();
            try {
                CloseableHttpResponse response = httpClient.execute(new HttpGet(url));
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    return EntityUtils.toString(entity);
                }
            } finally {
                httpClient.close();
            }
            return "";
        }
    }
}
