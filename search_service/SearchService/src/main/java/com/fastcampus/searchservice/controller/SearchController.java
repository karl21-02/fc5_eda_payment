package com.fastcampus.searchservice.controller;

import com.fastcampus.searchservice.dto.ProductTagDto;
import com.fastcampus.searchservice.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SearchController {

    @Autowired
    private final SearchService searchService;

    @PostMapping("/search/addTagCache")
    public void addTagCache(@RequestBody ProductTagDto productTagDto) {
        searchService.addTagCache(productTagDto.productId, productTagDto.tags);
    }

    @PostMapping("/search/removeTagCache")
    public void removeTagCache(@RequestBody ProductTagDto productTagDto) {
        searchService.removeTagCache(productTagDto.productId, productTagDto.tags);
    }

    @GetMapping("/search/tags/{tag}/productIds")
    public List<Long> getProductIdsByTag(@PathVariable String tag) {
        return searchService.getProductIdsByTag(tag);
    }
}