package com.ocreate.vo;

import com.ocreate.entity.CreditLedger;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreditLedgerVO {

    private Long id;
    private Integer changeAmount;
    private Integer balanceAfter;
    private String type;
    private String remark;
    private LocalDateTime createTime;

    public static CreditLedgerVO from(CreditLedger ledger) {
        CreditLedgerVO vo = new CreditLedgerVO();
        vo.setId(ledger.getId());
        vo.setChangeAmount(ledger.getChangeAmount());
        vo.setBalanceAfter(ledger.getBalanceAfter());
        vo.setType(ledger.getType());
        vo.setRemark(ledger.getRemark());
        vo.setCreateTime(ledger.getCreateTime());
        return vo;
    }
}
