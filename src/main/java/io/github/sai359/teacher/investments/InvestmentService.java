package io.github.sai359.teacher.investments;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import io.github.sai359.teacher.common.NotImplementedYetException;

@Service
public class InvestmentService {

    private final Map<InvestmentType, InvestmentCalculator> calculators = new EnumMap<>(InvestmentType.class);

    /** Spring injects every InvestmentCalculator bean it finds. */
    public InvestmentService(List<InvestmentCalculator> all) {
        for (var c : all) {
            var previous = calculators.put(c.type(), c);
            if (previous != null) {
                throw new IllegalStateException("Two calculators for " + c.type() + ": "
                        + previous.getClass().getSimpleName() + " and " + c.getClass().getSimpleName());
            }
        }
    }

    public ProjectionResult project(ProjectionRequest request) {
        var calculator = calculators.get(request.type());
        if (calculator == null) {
            throw new NotImplementedYetException("A calculator for " + request.type());
        }
        return calculator.project(request);
    }

    public List<TypeInfo> types() {
        return calculators.values().stream()
                .map(c -> new TypeInfo(c.type(), c.description()))
                .sorted(Comparator.comparing(TypeInfo::type))
                .toList();
    }

    public record TypeInfo(InvestmentType type, String description) {}
}
