package com.lin.bountytask.feign;

import com.lin.bountytask.dto.Result;
import com.lin.bountytask.dto.SettleRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * 钱包服务 Feign 客户端
 */
@FeignClient(name = "bounty-wallet")
public interface WalletFeignClient {
    
    /**
     * 任务结算
     */
    @PostMapping("/wallet/settle")
    Result<Void> settleTask(
            @RequestParam("publisherId") Long publisherId,
            @RequestParam("hunterId") Long hunterId,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("taskId") Long taskId,
            @RequestParam(value = "simulateError", required = false, defaultValue = "false") Boolean simulateError
    );
}
