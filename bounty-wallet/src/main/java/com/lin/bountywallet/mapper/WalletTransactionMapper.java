package com.lin.bountywallet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lin.bountywallet.entity.WalletTransaction;
import org.apache.ibatis.annotations.Mapper;

/**
 * 钱包交易Mapper接口
 */
@Mapper
public interface WalletTransactionMapper extends BaseMapper<WalletTransaction> {
}
