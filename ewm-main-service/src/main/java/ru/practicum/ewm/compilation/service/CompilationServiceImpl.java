package ru.practicum.ewm.compilation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.compilation.dal.mappers.CompilationMapper;
import ru.practicum.ewm.compilation.dto.CompilationDto;
import ru.practicum.ewm.compilation.repository.CompilationRepository;
import ru.practicum.ewm.exception.NotFoundException;

import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompilationServiceImpl implements CompilationService {

    private final CompilationRepository compilationRepository;
    private final CompilationMapper compilationMapper;

    @Override
    public CompilationDto getCompilationById(long id) {
        return compilationMapper.toDto(compilationRepository.findById(id).orElseThrow(()
                -> new NotFoundException("Compilation with id=" + id + " was not found")));
    }

    public List<CompilationDto> getCompilations(Boolean pinned, int from, int size) {
        return compilationRepository.findByPinnedAndIdGreaterThanOrderByIdAsc(pinned, from, Limit.of(size)).stream()
                .map(compilationMapper::toDto)
                .toList();
    }

}