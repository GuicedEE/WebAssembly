// SPDX-License-Identifier: Apache-2.0
import org.teavm.model.*;
import org.teavm.model.instructions.*;
import org.teavm.model.text.ListingBuilder;
import org.teavm.model.util.PhiUpdater;
import org.teavm.model.util.RegisterAllocator;

/** Compiler-side control: same SSA for joins/loops, bounded storage for sparse graphs. */
public final class PhiStorageProbe {
    static void constant(BasicBlock block, Variable target, int value) {
        var instruction = new IntegerConstantInstruction();
        instruction.setReceiver(target); instruction.setConstant(value); block.add(instruction);
    }
    static void jump(BasicBlock from, BasicBlock to) {
        var instruction = new JumpInstruction(); instruction.setTarget(to); from.add(instruction);
    }
    static void branch(BasicBlock from, Variable condition, BasicBlock yes, BasicBlock no) {
        var instruction = new BranchingInstruction(BranchingCondition.GREATER);
        instruction.setOperand(condition); instruction.setConsequent(yes); instruction.setAlternative(no); from.add(instruction);
    }
    static Program joinedLoop() {
        var p = new Program();
        var condition = p.createVariable(); var value = p.createVariable(); var one = p.createVariable();
        var entry = p.createBasicBlock(); var left = p.createBasicBlock(); var right = p.createBasicBlock();
        var join = p.createBasicBlock(); var body = p.createBasicBlock(); var done = p.createBasicBlock();
        constant(entry, one, 1); branch(entry, condition, left, right);
        constant(left, value, 10); jump(left, join);
        constant(right, value, 20); jump(right, join);
        branch(join, value, body, done);
        var decrement = new BinaryInstruction(BinaryOperation.SUBTRACT, NumericOperandType.INT);
        decrement.setFirstOperand(value); decrement.setSecondOperand(one); decrement.setReceiver(value); body.add(decrement);
        jump(body, join);
        var exit = new ExitInstruction(); exit.setValueToReturn(value); done.add(exit);
        return p;
    }
    public static void main(String[] args) {
        Program p;
        if (args.length > 0 && args[0].equals("register")) {
            for (int size : new int[] {16, 9000}) {
                p = new Program(); p.createVariable();
                var input = p.createVariable(); var block = p.createBasicBlock();
                var previous = input;
                for (int i = 0; i < size; ++i) {
                    var next = p.createVariable(); var copy = new AssignInstruction();
                    copy.setAssignee(previous); copy.setReceiver(next); block.add(copy); previous = next;
                }
                var exit = new ExitInstruction(); exit.setValueToReturn(previous); block.add(exit);
                new RegisterAllocator((program, method) -> {
                    Object[] categories = new Object[program.variableCount()];
                    java.util.Arrays.fill(categories, "int"); return categories;
                }).allocateRegisters(new MethodReference("Test", "copies", ValueType.INTEGER, ValueType.INTEGER), p, false);
                int[] registers = new int[p.variableCount()]; registers[p.variableAt(1).getRegister()] = 42;
                boolean returned = false;
                for (var instruction : block) {
                    if (instruction instanceof AssignInstruction copy)
                        registers[copy.getReceiver().getRegister()] = registers[copy.getAssignee().getRegister()];
                    else if (instruction instanceof ExitInstruction out) {
                        if (registers[out.getValueToReturn().getRegister()] != 42) throw new AssertionError("Copy allocation changed result");
                        returned = true;
                    } else throw new AssertionError("Unexpected instruction");
                }
                if (!returned) throw new AssertionError("Missing return");
            }
            System.out.println("REGISTER_COPY_OK small large result=42");
        } else if (args.length == 0) {
            p = joinedLoop(); new PhiUpdater().updatePhis(p, 1);
            long phis = 0;
            for (var block : p.getBasicBlocks()) phis += block.getPhis().size();
            if (phis < 1) throw new AssertionError("Join/loop did not synthesize phis");
            System.out.print(new ListingBuilder().buildListing(p, ""));
            System.out.println("PHI_JOIN_LOOP_OK");
        } else {
            p = new Program();
            for (int i = 0; i < 12000; ++i) p.createVariable();
            BasicBlock previous = null;
            for (int i = 0; i < 3000; ++i) {
                var block = p.createBasicBlock();
                if (previous != null) jump(previous, block);
                previous = block;
            }
            previous.add(new ExitInstruction());
            new PhiUpdater().updatePhis(p, 0);
            for (var block : p.getBasicBlocks())
                if (!block.getPhis().isEmpty()) throw new AssertionError("Sparse graph acquired phis");
            System.out.println("PHI_SPARSE_OK blocks=3000 variables=12000");
        }
    }
}
