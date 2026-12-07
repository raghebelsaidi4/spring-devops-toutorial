package com.ragheb.kubernetes.mapper;

import com.ragheb.kubernetes.dto.BookMarkDto;
import com.ragheb.kubernetes.entity.BookMarker;
import org.springframework.stereotype.Component;

@Component
public class BookMarkMapper {

    public BookMarkDto toDTO(BookMarker bookMarker) {
        BookMarkDto bookMarkDto = new BookMarkDto();
        bookMarkDto.setId(bookMarker.getId());
        bookMarkDto.setTitle(bookMarker.getTitle());
        bookMarkDto.setUrl(bookMarker.getUrl());
        bookMarkDto.setCreatedAt(bookMarker.getCreatedAt());
        return bookMarkDto;
    }

    public BookMarker ToEntity(BookMarkDto bookMarkDto) {
        BookMarker bookMarker = new BookMarker();
        bookMarker.setId(bookMarkDto.getId());
        bookMarker.setTitle(bookMarkDto.getTitle());
        bookMarker.setUrl(bookMarkDto.getUrl());
        bookMarker.setCreatedAt(bookMarkDto.getCreatedAt());
        return bookMarker;
    }
}
