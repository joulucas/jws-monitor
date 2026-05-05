package com.joubert.jwsmonitor.controller;

import com.joubert.jwsmonitor.metrics.JwsMetricsService;
import com.joubert.jwsmonitor.model.ValidationEvent;
import com.joubert.jwsmonitor.model.ValidationEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Controller MVC que serve o dashboard Thymeleaf.
 * Popula o Model com as métricas e eventos recentes.
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final JwsMetricsService metricsService;
    private final ValidationEventRepository eventRepository;

    /**
     * Página principal do dashboard.
     * Acessível em: http://localhost:8080/
     */
    @GetMapping("/")
    public String dashboard(Model model) {

        // Métricas do Micrometer
        model.addAttribute("totalValidations",  (long) metricsService.getTotalCount());
        model.addAttribute("validCount",         (long) metricsService.getValidCount());
        model.addAttribute("invalidCount",       (long) metricsService.getInvalidCount());
        model.addAttribute("errorCount",         (long) metricsService.getErrorCount());
        model.addAttribute("avgProcessingTime",  String.format("%.2f", metricsService.getAvgTimeMs()));

        // Taxa de sucesso (para a barra de progresso)
        long total = (long) metricsService.getTotalCount();
        double successRate = total == 0 ? 0.0
                : (metricsService.getValidCount() / total) * 100.0;
        model.addAttribute("successRate", String.format("%.1f", successRate));

        // Últimos 20 eventos para a tabela
        List<ValidationEvent> recentEvents = eventRepository.findTop20ByOrderByValidatedAtDesc();
        model.addAttribute("recentEvents", recentEvents);

        // Dados para o gráfico de algoritmos
        List<Object[]> algoData = eventRepository.countByAlgorithm();
        model.addAttribute("algorithmLabels",
                algoData.stream().map(r -> "\"" + r[0] + "\"").toList().toString());
        model.addAttribute("algorithmCounts",
                algoData.stream().map(r -> r[1].toString()).toList().toString());

        return "dashboard";
    }
}
