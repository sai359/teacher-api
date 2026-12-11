package io.github.sai359.teacher.investments;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * GET  /v1/investments/types        -> which investment kinds are available
 * POST /v1/investments/projections  -> project growth for one investment
 *
 * Thin on purpose: no maths here. Controllers translate HTTP <-> objects; services/calculators do the work.
 */
@RestController
@RequestMapping("/v1/investments")
public class InvestmentController {

    private final InvestmentService service;

    public InvestmentController(InvestmentService service) {
        this.service = service;
    }

    @GetMapping("/types")
    public List<InvestmentService.TypeInfo> types() {
        return service.types();
    }

    @PostMapping("/projections")
    public ProjectionResult project(@Valid @RequestBody ProjectionRequest request) {
        return service.project(request);
    }
}
