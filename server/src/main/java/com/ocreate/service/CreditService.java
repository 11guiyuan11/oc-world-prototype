package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.result.PageResult;
import com.ocreate.entity.CreditAccount;
import com.ocreate.entity.CreditHold;
import com.ocreate.entity.CreditLedger;
import com.ocreate.mapper.CreditAccountMapper;
import com.ocreate.mapper.CreditHoldMapper;
import com.ocreate.mapper.CreditLedgerMapper;
import com.ocreate.vo.CreditLedgerVO;
import com.ocreate.vo.CreditVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreditService {

    private final CreditAccountMapper accountMapper;
    private final CreditLedgerMapper ledgerMapper;
    private final CreditHoldMapper holdMapper;

    public CreditAccount getOrCreate(Long userId) {
        CreditAccount account = accountMapper.selectOne(Wrappers.<CreditAccount>lambdaQuery()
                .eq(CreditAccount::getUserId, userId)
                .last("LIMIT 1"));
        if (account != null) {
            return account;
        }
        account = new CreditAccount();
        account.setUserId(userId);
        account.setBalance(0);
        account.setTotalPurchased(0);
        account.setTotalConsumed(0);
        try {
            accountMapper.insert(account);
            return account;
        } catch (DuplicateKeyException e) {
            return accountMapper.selectOne(Wrappers.<CreditAccount>lambdaQuery()
                    .eq(CreditAccount::getUserId, userId)
                    .last("LIMIT 1"));
        }
    }

    public CreditVO balance(Long userId) {
        CreditAccount account = getOrCreate(userId);
        CreditVO vo = new CreditVO();
        vo.setBalance(account.getBalance());
        vo.setTotalPurchased(account.getTotalPurchased());
        vo.setTotalConsumed(account.getTotalConsumed());
        return vo;
    }

    public PageResult<CreditLedgerVO> ledger(Long userId, long current, long size) {
        Page<CreditLedger> page = new Page<>(Math.max(current, 1), Math.min(Math.max(size, 1), 100));
        Page<CreditLedger> result = ledgerMapper.selectPage(page,
                Wrappers.<CreditLedger>lambdaQuery()
                        .eq(CreditLedger::getUserId, userId)
                        .orderByDesc(CreditLedger::getId));
        return PageResult.of(result.convert(CreditLedgerVO::from));
    }

    @Transactional(rollbackFor = Exception.class)
    public void grant(Long userId, int points, String remark) {
        if (points <= 0) {
            throw new BusinessException(400, "CREDIT_4001", "赠送点数必须大于 0");
        }
        getOrCreate(userId);
        CreditAccount account = accountMapper.selectByUserIdForUpdate(userId);
        int after = account.getBalance() + points;
        account.setBalance(after);
        int rows = accountMapper.updateById(account);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "点数账户已被修改，请重试");
        }
        CreditLedger ledger = new CreditLedger();
        ledger.setUserId(userId);
        ledger.setChangeAmount(points);
        ledger.setBalanceAfter(after);
        ledger.setType("GRANT");
        ledger.setRefType("ADMIN");
        ledger.setIdempotencyKey("grant:" + UUID.randomUUID());
        ledger.setRemark(remark == null || remark.isBlank() ? "管理员赠送" : remark);
        ledgerMapper.insert(ledger);
    }

    @Transactional(rollbackFor = Exception.class)
    public void grantPurchase(Long userId, int points, Long orderId, String orderNo) {
        if (points <= 0) {
            throw new BusinessException(400, "CREDIT_4001", "购买点数必须大于 0");
        }
        String idempotencyKey = "purchase:" + orderNo;
        Long existing = ledgerMapper.selectCount(Wrappers.<CreditLedger>lambdaQuery()
                .eq(CreditLedger::getIdempotencyKey, idempotencyKey));
        if (existing != null && existing > 0) {
            return;
        }
        getOrCreate(userId);
        CreditAccount account = accountMapper.selectByUserIdForUpdate(userId);
        int after = account.getBalance() + points;
        account.setBalance(after);
        account.setTotalPurchased((account.getTotalPurchased() == null ? 0 : account.getTotalPurchased()) + points);
        int rows = accountMapper.updateById(account);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "点数账户已被修改，请重试");
        }
        CreditLedger ledger = new CreditLedger();
        ledger.setUserId(userId);
        ledger.setChangeAmount(points);
        ledger.setBalanceAfter(after);
        ledger.setType("PURCHASE");
        ledger.setRefType("ORDER");
        ledger.setRefId(orderId);
        ledger.setIdempotencyKey(idempotencyKey);
        ledger.setRemark("购买点数包：" + orderNo);
        ledgerMapper.insert(ledger);
    }

    @Transactional(rollbackFor = Exception.class)
    public void hold(Long userId, int points, String requestId, String feature) {
        if (points <= 0) {
            throw new BusinessException(400, "CREDIT_4001", "扣减点数必须大于 0");
        }
        getOrCreate(userId);
        CreditAccount account = accountMapper.selectByUserIdForUpdate(userId);
        if (account.getBalance() < points) {
            throw new BusinessException(400, "PLAN_3002",
                    "点数不足，本次需要 " + points + " 点，当前余额 " + account.getBalance() + " 点");
        }
        int after = account.getBalance() - points;
        account.setBalance(after);
        account.setTotalConsumed((account.getTotalConsumed() == null ? 0 : account.getTotalConsumed()) + points);
        int rows = accountMapper.updateById(account);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "点数账户已被修改，请重试");
        }

        CreditLedger ledger = new CreditLedger();
        ledger.setUserId(userId);
        ledger.setChangeAmount(-points);
        ledger.setBalanceAfter(after);
        ledger.setType("CONSUME");
        ledger.setRefType(feature);
        ledger.setIdempotencyKey("hold:" + requestId);
        ledger.setRemark("AI 调用预扣");
        ledgerMapper.insert(ledger);

        CreditHold hold = new CreditHold();
        hold.setUserId(userId);
        hold.setRequestId(requestId);
        hold.setAmount(points);
        hold.setStatus("HELD");
        hold.setFeature(feature);
        holdMapper.insert(hold);
    }

    @Transactional(rollbackFor = Exception.class)
    public void settle(String requestId) {
        CreditHold hold = holdMapper.selectOne(Wrappers.<CreditHold>lambdaQuery()
                .eq(CreditHold::getRequestId, requestId)
                .last("LIMIT 1"));
        if (hold != null && "HELD".equals(hold.getStatus())) {
            hold.setStatus("SETTLED");
            holdMapper.updateById(hold);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void release(Long userId, String requestId) {
        CreditHold hold = holdMapper.selectOne(Wrappers.<CreditHold>lambdaQuery()
                .eq(CreditHold::getRequestId, requestId)
                .last("LIMIT 1"));
        if (hold == null || !"HELD".equals(hold.getStatus())) {
            return;
        }
        CreditAccount account = accountMapper.selectByUserIdForUpdate(userId);
        int after = account.getBalance() + hold.getAmount();
        account.setBalance(after);
        account.setTotalConsumed(Math.max((account.getTotalConsumed() == null ? 0 : account.getTotalConsumed())
                - hold.getAmount(), 0));
        int rows = accountMapper.updateById(account);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "点数账户已被修改，请重试");
        }
        CreditLedger ledger = new CreditLedger();
        ledger.setUserId(userId);
        ledger.setChangeAmount(hold.getAmount());
        ledger.setBalanceAfter(after);
        ledger.setType("RELEASE");
        ledger.setRefType(hold.getFeature());
        ledger.setIdempotencyKey("release:" + requestId);
        ledger.setRemark("AI 调用失败退还");
        ledgerMapper.insert(ledger);

        hold.setStatus("RELEASED");
        holdMapper.updateById(hold);
    }
}
