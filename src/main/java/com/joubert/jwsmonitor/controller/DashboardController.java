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
 * Controller MVC que serve todas as páginas Thymeleaf do sistema.
 *
 * Páginas:
 *   GET /            → dashboard.html
 *   GET /validar     → validar.html
 *   GET /gerar       → gerar.html
 *   GET /certificados → certificados.html
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final JwsMetricsService metricsService;
    private final ValidationEventRepository eventRepository;

    // ── Dashboard principal ──────────────────────────────────────────────────

    @GetMapping("/")
    public String dashboard(Model model) {
        populateMetrics(model);
        List<ValidationEvent> recentEvents = eventRepository.findTop20ByOrderByValidatedAtDesc();
        model.addAttribute("recentEvents", recentEvents);

        List<Object[]> algoData = eventRepository.countByAlgorithm();
        model.addAttribute("algorithmLabels",
                algoData.stream().map(r -> r[0] != null ? r[0].toString() : "?").toList().toString());
        model.addAttribute("algorithmCounts",
                algoData.stream().map(r -> r[1].toString()).toList().toString());

        return "dashboard";
    }

    // ── Tela de validação interativa ─────────────────────────────────────────

    @GetMapping("/validar")
    public String validar(Model model) {
        populateMetrics(model);
        return "validar";
    }

    // ── Tela de geração de tokens ────────────────────────────────────────────

    @GetMapping("/gerar")
    public String gerar(Model model) {
        populateMetrics(model);
        return "gerar";
    }

    // ── Gerador de certificados ──────────────────────────────────────────────

    @GetMapping("/certificados")
    public String certificados(Model model) {
        populateMetrics(model);
        return "certificados";
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    /**
     * Popula o Model com as métricas comuns a todas as páginas.
     * Centraliza a lógica para evitar duplicação.
     */
    private void populateMetrics(Model model) {
        long total    = (long) metricsService.getTotalCount();
        long valid    = (long) metricsService.getValidCount();
        long invalid  = (long) metricsService.getInvalidCount();
        long errors   = (long) metricsService.getErrorCount();
        double avgMs  = metricsService.getAvgTimeMs();

        double successRate = total == 0 ? 0.0 : ((double) valid / total) * 100.0;

        model.addAttribute("totalValidations",  total);
        model.addAttribute("validCount",         valid);
        model.addAttribute("invalidCount",       invalid);
        model.addAttribute("errorCount",         errors);
        model.addAttribute("avgProcessingTime",  String.format("%.1f", avgMs));
        model.addAttribute("successRate",        String.format("%.1f", successRate));
    }
}
