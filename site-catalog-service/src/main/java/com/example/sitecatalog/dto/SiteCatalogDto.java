package com.example.sitecatalog.dto;

import lombok.Builder;

public class SiteCatalogDto {

    @Builder
    public record CreateSiteCatalogRequest(
            String siteName,
            String siteDesc,
            String siteType,
            String imgUrl,
            String devTeam,
            String bizTeam,
            String pcUrl,
            String mobileUrl,
            String isActive,
            String jenniferUrl,
            String jenniferDomain,
            String jenniferInstance)
    {}
}
