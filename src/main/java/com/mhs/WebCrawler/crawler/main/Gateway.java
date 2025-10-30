package com.mhs.WebCrawler.crawler.main;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.HandlerMapping;

@Controller
@RequestMapping("/gateway")
public class Gateway {

    @RequestMapping("/**")
    public String gateway(HttpServletRequest httpServletRequest){
        String path = (String) httpServletRequest.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String subPath = path.replaceFirst("/gateway/", "");
        return "forward:/internal/" +subPath;
    }

}
