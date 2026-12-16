package com.example.tutormatch.feature;

import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TeachingMode;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.service.MatchingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:alternatives;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class SearchAlternativesTest {
    @Autowired MockMvc mvc;
    @Autowired MatchingService matching;
    @Autowired SubjectRepository subjects;

    private Long math() {
        return subjects.findByName("Math").orElseThrow().getId();
    }

    @Test
    void suggestsOnlyRelaxationsThatProduceMatches() {
        SearchForm form = new SearchForm();
        form.setSubjectId(math());
        form.setLevel(Level.HIGH_SCHOOL);
        form.setMaxRate(new BigDecimal("180000"));

        var alternatives = matching.alternatives(form);

        assertThat(alternatives).extracting(MatchingService.Alternative::label)
                .containsExactly("Bỏ mức học phí tối đa", "Xem mọi cấp học");
        assertThat(alternatives.get(0).query()).isEqualTo("subjectId=" + math() + "&level=HIGH_SCHOOL");
        assertThat(alternatives.get(0).count()).isEqualTo(1);
    }

    @Test
    void districtAlternativeAppearsForInPersonSearches() {
        SearchForm form = new SearchForm();
        form.setSubjectId(math());
        form.setMode(TeachingMode.IN_PERSON);
        form.setDistrict("Ba Vì");

        assertThat(matching.alternatives(form)).extracting(MatchingService.Alternative::label)
                .contains("Bỏ lọc quận/huyện", "Học trực tuyến thay vì trực tiếp");
    }

    @Test
    void alternativeLinksFormEncodeTheDistrict() {
        SearchForm form = new SearchForm();
        form.setSubjectId(math());
        form.setLevel(Level.SECONDARY);
        form.setMode(TeachingMode.IN_PERSON);
        form.setDistrict("Cầu Giấy");
        var anyLevel = matching.alternatives(form).stream()
                .filter(a -> a.label().equals("Xem mọi cấp học")).findFirst().orElseThrow();
        assertThat(anyLevel.query()).isEqualTo("subjectId=" + math() + "&mode=IN_PERSON&district=C%E1%BA%A7u+Gi%E1%BA%A5y");
        form.setDistrict("A+B");
        assertThat(MatchingService.query(form)).endsWith("&district=A%2BB");
    }

    @Test
    void emptyResultsPageLinksToTheAlternative() throws Exception {
        mvc.perform(get("/tutors").param("subjectId", math().toString()).param("level", "HIGH_SCHOOL")
                        .param("maxRate", "180000"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Thử nới một tiêu chí")))
                .andExpect(content().string(containsString("href=\"/tutors?subjectId=" + math() + "&amp;level=HIGH_SCHOOL\"")));
    }
}
