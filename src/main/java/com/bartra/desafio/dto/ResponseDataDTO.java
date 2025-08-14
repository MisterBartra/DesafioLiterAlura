package com.bartra.desafio.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseDataDTO {
    private List<BookDTO> results;

    public List<BookDTO> getResults() { return results;}

    public void setResults(List<BookDTO> results){this.results = results;}
}




























































