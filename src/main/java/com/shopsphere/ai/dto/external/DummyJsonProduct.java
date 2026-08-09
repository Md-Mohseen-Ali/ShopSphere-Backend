package com.shopsphere.ai.dto.external;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DummyJsonProduct {

    private Long id;
    private String title;
    private String category;
    private String thumbnail;
    private List<String> images;
}