package com.snbc.eduhelper

import com.snbc.eduhelper.data.network.ElectricityMeterParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ElectricityMeterParserTest {

    @Test
    fun testNormalMeterHtmlParsing() {
        val sampleHtml = """
            <!DOCTYPE html>
            <html>
            <body>
            <table class="listTable">
				<tr>
					<th colspan="7">3-302房间信息</th>
				</tr>
				<tr>
					<td>集中器号:</td>
					<td id="jzqh">100005</td>	
					<td>通道号:</td>
					<td id="tdh">0</td>	
					<td>电表号:</td>
					<td id="dbh">900000000001</td>	
					<td id="db1" rowspan="4">
                        <img src="sys!shownum.action?gongl=152&&bid=837" />
					</td>																
				</tr>				
				<tr>
					<td>基本账户:</td>
					<td id="sjbzh">4.0572元</td>	
					<td>电补账户:</td>
					<td>0元</td>	
					<td>总余额：</td>
					<td>4.0572元</td>																		
				</tr>					
				<tr>
					<td>总用电量:</td>
					<td>5736.55度</td>	
					<td>电表类型</td>
					<td>校园表</td>	
					<td>电表通讯:</td>
					<td><font color="green">正常</font></td>																		
				</tr>	
				<tr>
					<td>照明通道:</td>
					<td><font color="blue">正常</font></td>
					<td>空调通道:</td>
					<td><font color="blue">正常</font></td>	
					<td>电表类型</td>
					<td>校园表</td>																
				</tr>	
			</table>
            <svg>
                <text id="Energy-1">000000152</text>
            </svg>
            <span>通讯时间：2026-07-11 17:41:34</span>
            </body>
            </html>
        """.trimIndent()

        val info = ElectricityMeterParser.parseHtml(sampleHtml, "3-302")
        assertEquals("3-302", info.roomName)
        assertEquals(4.0572, info.totalBalance, 0.0001)
        assertEquals(4.0572, info.baseAccountBalance, 0.0001)
        assertEquals(0.0, info.subsidyAccountBalance, 0.0001)
        assertEquals(5736.55, info.totalEnergyUsage, 0.0001)
        assertEquals(152.0, info.instantPower, 0.0001)
        assertEquals("900000000001", info.meterNo)
        assertEquals("100005", info.concentratorNo)
        assertEquals("2026-07-11 17:41:34", info.communicationTime)
        assertEquals("正常开电", info.lightingChannelStatus)
        assertEquals("正常开电", info.airConditionChannelStatus)
        assertFalse(info.isDebt)
        assertEquals("4.06", info.formattedTotalBalance)
    }

    @Test
    fun testDebtMeterHtmlParsing() {
        val debtHtml = """
            <!DOCTYPE html>
            <html>
            <body>
            <table class="listTable">
				<tr>
					<th colspan="7">1-102房间信息</th>
				</tr>
				<tr>
					<td>集中器号:</td>
					<td id="jzqh">100001</td>	
					<td>通道号:</td>
					<td id="tdh">0</td>	
					<td>电表号:</td>
					<td id="dbh">900000000002</td>	
					<td id="db1"></td>																
				</tr>				
				<tr>
					<td>基本账户:</td>
					<td id="sjbzh">-1431.9525元</td>	
					<td>电补账户:</td>
					<td>0元</td>	
					<td>总余额：</td>
					<td>-1431.9525元</td>																		
				</tr>					
				<tr>
					<td>总用电量:</td>
					<td>7584.07度</td>	
					<td>电表类型</td>
					<td>校园表</td>	
					<td>电表通讯:</td>
					<td>电表通讯失败</td>																		
				</tr>	
				<tr>
					<td>照明通道:</td>
					<td>欠费断电</td>
					<td>空调通道:</td>
					<td>欠费断电</td>	
					<td>电表类型</td>
					<td>校园表</td>																
				</tr>	
			</table>
            <span>2026-08-26 11:19:23</span>
            </body>
            </html>
        """.trimIndent()

        val info = ElectricityMeterParser.parseHtml(debtHtml, "1-102")
        assertEquals("1-102", info.roomName)
        assertEquals(-1431.9525, info.totalBalance, 0.0001)
        assertTrue(info.isDebt)
        assertEquals("-1431.95", info.formattedTotalBalance)
        assertEquals(7584.07, info.totalEnergyUsage, 0.0001)
        assertEquals("欠费断电", info.lightingChannelStatus)
        assertEquals("欠费断电", info.airConditionChannelStatus)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidRoomThrowsException() {
        val errorHtml = """
            <!DOCTYPE html>
            <html>
            <head>
            <script type="text/javascript">
            var strinfo="";
            strinfo+="请重新输入房间名称！<br>";
            if (strinfo!="") {
                $.messager.alert('提示',strinfo,'info');
            }
            </script>
            </head>
            <body></body>
            </html>
        """.trimIndent()

        ElectricityMeterParser.parseHtml(errorHtml, "99-999")
    }

    @Test
    fun testBalanceStatusThresholds() {
        val debtInfo = com.snbc.eduhelper.data.model.DormElectricityInfo(totalBalance = 0.0)
        assertEquals(com.snbc.eduhelper.data.model.DormElectricityInfo.BalanceStatus.DEBT, debtInfo.balanceStatus)
        assertTrue(debtInfo.isDebt)
        assertFalse(debtInfo.isLowBalance)

        val debtNegativeInfo = com.snbc.eduhelper.data.model.DormElectricityInfo(totalBalance = -12.5)
        assertEquals(com.snbc.eduhelper.data.model.DormElectricityInfo.BalanceStatus.DEBT, debtNegativeInfo.balanceStatus)

        val lowInfo = com.snbc.eduhelper.data.model.DormElectricityInfo(totalBalance = 4.06)
        assertEquals(com.snbc.eduhelper.data.model.DormElectricityInfo.BalanceStatus.LOW, lowInfo.balanceStatus)
        assertFalse(lowInfo.isDebt)
        assertTrue(lowInfo.isLowBalance)

        val lowBoundaryInfo = com.snbc.eduhelper.data.model.DormElectricityInfo(totalBalance = 5.00)
        assertEquals(com.snbc.eduhelper.data.model.DormElectricityInfo.BalanceStatus.LOW, lowBoundaryInfo.balanceStatus)
        assertTrue(lowBoundaryInfo.isLowBalance)

        val sufficientInfo = com.snbc.eduhelper.data.model.DormElectricityInfo(totalBalance = 5.01)
        assertEquals(com.snbc.eduhelper.data.model.DormElectricityInfo.BalanceStatus.SUFFICIENT, sufficientInfo.balanceStatus)
        assertFalse(sufficientInfo.isLowBalance)
        assertFalse(sufficientInfo.isDebt)
    }
}
