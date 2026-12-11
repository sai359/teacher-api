package io.github.sai359.teacher.investments;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class InvestmentControllerTest {

    @Autowired MockMvc mvc;

    private static final String VALID = """
            {"type":"LUMP_SUM","initialAmount":1000,"monthlyContribution":0,"annualRatePercent":5,"years":10}
            """;

    @Test
    void listsAllTypes() throws Exception {
        mvc.perform(get("/v1/investments/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(InvestmentType.values().length))
                .andExpect(jsonPath("$[0].description").isNotEmpty());
    }

    @Test
    void rejectsMissingFields() throws Exception {
        mvc.perform(post("/v1/investments/projections").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsZeroYears() throws Exception {
        mvc.perform(post("/v1/investments/projections").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID.replace("\"years\":10", "\"years\":0")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownType() throws Exception {
        mvc.perform(post("/v1/investments/projections").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID.replace("LUMP_SUM", "CRYPTO_MOON")))
                .andExpect(status().isBadRequest());
    }

    /**
     * Until you implement the calculator this returns 501 Not Implemented.
     * TODO(you): once LumpSumCalculator works, change this to expect 200 and check finalValue.
     */
    @Test
    void validRequestReachesTheCalculator() throws Exception {
        mvc.perform(post("/v1/investments/projections").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.title").value("Not implemented yet"));
    }
}
