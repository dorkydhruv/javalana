#!/usr/bin/env bash
set -e

echo "Building Javalana..."

# Generate bitcode directly
mvn -q compile exec:java -Dexec.mainClass="Javalana"

# Link to sBPF
sbpf-linker --cpu v3 --export entrypoint --output program.so program.bc 2>&1 | grep -vE "^unable to (read dir|open LLVM shared lib)" || true

echo "Check program.so for the program file."

# Deploy (optional - requires running test validator)
if command -v solana >/dev/null 2>&1; then
  solana program deploy program.so || echo "⚠️  Deployment failed (is test validator running?)"
else
  echo "⚠️  Solana CLI not found, skipping deployment"
fi

echo ""
echo "Done! Invoke with: node invoke.js <PROGRAM_ID>"
