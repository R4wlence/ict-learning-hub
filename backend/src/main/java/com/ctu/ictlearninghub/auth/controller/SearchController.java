package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m5dto.GlobalSearchResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.service.m5service.SearchService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public GlobalSearchResponse search(
            @RequestParam String query,
            @RequestParam(required = false) YearLevel yearLevel,
            @RequestParam(required = false) String category,
            @AuthenticationPrincipal User currentUser) {
        return searchService.searchResources(
                query,
                yearLevel,
                category,
                currentUser.getEmail()
        );
    }
}
