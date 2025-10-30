# WebCrawler

A basic (test) web crawler application coded in java Spring boot. The application consists of two parts, the first one is the AI part and the second one is the crawler.
The AI part is also a web crawler intended to crawl ecommerce website and find pages that are in fact pages of products based on a number of features.
The features in fact are hardcoded in java class files. The AI part is responsible to gather a dataset of products and not-products pages to create an AI model which then
will be used by a separate Crawler that uses the AI model to distinguish product pages from not product pages.

## jsoup

I used Jsoup to crawl static website.

## Selenium

I used Selenium to crawl javascript file.

Perhaps I should mention that for a successful crawling a number of circumstances should be taken into consideration including politeness , ip rotations ....

## politeness

Politeness in web crawling refers to a set of rules that web crawlers follow to avoid overloading a website's server, which includes respecting robots.txt, staggering requests,
and monitoring server load. It ensures the crawler does not act as a denial-of-service attack, allowing websites to function properly while still being crawled. 
Key practices include limiting request rates respecting the Crawl-delay directive in robots.txt, and using a custom User-Agent to identify the crawler to website administrators.
In this project I follow all these practices.

## decompression mechanism
We should take into consideration that many servers use different algorithms to compress the responses that are sent to the users, for instance using gzip,BROTLI,deflate ...
while crawling and extracting data from the pages provided by these servers we should also implement compression mechanisms.

## AI model

As I already mentioned the objective of this crawler is to create a dataset to create an AI model. After successful crawling of websites and saving all the required features 
to distinguish between product and non-product pages in the db , a dataset.arff should be created. Next step A trainer creates a model from the dataset.arff.

## AIController

AIController here is the main controller which is responsible to read the address of each url from the database, visit each url, extract the required features and save them
into the database.

## Processing based on CPU

Based on a basic calculation and the CPU power of my computer , I initialized a pool size to schedule the task of the ScheduledExecutorService , also I used scheduleWithFixedDelay
to wait for a few second for each task to finish.

## AIDomainCrawler

AIDomainCrawler is vital part of the app since it determines the speed of the tasks execution based on schedulers, retry mechanism and so.

## speed 

Based on the speed of my pc and the internet bandwidth that I connected to,As far as I recall, I could crawl 1000 urls between 20 and 30 minutes considering wait time and retry mechanism.

## Note
The AI part of the app is working as I expected, but it is incomplete , no perfect packaging structure is considered so accept my apologies.

## The crawler part
The crawler part is incomplete. 

## AI model - dataset

The Ai model and dataset of almost 1000 websites is included in this project. 
