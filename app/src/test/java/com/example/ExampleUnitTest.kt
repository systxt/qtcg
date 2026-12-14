package com.example

import com.example.model.CardTier
import com.example.model.PerformancePart
import com.example.model.UserCard
import com.example.model.VehicleDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testParseQuantumCardQrPayload() {
        val payload = "QUANTUMTCG://CARD?id=porsche-911-gt3rs&serial=#0042/0500&code=AUTOTCG-POR-911GT3RS"
        val parsed = VehicleDatabase.parsePayload(payload)

        assertNotNull("Parsed result should not be null", parsed)
        assertEquals("porsche-911-gt3rs", parsed?.carModel?.modelId)
        assertEquals("#0042/0500", parsed?.serialNumber)
        assertEquals(CardTier.A, parsed?.carModel?.tier)
        assertEquals(false, parsed?.isTransfer)
    }

    @Test
    fun testParseDirectCodePayload() {
        val payload = "AUTOTCG-BUG-PURSPORT"
        val parsed = VehicleDatabase.parsePayload(payload)

        assertNotNull("Direct code should resolve Bugatti Chiron", parsed)
        assertEquals("bugatti-chiron-pur-sport", parsed?.carModel?.modelId)
        assertEquals(CardTier.S, parsed?.carModel?.tier)
    }

    @Test
    fun testPerformanceUpgradesBoostStats() {
        val model = VehicleDatabase.findById("toyota-supra-mk4")
        assertNotNull(model)
        assertEquals(CardTier.B, model!!.tier)

        val stockCard = UserCard(
            instanceId = "test-supra",
            modelId = model.modelId,
            serialNumber = "#0001/1200",
            scannedAtTimestamp = System.currentTimeMillis(),
            formattedScanDate = "Nov 1, 2026",
            carModel = model
        )

        val tunedCard = stockCard.copy(
            ecuLevel = 2,
            turboLevel = 1,
            tireLevel = 1
        )

        // Base HP was 320. ECU lv2 (+50) + Turbo lv1 (+45) = 415 HP
        assertEquals(415, tunedCard.currentHp)
        assertTrue("0-60 time should be faster than stock", tunedCard.currentZeroToSixtySec < stockCard.currentZeroToSixtySec)
        assertTrue("Performance rating should be higher than stock", tunedCard.performanceRating > stockCard.performanceRating)
    }

    @Test
    fun testTransferPayloadParsing() {
        val payload = "QUANTUMTCG://TRANSFER?token=TX-TEST1234&id=dodge-challenger-demon170&serial=#0005/0750"
        val parsed = VehicleDatabase.parsePayload(payload)

        assertNotNull(parsed)
        assertTrue(parsed!!.isTransfer)
        assertEquals("TX-TEST1234", parsed.transferToken)
        assertEquals("dodge-challenger-demon170", parsed.carModel.modelId)
        assertEquals(CardTier.S, parsed.carModel.tier)
    }

    @Test
    fun testUserAccountCreationAndSync() {
        val account = com.example.model.UserAccount(
            userId = "QUANTUM-ABC12345",
            email = "pilot@quantumtcg.com",
            username = "ApexDrifter99"
        )
        assertEquals("QUANTUM-ABC12345", account.userId)
        assertEquals("ApexDrifter99", account.username)
        assertEquals("ApexDrifter99", account.driverTag) // backward compat test
        assertEquals("Email", account.authProvider)
        assertTrue(account.isCloudSynced)
        assertTrue(account.registeredTimestamp > 0)
    }

    @Test
    fun testSocialSignInProviders() {
        val googleAccount = com.example.model.UserAccount(
            userId = "QUANTUM-GGL001",
            email = "driver.google@gmail.com",
            username = "GoogleRacer_101",
            authProvider = "Google"
        )
        assertEquals("Google", googleAccount.authProvider)
        assertEquals("GoogleRacer_101", googleAccount.username)

        val appleAccount = com.example.model.UserAccount(
            userId = "QUANTUM-APL002",
            email = "driver.apple@icloud.com",
            username = "ApplePilot_202",
            authProvider = "Apple"
        )
        assertEquals("Apple", appleAccount.authProvider)
        assertEquals("ApplePilot_202", appleAccount.username)

        val microsoftAccount = com.example.model.UserAccount(
            userId = "QUANTUM-MSFT003",
            email = "driver.xbox@live.com",
            username = "ForzaDriver_303",
            authProvider = "Microsoft"
        )
        assertEquals("Microsoft", microsoftAccount.authProvider)
        assertEquals("ForzaDriver_303", microsoftAccount.username)

        val discordAccount = com.example.model.UserAccount(
            userId = "QUANTUM-DSC004",
            email = "driver#1234@discord.gg",
            username = "DiscordDrifter_404",
            authProvider = "Discord"
        )
        assertEquals("Discord", discordAccount.authProvider)
        assertEquals("DiscordDrifter_404", discordAccount.username)
    }

    @Test
    fun testLuckyBoxRewardsGeneration() {
        val rewards = com.example.model.LuckyBoxReward.generateRandomBoxes()
        assertEquals(6, rewards.size)
        // Ensure all 6 have valid title, description, and bonus display
        assertTrue(rewards.all { it.title.isNotBlank() })
        assertTrue(rewards.all { it.description.isNotBlank() })
        assertTrue(rewards.all { it.hpBonusDisplay.isNotBlank() })
        // Check that at least one is a Quantum Overclock
        assertTrue(rewards.any { it.isOverclock })
    }

    @Test
    fun testStatBattleRivalSquads() {
        val rivals = com.example.model.RivalSquad.ALL_RIVALS
        assertEquals(3, rivals.size)
        assertTrue(rivals.all { it.carModels.size == 3 })
        assertTrue(rivals.all { it.totalHp > 500 })
        assertTrue(rivals.all { it.totalTopSpeedMph > 300 })
        assertTrue(rivals.all { it.totalBattleScore > 0 })
    }
}
