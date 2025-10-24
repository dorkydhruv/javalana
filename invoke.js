#!/usr/bin/env node
const { Connection, Keypair, PublicKey, Transaction, TransactionInstruction, sendAndConfirmTransaction } = require('@solana/web3.js');
const fs = require('fs');

async function invoke() {
  const programId = new PublicKey(process.argv[2]);
  const connection = new Connection('http://localhost:8899', 'confirmed');
  const keypair = Keypair.fromSecretKey(
    new Uint8Array(JSON.parse(fs.readFileSync(`${process.env.HOME}/.config/solana/id.json`, 'utf-8')))
  );

  const tx = new Transaction().add(
    new TransactionInstruction({ keys: [], programId, data: Buffer.alloc(0) })
  );

  const signature = await sendAndConfirmTransaction(connection, tx, [keypair]);
  const txDetails = await connection.getTransaction(signature, { maxSupportedTransactionVersion: 0 });

  console.log('\nProgram logs:');
  txDetails?.meta?.logMessages?.forEach(log => console.log('  ' + log));
}

invoke().catch(console.error);

