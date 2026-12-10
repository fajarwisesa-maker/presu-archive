package com.example.nextbatch.util;

import com.example.nextbatch.R;

/**
 * Maps a project category to its color and icon, so every card, chip and
 * detail screen shows the same category the same way.
 * The names must match R.array.project_categories.
 */
public final class CategoryStyle {

    public static final String TECH = "Technology & App";
    public static final String IOT = "IoT & Hardware";
    public static final String FNB = "Food & Beverage";
    public static final String BEAUTY = "Perfume & Beauty";
    public static final String FASHION = "Fashion";
    public static final String ART = "Art & Design";
    public static final String RESEARCH = "Research";
    public static final String SOCIAL = "Social Impact";
    public static final String OTHER = "Other";

    /** All categories in display order. */
    public static final String[] ALL = {TECH, IOT, FNB, BEAUTY, FASHION, ART, RESEARCH, SOCIAL, OTHER};

    private CategoryStyle() {
    }

    public static int colorRes(String category) {
        if (category == null) return R.color.cat_other;
        switch (category) {
            case TECH: return R.color.cat_tech;
            case IOT: return R.color.cat_iot;
            case FNB: return R.color.cat_fnb;
            case BEAUTY: return R.color.cat_beauty;
            case FASHION: return R.color.cat_fashion;
            case ART: return R.color.cat_art;
            case RESEARCH: return R.color.cat_research;
            case SOCIAL: return R.color.cat_social;
            default: return R.color.cat_other;
        }
    }

    public static int softColorRes(String category) {
        if (category == null) return R.color.cat_other_soft;
        switch (category) {
            case TECH: return R.color.cat_tech_soft;
            case IOT: return R.color.cat_iot_soft;
            case FNB: return R.color.cat_fnb_soft;
            case BEAUTY: return R.color.cat_beauty_soft;
            case FASHION: return R.color.cat_fashion_soft;
            case ART: return R.color.cat_art_soft;
            case RESEARCH: return R.color.cat_research_soft;
            case SOCIAL: return R.color.cat_social_soft;
            default: return R.color.cat_other_soft;
        }
    }

    public static int iconRes(String category) {
        if (category == null) return R.drawable.ic_cat_other;
        switch (category) {
            case TECH: return R.drawable.ic_cat_tech;
            case IOT: return R.drawable.ic_cat_iot;
            case FNB: return R.drawable.ic_cat_fnb;
            case BEAUTY: return R.drawable.ic_cat_beauty;
            case FASHION: return R.drawable.ic_cat_fashion;
            case ART: return R.drawable.ic_cat_art;
            case RESEARCH: return R.drawable.ic_cat_research;
            case SOCIAL: return R.drawable.ic_cat_social;
            default: return R.drawable.ic_cat_other;
        }
    }
}
