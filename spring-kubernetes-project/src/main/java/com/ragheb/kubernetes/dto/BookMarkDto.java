package com.ragheb.kubernetes.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ragheb.kubernetes.entity.BookMarker;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.java.Log;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookMarkDto {
    private Long id;
    private String title;
    private String url;
    private Instant createdAt;
}
