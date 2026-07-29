# BridgeCash 

**Sending mobile money (like bKash) even when you have no internet — using Bluetooth.**

## What is this project?

Imagine you want to send money to a friend using bKash, but you have no internet connection. Normally, that's impossible — mobile money apps need the internet to talk to the bank's server.

BridgeCash solves this problem. It lets phones pass a transaction to each other over **Bluetooth**, like passing a note from person to person, until the note reaches someone who *does* have internet. That person's phone then delivers the transaction to the server — and the payment goes through.

This project is a **demo backend** (the "server side") that shows how this whole system could work.

## How does it work? 

1. **You send money** — your phone creates a small, encrypted transaction packet.
2. **No internet? No problem** — your phone passes that packet to nearby phones over Bluetooth.
3. **The packet keeps hopping** — from phone to phone, like a chain of people passing a letter — until it reaches a phone that has internet. This phone is called a **"bridge node."**
4. **Delivery** — the bridge node uploads the packet to the server, and the transaction is completed safely.

Along the way, the system makes sure that:
- The same transaction never gets processed twice, even if several bridge phones upload it at the same time.
- Old or reused packets are rejected, so no one can replay a transaction to steal money.
- Transaction data is encrypted so it stays private while it hops between phones.

## Features

- **Mesh Network Simulator** — Lets you pretend there's a whole network of phones out there. You can create fake devices, inject a transaction packet into the "mesh," and simulate it hopping from device to device (this hopping is called "gossiping"), then simulate it being flushed to the server.
- **Bridge Ingestion Endpoint** — This is the real, main door into the system. It's the endpoint that a phone with internet (a "bridge node") uses to hand over the packets it collected from offline phones.
- **Idempotency Handling** — A safety net that stops the same transaction from being processed twice, even if several bridge phones happen to upload the same packet at the same time.
- **Packet Freshness Validation** — Every packet has an expiry window (TTL, or "Time-To-Live"). If a packet is too old or has already been used, it gets rejected — this stops someone from re-using an old transaction to trick the system.
- **Hybrid Encryption** — Transaction contents are locked with AES-256-GCM, and the key to unlock them is itself locked with RSA-OAEP. In short: even if someone intercepts a packet while it's hopping across the mesh, they can't read or tamper with it.
- **In-Memory Database** — Uses H2, a lightweight database that lives in memory. No installation or setup — it's ready the moment you run the app.
- **Demo Dashboard** — A built-in web page (powered by Thymeleaf) where you can watch the simulated mesh, accounts, and live transactions as they happen.

## What do I need to run it?

- **Java 21** or newer installed on your computer
- That's it — the project comes with everything else it needs built in.

## How do I run it?

Open the project on VS Code and run it on terminal:

```
./mvnw spring-boot:run
```

Once it starts, open your browser and go to:
```
http://localhost:8080
```

## How to stop it

Go back to the terminal where it's running and press:
```
Ctrl + C
```
Then close the browser tab. This shuts down the server.

## Technologies Used

- **Java 21**
- **Spring Boot 3.3.5** (Web, Data JPA, Thymeleaf, Validation)
- **H2 Database** (In-memory)
- **Maven** for build and dependency management

