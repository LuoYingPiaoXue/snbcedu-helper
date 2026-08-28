package com.snbc.eduhelper.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DormElectricityInfo(
    val roomName: String = "",
    val totalBalance: Double = 0.0,
    val baseAccountBalance: Double = 0.0,
    val subsidyAccountBalance: Double = 0.0,
    val totalEnergyUsage: Double = 0.0,
    val instantPower: Double = 0.0,
    val lightingChannelStatus: String = "正常",
    val airConditionChannelStatus: String = "正常",
    val communicationTime: String = "",
    val meterNo: String = "",
    val concentratorNo: String = "",
    val meterType: String = "校园表",
    val meterCommunicationStatus: String = "正常"
) {
    enum class BalanceStatus {
        DEBT,       // 欠费 (<= 0.0)
        LOW,        // 余额不足 (0.0 < totalBalance <= 5.0)
        SUFFICIENT  // 余额充足 (> 5.0)
    }

    /**
     * 余额状态（分界线为 5.00 元）
     */
    val balanceStatus: BalanceStatus
        get() = when {
            totalBalance <= 0.0 -> BalanceStatus.DEBT
            totalBalance <= 5.0 -> BalanceStatus.LOW
            else -> BalanceStatus.SUFFICIENT
        }

    /**
     * 是否欠费 (总余额 <= 0)
     */
    val isDebt: Boolean
        get() = totalBalance <= 0.0

    /**
     * 是否余额不足 (0 < 总余额 <= 5.00)
     */
    val isLowBalance: Boolean
        get() = totalBalance > 0.0 && totalBalance <= 5.0

    /**
     * 格式化总余额显示 (保留 2 位小数)
     */
    val formattedTotalBalance: String
        get() = String.format("%.2f", totalBalance)

    /**
     * 格式化基本账户余额
     */
    val formattedBaseBalance: String
        get() = String.format("%.2f", baseAccountBalance)

    /**
     * 格式化电补账户余额
     */
    val formattedSubsidyBalance: String
        get() = String.format("%.2f", subsidyAccountBalance)

    /**
     * 格式化总用电量
     */
    val formattedEnergyUsage: String
        get() = String.format("%.2f", totalEnergyUsage)

    /**
     * 格式化瞬时功率显示 (如 0 W, 150 W, 1500 W (1.5 kW))
     */
    val formattedInstantPower: String
        get() = if (instantPower >= 1000.0) {
            "${instantPower.toInt()} W (${String.format("%.1f", instantPower / 1000.0)} kW)"
        } else {
            "${instantPower.toInt()} W"
        }
}
