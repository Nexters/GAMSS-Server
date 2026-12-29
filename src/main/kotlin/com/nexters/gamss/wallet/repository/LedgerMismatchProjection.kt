package com.nexters.gamss.wallet.repository

/** 지갑 잔액([balance])과 원장 변동의 합([ledgerTotal])이 다른 주체 하나. 지갑이 없으면 잔액을 0 으로 본다. */
interface LedgerMismatchProjection {
    val subjectKey: String
    val balance: Long
    val ledgerTotal: Long
}
