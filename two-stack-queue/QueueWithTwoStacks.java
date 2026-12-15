import java.util.NoSuchElementException;
import java.util.Stack;

/** A FIFO queue reconstructed from assignment 2, question 1. */
public class QueueWithTwoStacks {
    private final Stack<Integer> mainStack = new Stack<>();
    private final Stack<Integer> helper = new Stack<>();

    public void enQueue(int value) {
        mainStack.push(value);
    }

    public int deQueue() {
        if (mainStack.isEmpty()) {
            throw new NoSuchElementException("The queue is empty.");
        }
        while (!mainStack.isEmpty()) {
            helper.push(mainStack.pop());
        }
        int head = helper.pop();
        while (!helper.isEmpty()) {
            mainStack.push(helper.pop());
        }
        return head;
    }

    public static void main(String[] args) {
        QueueWithTwoStacks queue = new QueueWithTwoStacks();
        queue.enQueue(10);
        queue.enQueue(20);
        System.out.println(queue.deQueue());
        queue.enQueue(30);
        System.out.println(queue.deQueue());
        System.out.println(queue.deQueue());
    }
}
