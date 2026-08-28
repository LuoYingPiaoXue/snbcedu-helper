package com.snbc.eduhelper.data.mock

import com.snbc.eduhelper.data.model.DormElectricityInfo

object ElectricityMockData {

    val mockNormalInfo = DormElectricityInfo(
        roomName = "3-302",
        totalBalance = 28.50,
        baseAccountBalance = 28.50,
        subsidyAccountBalance = 0.0,
        totalEnergyUsage = 5736.55,
        instantPower = 152.0,
        lightingChannelStatus = "正常开电",
        airConditionChannelStatus = "正常开电",
        communicationTime = "2026-08-26 11:20:00",
        meterNo = "900000000001",
        concentratorNo = "100005",
        meterType = "校园表",
        meterCommunicationStatus = "正常"
    )

    val mockLowBalanceInfo = DormElectricityInfo(
        roomName = "3-302",
        totalBalance = 4.06,
        baseAccountBalance = 4.06,
        subsidyAccountBalance = 0.0,
        totalEnergyUsage = 5736.55,
        instantPower = 0.0,
        lightingChannelStatus = "正常开电",
        airConditionChannelStatus = "正常开电",
        communicationTime = "2026-08-26 11:20:00",
        meterNo = "900000000001",
        concentratorNo = "100005",
        meterType = "校园表",
        meterCommunicationStatus = "正常"
    )

    val mockDebtInfo = DormElectricityInfo(
        roomName = "1-102",
        totalBalance = -12.40,
        baseAccountBalance = -12.40,
        subsidyAccountBalance = 0.0,
        totalEnergyUsage = 7584.07,
        instantPower = 0.0,
        lightingChannelStatus = "欠费断电",
        airConditionChannelStatus = "欠费断电",
        communicationTime = "2026-08-26 11:20:00",
        meterNo = "900000000002",
        concentratorNo = "100001",
        meterType = "校园表",
        meterCommunicationStatus = "正常"
    )
}
