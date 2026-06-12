package com.example.slot_game_server.service;

import com.example.slot_game_server.dto.JackpotResponse;
import com.example.slot_game_server.entity.JackpotPool;
import com.example.slot_game_server.repository.JackpotPoolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JackpotService {

    private final JackpotPoolRepository jackpotPoolRepository;

    public JackpotPool getOrCreatePool() {

        List<JackpotPool> pools = jackpotPoolRepository.findAll();

        if (!pools.isEmpty()) {
            return pools.get(0);
        }

        JackpotPool pool = JackpotPool.builder()
                .poolAmount(BigDecimal.ZERO)
                .build();

        return jackpotPoolRepository.save(pool);
    }

    public BigDecimal addToPool(BigDecimal betAmount) {

        JackpotPool pool = getOrCreatePool();

        BigDecimal jackpotContribution = betAmount
                .multiply(new BigDecimal("0.02"))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal currentAmount = pool.getPoolAmount();

        if (currentAmount == null) {
            currentAmount = BigDecimal.ZERO;
        }

        BigDecimal newPoolAmount = currentAmount.add(jackpotContribution);

        pool.setPoolAmount(newPoolAmount);

        jackpotPoolRepository.save(pool);

        return jackpotContribution;
    }

    public JackpotResponse getPoolAmount() {

        JackpotPool pool = getOrCreatePool();

        BigDecimal amount = pool.getPoolAmount();

        if (amount == null) {
            amount = BigDecimal.ZERO;
        }

        return new JackpotResponse(true, "查詢成功", amount);
    }
}