package com.mhs.WebCrawler;

import com.mhs.WebCrawler.crawler.helper.URLExtensionHandler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest

class WebCrawlerApplicationTests {


	private URLExtensionHandler urlExtensionHandler;

	private String url = "https://www.chehape.ir/home.html";

	@Test
	void isCrawlingURLExtensionAllowed() {
		Assertions.assertTrue(urlExtensionHandler.isThisURLExtensionAllowed(url));
	}




}
