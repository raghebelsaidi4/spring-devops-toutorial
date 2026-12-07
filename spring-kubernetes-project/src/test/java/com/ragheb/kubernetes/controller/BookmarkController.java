package com.ragheb.kubernetes.controller;

import com.ragheb.kubernetes.entity.BookMarker;
import com.ragheb.kubernetes.entity.repository.BookMarkRepository;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/spring_devops"
})
class BookMarkerControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    BookMarkRepository BookMarkerRepository;

    private List<BookMarker> BookMarkers;

    @BeforeEach
    void setUp() {
        BookMarkerRepository.deleteAllInBatch();
        BookMarkers = new ArrayList<>();

        BookMarkers.add(new BookMarker(null, "SivaLabs", "https://sivalabs.in", Instant.now()));
        BookMarkers.add(new BookMarker(null, "SpringBlog", "https://spring.io/blog", Instant.now()));
        BookMarkers.add(new BookMarker(null, "Quarkus", "https://quarkus.io/", Instant.now()));
        BookMarkers.add(new BookMarker(null, "Micronaut", "https://micronaut.io/", Instant.now()));
        BookMarkers.add(new BookMarker(null, "JOOQ", "https://www.jooq.org/", Instant.now()));
        BookMarkers.add(new BookMarker(null, "VladMihalcea", "https://vladmihalcea.com", Instant.now()));
        BookMarkers.add(new BookMarker(null, "Thoughts On Java", "https://thorben-janssen.com/", Instant.now()));
        BookMarkers.add(new BookMarker(null, "DZone", "https://dzone.com/", Instant.now()));
        BookMarkers.add(new BookMarker(null, "DevOpsBookMarkers", "http://www.devopsBookMarkers.com/", Instant.now()));
        BookMarkers.add(new BookMarker(null, "Kubernetes docs", "https://kubernetes.io/docs/home/", Instant.now()));
        BookMarkers.add(new BookMarker(null, "Expressjs", "https://expressjs.com/", Instant.now()));
        BookMarkers.add(new BookMarker(null, "Marcobehler", "https://www.marcobehler.com", Instant.now()));
        BookMarkers.add(new BookMarker(null, "baeldung", "https://www.baeldung.com", Instant.now()));
        BookMarkers.add(new BookMarker(null, "devglan", "https://www.devglan.com", Instant.now()));
        BookMarkers.add(new BookMarker(null, "linuxize", "https://linuxize.com", Instant.now()));

        BookMarkerRepository.saveAll(BookMarkers);
    }

    @ParameterizedTest
    @CsvSource({
            "1,15,2,1,true,false,true,false",
            "2,15,2,2,false,true,false,true"
    })
    void shouldGetBookMarkers(int pageNo, int totalElements, int totalPages, int currentPage,
                              boolean isFirst, boolean isLast,
                              boolean hasNext, boolean hasPrevious) throws Exception {
        mvc.perform(get("/api/BookMarkers?page=" + pageNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].createdAt", everyItem(instanceOf(String.class))))
                .andExpect(jsonPath("$.totalElements", CoreMatchers.equalTo(totalElements)))
                .andExpect(jsonPath("$.totalPages", CoreMatchers.equalTo(totalPages)))
                .andExpect(jsonPath("$.currentPage", CoreMatchers.equalTo(currentPage)))
                .andExpect(jsonPath("$.isFirst", CoreMatchers.equalTo(isFirst)))
                .andExpect(jsonPath("$.isLast", CoreMatchers.equalTo(isLast)))
                .andExpect(jsonPath("$.hasNext", CoreMatchers.equalTo(hasNext)))
                .andExpect(jsonPath("$.hasPrevious", CoreMatchers.equalTo(hasPrevious)))
        ;
    }

    @Test
    void shouldCreateBookMarkerSuccessfully() throws Exception {
        this.mvc.perform(
                        post("/api/BookMarkers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "title": "SivaLabs Blog",
                                            "url": "https://sivalabs.in"
                                        }
                                        """)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("SivaLabs Blog")))
                .andExpect(jsonPath("$.url", is("https://sivalabs.in")))
                .andExpect(jsonPath("$.createdAt", instanceOf(String.class)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"title\":\"SivaLabs Blog\"}", "{\"title\":\"SivaLabs Blog\",\"url\":\"\"}"})
    void shouldFailToCreateBookMarkerWhenUrlIsMissingOrEmpty(String request) throws Exception {
        this.mvc.perform(
                        post("/api/BookMarkers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", is("application/problem+json")))
                .andExpect(jsonPath("$.type", is("https://zalando.github.io/problem/constraint-violation")))
                .andExpect(jsonPath("$.title", is("Constraint Violation")))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.violations", hasSize(1)))
                .andExpect(jsonPath("$.violations[0].field", is("url")))
                .andExpect(jsonPath("$.violations[0].message", is("Url should not be empty")))
                .andReturn();
    }
}