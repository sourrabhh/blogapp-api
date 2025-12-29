package com.saurabh.blogapp.utility;

import java.text.Normalizer;

public class SlugGeneration {
    public static String toSlug(String input){
        String noWhiteSpaces = input.trim().replace("\\s+","-");
        String normalized = Normalizer.normalize(noWhiteSpaces, Normalizer.Form.NFD);
        String slug = normalized.replaceAll("[^a-zA-Z0-9-]", "");

        return slug.toLowerCase();
    }
}
