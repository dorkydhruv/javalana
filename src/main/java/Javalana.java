import org.bytedeco.javacpp.*;
import org.bytedeco.llvm.LLVM.*;
import static org.bytedeco.llvm.global.LLVM.*;

/**
 * Javalana - Shouldn't have done this, but here we are.
 */
public class Javalana {
    public static void main(String[] args) {
        // initialize LLVM
        LLVMContextRef context = LLVMContextCreate();
        LLVMModuleRef module = LLVMModuleCreateWithNameInContext("javalana", context);
        LLVMSetTarget(module, "bpf");
        
        // types
        LLVMTypeRef i8 = LLVMInt8TypeInContext(context);
        LLVMTypeRef i64 = LLVMInt64TypeInContext(context);
        LLVMTypeRef i8_ptr = LLVMPointerType(i8, 0);
        LLVMTypeRef void_type = LLVMVoidTypeInContext(context);
        
        // create entrypoint: uint64_t entrypoint(uint8_t *input)
        LLVMTypeRef entrypoint_type = LLVMFunctionType(i64, i8_ptr, 1, 0);
        LLVMValueRef entrypoint = LLVMAddFunction(module, "entrypoint", entrypoint_type);
        LLVMSetLinkage(entrypoint, LLVMExternalLinkage);
        LLVMAddAttributeAtIndex(entrypoint, LLVMAttributeFunctionIndex,
            LLVMCreateStringAttribute(context, "noinline", 8, "", 0));
        
        // create basic block
        LLVMBasicBlockRef block = LLVMAppendBasicBlock(entrypoint, "entry");
        LLVMBuilderRef builder = LLVMCreateBuilderInContext(context);
        LLVMPositionBuilderAtEnd(builder, block);

        // create message
        String message = "Hello from Javalana!";
        LLVMValueRef msg = LLVMConstStringInContext(context, message, message.length(), 0);
        LLVMValueRef global_msg = LLVMAddGlobal(module, LLVMTypeOf(msg), "message");
        LLVMSetLinkage(global_msg, LLVMInternalLinkage);
        LLVMSetGlobalConstant(global_msg, 1);
        LLVMSetInitializer(global_msg, msg);
        LLVMSetAlignment(global_msg, 1);
        
        // sol_log_ syscall (0x207559bd)
        LLVMValueRef syscall = LLVMConstInt(i64, 544561597L, 0);
        LLVMTypeRef log_type = LLVMFunctionType(void_type, i8_ptr, 1, 0);
        LLVMTypeRef log_type2 = LLVMFunctionType(void_type, new PointerPointer<LLVMTypeRef>(i8_ptr, i64), 2, 0);
        LLVMValueRef log_ptr = LLVMBuildIntToPtr(builder, syscall, LLVMPointerType(log_type2, 0), "log");
        LLVMValueRef str_ptr = LLVMBuildBitCast(builder, global_msg, i8_ptr, "str");
        LLVMValueRef len = LLVMConstInt(i64, message.length() - 1, 0);
        
        // call sol_log_
        PointerPointer<LLVMValueRef> callArgs = new PointerPointer<>(str_ptr, len);
        LLVMBuildCall2(builder, log_type2, log_ptr, callArgs, 2, "");
        LLVMBuildRet(builder, LLVMConstInt(i64, 0, 0));
        
        // bitcode output
        if (LLVMWriteBitcodeToFile(module, "program.bc") != 0) {
            System.err.println("Error writing bitcode file");
            System.exit(1);
        }
        
        System.out.println("Check program.bc for the generated bitcode.");
        LLVMDisposeBuilder(builder);
        LLVMDisposeModule(module);
        LLVMContextDispose(context);
    }
}
