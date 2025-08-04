package com.devteria.electric.service;

import com.devteria.electric.entity.TierConfig;
import com.devteria.electric.repository.TierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TierService {

    private final TierRepository tierRepository;

    public List<TierConfig> getAllTiers() {
        return tierRepository.findAll();
    }

    public TierConfig createTier(TierConfig tier) {
        return tierRepository.save(tier);
    }

    public void deleteTier(Long id) {
        tierRepository.deleteById(id);
    }
}
