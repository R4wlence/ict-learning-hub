package com.ctu.ictlearninghub.auth.dto.m5dto;

import java.util.List;

public class GlobalSearchResponse {
    private String query;
    private List<SearchResultResponse> results;

    public GlobalSearchResponse(String query, List<SearchResultResponse> results) {
        this.query = query;
        this.results = results;
    }

    public String getQuery() {
        return query;
    }

    public List<SearchResultResponse> getResults() {
        return results;
    }
}
