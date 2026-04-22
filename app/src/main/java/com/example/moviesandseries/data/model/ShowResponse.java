package com.example.moviesandseries.data.model;

import java.util.List;

public class ShowResponse<T> {
    public int page;
    public List<T> results;
    public int total_pages;
}