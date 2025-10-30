package com.mhs.WebCrawler.crawler.helper;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@NoArgsConstructor
@Getter
@Setter
public class ProductData {

    private String url;
    private String name;
    private double currentPrice;
    private double oldPrice;
    private boolean availability;

    public ProductData(String url, double currentPrice, boolean availability) {
        this.url = url;
        this.currentPrice = currentPrice;
        this.availability = availability;
    }

    public ProductData(String url,String name, double currentPrice, double oldPrice, boolean availability) {
        this.url = url;
        this.name = name;
        this.currentPrice = currentPrice;
        this.oldPrice = oldPrice;
        this.availability = availability;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ProductData that = (ProductData) o;

        return Objects.equals(url, that.url);
    }

    @Override
    public int hashCode() {
        return url != null ? url.hashCode() : 0;
    }
}
