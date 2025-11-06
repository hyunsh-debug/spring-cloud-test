package com.example.sitecatalog.mapper;

import com.example.sitecatalog.dto.SiteCatalogDto;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SiteCatalogMapper {
    int insertSiteCatalog(SiteCatalogDto.CreateSiteCatalogRequest request);
}
