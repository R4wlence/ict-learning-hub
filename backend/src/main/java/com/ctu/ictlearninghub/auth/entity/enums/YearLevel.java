package com.ctu.ictlearninghub.auth.entity.enums;

import java.util.ArrayList;
import java.util.List;

public enum YearLevel {
    FIRST_YEAR(1),
    SECOND_YEAR(2),
    THIRD_YEAR(3);

    private final int level;

    YearLevel(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    public static YearLevel fromLevel(int level) {
        for (YearLevel yearLevel : values()) {
            if (yearLevel.level == level) {
                return yearLevel;
            }
        }
        throw new IllegalArgumentException("Invalid year level: " + level);
    }

    public static List<YearLevel> levelsThrough(YearLevel maximumLevel) {
        List<YearLevel> levels = new ArrayList<>();
        for (YearLevel yearLevel : values()) {
            if (yearLevel.level <= maximumLevel.level) {
                levels.add(yearLevel);
            }
        }
        return levels;
    }

    public boolean canAccess(YearLevel subjectYearLevel) {
        return subjectYearLevel.level <= this.level;
    }
}
