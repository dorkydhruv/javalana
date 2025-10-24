# Javalana

Compile shit to Solana programs via LLVM bitcode.

## What It Does

Java → LLVM bitcode → Solana sBPF → on-chain execution

Uses JavaCPP to call LLVM C API directly, generating bitcode without intermediate text representation.

## Quick Start

```bash
./build.sh
node invoke.js <PROGRAM_ID>
```

Expected output: `Program log: Hello from Javalana!`

## Setup

```bash
# Install dependencies
brew install llvm
cargo install sbpf-linker
```

## How Solana Syscalls Work

Syscalls are memory-mapped function pointers. Cast the address to a function pointer and call it:

```java
// sol_log_ lives at 0x207559bd
LLVMValueRef syscall_addr = LLVMConstInt(i64, 544561597L, 0);
LLVMValueRef func_ptr = LLVMBuildIntToPtr(builder, syscall_addr,
    LLVMPointerType(log_type, 0), "log");
LLVMBuildCall2(builder, log_type, func_ptr, args, 2, "");
```

In the end we're just generating LLVM bitcode that Solana can understand, and then linking it to sBPF with `sbpf-linker`.

## Resources

- [JavaCPP LLVM](https://github.com/bytedeco/javacpp-presets/tree/master/llvm)
- [Solana Docs](https://docs.solana.com/)
