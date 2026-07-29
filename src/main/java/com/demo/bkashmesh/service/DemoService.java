package com.demo.bkashmesh.service;

import com.demo.bkashmesh.crypto.HybridCryptoService;
import com.demo.bkashmesh.crypto.ServerKeyHolder;
import com.demo.bkashmesh.model.Account;
import com.demo.bkashmesh.model.AccountRepository;
import com.demo.bkashmesh.model.MeshPacket;
import com.demo.bkashmesh.model.PaymentInstruction;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.UUID;

/**
 * Helper service that:
 * - seeds demo accounts on startup
 * - simulates "sender phone creates an encrypted packet" flow
 */
@Service
public class DemoService {

    private static final Logger log = LoggerFactory.getLogger(DemoService.class);

    @Autowired
    private AccountRepository accounts;
    @Autowired
    private HybridCryptoService crypto;
    @Autowired
    private ServerKeyHolder serverKey;

    @PostConstruct
    public void seedAccounts() {
        if (accounts.count() == 0) {
            accounts.save(new Account("ahnaf12", "Ahnaf", new BigDecimal("5000.00")));
            accounts.save(new Account("borhan23", "Borhan", new BigDecimal("1000.00")));
            accounts.save(new Account("adib11", "Adib", new BigDecimal("2500.00")));
            accounts.save(new Account("tanim18", "Tanim", new BigDecimal("500.00")));
            log.info("Seeded 4 demo accounts");
        }
    }

    /**
     * Simulates the sender's phone:
     * 1. Build a PaymentInstruction with a fresh nonce + signedAt timestamp.
     * 2. Encrypt with the server's public key (hybrid RSA+AES).
     * 3. Wrap in a MeshPacket with TTL.
     *
     * In a real Android app, this exact code (minus the server-side reference)
     * would run on the phone. The phone would have already cached the server's
     * public key during a previous online session.
     */
    public MeshPacket createPacket(String senderVpa, String receiverVpa,
            BigDecimal amount, String pin, int ttl) throws Exception {
        if (senderVpa.equals(receiverVpa)) {
            throw new IllegalArgumentException("Sender and receiver cannot be the same");
        }

        PaymentInstruction instruction = new PaymentInstruction(
                senderVpa,
                receiverVpa,
                amount,
                sha256Hex(pin),
                UUID.randomUUID().toString(), // nonce â€” guarantees uniqueness
                Instant.now().toEpochMilli() // signedAt â€” for freshness check
        );

        String ciphertext = crypto.encrypt(instruction, serverKey.getPublicKey());

        MeshPacket packet = new MeshPacket();
        packet.setPacketId(UUID.randomUUID().toString());
        packet.setTtl(ttl);
        packet.setCreatedAt(Instant.now().toEpochMilli());
        packet.setCiphertext(ciphertext);
        return packet;
    }

    private String sha256Hex(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(input.getBytes());
        StringBuilder hex = new StringBuilder();
        for (byte b : hash)
            hex.append(String.format("%02x", b));
        return hex.toString();
    }
}
