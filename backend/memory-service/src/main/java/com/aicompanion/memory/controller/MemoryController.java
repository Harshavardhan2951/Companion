package com.aicompanion.memory.controller;

import com.aicompanion.memory.service.MemoryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/memory")
public class MemoryController {

    private final MemoryService memoryService;

    public MemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    @PostMapping("/search")
    public List<Map> search(
            @RequestBody SearchRequest request
            ) throws IOException {
        return memoryService.search(request.userId(), request.vector(), request.k());
    }

    public record SearchRequest(Integer userId, List<Float> vector, int k) {}
}