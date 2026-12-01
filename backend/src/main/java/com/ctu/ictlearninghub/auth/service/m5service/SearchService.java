package com.ctu.ictlearninghub.auth.service.m5service;

import com.ctu.ictlearninghub.auth.dto.m5dto.GlobalSearchResponse;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public interface SearchService {
    GlobalSearchResponse searchResources(
            String query,
            YearLevel filterYear,
            String category,
            String studentEmail);
}
