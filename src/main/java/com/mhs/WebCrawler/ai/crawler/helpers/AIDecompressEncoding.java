package com.mhs.WebCrawler.ai.crawler.helpers;

import com.mhs.WebCrawler.ai.crawler.AIDomainCrawler;
import org.brotli.dec.BrotliInputStream;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

@Component("AIDecompressEncoding")
public class AIDecompressEncoding {

    private static final Logger logger = LoggerFactory.getLogger(AIDomainCrawler.class);

    public Document decompressResponse(byte[] responseBytes) throws IOException {

        boolean isGzip = responseBytes.length > 2 && (responseBytes[0] == (byte) 0x1F && responseBytes[1] == (byte) 0x8B);
        boolean isBrotli = responseBytes.length > 4 && (responseBytes[0] == (byte) 0xCE && responseBytes[1] == (byte) 0xB2) ;
        boolean isDeflate = responseBytes.length > 2 && (responseBytes[0] == (byte) 0x78 && (responseBytes[1] == (byte) 0x9C || responseBytes[1] == (byte) 0x01 || responseBytes[1] == (byte) 0xDA));


        String decodedHTML;

        if (isGzip)
        {
            System.out.println("gzip");
            logger.info("INFO: GZIP page detected");
            decodedHTML = decompressGzip(responseBytes);
        } else if (isBrotli)
        {
            System.out.println("brotli");
            logger.info("INFO: BROTLI page detected");
            decodedHTML = decompressBrotli(responseBytes);

        }else if (isDeflate)
        {
            System.out.println("deflate");
            logger.info("INFO: DEFLATE page detected");
            decodedHTML = decompressDeflate(responseBytes);
        }else {
            logger.info("INFO: No encoding detected");
            decodedHTML = new String(responseBytes, StandardCharsets.UTF_8);
        }
        return Jsoup.parse(decodedHTML);
    }


    private String decompressGzip(byte[] compressed) throws IOException {
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            return new String(gis.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String decompressBrotli(byte[] compressed) throws IOException {
        try (BrotliInputStream bis = new BrotliInputStream(new ByteArrayInputStream(compressed))) {
            return new String(bis.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String decompressDeflate(byte[] compressed) throws IOException {
        try ( InflaterInputStream inflateStream = new InflaterInputStream(new ByteArrayInputStream(compressed),new Inflater(true))) {
            return new String(inflateStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }


}
