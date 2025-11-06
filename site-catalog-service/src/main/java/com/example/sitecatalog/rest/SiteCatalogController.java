package com.example.sitecatalog.rest;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@RestController
@RequestMapping("/sites")
@Slf4j
public class SiteCatalogController {

    @GetMapping
    public String test() {
        log.info("SiteController.test() called");
        return "Site Catalog Service is up and running!";
    }

}
