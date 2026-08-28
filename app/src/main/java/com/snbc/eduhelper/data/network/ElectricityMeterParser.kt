package com.snbc.eduhelper.data.network

import com.fleeksoft.ksoup.Ksoup
import com.snbc.eduhelper.data.model.DormElectricityInfo

object ElectricityMeterParser {

    private val numberRegex = Regex("""[-+]?\d+(?:\.\d+)?""")
    private val timeRegex = Regex("""\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}""")
    private val strInfoRegex = Regex("""strinfo\s*\+?=\s*["']([^"']+)["']""")

    /**
     * 解析宿舍电表 HTML 页面
     *
     * @param html 教务/电控系统返回的 HTML 字符串
     * @param defaultRoom 若页面中未解析出房间号时的兜底房间号
     * @return 解析后的 DormElectricityInfo 实体
     * @throws IllegalArgumentException 当房间号不存在或页面错误时抛出
     */
    fun parseHtml(html: String, defaultRoom: String = ""): DormElectricityInfo {
        val doc = Ksoup.parse(html)
        val listTable = doc.selectFirst(".listTable")

        if (listTable == null) {
            // 提取 strinfo 错误提示
            val strInfoMatch = strInfoRegex.find(html)
            val errorMsg = strInfoMatch?.groupValues?.get(1)?.replace("<br>", "")?.replace("&nbsp;", "")?.trim()
            val finalMsg = if (!errorMsg.isNullOrBlank()) {
                errorMsg
            } else {
                "房间号不存在或未通电，请检查输入（如 3-302、1-106）"
            }
            throw IllegalArgumentException(finalMsg)
        }

        var roomName = defaultRoom
        var concentratorNo = ""
        var channelNo = ""
        var meterNo = ""
        var baseBalance = 0.0
        var subsidyBalance = 0.0
        var totalBalance = 0.0
        var totalUsage = 0.0
        var meterType = "校园表"
        var meterCommStatus = "正常"
        var lightingStatus = "正常"
        var acStatus = "正常"
        var commTime = ""
        var instantPower = 0.0

        // 1. 房间标题 (如 3-302房间信息)
        val headerTh = listTable.selectFirst("th")
        if (headerTh != null) {
            val titleText = headerTh.text().trim()
            val parsedRoom = titleText.replace("房间信息", "").replace("信息", "").trim()
            if (parsedRoom.isNotBlank()) {
                roomName = parsedRoom
            }
        }

        // 2. 集中器号、通道号、电表号
        val jzqhEl = listTable.selectFirst("#jzqh")
        if (jzqhEl != null) concentratorNo = jzqhEl.text().trim()

        val tdhEl = listTable.selectFirst("#tdh")
        if (tdhEl != null) channelNo = tdhEl.text().trim()

        val dbhEl = listTable.selectFirst("#dbh")
        if (dbhEl != null) meterNo = dbhEl.text().trim()

        // 3. 逐行解析 TD 标签
        val rows = listTable.select("tr")
        for (row in rows) {
            val tds = row.select("td")
            for (i in 0 until tds.size) {
                val tdText = tds[i].text().trim()
                val nextTdText = if (i + 1 < tds.size) tds[i + 1].text().trim() else ""

                when {
                    tdText.contains("基本账户") -> {
                        baseBalance = extractNumber(nextTdText)
                    }
                    tdText.contains("电补账户") -> {
                        subsidyBalance = extractNumber(nextTdText)
                    }
                    tdText.contains("总余额") -> {
                        totalBalance = extractNumber(nextTdText)
                    }
                    tdText.contains("总用电量") -> {
                        totalUsage = extractNumber(nextTdText)
                    }
                    tdText.contains("电表通讯") -> {
                        meterCommStatus = nextTdText.ifEmpty { "正常" }
                    }
                    tdText.contains("照明通道") -> {
                        lightingStatus = nextTdText.ifEmpty { "正常" }
                    }
                    tdText.contains("空调通道") -> {
                        acStatus = nextTdText.ifEmpty { "正常" }
                    }
                    tdText.contains("电表类型") -> {
                        meterType = nextTdText.ifEmpty { "校园表" }
                    }
                }
            }
        }

        // 4. 解析时间戳 (从整个 HTML 或 SVG 中提取)
        val timeMatch = timeRegex.find(html)
        if (timeMatch != null) {
            commTime = timeMatch.value
        }

        // 5. 解析瞬时功率 (从 SVG 中的 id="Energy-1" 获取实际负载瓦数 W)
        val energy1El = doc.selectFirst("#Energy-1")
        if (energy1El != null) {
            val rawValue = energy1El.text().trim()
            instantPower = rawValue.toDoubleOrNull() ?: 0.0
        } else {
            val energy1Regex = Regex("""id=["']Energy-1["'][^>]*>([^<]+)<""")
            val energy1Match = energy1Regex.find(html)
            if (energy1Match != null) {
                instantPower = energy1Match.groupValues[1].trim().toDoubleOrNull() ?: 0.0
            }
        }

        // 6. 如果总用电量未能从表格中获取，从 SVG 中的 id="Energy" 获取兜底
        if (totalUsage == 0.0) {
            val energyEl = doc.selectFirst("#Energy")
            if (energyEl != null) {
                totalUsage = energyEl.text().trim().toDoubleOrNull() ?: 0.0
            } else {
                val energyRegex = Regex("""id=["']Energy["'][^>]*>([^<]+)<""")
                val energyMatch = energyRegex.find(html)
                if (energyMatch != null) {
                    totalUsage = energyMatch.groupValues[1].trim().toDoubleOrNull() ?: 0.0
                }
            }
        }

        return DormElectricityInfo(
            roomName = roomName,
            totalBalance = totalBalance,
            baseAccountBalance = baseBalance,
            subsidyAccountBalance = subsidyBalance,
            totalEnergyUsage = totalUsage,
            instantPower = instantPower,
            lightingChannelStatus = cleanStatus(lightingStatus),
            airConditionChannelStatus = cleanStatus(acStatus),
            communicationTime = commTime,
            meterNo = meterNo,
            concentratorNo = concentratorNo,
            meterType = meterType,
            meterCommunicationStatus = meterCommStatus
        )
    }

    private fun extractNumber(str: String): Double {
        val match = numberRegex.find(str) ?: return 0.0
        return match.value.toDoubleOrNull() ?: 0.0
    }

    private fun cleanStatus(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.contains("欠费") || trimmed.contains("断电") || trimmed.contains("关电") -> "欠费断电"
            trimmed.contains("开电") || trimmed.contains("正常") -> "正常开电"
            else -> trimmed.ifEmpty { "正常" }
        }
    }
}
