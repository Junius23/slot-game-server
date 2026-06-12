package com.example.slot_game_server.service;

import com.example.slot_game_server.dto.FreeGameStatusResponse;
import com.example.slot_game_server.dto.GameHistoryResponse;
import com.example.slot_game_server.dto.SpinRequest;
import com.example.slot_game_server.dto.SpinResponse;
import com.example.slot_game_server.entity.FreeGameSession;
import com.example.slot_game_server.entity.GameRound;
import com.example.slot_game_server.entity.User;
import com.example.slot_game_server.entity.Wallet;
import com.example.slot_game_server.entity.WalletTransaction;
import com.example.slot_game_server.repository.FreeGameSessionRepository;
import com.example.slot_game_server.repository.GameRoundRepository;
import com.example.slot_game_server.repository.UserRepository;
import com.example.slot_game_server.repository.WalletRepository;
import com.example.slot_game_server.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GameService {

    private final UserRepository userRepository;

    private final WalletRepository walletRepository;

    private final GameRoundRepository gameRoundRepository;

    private final WalletTransactionRepository walletTransactionRepository;

    private final FreeGameSessionRepository freeGameSessionRepository;

    private final JackpotService jackpotService;

    private final SecureRandom random = new SecureRandom();

    public SpinResponse spin(SpinRequest request) {

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return errorResponse("Email 不能空白");
        }

        if (request.getBetAmount() == null) {
            return errorResponse("下注金額不能空白");
        }

        if (request.getBetAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return errorResponse("下注金額必須大於 0");
        }

        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null) {
            return errorResponse("找不到使用者");
        }

        Wallet wallet = walletRepository.findByUser(user).orElse(null);

        if (wallet == null) {
            return errorResponse("找不到錢包");
        }

        BigDecimal balanceBefore = wallet.getBalance();

        if (balanceBefore.compareTo(request.getBetAmount()) < 0) {
            return new SpinResponse(
                    false,
                    "餘額不足",
                    null,
                    request.getBetAmount(),
                    BigDecimal.ZERO,
                    balanceBefore,
                    false,
                    getRemainingFreeSpins(user)
            );
        }

        // 1. 下注後餘額
        BigDecimal balanceAfterBet = balanceBefore.subtract(request.getBetAmount());

        // 2. 記錄下注交易 BET
        WalletTransaction betTransaction = WalletTransaction.builder()
                .user(user)
                .type("BET")
                .amount(request.getBetAmount())
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfterBet)
                .build();

        walletTransactionRepository.save(betTransaction);

        // 3. 每次下注抽 2% 進 Jackpot Pool
        jackpotService.addToPool(request.getBetAmount());

        // 4. 產生拉霸結果
        List<String> symbols = generateSymbols();

        // 5. 計算中獎金額
        BigDecimal winAmount = calculateWinAmount(symbols, request.getBetAmount());

        // 6. 最終餘額 = 下注後餘額 + 中獎金額
        BigDecimal balanceAfter = balanceAfterBet.add(winAmount);

        // 7. 如果有中獎，記錄 WIN 交易
        if (winAmount.compareTo(BigDecimal.ZERO) > 0) {
            WalletTransaction winTransaction = WalletTransaction.builder()
                    .user(user)
                    .type("WIN")
                    .amount(winAmount)
                    .balanceBefore(balanceAfterBet)
                    .balanceAfter(balanceAfter)
                    .build();

            walletTransactionRepository.save(winTransaction);
        }

        // 8. 判斷是否觸發 Free Game
        boolean freeGameTriggered = isFreeGameTriggered(symbols);

        if (freeGameTriggered) {
            addFreeSpins(user, 5);
        }

        // 9. 更新錢包餘額
        wallet.setBalance(balanceAfter);
        walletRepository.save(wallet);

        // 10. 儲存遊戲紀錄
        GameRound gameRound = GameRound.builder()
                .user(user)
                .betAmount(request.getBetAmount())
                .winAmount(winAmount)
                .symbols(String.join(",", symbols))
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .build();

        gameRoundRepository.save(gameRound);

        String message;

        if (freeGameTriggered) {
            message = "觸發 Free Game，獲得 5 次免費遊戲";
        } else if (winAmount.compareTo(BigDecimal.ZERO) > 0) {
            message = "恭喜中獎";
        } else {
            message = "沒有中獎";
        }

        return new SpinResponse(
                true,
                message,
                symbols,
                request.getBetAmount(),
                winAmount,
                balanceAfter,
                freeGameTriggered,
                getRemainingFreeSpins(user)
        );
    }

    public SpinResponse freeSpin(SpinRequest request) {

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return errorResponse("Email 不能空白");
        }

        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null) {
            return errorResponse("找不到使用者");
        }

        Wallet wallet = walletRepository.findByUser(user).orElse(null);

        if (wallet == null) {
            return errorResponse("找不到錢包");
        }

        FreeGameSession session = freeGameSessionRepository
                .findFirstByUserAndStatusOrderByCreatedAtDesc(user, "ACTIVE")
                .orElse(null);

        if (session == null || session.getRemainingSpins() <= 0) {
            return new SpinResponse(
                    false,
                    "沒有可用的 Free Game 次數",
                    null,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    wallet.getBalance(),
                    false,
                    0
            );
        }

        BigDecimal balanceBefore = wallet.getBalance();

        // Free Game 不扣錢，所以下注金額設定為 0
        BigDecimal freeBetAmount = BigDecimal.ZERO;

        // 但為了讓 Free Game 可以中獎，設定一個固定基礎下注金額
        BigDecimal baseBetForWin = new BigDecimal("100");

        // 1. 消耗一次 Free Game
        session.setRemainingSpins(session.getRemainingSpins() - 1);

        if (session.getRemainingSpins() <= 0) {
            session.setStatus("FINISHED");
        }

        freeGameSessionRepository.save(session);

        // 2. 產生拉霸結果
        List<String> symbols = generateSymbols();

        // 3. 計算中獎金額
        BigDecimal winAmount = calculateWinAmount(symbols, baseBetForWin);

        BigDecimal balanceAfter = balanceBefore.add(winAmount);

        // 4. 如果有中獎，記錄 WIN 交易
        if (winAmount.compareTo(BigDecimal.ZERO) > 0) {
            WalletTransaction winTransaction = WalletTransaction.builder()
                    .user(user)
                    .type("FREE_GAME_WIN")
                    .amount(winAmount)
                    .balanceBefore(balanceBefore)
                    .balanceAfter(balanceAfter)
                    .build();

            walletTransactionRepository.save(winTransaction);
        }

        // 5. Free Game 也可能再次觸發 Free Game
        boolean freeGameTriggered = isFreeGameTriggered(symbols);

        if (freeGameTriggered) {
            addFreeSpins(user, 5);
        }

        // 6. 更新錢包
        wallet.setBalance(balanceAfter);
        walletRepository.save(wallet);

        // 7. 儲存遊戲紀錄
        GameRound gameRound = GameRound.builder()
                .user(user)
                .betAmount(freeBetAmount)
                .winAmount(winAmount)
                .symbols(String.join(",", symbols))
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .build();

        gameRoundRepository.save(gameRound);

        String message;

        if (freeGameTriggered) {
            message = "Free Game 再次觸發，額外獲得 5 次免費遊戲";
        } else if (winAmount.compareTo(BigDecimal.ZERO) > 0) {
            message = "Free Game 中獎";
        } else {
            message = "Free Game 沒有中獎";
        }

        return new SpinResponse(
                true,
                message,
                symbols,
                freeBetAmount,
                winAmount,
                balanceAfter,
                freeGameTriggered,
                getRemainingFreeSpins(user)
        );
    }

    public FreeGameStatusResponse getFreeGameStatus(String email) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return new FreeGameStatusResponse(false, "找不到使用者", 0, "NONE");
        }

        FreeGameSession session = freeGameSessionRepository
                .findFirstByUserAndStatusOrderByCreatedAtDesc(user, "ACTIVE")
                .orElse(null);

        if (session == null) {
            return new FreeGameStatusResponse(true, "目前沒有 Free Game", 0, "NONE");
        }

        return new FreeGameStatusResponse(
                true,
                "查詢成功",
                session.getRemainingSpins(),
                session.getStatus()
        );
    }

    public List<GameHistoryResponse> getHistory(String email) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return new ArrayList<>();
        }

        List<GameRound> rounds = gameRoundRepository.findByUserOrderByCreatedAtDesc(user);

        List<GameHistoryResponse> responses = new ArrayList<>();

        for (GameRound round : rounds) {
            GameHistoryResponse response = new GameHistoryResponse(
                    round.getId(),
                    round.getBetAmount(),
                    round.getWinAmount(),
                    round.getSymbols(),
                    round.getBalanceBefore(),
                    round.getBalanceAfter(),
                    round.getCreatedAt()
            );

            responses.add(response);
        }

        return responses;
    }

    private SpinResponse errorResponse(String message) {
        return new SpinResponse(
                false,
                message,
                null,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                false,
                0
        );
    }

    private List<String> generateSymbols() {
        return Arrays.asList(
                randomSymbol(),
                randomSymbol(),
                randomSymbol()
        );
    }

    private String randomSymbol() {
        int number = random.nextInt(100) + 1;

        if (number <= 32) {
            return "CHERRY";
        } else if (number <= 56) {
            return "LEMON";
        } else if (number <= 76) {
            return "WATERMELON";
        } else if (number <= 88) {
            return "BELL";
        } else if (number <= 96) {
            return "SEVEN";
        } else {
            return "SCATTER";
        }
    }

    private BigDecimal calculateWinAmount(List<String> symbols, BigDecimal betAmount) {

        String first = symbols.get(0);
        String second = symbols.get(1);
        String third = symbols.get(2);

        boolean same = first.equals(second) && second.equals(third);

        if (!same) {
            return BigDecimal.ZERO;
        }

        int multiplier;

        switch (first) {
            case "CHERRY":
                multiplier = 3;
                break;
            case "LEMON":
                multiplier = 4;
                break;
            case "WATERMELON":
                multiplier = 5;
                break;
            case "BELL":
                multiplier = 8;
                break;
            case "SEVEN":
                multiplier = 20;
                break;
            case "SCATTER":
                multiplier = 0;
                break;
            default:
                multiplier = 0;
        }

        return betAmount.multiply(BigDecimal.valueOf(multiplier));
    }

    private boolean isFreeGameTriggered(List<String> symbols) {
        return symbols.get(0).equals("SCATTER")
                && symbols.get(1).equals("SCATTER")
                && symbols.get(2).equals("SCATTER");
    }

    private void addFreeSpins(User user, int spins) {

        FreeGameSession session = freeGameSessionRepository
                .findFirstByUserAndStatusOrderByCreatedAtDesc(user, "ACTIVE")
                .orElse(null);

        if (session == null) {
            session = FreeGameSession.builder()
                    .user(user)
                    .remainingSpins(spins)
                    .status("ACTIVE")
                    .build();
        } else {
            session.setRemainingSpins(session.getRemainingSpins() + spins);
            session.setStatus("ACTIVE");
        }

        freeGameSessionRepository.save(session);
    }

    private Integer getRemainingFreeSpins(User user) {

        FreeGameSession session = freeGameSessionRepository
                .findFirstByUserAndStatusOrderByCreatedAtDesc(user, "ACTIVE")
                .orElse(null);

        if (session == null) {
            return 0;
        }

        return session.getRemainingSpins();
    }
}