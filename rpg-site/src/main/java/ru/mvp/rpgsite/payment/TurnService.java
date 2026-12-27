package ru.mvp.rpgsite.payment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class TurnService {

    private final UserAccountRepository users;
    private final SubscriptionService subscriptions;

    public TurnService(UserAccountRepository users, SubscriptionService subscriptions) {
        this.users = users;
        this.subscriptions = subscriptions;
    }

    @Transactional(readOnly = true)
    public int balance(Long userId) {
        return users.findById(userId).map(UserAccount::getTurnsBalance).orElse(0);
    }

    @Transactional
    public int grant(UserAccount user, int turns) {
        if (turns <= 0) {
            return balance(user.getId());
        }
        UserAccount account = users.findByIdForUpdate(user.getId())
                .orElseThrow(() -> new BusinessException("Аккаунт не найден."));
        account.setTurnsBalance(account.getTurnsBalance() + turns);
        users.save(account);
        return account.getTurnsBalance();
    }

    @Transactional
    public int consume(UserAccount user, int turns) {
        if (turns < 1) {
            throw new BusinessException("Число ходов должно быть больше нуля.");
        }
        UserAccount account = users.findByIdForUpdate(user.getId())
                .orElseThrow(() -> new BusinessException("Аккаунт не найден."));
        if (subscriptions.isActive(account.getId())) {
            return account.getTurnsBalance();
        }
        if (account.getTurnsBalance() < turns) {
            throw new BusinessException("Ходы закончились. Купите пакет ходов или оформите подписку.");
        }
        account.setTurnsBalance(account.getTurnsBalance() - turns);
        users.save(account);
        return account.getTurnsBalance();
    }
}
