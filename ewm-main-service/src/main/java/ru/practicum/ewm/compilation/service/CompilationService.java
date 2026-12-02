package ru.practicum.ewm.compilation.service;

import ru.practicum.ewm.compilation.dto.CompilationDto;

import java.util.List;

public interface CompilationService {
    CompilationDto getCompilationById(long id);

    List<CompilationDto> getCompilations(Boolean pinned, int from, int size);
}