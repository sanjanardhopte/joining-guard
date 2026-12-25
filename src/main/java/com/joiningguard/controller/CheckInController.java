package com.joiningguard.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import com.joiningguard.entity.CheckIn;
import com.joiningguard.service.CheckInService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CheckInController {
    private final CheckInService service;

    public record ReplyRequest(@NotBlank @Size(max = 1000) String text) {}

    @GetMapping("/placements/{id}/check-ins")
    public List<CheckIn> list(@PathVariable Long id) {
        return service.findByPlacement(id);
    }

    @GetMapping("/risks")
    public List<CheckInService.Alert> risks() {
        return service.alerts();
    }

    // The date parameter is only for demo testing
    @PostMapping("/check-ins/run")
    public int run(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.sendDue(date);
    }

    @PostMapping("/check-ins/{id}/reply")
    public CheckIn reply(@PathVariable Long id, @Valid @RequestBody ReplyRequest request) {
        return service.reply(id, request.text());
    }
}